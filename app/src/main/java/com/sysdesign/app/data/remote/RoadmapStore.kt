package com.sysdesign.app.data.remote

import com.sysdesign.app.data.content.LearnLibrary
import com.sysdesign.app.data.content.RoadmapLinks
import com.sysdesign.app.data.model.LearnNode
import com.sysdesign.app.data.model.LearnResource
import com.sysdesign.app.data.model.ResourceKind
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class CachedResource(val title: String, val url: String, val kind: String, val source: String) {
    fun toResource() = LearnResource(title, url, runCatching { ResourceKind.valueOf(kind) }.getOrDefault(ResourceKind.ARTICLE), source)
}

/** roadmap.sh resources per topic slug, saved on the device for offline use. */
@Serializable
data class RoadmapCache(
    val bySlug: Map<String, List<CachedResource>> = emptyMap(),
    val fetchedAt: Long = 0,
)

data class RoadmapState(
    val cache: RoadmapCache = RoadmapCache(),
    val loading: Boolean = false,
    val error: String? = null,
)

@Serializable
private data class ContentEntry(val name: String, val type: String, val download_url: String? = null)

/**
 * Downloads the free resources listed on roadmap.sh/system-design from the roadmap's public
 * GitHub repository, on the device, and keeps them in a local file.
 */
class RoadmapStore(private val file: File) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val mutex = Mutex()
    private val client = HttpClient(OkHttp) {
        expectSuccess = true
        install(HttpTimeout) {
            requestTimeoutMillis = 20_000
            connectTimeoutMillis = 10_000
        }
    }

    private val _state = MutableStateFlow(RoadmapState(cache = load()))
    val state: StateFlow<RoadmapState> = _state.asStateFlow()

    private fun load(): RoadmapCache = runCatching {
        if (file.exists()) json.decodeFromString(RoadmapCache.serializer(), file.readText()) else RoadmapCache()
    }.getOrDefault(RoadmapCache())

    val hasData: Boolean get() = _state.value.cache.bySlug.isNotEmpty()

    /**
     * Refreshes when there is nothing saved yet, the copy is older than [maxAgeMillis], or the
     * app now maps roadmap topics the saved copy doesn't have (new lessons after an update).
     */
    suspend fun refreshIfStale(maxAgeMillis: Long = WEEK) {
        val cache = _state.value.cache
        val age = System.currentTimeMillis() - cache.fetchedAt
        val missingTopics = !cache.bySlug.keys.containsAll(RoadmapLinks.allSlugs)
        if (!hasData || age > maxAgeMillis || missingTopics) refresh()
    }

    suspend fun refresh() {
        if (!mutex.tryLock()) return // a refresh is already running
        try {
            _state.update { it.copy(loading = true, error = null) }
            val cache = withContext(Dispatchers.IO) { download() }
            withContext(Dispatchers.IO) {
                val tmp = File(file.parentFile, file.name + ".tmp")
                tmp.writeText(json.encodeToString(RoadmapCache.serializer(), cache))
                if (!tmp.renameTo(file)) { file.writeText(tmp.readText()); tmp.delete() }
            }
            _state.update { RoadmapState(cache = cache) }
        } catch (e: Exception) {
            _state.update { it.copy(loading = false, error = e.message ?: e::class.simpleName) }
        } finally {
            mutex.unlock()
        }
    }

    private suspend fun download(): RoadmapCache = coroutineScope {
        val listing = client.get(RoadmapLinks.CONTENT_LISTING_URL) {
            header("Accept", "application/vnd.github+json")
        }.bodyAsText()
        val entries = json.decodeFromString<List<ContentEntry>>(listing)
            .filter { it.type == "file" && it.download_url != null && RoadmapLinks.slugOf(it.name) in RoadmapLinks.allSlugs }
        check(entries.isNotEmpty()) { "roadmap.sh topics not found" }
        val gate = Semaphore(6)
        val parsed = entries.map { entry ->
            async {
                gate.withPermit {
                    val text = client.get(entry.download_url!!).bodyAsText()
                    RoadmapLinks.slugOf(entry.name) to RoadmapLinks.parseResources(text)
                }
            }
        }.awaitAll()
        // Some slugs have more than one file: combine them, without repeating a link.
        val bySlug = parsed.groupBy({ it.first }, { it.second })
            .mapValues { (_, lists) ->
                lists.flatten().distinctBy { it.url }.map { CachedResource(it.title, it.url, it.kind.name, it.source) }
            }
        RoadmapCache(bySlug = bySlug, fetchedAt = System.currentTimeMillis())
    }

    companion object {
        const val WEEK = 7L * 24 * 60 * 60 * 1000

        /**
         * The links shown for [node]: roadmap.sh's resources when the topic is on roadmap.sh and
         * they have been downloaded, otherwise the node's own links.
         */
        fun resourcesFor(node: LearnNode, cache: RoadmapCache): ResolvedResources {
            val slugs = RoadmapLinks.slugsByNode[node.id]
                ?: return ResolvedResources(node.resources, ResourceOrigin.OWN)
            val fromRoadmap = slugs.flatMap { cache.bySlug[it].orEmpty() }.distinctBy { it.url }.map { it.toResource() }
            return if (fromRoadmap.isNotEmpty()) ResolvedResources(fromRoadmap, ResourceOrigin.ROADMAP)
            else ResolvedResources(node.resources, ResourceOrigin.FALLBACK)
        }

        /** Unique (reading, video) link counts across [node] and its sub-topics. */
        fun subtreeCounts(node: LearnNode, cache: RoadmapCache): Pair<Int, Int> {
            val seen = mutableSetOf<String>()
            var reading = 0
            var videos = 0
            fun walk(n: LearnNode) {
                resourcesFor(n, cache).items.forEach { r ->
                    if (seen.add(r.url)) if (r.kind == ResourceKind.VIDEO) videos++ else reading++
                }
                n.children.forEach(::walk)
            }
            walk(node)
            return reading to videos
        }

        fun allMappedNodesExist(): Boolean = RoadmapLinks.slugsByNode.keys.all { it in LearnLibrary.byId }
    }
}

enum class ResourceOrigin {
    /** roadmap.sh's exact list. */
    ROADMAP,
    /** On roadmap.sh, but not downloaded yet (offline): showing the app's own links meanwhile. */
    FALLBACK,
    /** roadmap.sh has no matching topic: the app's own links. */
    OWN,
}

data class ResolvedResources(val items: List<LearnResource>, val origin: ResourceOrigin)
