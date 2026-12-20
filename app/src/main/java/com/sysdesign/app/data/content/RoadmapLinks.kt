package com.sysdesign.app.data.content

import com.sysdesign.app.data.model.LearnResource
import com.sysdesign.app.data.model.ResourceKind
import java.net.URI

/**
 * Which roadmap.sh System Design topics each Learn node corresponds to.
 *
 * Only topic names live here. The resource lists themselves are roadmap.sh's content
 * (personal-use licence), so the app downloads them on the device from the roadmap's
 * open-source repository instead of shipping them in this public codebase.
 * Nodes without an entry are topics roadmap.sh doesn't cover; they keep their own links.
 */
object RoadmapLinks {

    const val ROADMAP_URL = "https://roadmap.sh/system-design"

    /** GitHub listing of the roadmap's topic files (one Markdown file per topic). */
    const val CONTENT_LISTING_URL =
        "https://api.github.com/repos/nilbuild/developer-roadmap/contents/roadmaps/system-design/content"

    /** Learn node id → roadmap.sh topic slugs, in the order their resources are shown. */
    val slugsByNode: Map<String, List<String>> = mapOf(
        "system-design" to listOf("what-is-system-design", "introduction"),
        "approaching-system-design" to listOf("how-to-approach-system-design"),

        "performance-vs-scalability" to listOf("performance-vs-scalability", "horizontal-scaling"),
        "latency-vs-throughput" to listOf("latency-vs-throughput"),
        "cap-theorem" to listOf(
            "cap-theorem", "availability-vs-consistency", "consistency-patterns",
            "weak-consistency", "eventual-consistency", "strong-consistency",
        ),

        "dns" to listOf("domain-name-system"),
        "cdn" to listOf("content-delivery-networks", "push-cdns", "pull-cdns"),
        "load-balancing" to listOf(
            "load-balancers", "load-balancing-algorithms", "layer-4-load-balancing",
            "layer-7-load-balancing", "lb-vs-reverse-proxy",
        ),
        "api-gateways" to listOf("gateway-routing", "gateway-aggregation", "gateway-offloading", "backends-for-frontend"),
        "protocols" to listOf("communication", "http", "tcp", "udp", "rpc", "rest", "grpc", "graphql"),

        "databases-storage" to listOf("databases"),
        "sql-vs-nosql" to listOf("sql-vs-nosql", "key-value-store", "document-store", "wide-column-store", "graph-databases"),
        "indexing" to listOf("sql-tuning", "index-table"),
        "replication" to listOf("replication"),
        "sharding" to listOf("sharding", "federation", "denormalization"),
        "object-storage" to listOf("static-content-hosting", "valet-key"),

        "caching-async" to listOf("caching", "asynchronism"),
        "caching-strategies" to listOf(
            "cache-aside", "write-through", "write-behind", "refresh-ahead",
            "client-caching", "cdn-caching", "web-server-caching", "database-caching", "application-caching",
        ),
        "message-queues" to listOf(
            "message-queues", "messaging", "publishersubscriber", "task-queues", "competing-consumers", "priority-queue",
        ),
        "event-streaming" to listOf("event-driven"),
        "idempotency-load-leveling" to listOf("idempotent-operations", "queue-based-load-leveling", "back-pressure"),

        "reliability-patterns" to listOf(
            "reliability-patterns", "resiliency", "availability-patterns", "fail-over", "compensating-transaction",
        ),
        "rate-limiting" to listOf("throttling"),
        "circuit-breaker-bulkhead" to listOf("circuit-breaker", "bulkhead"),
        "retries-backoff" to listOf("retry", "retry-storm"),
        "consensus-raft" to listOf("leader-election"),

        "architecture-observability" to listOf("cloud-design-patterns"),
        "cqrs-event-sourcing" to listOf("cqrs", "event-sourcing"),
        "strangler-fig" to listOf("strangler-fig", "anti-corruption-layer"),
        "observability" to listOf(
            "monitoring", "health-monitoring", "availability-monitoring", "performance-monitoring",
            "instrumentation", "visualization--alerts", "health-endpoint-monitoring",
        ),

        // Added: availability, microservices, background jobs, messaging, deployment,
        // cloud design patterns, monitoring and performance antipatterns.
        "availability" to listOf("availability", "high-availability"),
        "availability-in-numbers" to listOf("availability-in-numbers"),
        "microservices" to listOf("application-layer", "microservices"),
        "service-discovery" to listOf("service-discovery"),
        "background-jobs" to listOf("background-jobs", "schedule-driven", "returning-results"),
        "async-request-reply" to listOf("async-request-reply"),
        "claim-check" to listOf("claim-check"),
        "choreography" to listOf("choreography"),
        "scheduler-agent-supervisor" to listOf("scheduler-agent-supervisor", "scheduling-agent-supervisor"),
        "sequential-convoy" to listOf("sequential-convoy"),
        "deployment-stamps" to listOf("deployment-stamps"),
        "geodes" to listOf("geodes"),
        "data-management-patterns" to listOf("data-management"),
        "materialized-view" to listOf("materialized-view"),
        "design-implementation-patterns" to listOf("design--implementation"),
        "ambassador" to listOf("ambassador"),
        "sidecar" to listOf("sidecar"),
        "pipes-and-filters" to listOf("pipes-and-filters", "pipes--filters"),
        "external-config-store" to listOf("external-config-store"),
        "compute-resource-consolidation" to listOf("compute-resource-consolidation"),
        "security-patterns" to listOf("security"),
        "gatekeeper" to listOf("gatekeeper"),
        "federated-identity" to listOf("federated-identity"),
        "security-monitoring" to listOf("security-monitoring"),
        "usage-monitoring" to listOf("usage-monitoring"),
        "performance-antipatterns" to listOf("performance-antipatterns"),
        "busy-database" to listOf("busy-database"),
        "busy-frontend" to listOf("busy-frontend"),
        "chatty-io" to listOf("chatty-io"),
        "extraneous-fetching" to listOf("extraneous-fetching"),
        "improper-instantiation" to listOf("improper-instantiation"),
        "monolithic-persistence" to listOf("monolithic-persistence"),
        "no-caching" to listOf("no-caching"),
        "noisy-neighbor" to listOf("noisy-neighbor"),
        "synchronous-io" to listOf("synchronous-io"),
    )

    val allSlugs: Set<String> by lazy { slugsByNode.values.flatten().toSet() }

    fun isMapped(nodeId: String): Boolean = nodeId in slugsByNode

    /** Topic file name "cap-theorem@tcGdVQ….md" → slug "cap-theorem". */
    fun slugOf(fileName: String): String = fileName.substringBefore('@').removeSuffix(".md")

    private val resourceLine = Regex("""^\s*[-*]\s*\[@([a-zA-Z-]+)@([^\]]+)]\((\S+?)\)""")

    /** Parses the "- [@kind@Title](url)" resource lines of a roadmap topic file. */
    fun parseResources(markdown: String): List<LearnResource> =
        markdown.lineSequence().mapNotNull { line ->
            val m = resourceLine.find(line) ?: return@mapNotNull null
            val (kind, title, url) = m.destructured
            if (!url.startsWith("http")) return@mapNotNull null
            LearnResource(title = title.trim(), url = url, kind = kindOf(kind), source = sourceOf(url))
        }.toList()

    fun kindOf(tag: String): ResourceKind = when (tag.lowercase()) {
        "video" -> ResourceKind.VIDEO
        "official" -> ResourceKind.OFFICIAL
        "opensource" -> ResourceKind.OPEN_SOURCE
        "course" -> ResourceKind.COURSE
        "book" -> ResourceKind.BOOK
        "podcast" -> ResourceKind.PODCAST
        "roadmap", "guide" -> ResourceKind.GUIDE
        else -> ResourceKind.ARTICLE
    }

    /** "https://www.youtube.com/watch?v=…" → "youtube.com". */
    fun sourceOf(url: String): String =
        runCatching { URI(url).host.orEmpty().removePrefix("www.") }.getOrDefault("").ifEmpty { "link" }
}
