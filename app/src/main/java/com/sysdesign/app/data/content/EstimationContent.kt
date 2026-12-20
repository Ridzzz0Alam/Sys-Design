package com.sysdesign.app.data.content

import com.sysdesign.app.data.model.EstimationProblem

data class CheatSheetRow(val label: String, val value: String, val note: String = "")
data class CheatSheetGroup(val title: String, val rows: List<CheatSheetRow>)

/** 20 back-of-the-envelope capacity/latency estimation drills + reference cheat sheet. */
object EstimationContent {

    val cheatSheet: List<CheatSheetGroup> = listOf(
        CheatSheetGroup(
            title = "TIME & TRAFFIC SHORTCUTS",
            rows = listOf(
                CheatSheetRow("Seconds / day", "86,400 ≈ 10⁵", "8.64 × 10⁴"),
                CheatSheetRow("Seconds / month", "~2.5 × 10⁶", "30 days"),
                CheatSheetRow("Seconds / year", "~3 × 10⁷", "31.5M sec"),
                CheatSheetRow("1M req / day", "~12 QPS", "Peak ≈ 2–3× avg"),
                CheatSheetRow("100M req / day", "~1,150 QPS", "≈ 1k QPS"),
                CheatSheetRow("1B req / day", "~11,500 QPS", "≈ 12k QPS"),
            ),
        ),
        CheatSheetGroup(
            title = "DATA SIZES",
            rows = listOf(
                CheatSheetRow("1 KB / 1 MB", "10³ / 10⁶ B", "UUID: 16B · Tweet: ~300B"),
                CheatSheetRow("1 GB / 1 TB", "10⁹ / 10¹² B", "Photo: ~300 KB · 1m HD video: ~50 MB"),
                CheatSheetRow("1 PB", "10¹⁵ B (1,000 TB)", "1M × 1 GB"),
                CheatSheetRow("1536d float32 vector", "~6 KB", "1,536 × 4 bytes"),
            ),
        ),
        CheatSheetGroup(
            title = "LATENCY LADDER",
            rows = listOf(
                CheatSheetRow("L1 / L2 cache", "1–5 ns", "CPU core"),
                CheatSheetRow("Main memory (RAM)", "~100 ns", "10,000× faster than network"),
                CheatSheetRow("Redis / Memcached", "0.5–1 ms", "Same datacenter"),
                CheatSheetRow("NVMe SSD random read", "~0.1 ms", "100 µs"),
                CheatSheetRow("Same-region RPC", "0.5–2 ms", "Across AZs: ~1–2 ms"),
                CheatSheetRow("Cross-continent RTT", "70–150 ms", "Speed of light floor"),
            ),
        ),
        CheatSheetGroup(
            title = "AVAILABILITY NINES",
            rows = listOf(
                CheatSheetRow("99.9% (three nines)", "8.76 hrs / yr", "~43 min / mo"),
                CheatSheetRow("99.95%", "4.38 hrs / yr", "~22 min / mo"),
                CheatSheetRow("99.99% (four nines)", "52.6 min / yr", "~4.4 min / mo"),
                CheatSheetRow("99.999% (five nines)", "5.26 min / yr", "Auto-failover mandatory"),
            ),
        ),
    )

    val all: List<EstimationProblem> by lazy { raw.map { it.shuffled() } }

    private val raw: List<EstimationProblem> = listOf(
        EstimationProblem(
            id = "e01",
            category = "QPS",
            prompt = "Estimate peak write QPS for a microblogging app (assuming peak is 3× average).",
            givens = listOf(
                "100M Daily Active Users (DAU)",
                "Each user posts 2 times/day on average",
                "1 day ≈ 10⁵ seconds (86,400 s)",
                "Peak multiplier = 3× average",
            ),
            options = listOf("~600 QPS", "~6,000 QPS", "~60,000 QPS", "~600,000 QPS"),
            answer = 1,
            steps = listOf(
                "Writes/day = 100M × 2 = 200M = 2 × 10⁸",
                "Avg QPS = (2 × 10⁸) / 10⁵ ≈ 2,000 QPS (exact: 2,315)",
                "Peak QPS = 3 × 2,000 ≈ 6,000 QPS (exact: ~7k)",
            ),
            takeaway = "6k–7k writes/sec is moderate—a small fleet of stateless API pods and a single well-tuned or lightly sharded database handles it easily.",
        ),
        EstimationProblem(
            id = "e02",
            category = "STORAGE",
            prompt = "How much raw storage do 5 years of URL shortener mappings take?",
            givens = listOf(
                "100M new short URLs created per month",
                "Each record (short code + long URL + metadata) ≈ 500 bytes",
                "Retention = 5 years (60 months)",
            ),
            options = listOf("~30 GB", "~300 GB", "~3 TB", "~30 TB"),
            answer = 2,
            steps = listOf(
                "Total URLs = 100M/mo × 60 months = 6 × 10⁹ (6 billion)",
                "Storage = 6 × 10⁹ × 500 B = 3 × 10¹² bytes",
                "3 × 10¹² bytes = 3 TB",
            ),
            takeaway = "3 TB fits comfortably on a single modern NVMe node (or a tiny replicated KV cluster)—storage is not the hard part; hot read caching is.",
        ),
        EstimationProblem(
            id = "e03",
            category = "MEMORY",
            prompt = "Using the 80/20 rule (cache the hottest 20% of daily reads), how much Redis RAM do you need for a URL shortener?",
            givens = listOf(
                "10B redirects per day",
                "Average redirect hits hot URLs ~10 times/day → 1B unique URLs read/day",
                "Cache top 20% of unique daily URLs (200M entries)",
                "Each entry in Redis ≈ 500 bytes",
            ),
            options = listOf("~1 GB", "~10 GB", "~100 GB", "~1 TB"),
            answer = 2,
            steps = listOf(
                "Hot keys to cache = 20% of 1B = 2 × 10⁸ keys",
                "RAM = 2 × 10⁸ × 500 B = 10¹¹ bytes",
                "10¹¹ bytes = 100 GB",
            ),
            takeaway = "100 GB fits on just 2–3 standard 64 GB Redis shards (plus replicas), absorbing 80% of all redirect traffic in <1ms.",
        ),
        EstimationProblem(
            id = "e04",
            category = "QPS",
            prompt = "Estimate average location-update write QPS for a ride-hailing platform.",
            givens = listOf(
                "1M active drivers online simultaneously",
                "Each driver app sends a GPS ping every 4 seconds",
            ),
            options = listOf("~25,000 QPS", "~250,000 QPS", "~2,500,000 QPS", "~4,000,000 QPS"),
            answer = 1,
            steps = listOf(
                "Updates/sec = 1,000,000 drivers / 4 seconds",
                "= 250,000 writes/sec",
            ),
            takeaway = "250k ephemeral GPS writes/sec would crush a single disk-backed SQL DB—keep live driver locations in sharded in-memory spatial stores (Redis/H3) and sample to disk.",
        ),
        EstimationProblem(
            id = "e05",
            category = "BANDWIDTH",
            prompt = "Estimate outbound CDN bandwidth needed to stream a live match to 1M concurrent viewers.",
            givens = listOf(
                "1,000,000 concurrent viewers",
                "Average adaptive bitrate = 4 Mbps (0.5 MB/s) per viewer",
            ),
            options = listOf("~40 Gbps", "~400 Gbps", "~4 Tbps", "~40 Tbps"),
            answer = 2,
            steps = listOf(
                "Bandwidth = 10⁶ viewers × 4 Mbps",
                "= 4 × 10⁶ Mbps = 4,000 Gbps",
                "= 4 Tbps (terabits per second)",
            ),
            takeaway = "4 Tbps far exceeds any single datacenter origin—HLS/DASH segments MUST be served from multi-CDN edge PoPs close to ISPs.",
        ),
        EstimationProblem(
            id = "e06",
            category = "STORAGE",
            prompt = "Estimate annual object storage growth for a photo-sharing app.",
            givens = listOf(
                "50M photos uploaded per day",
                "Average stored size across thumbnails + full res = 500 KB per photo",
                "1 year ≈ 365 days (≈ 400 for quick rounding, or 365 exact)",
            ),
            options = listOf("~90 TB / year", "~900 TB / year", "~9 PB / year", "~90 PB / year"),
            answer = 2,
            steps = listOf(
                "Daily storage = 5 × 10⁷ × 5 × 10⁵ B = 2.5 × 10¹³ B = 25 TB/day",
                "Annual storage = 25 TB/day × 365 ≈ 9,125 TB",
                "≈ 9 PB / year",
            ),
            takeaway = "At 9 PB/year, object storage lifecycle tiering (hot → infrequent access → cold archive) and modern codecs (WebP/AVIF) save millions annually.",
        ),
        EstimationProblem(
            id = "e07",
            category = "MEMORY",
            prompt = "Roughly how much raw RAM is needed just to hold 10M dense embeddings in memory (before HNSW graph overhead)?",
            givens = listOf(
                "10M document chunks",
                "1,536 dimensions per vector",
                "float32 = 4 bytes per dimension (~6 KB per vector)",
            ),
            options = listOf("~600 MB", "~6 GB", "~60 GB", "~600 GB"),
            answer = 2,
            steps = listOf(
                "1 vector = 1,536 × 4 B ≈ 6,144 B ≈ 6 KB",
                "10M vectors = 10⁷ × 6 × 10³ B = 6 × 10¹⁰ B",
                "= ~60 GB raw (+ ~30–50% HNSW graph links ≈ 85–95 GB total)",
            ),
            takeaway = "Uncompressed float32 vectors eat RAM fast—int8 scalar quantization cuts memory 4× (down to ~15 GB) with <1% recall loss.",
        ),
        EstimationProblem(
            id = "e08",
            category = "QPS",
            prompt = "A messaging app handles 50B messages/day. What is the average message throughput per second?",
            givens = listOf(
                "50B messages/day (5 × 10¹⁰)",
                "1 day ≈ 86,400 s (≈ 10⁵ s for quick mental math)",
            ),
            options = listOf("~5,800 msg/s", "~58,000 msg/s", "~580,000 msg/s", "~5,800,000 msg/s"),
            answer = 2,
            steps = listOf(
                "Quick estimate: (5 × 10¹⁰) / 10⁵ = 500,000 msg/s",
                "Exact: 50,000,000,000 / 86,400 ≈ 578,700 msg/s",
            ),
            takeaway = "At ~600k msg/sec average (>1.5M peak), you must shard chat state and storage by conversation_id and use LSM-backed wide-column/KV storage.",
        ),
        EstimationProblem(
            id = "e09",
            category = "MEMORY",
            prompt = "How many gigabytes of RAM does a Bloom filter need to track 10 billion crawled URLs at ~1% false-positive rate?",
            givens = listOf(
                "10B URLs (10¹⁰ items)",
                "Rule of thumb: ~10 bits per item gives ~1% false-positive rate",
                "8 bits = 1 byte",
            ),
            options = listOf("~125 MB", "~1.25 GB", "~12.5 GB", "~125 GB"),
            answer = 2,
            steps = listOf(
                "Total bits = 10¹⁰ × 10 bits = 10¹¹ bits",
                "Bytes = 10¹¹ / 8 = 1.25 × 10¹⁰ B",
                "= 12.5 GB of RAM (vs ~1 TB for raw URL strings!)",
            ),
            takeaway = "Remember the golden rule: ~10 bits/key ≈ 1% FP rate. That shrinks 10B URLs from >1 TB down to a single 16 GB RAM server.",
        ),
        EstimationProblem(
            id = "e10",
            category = "LATENCY",
            prompt = "A request fans out serially through 5 independent microservices, each with 99.9% availability. Roughly what is the combined availability?",
            givens = listOf(
                "5 services in series (all 5 must succeed)",
                "Each service availability = 99.9% (0.1% failure rate)",
                "Shortcut for small p: (1 − p)ⁿ ≈ 1 − n·p",
            ),
            options = listOf("~99.9%", "~99.5%", "~99.999%", "~95.0%"),
            answer = 1,
            steps = listOf(
                "Combined = 0.999⁵",
                "Using shortcut: 1 − (5 × 0.001) = 1 − 0.005 = 0.995",
                "= 99.5% (~44 hours of downtime/year instead of 8.8 hours!)",
            ),
            takeaway = "Every synchronous serial hop eats into your error budget. Flatten critical paths, make non-critical calls async, or degrade gracefully with cached fallbacks.",
        ),
        EstimationProblem(
            id = "e11",
            category = "BANDWIDTH",
            prompt = "Estimate total write throughput (MB/s) into a Kafka cluster ingesting clickstream telemetry.",
            givens = listOf(
                "500,000 events/sec",
                "Average JSON/Protobuf event payload = 400 bytes",
                "Replication factor = 3 across brokers",
            ),
            options = listOf("~20 MB/s total (~60 MB/s replicated)", "~200 MB/s ingress (~600 MB/s replicated)", "~2 GB/s ingress (~6 GB/s replicated)", "~2 MB/s ingress"),
            answer = 1,
            steps = listOf(
                "Ingress = 5 × 10⁵ × 400 B = 2 × 10⁸ B/s = 200 MB/s",
                "With RF = 3, total broker disk/network write ≈ 3 × 200 = 600 MB/s",
                "(Batch compression with LZ4/Zstd typically cuts this 3–5×!)",
            ),
            takeaway = "Always factor in replication factor (3×) and batch compression (often 3–5× savings) when sizing Kafka brokers and disk throughput.",
        ),
        EstimationProblem(
            id = "e12",
            category = "STORAGE",
            prompt = "An observability platform collects 100 metrics every 10 seconds from 20,000 servers. Roughly how many data points arrive per second?",
            givens = listOf(
                "20,000 servers",
                "100 metrics per server",
                "Scrape interval = every 10 seconds",
            ),
            options = listOf("~20,000 pts/s", "~200,000 pts/s", "~2,000,000 pts/s", "~20,000,000 pts/s"),
            answer = 1,
            steps = listOf(
                "Total active time series = 20,000 × 100 = 2,000,000 (2M)",
                "Points/sec = 2,000,000 / 10 s = 200,000 data points/sec",
                "At ~2 bytes/point (Gorilla delta compression) → only ~400 KB/s compressed!",
            ),
            takeaway = "Time-series delta-of-delta compression (Gorilla/Prometheus) packs 200k points/sec into <1 MB/s—the real bottleneck is high-cardinality label indexing, not raw samples.",
        ),
        EstimationProblem(
            id = "e13",
            category = "MEMORY",
            prompt = "A chat service keeps 20M simultaneous WebSocket connections open. Each connection uses ~20 KB of kernel + app buffers. How many 64 GB RAM edge servers are needed at minimum?",
            givens = listOf(
                "20M concurrent WebSocket connections",
                "~20 KB RAM per connection",
                "Each edge server has ~50 GB usable RAM (out of 64 GB)",
            ),
            options = listOf("~8 servers", "~80 servers", "~800 servers", "~8,000 servers"),
            answer = 0,
            steps = listOf(
                "Total RAM = 2 × 10⁷ × 2 × 10⁴ B = 4 × 10¹¹ B = 400 GB",
                "Servers = 400 GB / 50 GB ≈ 8 servers minimum",
                "(In practice, deploy ~20–40 servers for headroom, rolling deploys, and 500k–1M conn/box limits)",
            ),
            takeaway = "Modern Linux boxes easily hold 500k–1M idle WebSockets each; size edge fleets for failover headroom and deployment drains, not just raw RAM.",
        ),
        EstimationProblem(
            id = "e14",
            category = "QPS",
            prompt = "Estimate read QPS for a news feed app with 50M DAU.",
            givens = listOf(
                "50M Daily Active Users",
                "Each user opens/refreshes their feed 10 times/day",
                "1 day ≈ 10⁵ seconds",
            ),
            options = listOf("~500 QPS", "~5,000 QPS", "~50,000 QPS", "~500,000 QPS"),
            answer = 1,
            steps = listOf(
                "Feed reads/day = 50M × 10 = 5 × 10⁸",
                "Avg QPS = (5 × 10⁸) / 10⁵ = 5,000 QPS (exact: ~5,787)",
                "Peak (3×) ≈ 15k–17k QPS",
            ),
            takeaway = "5k avg / 17k peak read QPS is completely comfortable for a precomputed Redis feed cache—focus design effort on fan-out and ranking freshness.",
        ),
        EstimationProblem(
            id = "e15",
            category = "LATENCY",
            prompt = "A checkout endpoint makes 40 sequential 1ms Redis calls in a loop vs 1 pipelined Redis MGET call. Roughly how much latency does batching save?",
            givens = listOf(
                "Same-AZ Redis RTT = ~1 ms",
                "40 keys needed per checkout",
                "Loop = 40 sequential round-trips vs 1 pipelined round-trip",
            ),
            options = listOf("~1 ms saved", "~39 ms saved (40ms → ~1.5ms)", "~400 ms saved", "Zero — Redis is in-memory"),
            answer = 1,
            steps = listOf(
                "Sequential: 40 × 1 ms = 40 ms spent purely waiting on network RTT",
                "Pipelined / MGET: 1 RTT (~1.5 ms total)",
                "Net savings ≈ 38–39 ms per request!",
            ),
            takeaway = "Even against sub-millisecond Redis, chatty sequential loops add up fast. Always batch with MGET or pipelining.",
        ),
        EstimationProblem(
            id = "e16",
            category = "STORAGE",
            prompt = "A 6-character Base62 short URL (a–z, A–Z, 0–9) can represent roughly how many unique links?",
            givens = listOf(
                "Alphabet size = 26 + 26 + 10 = 62 characters",
                "Code length = 6 characters",
                "62⁶ ≈ (60)⁶ ≈ 4.7 × 10¹⁰ (exact: 56.8B)",
            ),
            options = listOf("~56 million", "~5.6 billion", "~56 billion", "~56 trillion"),
            answer = 2,
            steps = listOf(
                "62² = 3,844 ≈ 4 × 10³",
                "62⁶ = (62²)³ ≈ (3.84 × 10³)³ ≈ 56.8 × 10⁹",
                "≈ 56.8 billion unique URLs (7 chars → 3.5 trillion!)",
            ),
            takeaway = "Adding just ONE character to a Base62 code multiplies namespace capacity by 62× (6 chars = 56B, 7 chars = 3.5T)—enough for decades at 100M URLs/month.",
        ),
        EstimationProblem(
            id = "e17",
            category = "BANDWIDTH",
            prompt = "A Typeahead autocomplete service serves 30k QPS, returning 5 suggestions (~200 bytes JSON + headers ≈ 500 bytes total). Estimate outbound bandwidth.",
            givens = listOf(
                "30,000 QPS",
                "~500 bytes per response",
                "1 byte = 8 bits",
            ),
            options = listOf("~1.5 MB/s (~12 Mbps)", "~15 MB/s (~120 Mbps)", "~150 MB/s (~1.2 Gbps)", "~1.5 GB/s (~12 Gbps)"),
            answer = 1,
            steps = listOf(
                "Bytes/sec = 3 × 10⁴ × 500 B = 1.5 × 10⁷ B/s = 15 MB/s",
                "Bits/sec = 15 MB/s × 8 = 120 Mbps",
            ),
            takeaway = "Autocomplete bandwidth is tiny (120 Mbps fits on a single 1 Gbps NIC!). The real design constraints are p99 latency (<40ms) and client-side debouncing.",
        ),
        EstimationProblem(
            id = "e18",
            category = "QPS",
            prompt = "How many Snowflake IDs can ONE worker node generate per second if its sequence counter has 12 bits per millisecond?",
            givens = listOf(
                "12-bit sequence field → 2¹² = 4,096 IDs per millisecond",
                "1,000 milliseconds per second",
            ),
            options = listOf("~4,096 IDs/sec", "~409,600 IDs/sec", "~4.1 million IDs/sec", "~410 million IDs/sec"),
            answer = 2,
            steps = listOf(
                "IDs/ms = 2¹² = 4,096",
                "IDs/sec = 4,096 × 1,000 = 4,096,000 ≈ 4.1M IDs/sec per worker!",
            ),
            takeaway = "One Snowflake node emits >4M unique sortable IDs/sec with zero coordination—and 10 worker bits support 1,024 nodes (>4B IDs/sec globally).",
        ),
        EstimationProblem(
            id = "e19",
            category = "STORAGE",
            prompt = "Your microservices fleet emits 1 KB structured logs at 100k log lines/sec. How much raw log volume is generated per day (before compression)?",
            givens = listOf(
                "100,000 log lines/sec",
                "1 KB per log line",
                "1 day ≈ 86,400 s (≈ 10⁵ s)",
            ),
            options = listOf("~86 GB / day", "~860 GB / day", "~8.6 TB / day", "~86 TB / day"),
            answer = 2,
            steps = listOf(
                "Rate = 10⁵ lines/s × 10³ B = 10⁸ B/s = 100 MB/s",
                "Per day = 100 MB/s × 86,400 s = 8.64 × 10⁶ MB",
                "≈ 8.6 TB / day raw (often ~1–2 TB/day gzipped)",
            ),
            takeaway = "Verbose debug logs quietly become your biggest cloud bill. Use tail-based sampling for traces, structured log levels, and short hot retention (7–14d) + S3 cold archive.",
        ),
        EstimationProblem(
            id = "e20",
            category = "LATENCY",
            prompt = "A client in Tokyo makes a fresh HTTPS request (DNS cached) to an origin in Virginia (~150ms RTT) over TCP + TLS 1.3 + HTTP GET. Roughly what is the minimum latency before first response byte?",
            givens = listOf(
                "Tokyo ↔ Virginia RTT ≈ 150 ms",
                "TCP 3-way handshake = 1 RTT",
                "TLS 1.3 handshake = 1 RTT",
                "HTTP GET → response = 1 RTT",
            ),
            options = listOf("~150 ms (1 RTT)", "~300 ms (2 RTT)", "~450 ms (3 RTT)", "~900 ms (6 RTT)"),
            answer = 2,
            steps = listOf(
                "TCP handshake: 1 RTT (150 ms)",
                "TLS 1.3 handshake: 1 RTT (150 ms)",
                "HTTP request + response: 1 RTT (150 ms)",
                "Total ≈ 3 RTT = ~450 ms (plus server compute!)",
            ),
            takeaway = "Terminating TCP + TLS at a nearby Tokyo CDN/edge PoP drops those first 2 handshakes from 300ms to ~10ms, and HTTP/3 (QUIC) combines TCP + TLS into 1 RTT.",
        ),
    )

    private fun EstimationProblem.shuffled(): EstimationProblem {
        val order = options.indices.shuffled(kotlin.random.Random(id.hashCode()))
        return copy(options = order.map { options[it] }, answer = order.indexOf(answer))
    }
}
