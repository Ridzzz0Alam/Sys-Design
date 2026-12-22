package com.sysdesign.app

import com.sysdesign.app.data.content.EstimationContent
import com.sysdesign.app.data.content.FlashcardDeck
import com.sysdesign.app.data.content.GameContent
import com.sysdesign.app.data.content.Glossary
import com.sysdesign.app.data.content.LearnLibrary
import com.sysdesign.app.data.content.QuestionLinks
import com.sysdesign.app.data.content.QuestionReading
import com.sysdesign.app.data.content.RoadmapLinks
import com.sysdesign.app.data.model.Difficulty
import com.sysdesign.app.data.model.ResourceKind
import com.sysdesign.app.data.remote.CachedResource
import com.sysdesign.app.data.remote.ResourceOrigin
import com.sysdesign.app.data.remote.RoadmapCache
import com.sysdesign.app.data.remote.RoadmapStore
import com.sysdesign.app.domain.Lessons
import com.sysdesign.app.domain.MistakeStage
import com.sysdesign.app.data.content.QuestionBank
import com.sysdesign.app.data.model.AnswerRecord
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.CardSchedule
import com.sysdesign.app.data.remote.SyncPayload
import com.sysdesign.app.data.remote.mergeWith
import com.sysdesign.app.domain.DailyPicker
import com.sysdesign.app.domain.Levels
import com.sysdesign.app.domain.Practice
import com.sysdesign.app.domain.Xp
import com.sysdesign.app.data.model.PracticeMode
import com.sysdesign.app.data.model.PracticeRecord
import com.sysdesign.app.data.model.Topic
import com.sysdesign.app.domain.Srs
import com.sysdesign.app.domain.Streaks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicTest {

    @Test fun contentSizes() {
        assertEquals(120, QuestionBank.all.size)
        assertEquals(150, FlashcardDeck.all.size)
        assertEquals(120, QuestionBank.all.map { it.id }.toSet().size)
        assertEquals(150, FlashcardDeck.all.map { it.id }.toSet().size)
        Topic.entries.forEach { t ->
            val topicQs = QuestionBank.all.filter { it.topic == t }
            assertEquals("Expected 24 questions for $t", 24, topicQs.size)
            assertTrue("Expected all difficulty tiers for $t", topicQs.map { it.difficulty }.toSet().size == Difficulty.entries.size)
        }
        QuestionBank.all.forEach { q ->
            assertTrue(q.id, q.answer in q.options.indices)
            assertEquals("Expected optionNotes matching options on ${q.id}", q.options.size, q.optionNotes.size)
            assertTrue("Blank optionNote on ${q.id}", q.optionNotes.all { it.isNotBlank() })
        }
        assertEquals(25, GameContent.flows.size)
        assertEquals(25, GameContent.flows.map { it.id }.toSet().size)
        assertEquals(28, GameContent.bottlenecks.size)
        assertEquals(28, GameContent.bottlenecks.map { it.id }.toSet().size)
        GameContent.bottlenecks.forEach { assertTrue(it.id, it.answer in it.components.indices) }
        assertEquals(20, EstimationContent.all.size)
        assertEquals(20, EstimationContent.all.map { it.id }.toSet().size)
        assertTrue(EstimationContent.cheatSheet.isNotEmpty())
        EstimationContent.all.forEach { e ->
            assertTrue(e.id, e.answer in e.options.indices)
            assertTrue(e.id, e.givens.isNotEmpty() && e.steps.isNotEmpty() && e.takeaway.isNotBlank())
        }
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

    private fun practice(qid: String, correct: Boolean, at: Long, day: Long = 1, mode: PracticeMode = PracticeMode.PRACTICE, xp: Int = 0) =
        PracticeRecord("p$at", qid, 0, correct, mode, day, at, xp)

    @Test fun mistakesQueueUsesTheLatestAttempt() {
        val (a, b, c) = QuestionBank.all.take(3).map { it.id }
        val st = AppState(
            answers = listOf(AnswerRecord(1, a, 0, false, 10), AnswerRecord(2, b, 0, false, 20), AnswerRecord(3, c, 0, true, 30)),
            practice = listOf(practice(a, true, 40), practice(c, false, 50)),
        )
        // a was fixed later, b is still wrong, c was answered right then wrong in practice.
        assertEquals(listOf(b, c), Practice.mistakes(st, today = 3).map { it.id })
    }

    @Test fun practiceRoundHidesTodaysUnansweredDailyQuestion() {
        val st = AppState()
        val daily = DailyPicker.questionFor(st, 500).id
        val round = Practice.round(st, 500, topic = null, seed = 1, size = QuestionBank.all.size)
        assertTrue(round.none { it.id == daily })
        assertEquals(QuestionBank.all.size - 1, round.size)
    }

    @Test fun practiceRoundFiltersByTopicAndPrefersUnseen() {
        val dbQuestions = QuestionBank.all.filter { it.topic == Topic.DATABASES }
        val seen = dbQuestions.take(dbQuestions.size - 2).map { it.id }
        val st = AppState(
            answers = listOf(AnswerRecord(500, "x", 0, true, 1)), // daily done, nothing hidden
            practice = seen.mapIndexed { i, id -> practice(id, true, 100L + i) },
        )
        val round = Practice.round(st, 500, Topic.DATABASES, seed = 7, size = 3)
        assertTrue(round.all { it.topic == Topic.DATABASES })
        assertTrue(round.take(2).none { it.id in seen })
        assertEquals(seen.first(), round[2].id) // then the one tried longest ago
    }

    @Test fun practiceXpIsCappedPerDay() {
        val nearCap = AppState(practice = listOf(practice("q", true, 1, day = 5, xp = Xp.PRACTICE_DAILY_CAP - 3)))
        assertEquals(3, Practice.xpFor(nearCap, 5, PracticeMode.MISTAKES, correct = true))
        assertEquals(Xp.MISTAKE_FIXED, Practice.xpFor(nearCap, 6, PracticeMode.MISTAKES, correct = true))
        assertEquals(Xp.PRACTICE_CORRECT, Practice.xpFor(AppState(), 5, PracticeMode.PRACTICE, correct = true))
    }

    @Test fun mergeUnionsPracticeById() {
        val local = AppState(practice = listOf(practice("a", true, 1), practice("b", false, 2)))
        val remote = SyncPayload(practice = listOf(practice("b", false, 2), practice("c", true, 3)))
        assertEquals(listOf("p1", "p2", "p3"), local.mergeWith(remote).practice.map { it.id })
    }

    @Test fun learnLibraryIntegrityAndNavigation() {
        val nodes = LearnLibrary.allNodes
        assertTrue("Expected rich curriculum", nodes.size >= 25)
        assertEquals(nodes.size, nodes.map { it.id }.toSet().size)
        nodes.forEach { node ->
            assertTrue("Summary blank on ${node.id}", node.summary.isNotBlank())
            assertTrue("Missing free resources on ${node.id}", node.resources.isNotEmpty())
            node.resources.forEach { r ->
                assertTrue("Invalid URL ${r.url} on ${node.id}", r.url.startsWith("https://"))
                assertTrue("Blank title on ${node.id}", r.title.isNotBlank())
            }
        }
        val crumbs = LearnLibrary.breadcrumb("ai-rag").map { it.id }
        assertEquals(listOf("system-design", "system-design-ai-era", "ai-rag"), crumbs)
        val sysDesign = LearnLibrary.byId.getValue("system-design")
        val (done, total) = LearnLibrary.progressOf(sysDesign, setOf("system-design", "ai-rag"))
        assertEquals(2, done)
        assertEquals(6, total)
        assertTrue(LearnLibrary.search("kafka").any { it.id == "event-streaming" })
    }

    @Test fun mergeUnionsCompletedLessons() {
        val local = AppState(completedLessons = setOf("system-design", "cap-theorem"))
        val remote = SyncPayload(completedLessons = listOf("cap-theorem", "ai-rag"))
        val merged = local.mergeWith(remote)
        assertEquals(setOf("system-design", "cap-theorem", "ai-rag"), merged.completedLessons)
    }

    @Test fun lessonXpIsGivenOnlyOnce() {
        var st = AppState()
        st = Lessons.toggle(st, "cap-theorem", 10)
        assertEquals(Xp.LESSON_COMPLETED, st.dailyXp[10])
        repeat(5) {
            st = Lessons.toggle(st, "cap-theorem", 10) // un-mark
            st = Lessons.toggle(st, "cap-theorem", 10) // mark again
        }
        assertEquals(Xp.LESSON_COMPLETED, st.dailyXp.values.sum())
        assertTrue("cap-theorem" in st.completedLessons)
        // A lesson completed before the fix (no reward record) can't pay out again either.
        val old = AppState(completedLessons = setOf("dns"))
        val again = Lessons.toggle(Lessons.toggle(old, "dns", 10), "dns", 10)
        assertEquals(0, again.dailyXp.values.sum())
    }

    @Test fun everyQuestionHasAReadMoreTopic() {
        QuestionBank.all.forEach { q ->
            assertTrue("No Learn topic for ${q.id}", QuestionReading.nodeFor(q.id) != null)
        }
        assertEquals(QuestionBank.all.map { it.id }.toSet(), QuestionReading.mappedQuestionIds)
    }

    @Test fun everyQuestionHasItsOwnLinks() {
        assertEquals(QuestionBank.all.map { it.id }.toSet(), QuestionLinks.questionIds)
        QuestionBank.all.forEach { q ->
            val links = QuestionLinks.forQuestion(q.id)
            assertTrue("Expected 1-2 links on ${q.id}", links.size in 1..2)
            assertEquals("Repeated link on ${q.id}", links.size, links.map { it.url }.toSet().size)
            links.forEach { assertTrue("Invalid URL ${it.url} on ${q.id}", it.url.startsWith("https://")) }
        }
    }

    @Test fun everyFlashcardHasALearnMoreLink() {
        FlashcardDeck.all.forEach { card ->
            val term = Glossary.forCard(card)
            assertTrue("No link for ${card.id} ${card.term}", term != null && term.url.startsWith("https://"))
        }
    }

    @Test fun keyTermsAreFewAndDoNotRepeatTheQuestionLinks() {
        fun page(url: String) = url.substringBefore('#')
        Glossary.questionIds.forEach { id ->
            assertTrue("Unknown question $id", id in QuestionBank.byId)
            val terms = Glossary.forQuestion(id)
            assertTrue("Expected 1-${Glossary.MAX_TERMS} terms on $id", terms.size in 1..Glossary.MAX_TERMS)
            val pages = terms.map { page(it.url) }
            assertEquals("Repeated page on $id", pages.size, pages.toSet().size)
            val own = QuestionLinks.forQuestion(id).map { page(it.url) }.toSet()
            assertTrue("Term repeats a question link on $id", pages.none { it in own })
        }
    }

    @Test fun roadmapMappingPointsAtRealLearnTopics() {
        assertTrue(RoadmapStore.allMappedNodesExist())
        assertEquals("cap-theorem", RoadmapLinks.slugOf("cap-theorem@tcGdVQsCEobdV9hgOq3eG.md"))
    }

    @Test fun parsesRoadmapResourceLines() {
        val md = """
            # CAP Theorem

            Some text with a [normal link](https://example.com) that isn't a resource.

            - [@opensource@CAP FAQ](https://github.com/henryr/cap-faq)
            - [@article@A plain english introduction](http://ksat.me/a-plain-english-introduction-to-cap-theorem)
            - [@video@The CAP theorem](https://www.youtube.com/watch?v=k-Yaq8AHlFA)
            - [@official@Docs page](https://learn.microsoft.com/en-us/azure/architecture/patterns/bulkhead)
        """.trimIndent()
        val res = RoadmapLinks.parseResources(md)
        assertEquals(4, res.size)
        assertEquals(listOf(ResourceKind.OPEN_SOURCE, ResourceKind.ARTICLE, ResourceKind.VIDEO, ResourceKind.OFFICIAL), res.map { it.kind })
        assertEquals("CAP FAQ", res[0].title)
        assertEquals("youtube.com", res[2].source)
    }

    @Test fun resourcesComeFromRoadmapWhenDownloaded() {
        val node = LearnLibrary.byId.getValue("cap-theorem")
        // Not downloaded yet: the node's own links, marked as a fallback.
        val before = RoadmapStore.resourcesFor(node, RoadmapCache())
        assertEquals(ResourceOrigin.FALLBACK, before.origin)
        assertEquals(node.resources, before.items)
        // Downloaded: exactly roadmap.sh's links, in roadmap order, without repeats.
        val a = CachedResource("CAP FAQ", "https://github.com/henryr/cap-faq", "OPEN_SOURCE", "github.com")
        val b = CachedResource("Video", "https://www.youtube.com/watch?v=k-Yaq8AHlFA", "VIDEO", "youtube.com")
        val cache = RoadmapCache(mapOf("cap-theorem" to listOf(a, b), "eventual-consistency" to listOf(b)), fetchedAt = 1)
        val after = RoadmapStore.resourcesFor(node, cache)
        assertEquals(ResourceOrigin.ROADMAP, after.origin)
        assertEquals(listOf(a.url, b.url), after.items.map { it.url })
        // Topics roadmap.sh doesn't cover keep their own links.
        assertEquals(ResourceOrigin.OWN, RoadmapStore.resourcesFor(LearnLibrary.byId.getValue("ai-rag"), cache).origin)
    }

    @Test fun newLessonsSitUnderTheRightSections() {
        fun path(id: String) = LearnLibrary.breadcrumb(id).map { it.id }
        assertEquals(listOf("core-tradeoffs", "availability", "availability-in-numbers"), path("availability-in-numbers"))
        assertEquals(listOf("building-blocks", "service-discovery"), path("service-discovery"))
        assertEquals(listOf("caching-async", "message-queues", "claim-check"), path("claim-check"))
        assertEquals(listOf("architecture-observability", "design-implementation-patterns", "sidecar"), path("sidecar"))
        assertEquals(listOf("architecture-observability", "observability", "usage-monitoring"), path("usage-monitoring"))
        assertEquals(listOf("performance-antipatterns", "noisy-neighbor"), path("noisy-neighbor"))
        assertEquals(9, LearnLibrary.byId.getValue("performance-antipatterns").children.size)
        assertEquals(8, LearnLibrary.roots.size)
        // Each roadmap slug is used by exactly one lesson, so no link list is shown twice.
        val slugs = RoadmapLinks.slugsByNode.values.flatten()
        assertEquals(slugs.size, slugs.toSet().size)
    }

    @Test fun mistakeSpacedRepetitionSchedule() {
        val qid = QuestionBank.all.first().id
        val other = QuestionBank.all[1].id
        // Miss qid on day 1 -> due immediately as NEEDS_FIX.
        var st = AppState(
            answers = listOf(AnswerRecord(1, qid, 0, false, 10), AnswerRecord(2, other, 0, true, 15)),
        )
        assertEquals(listOf(MistakeStage.NEEDS_FIX), Practice.dueReviews(st, today = 1).map { it.stage })

        // Fix qid on day 1 -> hidden on days 1..3, scheduled in upcomingReviews for day 4 (1 + 3).
        st = st.copy(practice = st.practice + practice(qid, true, at = 20, day = 1, mode = PracticeMode.MISTAKES))
        assertTrue(Practice.dueReviews(st, today = 3).isEmpty())
        val upcoming1 = Practice.upcomingReviews(st, today = 3)
        assertEquals(1, upcoming1.size)
        assertEquals(MistakeStage.CHECK_3D, upcoming1.single().stage)
        assertEquals(4L, upcoming1.single().dueDay)

        // On day 4 -> resurfaces as CHECK_3D!
        val due3d = Practice.dueReviews(st, today = 4)
        assertEquals(listOf(qid), due3d.map { it.question.id })
        assertEquals(MistakeStage.CHECK_3D, due3d.single().stage)

        // Pass on day 4 -> scheduled for day 18 (4 + 14) as CHECK_14D.
        st = st.copy(practice = st.practice + practice(qid, true, at = 30, day = 4, mode = PracticeMode.MISTAKES))
        assertTrue(Practice.dueReviews(st, today = 17).isEmpty())
        val due14d = Practice.dueReviews(st, today = 18)
        assertEquals(listOf(MistakeStage.CHECK_14D), due14d.map { it.stage })

        // Pass on day 18 -> fully graduated!
        val graduated = st.copy(practice = st.practice + practice(qid, true, at = 40, day = 18, mode = PracticeMode.MISTAKES))
        assertTrue(Practice.dueReviews(graduated, today = 100).isEmpty())
        assertTrue(Practice.upcomingReviews(graduated, today = 100).isEmpty())

        // Missing on day 18 resets back to NEEDS_FIX immediately.
        val lapsed = st.copy(practice = st.practice + practice(qid, false, at = 40, day = 18, mode = PracticeMode.MISTAKES))
        assertEquals(listOf(MistakeStage.NEEDS_FIX), Practice.dueReviews(lapsed, today = 18).map { it.stage })
    }

    @Test fun difficultyFilterAndLearnNodeQuiz() {
        val st = AppState(answers = listOf(AnswerRecord(500, "x", 0, true, 1)))
        val staffRound = Practice.round(st, today = 500, topic = null, seed = 42, size = 10, difficulty = Difficulty.STAFF)
        assertEquals(10, staffRound.size)
        assertTrue(staffRound.all { it.difficulty == Difficulty.STAFF })

        val ragQuiz = Practice.forLearnNode(st, today = 500, nodeId = "ai-rag", seed = 7, size = 5)
        assertTrue("Expected at least 3 quiz questions for ai-rag", ragQuiz.size >= 3)
        assertEquals("pr13", ragQuiz.first().id) // directly mapped RAG question comes first

        val dbSubtreeQuiz = Practice.forLearnNode(st, today = 500, nodeId = "databases-storage", seed = 9, size = 5)
        assertEquals(5, dbSubtreeQuiz.size)
    }
}
