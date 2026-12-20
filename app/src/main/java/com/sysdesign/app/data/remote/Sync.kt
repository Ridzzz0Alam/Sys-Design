package com.sysdesign.app.data.remote

import com.sysdesign.app.data.model.AnswerRecord
import com.sysdesign.app.data.model.AppState
import com.sysdesign.app.data.model.CardSchedule
import com.sysdesign.app.data.model.GameScore
import com.sysdesign.app.data.model.PracticeRecord
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.max

/** What travels between the phone and the Neon-backed server. */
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

fun AppState.toPayload() = SyncPayload(
    answers = answers,
    practice = practice,
    cards = cards.values.toList(),
    games = games,
    completedLessons = completedLessons.sorted(),
    dailyXp = dailyXp.mapKeys { it.key.toString() },
    activeDays = activeDays.toList(),
    frozenDays = frozenDays.toList(),
    freezes = freezes,
)

/**
 * Merges what the server returned into local state. Rules (same as the server):
 * answers: one per day, earliest wins · cards: latest review wins · games: union by id ·
 * practice answers: union by id · lessons: union · XP per day: max · streak days: union.
 */
fun AppState.mergeWith(remote: SyncPayload): AppState {
    val answersByDay = (answers + remote.answers)
        .groupBy { it.day }
        .mapValues { (_, list) -> list.minBy { it.at } }
        .values.sortedBy { it.day }
    val mergedCards = cards.toMutableMap()
    remote.cards.forEach { r ->
        val local = mergedCards[r.cardId]
        if (local == null || r.lastReviewed > local.lastReviewed) mergedCards[r.cardId] = r
    }
    val mergedXp = dailyXp.toMutableMap()
    remote.dailyXp.forEach { (k, v) ->
        val day = k.toLongOrNull() ?: return@forEach
        mergedXp[day] = max(mergedXp[day] ?: 0, v)
    }
    return copy(
        answers = answersByDay,
        practice = (practice + remote.practice).distinctBy { it.id }.sortedBy { it.at },
        cards = mergedCards,
        games = (games + remote.games).distinctBy { it.id }.sortedBy { it.at },
        completedLessons = completedLessons + remote.completedLessons,
        // Anything completed on any device has already been rewarded.
        rewardedLessons = rewardedLessons + completedLessons + remote.completedLessons,
        dailyXp = mergedXp,
        activeDays = activeDays + remote.activeDays,
        frozenDays = frozenDays + remote.frozenDays,
        freezes = max(freezes, remote.freezes).coerceAtMost(3),
    )
}

class SyncApi {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val client = HttpClient(OkHttp) {
        expectSuccess = true
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) {
            requestTimeoutMillis = 20_000
            connectTimeoutMillis = 10_000
        }
    }

    suspend fun health(baseUrl: String): Boolean =
        runCatching { client.get("${baseUrl.trimEnd('/')}/health").status.value in 200..299 }.getOrDefault(false)

    suspend fun push(baseUrl: String, token: String, payload: SyncPayload): SyncPayload =
        client.post("${baseUrl.trimEnd('/')}/api/sync") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(payload)
        }.body()
}
