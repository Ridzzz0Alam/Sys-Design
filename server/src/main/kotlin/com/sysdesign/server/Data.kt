package com.sysdesign.server

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import kotlinx.serialization.Serializable
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.net.URI
import java.net.URLDecoder
import kotlin.math.max

// ───────── Wire format (must match the app's SyncPayload) ─────────

@Serializable
data class AnswerRecord(val day: Long, val questionId: String, val chosen: Int, val correct: Boolean, val at: Long)

@Serializable
data class PracticeRecord(
    val id: String,
    val questionId: String,
    val chosen: Int,
    val correct: Boolean,
    val mode: String,
    val day: Long,
    val at: Long,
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
    val introducedDay: Long = -1,
)

@Serializable
data class GameScore(val id: String, val game: String, val day: Long, val score: Int, val millis: Long, val at: Long)

@Serializable
data class SyncPayload(
    val answers: List<AnswerRecord> = emptyList(),
    val practice: List<PracticeRecord> = emptyList(),
    val cards: List<CardSchedule> = emptyList(),
    val games: List<GameScore> = emptyList(),
    val completedLessons: List<String> = emptyList(),
    val dailyXp: Map<String, Int> = emptyMap(),
    val activeDays: List<Long> = emptyList(),
    val frozenDays: List<Long> = emptyList(),
    val freezes: Int = 0,
)

// ───────── Tables (created by Flyway: src/main/resources/db/migration) ─────────

object Answers : Table("answers") {
    val day = long("day")
    val questionId = text("question_id")
    val chosen = integer("chosen")
    val correct = bool("correct")
    val answeredAt = long("answered_at")
    override val primaryKey = PrimaryKey(day)
}

object PracticeAnswers : Table("practice_answers") {
    val id = text("id")
    val questionId = text("question_id")
    val chosen = integer("chosen")
    val correct = bool("correct")
    val mode = text("mode")
    val day = long("day")
    val answeredAt = long("answered_at")
    val xp = integer("xp")
    override val primaryKey = PrimaryKey(id)
}

object FlashcardReviews : Table("flashcard_reviews") {
    val cardId = text("card_id")
    val ease = double("ease")
    val intervalDays = integer("interval_days")
    val reps = integer("reps")
    val dueDay = long("due_day")
    val lapses = integer("lapses")
    val lastReviewed = long("last_reviewed")
    val introducedDay = long("introduced_day")
    override val primaryKey = PrimaryKey(cardId)
}

object GameScores : Table("game_scores") {
    val id = text("id")
    val game = text("game")
    val day = long("day")
    val score = integer("score")
    val millis = long("millis")
    val playedAt = long("played_at")
    override val primaryKey = PrimaryKey(id)
}

object DailyXp : Table("daily_xp") {
    val day = long("day")
    val xp = integer("xp")
    override val primaryKey = PrimaryKey(day)
}

object StreakDays : Table("streak_days") {
    val day = long("day")
    val kind = text("kind")
    override val primaryKey = PrimaryKey(day, kind)
}

object SettingsTable : Table("settings") {
    val key = text("key")
    val value = text("value")
    override val primaryKey = PrimaryKey(key)
}

object CompletedLessons : Table("completed_lessons") {
    val lessonId = text("lesson_id")
    override val primaryKey = PrimaryKey(lessonId)
}

// ───────── Connection ─────────

object Db {
    /**
     * Accepts Neon's connection string as shown in the console
     * (postgresql://user:pass@host/db?sslmode=require) or a ready JDBC URL.
     */
    fun toJdbc(url: String): Triple<String, String?, String?> {
        if (url.startsWith("jdbc:")) return Triple(url, null, null)
        val uri = URI(url.replaceFirst("postgres://", "postgresql://"))
        val (user, pass) = (uri.rawUserInfo ?: ":").split(":", limit = 2).map { URLDecoder.decode(it, "UTF-8") }
            .let { it[0] to it.getOrElse(1) { "" } }
        val port = if (uri.port > 0) ":${uri.port}" else ""
        val query = uri.rawQuery?.let { "?$it" } ?: "?sslmode=require"
        val jdbc = "jdbc:postgresql://${uri.host}$port${uri.rawPath}$query"
        return Triple(jdbc, user.ifEmpty { null }, pass.ifEmpty { null })
    }

    fun connect(databaseUrl: String): Database {
        val (jdbc, user, pass) = toJdbc(databaseUrl)
        val ds = HikariDataSource(HikariConfig().apply {
            jdbcUrl = jdbc
            user?.let { username = it }
            pass?.let { password = it }
            maximumPoolSize = 4 // Neon free tier friendly
            minimumIdle = 0     // let Neon scale to zero when idle
            idleTimeout = 60_000
        })
        Flyway.configure().dataSource(ds).load().migrate()
        return Database.connect(ds)
    }
}

// ───────── Merge logic (same rules as the app) ─────────

class SyncService(private val db: Database) {

    fun snapshot(): SyncPayload = transaction(db) {
        SyncPayload(
            answers = Answers.selectAll().map {
                AnswerRecord(it[Answers.day], it[Answers.questionId], it[Answers.chosen], it[Answers.correct], it[Answers.answeredAt])
            },
            practice = PracticeAnswers.selectAll().orderBy(PracticeAnswers.answeredAt).map {
                PracticeRecord(
                    it[PracticeAnswers.id], it[PracticeAnswers.questionId], it[PracticeAnswers.chosen], it[PracticeAnswers.correct],
                    it[PracticeAnswers.mode], it[PracticeAnswers.day], it[PracticeAnswers.answeredAt], it[PracticeAnswers.xp],
                )
            },
            cards = FlashcardReviews.selectAll().map {
                CardSchedule(
                    it[FlashcardReviews.cardId], it[FlashcardReviews.ease], it[FlashcardReviews.intervalDays],
                    it[FlashcardReviews.reps], it[FlashcardReviews.dueDay], it[FlashcardReviews.lapses],
                    it[FlashcardReviews.lastReviewed], it[FlashcardReviews.introducedDay],
                )
            },
            games = GameScores.selectAll().map {
                GameScore(it[GameScores.id], it[GameScores.game], it[GameScores.day], it[GameScores.score], it[GameScores.millis], it[GameScores.playedAt])
            },
            completedLessons = CompletedLessons.selectAll().map { it[CompletedLessons.lessonId] }.sorted(),
            dailyXp = DailyXp.selectAll().associate { it[DailyXp.day].toString() to it[DailyXp.xp] },
            activeDays = StreakDays.selectAll().where { StreakDays.kind eq "active" }.map { it[StreakDays.day] },
            frozenDays = StreakDays.selectAll().where { StreakDays.kind eq "frozen" }.map { it[StreakDays.day] },
            freezes = SettingsTable.selectAll().where { SettingsTable.key eq "freezes" }
                .firstOrNull()?.get(SettingsTable.value)?.toIntOrNull() ?: 0,
        )
    }

    fun mergeAndSnapshot(incoming: SyncPayload): SyncPayload {
        transaction(db) {
            // Answers: one per day, earliest answer wins.
            val existingAnswers = Answers.selectAll().associate { it[Answers.day] to it[Answers.answeredAt] }
            incoming.answers.forEach { a ->
                val existing = existingAnswers[a.day]
                if (existing == null) {
                    Answers.insert {
                        it[day] = a.day; it[questionId] = a.questionId; it[chosen] = a.chosen
                        it[correct] = a.correct; it[answeredAt] = a.at
                    }
                } else if (a.at < existing) {
                    Answers.update({ Answers.day eq a.day }) {
                        it[questionId] = a.questionId; it[chosen] = a.chosen; it[correct] = a.correct; it[answeredAt] = a.at
                    }
                }
            }

            // Cards: most recent review wins.
            val existingCards = FlashcardReviews.selectAll().associate { it[FlashcardReviews.cardId] to it[FlashcardReviews.lastReviewed] }
            incoming.cards.forEach { c ->
                val existing = existingCards[c.cardId]
                if (existing == null) {
                    FlashcardReviews.insert {
                        it[cardId] = c.cardId; it[ease] = c.ease; it[intervalDays] = c.intervalDays; it[reps] = c.reps
                        it[dueDay] = c.dueDay; it[lapses] = c.lapses; it[lastReviewed] = c.lastReviewed; it[introducedDay] = c.introducedDay
                    }
                } else if (c.lastReviewed > existing) {
                    FlashcardReviews.update({ FlashcardReviews.cardId eq c.cardId }) {
                        it[ease] = c.ease; it[intervalDays] = c.intervalDays; it[reps] = c.reps; it[dueDay] = c.dueDay
                        it[lapses] = c.lapses; it[lastReviewed] = c.lastReviewed; it[introducedDay] = c.introducedDay
                    }
                }
            }

            // Practice answers: union by id.
            val existingPractice = PracticeAnswers.selectAll().map { it[PracticeAnswers.id] }.toSet()
            incoming.practice
                .filter { it.id !in existingPractice && it.mode in setOf("PRACTICE", "MISTAKES") }
                .distinctBy { it.id }
                .forEach { p ->
                    PracticeAnswers.insert {
                        it[id] = p.id; it[questionId] = p.questionId; it[chosen] = p.chosen; it[correct] = p.correct
                        it[mode] = p.mode; it[day] = p.day; it[answeredAt] = p.at; it[xp] = p.xp
                    }
                }

            // Games: union by id.
            val existingGames = GameScores.selectAll().map { it[GameScores.id] }.toSet()
            incoming.games.filter { it.id !in existingGames }.forEach { g ->
                GameScores.insert {
                    it[id] = g.id; it[game] = g.game; it[day] = g.day; it[score] = g.score
                    it[millis] = g.millis; it[playedAt] = g.at
                }
            }

            // Completed lessons: union.
            val existingLessons = CompletedLessons.selectAll().map { it[CompletedLessons.lessonId] }.toSet()
            incoming.completedLessons
                .distinct()
                .filter { it.isNotBlank() && it !in existingLessons }
                .forEach { id -> CompletedLessons.insert { it[lessonId] = id } }

            // XP per day: keep the max.
            val existingXp = DailyXp.selectAll().associate { it[DailyXp.day] to it[DailyXp.xp] }
            incoming.dailyXp.forEach { (k, v) ->
                val d = k.toLongOrNull() ?: return@forEach
                val existing = existingXp[d]
                if (existing == null) DailyXp.insert { it[day] = d; it[xp] = v }
                else if (v > existing) DailyXp.update({ DailyXp.day eq d }) { it[xp] = v }
            }

            // Streak days: union.
            val existingDays = StreakDays.selectAll().map { it[StreakDays.day] to it[StreakDays.kind] }.toSet()
            (incoming.activeDays.map { it to "active" } + incoming.frozenDays.map { it to "frozen" })
                .filter { it !in existingDays }
                .forEach { (d, k) -> StreakDays.insert { it[day] = d; it[kind] = k } }

            // Freezes: keep the larger count.
            val current = SettingsTable.selectAll().where { SettingsTable.key eq "freezes" }
                .firstOrNull()?.get(SettingsTable.value)?.toIntOrNull()
            val next = max(current ?: 0, incoming.freezes).coerceAtMost(3)
            if (current == null) SettingsTable.insert { it[key] = "freezes"; it[value] = next.toString() }
            else if (next != current) SettingsTable.update({ SettingsTable.key eq "freezes" }) { it[value] = next.toString() }
        }
        return snapshot()
    }
}
