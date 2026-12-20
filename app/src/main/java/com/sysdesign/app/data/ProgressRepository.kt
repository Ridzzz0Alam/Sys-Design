package com.sysdesign.app.data

import android.content.Context
import com.sysdesign.app.data.local.LocalStore
import com.sysdesign.app.data.model.AnswerRecord
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.CardSchedule
import com.sysdesign.app.data.model.GameScore
import com.sysdesign.app.data.model.GameType
import com.sysdesign.app.data.model.PracticeMode
import com.sysdesign.app.data.model.PracticeRecord
import com.sysdesign.app.data.model.Question
import com.sysdesign.app.data.model.Settings
import com.sysdesign.app.data.remote.SyncApi
import com.sysdesign.app.data.remote.mergeWith
import com.sysdesign.app.data.remote.toPayload
import com.sysdesign.app.domain.Days
import com.sysdesign.app.domain.Lessons
import com.sysdesign.app.domain.Practice
import com.sysdesign.app.domain.Srs
import com.sysdesign.app.domain.Streaks
import com.sysdesign.app.domain.Xp
import com.sysdesign.app.notify.ReminderScheduler
import com.sysdesign.app.widget.StreakWidget
import com.sysdesign.app.work.SyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class AnswerOutcome(
    val correct: Boolean,
    val xpGained: Int,
    val streak: Int,
    /** Set when this answer reached a new streak milestone (7, 30, 100, 365). */
    val milestone: Int?,
)

data class PracticeOutcome(
    val correct: Boolean,
    val xpGained: Int,
    /** True when today's practice XP cap was already reached. */
    val capped: Boolean,
)

/** All reads and writes of progress go through here. */
class ProgressRepository(
    private val context: Context,
    private val store: LocalStore,
    private val api: SyncApi,
    private val appScope: CoroutineScope,
) {
    val state: StateFlow<AppState> = store.state

    suspend fun completeOnboarding(settings: Settings) {
        val s = store.update { it.copy(onboarded = true, settings = settings) }
        ReminderScheduler.scheduleAll(context, s.settings)
    }

    suspend fun updateSettings(transform: (Settings) -> Settings) {
        val s = store.update { it.copy(settings = transform(it.settings)) }
        ReminderScheduler.scheduleAll(context, s.settings)
        SyncWorker.schedulePeriodic(context, s.settings)
    }

    suspend fun answer(question: Question, chosen: Int): AnswerOutcome {
        val today = Days.today()
        val correct = chosen == question.answer
        var outcome: AnswerOutcome? = null
        store.update { st ->
            if (st.answers.any { it.day == today }) {
                // Already answered today: keep the first answer.
                val rec = st.answers.first { it.day == today }
                outcome = AnswerOutcome(rec.correct, 0, Streaks.current(st.activeDays, st.frozenDays, today), null)
                return@update st
            }
            val gained = if (correct) Xp.CORRECT_ANSWER else Xp.WRONG_ANSWER
            val withAnswer = st.copy(
                answers = st.answers + AnswerRecord(today, question.id, chosen, correct, System.currentTimeMillis()),
            ).addXp(today, gained).markActive(today)
            val streak = Streaks.current(withAnswer.activeDays, withAnswer.frozenDays, today)
            val milestone = Streaks.MILESTONES.firstOrNull { it == streak && it !in st.celebratedMilestones }
            val rewarded = if (milestone != null) {
                withAnswer.copy(
                    celebratedMilestones = withAnswer.celebratedMilestones + milestone,
                    freezes = (withAnswer.freezes + 1).coerceAtMost(Streaks.MAX_FREEZES),
                ).addXp(today, Xp.MILESTONE_BONUS)
            } else withAnswer
            outcome = AnswerOutcome(correct, gained + if (milestone != null) Xp.MILESTONE_BONUS else 0, streak, milestone)
            rewarded
        }
        afterChange()
        return outcome!!
    }

    /**
     * Records an extra-practice or mistakes-queue answer. It never changes the daily answer or
     * streak milestones, but it does count as activity for today.
     */
    suspend fun answerPractice(question: Question, chosen: Int, mode: PracticeMode): PracticeOutcome {
        val today = Days.today()
        val correct = chosen == question.answer
        var gained = 0
        store.update { st ->
            gained = Practice.xpFor(st, today, mode, correct)
            val record = PracticeRecord(
                id = UUID.randomUUID().toString(),
                questionId = question.id,
                chosen = chosen,
                correct = correct,
                mode = mode,
                day = today,
                at = System.currentTimeMillis(),
                xp = gained,
            )
            st.copy(practice = st.practice + record).addXp(today, gained).markActive(today)
        }
        afterChange()
        return PracticeOutcome(correct, gained, capped = gained == 0 && correct)
    }

    suspend fun reviewCard(cardId: String, quality: Int) {
        val today = Days.today()
        store.update { st ->
            val current = st.cards[cardId] ?: CardSchedule(cardId, introducedDay = today)
            val next = Srs.review(current, quality, today, System.currentTimeMillis())
            st.copy(cards = st.cards + (cardId to next)).addXp(today, Xp.CARD_REVIEW).markActive(today)
        }
        afterChange()
    }

    suspend fun recordGame(game: GameType, score: Int, millis: Long) {
        val today = Days.today()
        store.update { st ->
            val firstToday = st.games.none { it.game == game && it.day == today }
            val entry = GameScore(UUID.randomUUID().toString(), game, today, score, millis, System.currentTimeMillis())
            // Full XP for the first run of each game per day, a small amount for replays.
            st.copy(games = st.games + entry)
                .addXp(today, if (firstToday) score / 2 else score / 10)
                .markActive(today)
        }
        afterChange()
    }

    /** Marks or unmarks a Learn topic as completed. XP is given only the first time a topic is completed. */
    suspend fun toggleLessonCompleted(lessonId: String): Boolean {
        val next = store.update { Lessons.toggle(it, lessonId, Days.today()) }
        afterChange()
        return lessonId in next.completedLessons
    }

    /** Called when the app opens: protects the streak with a freeze if yesterday was missed. */
    suspend fun applyStreakFreeze() {
        store.update { Streaks.applyFreeze(it, Days.today()) }
    }

    suspend fun resetProgress() {
        store.update { AppState(onboarded = true, settings = it.settings) }
        afterChange()
    }

    /** Pushes local progress to the server and merges the answer back. */
    suspend fun sync(): Result<Unit> {
        val settings = store.state.value.settings
        if (settings.serverUrl.isBlank() || settings.apiToken.isBlank()) {
            return Result.failure(IllegalStateException("Add your server URL and token in Settings first."))
        }
        return runCatching {
            val remote = api.push(settings.serverUrl, settings.apiToken, store.state.value.toPayload())
            store.update { it.mergeWith(remote).copy(lastSyncAt = System.currentTimeMillis(), lastSyncError = null) }
            refreshWidget()
        }.onFailure { e ->
            store.update { it.copy(lastSyncError = e.message ?: e::class.simpleName) }
        }
    }

    suspend fun serverReachable(): Boolean {
        val url = store.state.value.settings.serverUrl
        return url.isNotBlank() && api.health(url)
    }

    private fun afterChange() {
        refreshWidget()
        SyncWorker.scheduleSoon(context, store.state.value.settings)
    }

    private fun refreshWidget() {
        appScope.launch { runCatching { StreakWidget.refresh(context) } }
    }

    private fun AppState.addXp(day: Long, amount: Int) =
        copy(dailyXp = dailyXp + (day to (dailyXp[day] ?: 0) + amount))

    private fun AppState.markActive(day: Long) = copy(activeDays = activeDays + day)
}
