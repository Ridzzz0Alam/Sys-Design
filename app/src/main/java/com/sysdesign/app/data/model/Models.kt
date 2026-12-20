package com.sysdesign.app.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class Topic(val label: String, val tag: String) {
    DATABASES("Databases", "DB"),
    INFRASTRUCTURE("Infrastructure", "INFRA"),
    APIS("APIs", "API"),
    THEORY("Distributed theory", "THEORY"),
    PRODUCT("Product design", "PRODUCT"),
}

@Serializable
enum class Difficulty(val label: String) {
    CORE("Core"),
    SENIOR("Senior"),
    STAFF("Staff"),
}

/** A daily or practice multiple-choice question. [diagram] is an optional flow drawn under the explanation. */
data class Question(
    val id: String,
    val topic: Topic,
    val prompt: String,
    val options: List<String>,
    val answer: Int,
    val explanation: String,
    val diagram: List<String> = emptyList(),
    val difficulty: Difficulty = Difficulty.CORE,
    /** 1-sentence rationale per option (aligned with [options]) explaining why each choice works or fails. */
    val optionNotes: List<String> = emptyList(),
)

data class Flashcard(
    val id: String,
    val topic: Topic,
    val term: String,
    val definition: String,
)

/** "Order the request flow" game round. [steps] are in the correct order. */
data class FlowPuzzle(val id: String, val title: String, val steps: List<String>)

/** "Spot the bottleneck" game round. */
data class BottleneckScenario(
    val id: String,
    val situation: String,
    val components: List<String>,
    val answer: Int,
    val why: String,
)

/** "Back-of-the-envelope" capacity/latency math drill. */
data class EstimationProblem(
    val id: String,
    val category: String,
    val prompt: String,
    val givens: List<String>,
    val options: List<String>,
    val answer: Int,
    val steps: List<String>,
    val takeaway: String,
)

enum class ResourceKind(val label: String) {
    ARTICLE("Article"),
    VIDEO("Video"),
    GUIDE("Guide"),
    PAPER("Paper"),
    OFFICIAL("Docs"),
    COURSE("Course"),
    OPEN_SOURCE("Open source"),
    BOOK("Book"),
    PODCAST("Podcast"),
}

data class LearnResource(
    val title: String,
    val url: String,
    val kind: ResourceKind,
    val source: String,
)

/** Recursive learning node: overview + free articles/videos + nested sub-topics. */
data class LearnNode(
    val id: String,
    val title: String,
    val subtitle: String,
    val topic: Topic,
    val summary: String,
    val keyPoints: List<String> = emptyList(),
    val diagram: List<String> = emptyList(),
    val resources: List<LearnResource> = emptyList(),
    val children: List<LearnNode> = emptyList(),
)

@Serializable
data class AnswerRecord(
    val day: Long,
    val questionId: String,
    val chosen: Int,
    val correct: Boolean,
    val at: Long,
)

@Serializable
enum class PracticeMode { PRACTICE, MISTAKES }

/** One answer given outside the daily question: extra practice or the mistakes queue. */
@Serializable
data class PracticeRecord(
    val id: String,
    val questionId: String,
    val chosen: Int,
    val correct: Boolean,
    val mode: PracticeMode,
    val day: Long,
    val at: Long,
    /** XP actually awarded (after the daily practice cap). */
    val xp: Int = 0,
)

@Serializable
data class CardSchedule(
    val cardId: String,
    val ease: Double = 2.5,
    val intervalDays: Int = 0,
    val reps: Int = 0,
    val dueDay: Long = 0,
    val lapses: Int = 0,
    val lastReviewed: Long = 0,
    /** Epoch day the card was first studied, used for the daily new-card budget. */
    val introducedDay: Long = -1,
)

@Serializable
enum class GameType(val label: String) {
    MATCH("Match the term"),
    ORDER("Order the request flow"),
    BOTTLENECK("Spot the bottleneck"),
    ESTIMATE("Capacity math"),
}

@Serializable
data class GameScore(
    val id: String,
    val game: GameType,
    val day: Long,
    val score: Int,
    val millis: Long,
    val at: Long,
)

@Serializable
enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Serializable
data class Settings(
    val topics: Set<Topic> = Topic.entries.toSet(),
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val eveningReminder: Boolean = true,
    val weeklySummary: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val serverUrl: String = "",
    val apiToken: String = "",
)

/** Everything the app remembers, stored as one JSON file on the device. */
@Serializable
data class AppState(
    val onboarded: Boolean = false,
    val settings: Settings = Settings(),
    val answers: List<AnswerRecord> = emptyList(),
    /** Extra practice and mistakes-queue answers. They never replace the daily answer. */
    val practice: List<PracticeRecord> = emptyList(),
    val cards: Map<String, CardSchedule> = emptyMap(),
    val games: List<GameScore> = emptyList(),
    /** IDs of Learn topics/sub-topics the user marked as completed. */
    val completedLessons: Set<String> = emptySet(),
    /** Learn topics that have already given their XP, so un-marking and re-marking can't repeat it. */
    val rewardedLessons: Set<String> = emptySet(),
    /** XP earned per epoch day. */
    val dailyXp: Map<Long, Int> = emptyMap(),
    val activeDays: Set<Long> = emptySet(),
    val frozenDays: Set<Long> = emptySet(),
    val freezes: Int = 1,
    val celebratedMilestones: Set<Int> = emptySet(),
    val lastSyncAt: Long = 0,
    val lastSyncError: String? = null,
    val updatedAt: Long = 0,
)
