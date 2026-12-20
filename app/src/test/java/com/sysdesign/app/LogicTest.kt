package com.sysdesign.app

import com.sysdesign.app.data.content.FlashcardDeck
import com.sysdesign.app.data.content.QuestionBank
import com.sysdesign.app.data.model.AnswerRecord
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.CardSchedule
import com.sysdesign.app.data.remote.SyncPayload
import com.sysdesign.app.data.remote.mergeWith
import com.sysdesign.app.domain.DailyPicker
import com.sysdesign.app.domain.Levels
import com.sysdesign.app.domain.Srs
import com.sysdesign.app.domain.Streaks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicTest {

    @Test fun contentSizes() {
        assertEquals(60, QuestionBank.all.size)
        assertEquals(150, FlashcardDeck.all.size)
        assertEquals(60, QuestionBank.all.map { it.id }.toSet().size)
        assertEquals(150, FlashcardDeck.all.map { it.id }.toSet().size)
        QuestionBank.all.forEach { assertTrue(it.id, it.answer in it.options.indices) }
    }

    @Test fun answersAreNotAllInTheSameSlot() {
        val slots = QuestionBank.all.groupingBy { it.answer }.eachCount()
        assertTrue("answers spread over slots: $slots", slots.size >= 3)
    }

    @Test fun streakCountsBackFromTodayOrYesterday() {
        val today = 1000L
        assertEquals(3, Streaks.current(setOf(998, 999, 1000), emptySet(), today))
        assertEquals(2, Streaks.current(setOf(998, 999), emptySet(), today))
        assertEquals(0, Streaks.current(setOf(997), emptySet(), today))
    }

    @Test fun frozenDayBridgesTheGap() {
        val today = 1000L
        assertEquals(3, Streaks.current(setOf(997, 998, 1000), setOf(999), today))
        assertEquals(3, Streaks.longest(setOf(997, 998, 1000), setOf(999)))
    }

    @Test fun freezeIsSpentOnlyWhenNeeded() {
        val st = AppState(activeDays = setOf(998), freezes = 1)
        val after = Streaks.applyFreeze(st, 1000)
        assertEquals(setOf(999L), after.frozenDays)
        assertEquals(0, after.freezes)
        assertEquals(after, Streaks.applyFreeze(after, 1000))
    }

    @Test fun sm2Intervals() {
        var c = CardSchedule("x")
        c = Srs.review(c, Srs.GOOD, 0, 1)
        assertEquals(1, c.intervalDays)
        c = Srs.review(c, Srs.GOOD, 1, 2)
        assertEquals(3, c.intervalDays)
        c = Srs.review(c, Srs.GOOD, 4, 3)
        assertTrue(c.intervalDays > 3)
        c = Srs.review(c, Srs.AGAIN, 10, 4)
        assertEquals(1, c.intervalDays)
        assertEquals(1, c.lapses)
    }

    @Test fun dailyQuestionIsStableAndPrefersUnseen() {
        val st = AppState()
        assertEquals(DailyPicker.questionFor(st, 500).id, DailyPicker.questionFor(st, 500).id)
        val q = DailyPicker.questionFor(st, 500)
        val answered = st.copy(answers = listOf(AnswerRecord(499, q.id, 0, true, 1)))
        assertTrue(DailyPicker.questionFor(answered, 500).id != q.id)
    }

    @Test fun levels() {
        assertEquals(1, Levels.levelFor(0))
        assertEquals(2, Levels.levelFor(100))
        assertEquals(3, Levels.levelFor(300))
    }

    @Test fun mergeKeepsLatestCardAndEarliestAnswer() {
        val local = AppState(
            answers = listOf(AnswerRecord(1, "a", 0, true, 50)),
            cards = mapOf("c" to CardSchedule("c", intervalDays = 3, lastReviewed = 10)),
            dailyXp = mapOf(1L to 30),
        )
        val remote = SyncPayload(
            answers = listOf(AnswerRecord(1, "b", 1, false, 40)),
            cards = listOf(CardSchedule("c", intervalDays = 8, lastReviewed = 20)),
            dailyXp = mapOf("1" to 10, "2" to 5),
            activeDays = listOf(2),
        )
        val merged = local.mergeWith(remote)
        assertEquals("b", merged.answers.single().questionId)
        assertEquals(8, merged.cards["c"]!!.intervalDays)
        assertEquals(mapOf(1L to 30, 2L to 5), merged.dailyXp)
        assertEquals(setOf(2L), merged.activeDays)
    }
}
