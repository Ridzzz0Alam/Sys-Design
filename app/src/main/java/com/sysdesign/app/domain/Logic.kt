package com.sysdesign.app.domain

import com.sysdesign.app.data.content.FlashcardDeck
import com.sysdesign.app.data.content.LearnLibrary
import com.sysdesign.app.data.content.QuestionBank
import com.sysdesign.app.data.content.QuestionReading
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.CardSchedule
import com.sysdesign.app.data.model.Difficulty
import com.sysdesign.app.data.model.Flashcard
import com.sysdesign.app.data.model.GameType
import com.sysdesign.app.data.model.PracticeMode
import com.sysdesign.app.data.model.Question
import com.sysdesign.app.data.model.Topic
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt

object Days {
    fun today(): Long = LocalDate.now().toEpochDay()
    fun date(day: Long): LocalDate = LocalDate.ofEpochDay(day)
    /** Epoch day of the Monday that starts the week containing [day]. */
    fun weekStart(day: Long): Long = date(day).with(DayOfWeek.MONDAY).toEpochDay()
}

object Xp {
    const val CORRECT_ANSWER = 30
    const val WRONG_ANSWER = 10
    const val CARD_REVIEW = 2
    const val MILESTONE_BONUS = 50
    const val PRACTICE_CORRECT = 5
    const val PRACTICE_WRONG = 1
    const val MISTAKE_FIXED = 10
    const val LESSON_COMPLETED = 15
    /** Most XP that extra practice and the mistakes queue can give per day, so the daily question stays the main source. */
    const val PRACTICE_DAILY_CAP = 100
}

/** Levels grow by 100 XP more each time: L1→2 needs 100, L2→3 needs 200, ... */
object Levels {
    fun threshold(level: Int): Int = 50 * (level - 1) * level

    fun levelFor(xp: Int): Int {
        var level = 1
        while (xp >= threshold(level + 1)) level++
        return level
    }

    /** Progress 0..1 inside the current level. */
    fun progress(xp: Int): Float {
        val level = levelFor(xp)
        val start = threshold(level)
        val end = threshold(level + 1)
        return ((xp - start).toFloat() / (end - start)).coerceIn(0f, 1f)
    }

    fun title(level: Int): String = when {
        level < 3 -> "Intern Architect"
        level < 6 -> "Junior Architect"
        level < 10 -> "Systems Engineer"
        level < 15 -> "Senior Architect"
        level < 20 -> "Staff Architect"
        else -> "Principal Architect"
    }
}

object Streaks {
    val MILESTONES = listOf(7, 30, 100, 365)
    const val MAX_FREEZES = 3

    /** Current streak, counting today if done, otherwise ending yesterday. Frozen days keep it alive. */
    fun current(active: Set<Long>, frozen: Set<Long>, today: Long): Int {
        val alive = active + frozen
        var day = if (today in alive) today else today - 1
        var count = 0
        while (day in alive) {
            if (day in active) count++
            day--
        }
        return count
    }

    fun longest(active: Set<Long>, frozen: Set<Long>): Int {
        val alive = (active + frozen).sorted()
        var best = 0
        var run = 0
        var prev = Long.MIN_VALUE
        for (day in alive) {
            if (day != prev + 1) run = 0
            if (day in active) run++
            best = max(best, run)
            prev = day
        }
        return best
    }

    /**
     * If yesterday was missed but the streak before it is alive, spend one freeze to protect it.
     * Returns the updated state (unchanged if no freeze is needed or available).
     */
    fun applyFreeze(state: AppState, today: Long): AppState {
        val yesterday = today - 1
        val alive = state.activeDays + state.frozenDays
        val needsFreeze = yesterday !in alive && (yesterday - 1) in alive
        return if (needsFreeze && state.freezes > 0) {
            state.copy(frozenDays = state.frozenDays + yesterday, freezes = state.freezes - 1)
        } else state
    }
}

/** SM-2 spaced repetition. quality: 0..5 (we use 1 = again, 3 = hard, 4 = good, 5 = easy). */
object Srs {
    const val AGAIN = 1
    const val HARD = 3
    const val GOOD = 4
    const val EASY = 5
    const val NEW_CARDS_PER_DAY = 10
    const val MASTERED_INTERVAL = 21

    fun review(card: CardSchedule, quality: Int, today: Long, now: Long): CardSchedule {
        val ease = max(1.3, card.ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)))
        if (quality < 3) {
            return card.copy(
                ease = ease, reps = 0, intervalDays = 1, dueDay = today + 1,
                lapses = card.lapses + 1, lastReviewed = now,
            )
        }
        val reps = card.reps + 1
        val interval = when (reps) {
            1 -> 1
            2 -> if (quality == EASY) 4 else 3
            else -> (card.intervalDays * ease * if (quality == HARD) 0.8 else 1.0).roundToInt().coerceAtLeast(card.intervalDays + 1)
        }
        return card.copy(
            ease = ease, reps = reps, intervalDays = interval,
            dueDay = today + interval, lastReviewed = now,
        )
    }

    /** Due reviews first, then up to [NEW_CARDS_PER_DAY] unseen cards from the chosen topics. */
    fun session(state: AppState, today: Long): List<Flashcard> {
        val topics = state.settings.topics.ifEmpty { Topic.entries.toSet() }
        val pool = FlashcardDeck.all.filter { it.topic in topics }
        val due = pool.filter { state.cards[it.id]?.let { s -> s.dueDay <= today } == true }
            .sortedBy { state.cards[it.id]!!.dueDay }
        val introducedToday = state.cards.values.count { it.introducedDay == today }
        val newBudget = (NEW_CARDS_PER_DAY - introducedToday).coerceAtLeast(0)
        val fresh = pool.filter { it.id !in state.cards }.take(newBudget)
        return due + fresh
    }

    /** Focused topic drill: due cards first, then unseen, falling back to a 10-card review shuffle. */
    fun topicSession(state: AppState, topic: Topic, today: Long, limit: Int = 10): List<Flashcard> {
        val pool = FlashcardDeck.all.filter { it.topic == topic }
        val due = pool.filter { state.cards[it.id]?.let { s -> s.dueDay <= today } == true }
            .sortedBy { state.cards[it.id]!!.dueDay }
        val fresh = pool.filter { it.id !in state.cards }
        val priority = (due + fresh).take(limit)
        if (priority.isNotEmpty()) return priority
        return pool.sortedBy { state.cards[it.id]?.dueDay ?: 0L }.take(limit)
    }

    /** Human-readable preview of the next interval for a grading button. */
    fun previewIntervalLabel(schedule: CardSchedule?, quality: Int, today: Long): String {
        if (quality == AGAIN) return "now"
        val next = review(schedule ?: CardSchedule(""), quality, today, 0L)
        return when {
            next.intervalDays < 14 -> "${next.intervalDays}d"
            next.intervalDays < 60 -> "${next.intervalDays / 7}w"
            else -> "${next.intervalDays / 30}mo"
        }
    }

    fun mastered(state: AppState, topic: Topic): Int =
        FlashcardDeck.all.count { it.topic == topic && (state.cards[it.id]?.intervalDays ?: 0) >= MASTERED_INTERVAL }

    fun seen(state: AppState, topic: Topic): Int =
        FlashcardDeck.all.count { it.topic == topic && it.id in state.cards }

}

object DailyPicker {
    /** The question for [day]: stays the same all day, prefers questions not answered before. */
    fun questionFor(state: AppState, day: Long): Question {
        state.answers.firstOrNull { it.day == day }?.let { rec ->
            QuestionBank.byId[rec.questionId]?.let { return it }
        }
        val topics = state.settings.topics.ifEmpty { Topic.entries.toSet() }
        val pool = QuestionBank.all.filter { it.topic in topics }.ifEmpty { QuestionBank.all }
        val answered = state.answers.map { it.questionId }.toSet()
        val fresh = pool.filter { it.id !in answered }
        val source = fresh.ifEmpty { pool }
        val index = Math.floorMod(day * 2654435761L, source.size.toLong()).toInt()
        return source[index]
    }
}

/** Marking Learn topics as learned. */
object Lessons {
    /**
     * Marks [lessonId] learned (or un-marks it). XP is given only the first time a topic is
     * ever completed, so un-marking and re-marking can't be used to farm XP.
     */
    fun toggle(state: AppState, lessonId: String, today: Long): AppState {
        if (lessonId in state.completedLessons) {
            return state.copy(
                completedLessons = state.completedLessons - lessonId,
                rewardedLessons = state.rewardedLessons + lessonId,
            )
        }
        val firstTime = lessonId !in state.rewardedLessons
        val xp = if (firstTime) Xp.LESSON_COMPLETED else 0
        return state.copy(
            completedLessons = state.completedLessons + lessonId,
            rewardedLessons = state.rewardedLessons + lessonId,
            activeDays = state.activeDays + today,
            dailyXp = if (xp == 0) state.dailyXp else state.dailyXp + (today to (state.dailyXp[today] ?: 0) + xp),
        )
    }
}

/** Spaced-repetition stage for a previously missed question. */
enum class MistakeStage(val badge: String) {
    /** Latest attempt was wrong: due immediately. */
    NEEDS_FIX("NEEDS FIX"),
    /** Fixed once: resurfaces 3 days later to verify retention. */
    CHECK_3D("3D CHECK"),
    /** Verified once: resurfaces 14 days later for long-term retention. */
    CHECK_14D("14D CHECK"),
}

data class ReviewItem(
    val question: Question,
    val stage: MistakeStage,
    val dueDay: Long,
)

/** Extra practice rounds and the spaced-repetition mistakes queue. */
object Practice {
    const val ROUND_SIZE = 5
    const val FIRST_RETENTION_DAYS = 3L
    const val SECOND_RETENTION_DAYS = 14L

    private data class Attempt(val questionId: String, val correct: Boolean, val day: Long, val at: Long)

    private fun AppState.attempts(): List<Attempt> =
        answers.map { Attempt(it.questionId, it.correct, it.day, it.at) } +
            practice.map { Attempt(it.questionId, it.correct, it.day, it.at) }

    /** Today's daily question while it is still unanswered: kept out of practice so it isn't spoiled. */
    private fun hiddenDaily(state: AppState, today: Long): String? =
        if (state.answers.any { it.day == today }) null else DailyPicker.questionFor(state, today).id

    private data class ScheduledMistake(
        val questionId: String,
        val stage: MistakeStage,
        val dueDay: Long,
        val lastAt: Long,
    )

    /**
     * Computes the spaced-repetition review state for every question ever answered wrong:
     * - Wrong attempt resets to [MistakeStage.NEEDS_FIX] (due immediately).
     * - Fixing it schedules [MistakeStage.CHECK_3D] in 3 days.
     * - Passing on or after the 3-day check schedules [MistakeStage.CHECK_14D] in 14 days.
     * - Passing on or after the 14-day check graduates the question out of the review cycle.
     */
    private fun scheduledMistakes(state: AppState, today: Long): List<ScheduledMistake> {
        val hidden = hiddenDaily(state, today)
        return state.attempts()
            .groupBy { it.questionId }
            .mapNotNull { (qid, raw) ->
                if (qid == hidden) return@mapNotNull null
                val ordered = raw.sortedBy { it.at }
                val lastWrongIdx = ordered.indexOfLast { !it.correct }
                if (lastWrongIdx < 0) return@mapNotNull null
                val lastWrong = ordered[lastWrongIdx]
                var stage = 0 // 0 = NEEDS_FIX, 1 = CHECK_3D, 2 = CHECK_14D, 3 = graduated
                var dueDay = lastWrong.day
                for (i in (lastWrongIdx + 1) until ordered.size) {
                    val a = ordered[i]
                    if (!a.correct) {
                        stage = 0
                        dueDay = a.day
                    } else if (stage == 0) {
                        stage = 1
                        dueDay = a.day + FIRST_RETENTION_DAYS
                    } else if (stage == 1 && a.day >= dueDay) {
                        stage = 2
                        dueDay = a.day + SECOND_RETENTION_DAYS
                    } else if (stage == 2 && a.day >= dueDay) {
                        stage = 3
                    }
                }
                val enumStage = when (stage) {
                    0 -> MistakeStage.NEEDS_FIX
                    1 -> MistakeStage.CHECK_3D
                    2 -> MistakeStage.CHECK_14D
                    else -> return@mapNotNull null
                }
                ScheduledMistake(qid, enumStage, dueDay, ordered.last().at)
            }
    }

    /**
     * Due items in the review queue (immediate fixes + due 3d/14d retention checks).
     * Needs-fix items come first (oldest mistake first), followed by due retention checks.
     */
    fun dueReviews(state: AppState, today: Long): List<ReviewItem> =
        scheduledMistakes(state, today)
            .filter { it.stage == MistakeStage.NEEDS_FIX || it.dueDay <= today }
            .sortedWith(
                compareBy<ScheduledMistake> { it.stage.ordinal }
                    .thenBy { if (it.stage == MistakeStage.NEEDS_FIX) 0L else it.dueDay }
                    .thenBy { it.lastAt },
            )
            .mapNotNull { s -> QuestionBank.byId[s.questionId]?.let { ReviewItem(it, s.stage, s.dueDay) } }

    /** Retention checks scheduled for future days (not due yet). */
    fun upcomingReviews(state: AppState, today: Long): List<ReviewItem> =
        scheduledMistakes(state, today)
            .filter { it.stage != MistakeStage.NEEDS_FIX && it.dueDay > today }
            .sortedBy { it.dueDay }
            .mapNotNull { s -> QuestionBank.byId[s.questionId]?.let { ReviewItem(it, s.stage, s.dueDay) } }

    /**
     * Questions due in the mistakes/review queue today.
     * Answering a mistake correctly schedules a 3-day and then 14-day retention check.
     */
    fun mistakes(state: AppState, today: Long): List<Question> =
        dueReviews(state, today).map { it.question }

    /**
     * A practice round from [topic] (or the chosen topics) and optional [difficulty]:
     * questions never tried first, then the ones tried longest ago. [seed] varies order between rounds.
     */
    fun round(
        state: AppState,
        today: Long,
        topic: Topic?,
        seed: Long,
        size: Int = ROUND_SIZE,
        difficulty: Difficulty? = null,
    ): List<Question> {
        val topics = topic?.let { setOf(it) } ?: state.settings.topics.ifEmpty { Topic.entries.toSet() }
        val hidden = hiddenDaily(state, today)
        val lastTried = state.attempts().groupBy { it.questionId }.mapValues { (_, l) -> l.maxOf { it.at } }
        val pool = QuestionBank.all.filter {
            it.topic in topics &&
                it.id != hidden &&
                (difficulty == null || it.difficulty == difficulty)
        }
        val random = kotlin.random.Random(seed)
        val (fresh, seen) = pool.partition { it.id !in lastTried }
        return (fresh.shuffled(random) + seen.sortedBy { lastTried[it.id] }).take(size)
    }

    /**
     * Builds a focused quiz for a Learn node: uses questions mapped to [nodeId] and its
     * sub-topics first, then tops up from the node's parent [Topic] if fewer than [minSize] exist.
     */
    fun forLearnNode(
        state: AppState,
        today: Long,
        nodeId: String,
        seed: Long,
        size: Int = ROUND_SIZE,
        minSize: Int = 3,
    ): List<Question> {
        val node = LearnLibrary.byId[nodeId] ?: return emptyList()
        val hidden = hiddenDaily(state, today)
        val lastTried = state.attempts().groupBy { it.questionId }.mapValues { (_, l) -> l.maxOf { it.at } }
        val random = kotlin.random.Random(seed)

        fun orderPool(items: List<Question>): List<Question> {
            val (fresh, seen) = items.partition { it.id !in lastTried }
            return fresh.shuffled(random) + seen.sortedBy { lastTried[it.id] }
        }

        val directIds = QuestionReading.questionIdsForSubtree(nodeId)
        val direct = orderPool(QuestionBank.all.filter { it.id in directIds && it.id != hidden })
        if (direct.size >= minSize) return direct.take(size)

        val fallback = orderPool(
            QuestionBank.all.filter { it.topic == node.topic && it.id !in directIds && it.id != hidden },
        )
        return (direct + fallback).take(minSize.coerceAtMost(size))
    }

    /** XP already earned from practice today (after the cap). */
    fun xpToday(state: AppState, today: Long): Int = state.practice.filter { it.day == today }.sumOf { it.xp }

    /** XP for one attempt, limited by what is left of today's [Xp.PRACTICE_DAILY_CAP]. */
    fun xpFor(state: AppState, today: Long, mode: PracticeMode, correct: Boolean): Int {
        val raw = when {
            !correct -> Xp.PRACTICE_WRONG
            mode == PracticeMode.MISTAKES -> Xp.MISTAKE_FIXED
            else -> Xp.PRACTICE_CORRECT
        }
        return raw.coerceAtMost((Xp.PRACTICE_DAILY_CAP - xpToday(state, today)).coerceAtLeast(0))
    }
}

/** Derived numbers shown across the app. */
data class Stats(
    val xp: Int,
    val level: Int,
    val levelProgress: Float,
    val streak: Int,
    val longestStreak: Int,
    val answeredToday: Boolean,
    val answered: Int,
    val correct: Int,
    val bestWeekXp: Int,
    val thisWeekXp: Int,
    val dueCards: Int,
    val gamesDoneToday: Set<GameType>,
    val bestScores: Map<GameType, Int>,
    val fastestMatchMillis: Long?,
    val accuracyByTopic: Map<Topic, Float>,
    /** Questions due right now in the mistakes/review queue (fixes + due 3d/14d checks). */
    val mistakes: Int,
    /** Retention checks scheduled for future days. */
    val upcomingMistakes: Int,
    val practicedToday: Int,
)

fun AppState.stats(today: Long = Days.today()): Stats {
    val xp = dailyXp.values.sum()
    val weekly = dailyXp.entries.groupBy({ Days.weekStart(it.key) }, { it.value }).mapValues { it.value.sum() }
    val byTopic = answers.groupBy { QuestionBank.byId[it.questionId]?.topic }
    return Stats(
        xp = xp,
        level = Levels.levelFor(xp),
        levelProgress = Levels.progress(xp),
        streak = Streaks.current(activeDays, frozenDays, today),
        longestStreak = Streaks.longest(activeDays, frozenDays),
        answeredToday = answers.any { it.day == today },
        answered = answers.size,
        correct = answers.count { it.correct },
        bestWeekXp = weekly.values.maxOrNull() ?: 0,
        thisWeekXp = weekly[Days.weekStart(today)] ?: 0,
        dueCards = Srs.session(this, today).size,
        gamesDoneToday = games.filter { it.day == today }.map { it.game }.toSet(),
        bestScores = games.groupBy { it.game }.mapValues { (_, s) -> s.maxOf { it.score } },
        fastestMatchMillis = games.filter { it.game == GameType.MATCH }.minOfOrNull { it.millis },
        accuracyByTopic = Topic.entries.associateWith { t ->
            val list = byTopic[t].orEmpty()
            if (list.isEmpty()) 0f else list.count { it.correct }.toFloat() / list.size
        },
        mistakes = Practice.dueReviews(this, today).size,
        upcomingMistakes = Practice.upcomingReviews(this, today).size,
        practicedToday = practice.count { it.day == today },
    )
}
