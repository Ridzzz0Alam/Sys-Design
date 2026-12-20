package com.sysdesign.app.data.content

import com.sysdesign.app.data.model.BottleneckScenario
import com.sysdesign.app.data.model.FlowPuzzle

object GameContent {

    val flows: List<FlowPuzzle> = listOf(
        FlowPuzzle("f01", "Loading a web page", listOf(
            "DNS resolves the domain", "TCP + TLS handshake", "CDN edge checks its cache",
            "Load balancer picks a server", "App server renders the response", "Browser paints the page")),
        FlowPuzzle("f02", "Placing an order", listOf(
            "Client sends POST with idempotency key", "API gateway authenticates", "Order service reserves stock",
            "Payment service charges the card", "Order event published to queue", "Email worker sends confirmation")),
        FlowPuzzle("f03", "Cache-aside read", listOf(
            "Request arrives at service", "Look up key in cache", "Cache miss",
            "Query the database", "Write result into cache with TTL", "Return response")),
        FlowPuzzle("f04", "Uploading a video", listOf(
            "Client asks for a pre-signed URL", "Client uploads chunks to object storage", "Storage emits an upload event",
            "Transcoder workers create renditions", "Metadata saved to database", "Video appears in the feed")),
        FlowPuzzle("f05", "Raft write", listOf(
            "Client sends write to leader", "Leader appends to its log", "Leader replicates to followers",
            "Majority acknowledges", "Entry is committed", "Leader replies to client")),
        FlowPuzzle("f06", "Sending a chat message", listOf(
            "Sender's app sends over WebSocket", "Chat server assigns a sequence number", "Message stored durably",
            "Server looks up recipient presence", "Delivered to recipient's connection", "Recipient app sends read receipt")),
        FlowPuzzle("f07", "OAuth login", listOf(
            "App redirects user to auth server", "User signs in and consents", "Auth server redirects back with a code",
            "App exchanges code for tokens", "App calls API with access token", "API validates token and responds")),
        FlowPuzzle("f08", "Shortened link click", listOf(
            "User opens short link", "Edge cache checks the code", "Miss: service reads key-value store",
            "Click event sent to analytics stream", "Service returns redirect", "Browser loads the long URL")),
        FlowPuzzle("f09", "Change data capture", listOf(
            "App commits a row update", "Database writes it to the WAL", "CDC connector tails the log",
            "Change published to a topic", "Search indexer consumes it", "Search index reflects the change")),
        FlowPuzzle("f10", "Canary deployment", listOf(
            "Build and test new version", "Deploy to a small canary group", "Route 5% of traffic to canary",
            "Compare error rate and latency", "Gradually raise to 100%", "Retire the old version")),
    )

    val bottlenecks: List<BottleneckScenario> = listOf(
        BottleneckScenario("b01",
            "Checkout p99 latency jumped to 4s. App CPU 30%, DB CPU 35%, DB connection pool: 100/100 in use with 400 waiting.",
            listOf("App server CPU", "Database connection pool", "CDN", "DNS"), 1,
            "Every connection is busy and requests queue for one. Raise the pool size carefully, fix slow queries, or add a pooler."),
        BottleneckScenario("b02",
            "Image thumbnails take 20 minutes to appear. Upload API is fast. Queue depth: 1.2M and rising. Workers: 2 at 95% CPU.",
            listOf("Upload API", "Object storage", "Too few thumbnail workers", "Load balancer"), 2,
            "The backlog grows because consumers can't keep up. Autoscale workers on queue depth."),
        BottleneckScenario("b03",
            "Homepage is slow in Australia only. Origin is in Europe. Static assets are served directly from the app servers.",
            listOf("Database indexes", "Missing CDN for static assets", "Message queue", "Rate limiter"), 1,
            "Every asset crosses the globe. A CDN serves it from a nearby edge."),
        BottleneckScenario("b04",
            "Search page takes 3s. Trace: gateway 5ms, auth 8ms, search service 20ms, product DB query 2.9s (full table scan).",
            listOf("Gateway", "Auth service", "Missing database index", "Search service code"), 2,
            "The full scan dominates the trace. An index on the filtered column fixes it."),
        BottleneckScenario("b05",
            "After a cache flush, the DB hits 100% CPU and errors spike. Cache hit ratio was 98%, now 10%.",
            listOf("Cache stampede on the database", "Disk space", "TLS certificates", "DNS TTL"), 0,
            "All misses hammer the DB at once. Warm the cache gradually and use request coalescing."),
        BottleneckScenario("b06",
            "One shard of the likes table sits at 100% CPU, the other 15 shards at 10%. One viral post is trending.",
            listOf("Too few shards", "Hot key on one shard", "Slow network", "App memory"), 1,
            "A single hot key overloads its shard. Split the counter into sub-keys or buffer increments."),
        BottleneckScenario("b07",
            "Orders API threads are all blocked. The payment provider is timing out after 30s on every call.",
            listOf("Missing circuit breaker and long timeouts on payment calls", "Too many CPUs", "CDN misconfiguration", "Index bloat"), 0,
            "Slow dependency calls consume every thread. Short timeouts plus a circuit breaker fail fast."),
        BottleneckScenario("b08",
            "Read replica dashboards show data 15 minutes old. Primary write rate doubled. Replica disk at 100% I/O.",
            listOf("Load balancer", "Replica can't apply changes fast enough (replication lag)", "Client caching", "DNS"), 1,
            "The replica's disk can't keep up with replaying writes. Use faster disks, more replicas, or reduce write volume."),
        BottleneckScenario("b09",
            "API returns many 429s for a partner. Partner sends bursts of 500 requests at the top of each minute. Limit: 100/sec, bucket size 50.",
            listOf("Bucket capacity too small for legitimate bursts", "Database", "Disk", "TLS"), 0,
            "The average rate is fine, but bursts exceed the bucket. Raise burst capacity or ask the partner to smooth traffic."),
        BottleneckScenario("b10",
            "Feed generation for a celebrity post takes 40 minutes. Fan-out on write to 30M followers. Writers at 100%.",
            listOf("Push fan-out for a celebrity account", "Too many CDNs", "Small images", "Session store"), 0,
            "Pushing to 30M timelines is a write storm. Pull celebrity posts at read time instead (hybrid feed)."),
        BottleneckScenario("b11",
            "Every request to the profile service makes 101 database queries for a list of 100 friends.",
            listOf("Network bandwidth", "N+1 query pattern", "Load balancer algorithm", "Log volume"), 1,
            "One query per friend multiplies latency. Batch them with a single IN query or a join."),
        BottleneckScenario("b12",
            "Under load, a JVM service pauses for 2s at a time. Heap is 98% full. CPU is low between pauses.",
            listOf("Garbage collection pressure from a nearly full heap", "Slow DNS", "Missing CDN", "Too many replicas"), 0,
            "A nearly full heap causes long GC pauses. Fix memory leaks, tune the heap, or reduce allocations."),
    )
}
