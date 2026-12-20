package com.sysdesign.app.data.content

import com.sysdesign.app.data.model.LearnNode
import com.sysdesign.app.data.model.LearnResource
import com.sysdesign.app.data.model.ResourceKind
import com.sysdesign.app.data.model.Topic

/**
 * Hierarchical system-design curriculum with original concise summaries and
 * curated free articles, official docs, and YouTube lectures.
 */
object LearnLibrary {

    val roots: List<LearnNode> = listOf(
        // ─────────────────────────────────────────────────────────────────────
        // 1. System Design
        // ─────────────────────────────────────────────────────────────────────
        LearnNode(
            id = "system-design",
            title = "System Design",
            subtitle = "Foundations, interview methodology, and designing for the AI era",
            topic = Topic.PRODUCT,
            summary = "System design is the discipline of turning ambiguous product goals into reliable, scalable architectures. It connects user needs, data flow, failure modes, and cost constraints into deliberate trade-offs.",
            keyPoints = listOf(
                "Start from user workflows and measurable constraints before picking technologies.",
                "Every architectural decision trades one dimension (latency, consistency, cost, simplicity) for another.",
                "Modern systems combine deterministic backend services with probabilistic AI components.",
            ),
            diagram = listOf(
                "Clarify functional & non-functional requirements",
                "Estimate traffic, storage & bandwidth",
                "Sketch APIs, data model & high-level flow",
                "Deep-dive bottlenecks, scaling & failure modes",
            ),
            resources = listOf(
                LearnResource(
                    title = "The System Design Primer",
                    url = "https://github.com/donnemartin/system-design-primer",
                    kind = ResourceKind.GUIDE,
                    source = "GitHub · Open Source",
                ),
                LearnResource(
                    title = "System Design Roadmap Reference",
                    url = "https://roadmap.sh/system-design",
                    kind = ResourceKind.GUIDE,
                    source = "roadmap.sh",
                ),
                LearnResource(
                    title = "System Design for Beginners Course",
                    url = "https://www.youtube.com/watch?v=m8Icp_Cid5o",
                    kind = ResourceKind.VIDEO,
                    source = "freeCodeCamp.org",
                ),
                LearnResource(
                    title = "System Design Primer: How to Start with Distributed Systems",
                    url = "https://www.youtube.com/watch?v=SqcXvc3ZmRU",
                    kind = ResourceKind.VIDEO,
                    source = "Gaurav Sen",
                ),
                LearnResource(
                    title = "20 System Design Concepts Explained in 10 Minutes",
                    url = "https://www.youtube.com/watch?v=i53Gi_K3o7I",
                    kind = ResourceKind.VIDEO,
                    source = "NeetCode",
                ),
            ),
            children = listOf(
                LearnNode(
                    id = "approaching-system-design",
                    title = "Approaching System Design",
                    subtitle = "Step-by-step framework from requirements to deep dives",
                    topic = Topic.PRODUCT,
                    summary = "A structured delivery framework keeps you from jumping straight into premature micro-optimizations. Scope the problem first, anchor on concrete numbers, draw the happy path end-to-end, then stress-test the weakest links.",
                    keyPoints = listOf(
                        "Separate functional requirements (what it does) from non-functional ones (latency, availability, durability, scale).",
                        "Back-of-the-envelope math is only valuable when it changes a design choice (e.g. cache size, shard count, bandwidth).",
                        "Define core entities and public APIs early so every component has crisp boundaries.",
                        "Reserve half your time for deep dives: hot keys, concurrency, failover, and observability.",
                    ),
                    diagram = listOf(
                        "1. Scope: core features + scale targets",
                        "2. Core entities & API contracts",
                        "3. End-to-end baseline architecture",
                        "4. Bottleneck deep dives & trade-offs",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "System Design Interview Delivery Framework",
                            url = "https://www.hellointerview.com/learn/system-design/in-a-hurry/delivery",
                            kind = ResourceKind.GUIDE,
                            source = "Hello Interview",
                        ),
                        LearnResource(
                            title = "System Design Interview – Step By Step Guide",
                            url = "https://www.youtube.com/watch?v=bUHFg8CZFws",
                            kind = ResourceKind.VIDEO,
                            source = "System Design Interview",
                        ),
                        LearnResource(
                            title = "Hello Interview System Design Walkthroughs",
                            url = "https://www.youtube.com/@hello_interview/videos",
                            kind = ResourceKind.VIDEO,
                            source = "Hello Interview",
                        ),
                    ),
                ),
                LearnNode(
                    id = "system-design-ai-era",
                    title = "System Design in the AI Era",
                    subtitle = "RAG pipelines, vector search, agents, and LLM reliability",
                    topic = Topic.PRODUCT,
                    summary = "Integrating foundation models shifts classic backend assumptions: inference latency is seconds instead of milliseconds, outputs are non-deterministic, token budgets drive cost, and retrieval quality matters as much as raw model size.",
                    keyPoints = listOf(
                        "Stream responses token-by-token (SSE/WebSockets) to reduce perceived latency (TTFT).",
                        "Ground models in fresh domain data via retrieval rather than constant fine-tuning.",
                        "Add semantic caching, guardrails, structured outputs, and offline evaluations before scaling traffic.",
                    ),
                    diagram = listOf(
                        "User prompt + Guardrails",
                        "Semantic cache / Retriever (Vector + BM25)",
                        "Context assembly & Prompt router",
                        "LLM inference (streamed) + Eval telemetry",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Building Effective Agents",
                            url = "https://www.anthropic.com/research/building-effective-agents",
                            kind = ResourceKind.ARTICLE,
                            source = "Anthropic Engineering",
                        ),
                        LearnResource(
                            title = "What is Retrieval-Augmented Generation (RAG)?",
                            url = "https://aws.amazon.com/what-is/retrieval-augmented-generation/",
                            kind = ResourceKind.ARTICLE,
                            source = "AWS",
                        ),
                        LearnResource(
                            title = "What is Retrieval-Augmented Generation (RAG)? (Video)",
                            url = "https://www.youtube.com/watch?v=T-D1OfcDW1M",
                            kind = ResourceKind.VIDEO,
                            source = "IBM Technology",
                        ),
                    ),
                    children = listOf(
                        LearnNode(
                            id = "ai-rag",
                            title = "Retrieval-Augmented Generation (RAG)",
                            subtitle = "Chunking, hybrid retrieval, reranking, and grounding",
                            topic = Topic.PRODUCT,
                            summary = "RAG separates knowledge storage from model weights by indexing external documents and injecting the top matching chunks into the prompt at query time.",
                            keyPoints = listOf(
                                "Combine dense vector search with lexical BM25 search (hybrid retrieval) so exact IDs and keywords are not missed.",
                                "Chunk size and overlap strongly affect recall; follow retrieval with a cross-encoder reranker for precision.",
                                "Keep document permissions (ACLs) enforced during retrieval, not after generation.",
                            ),
                            diagram = listOf(
                                "Ingest docs -> Chunk -> Embed -> Index",
                                "Query -> Hybrid search (Vector + Keyword)",
                                "Rerank top-K chunks -> Filter by ACL",
                                "Prompt + Context -> Grounded answer with citations",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "What is Retrieval-Augmented Generation (RAG)?",
                                    url = "https://aws.amazon.com/what-is/retrieval-augmented-generation/",
                                    kind = ResourceKind.ARTICLE,
                                    source = "AWS",
                                ),
                                LearnResource(
                                    title = "What is RAG? Explained Simply",
                                    url = "https://www.youtube.com/watch?v=T-D1OfcDW1M",
                                    kind = ResourceKind.VIDEO,
                                    source = "IBM Technology",
                                ),
                            ),
                        ),
                        LearnNode(
                            id = "ai-vector-dbs",
                            title = "Vector Databases & Embeddings",
                            subtitle = "High-dimensional similarity search and ANN indexes",
                            topic = Topic.DATABASES,
                            summary = "Vector indexes store dense numerical embeddings of text, images, or audio and retrieve nearest neighbors using Approximate Nearest Neighbor (ANN) algorithms like HNSW or IVF.",
                            keyPoints = listOf(
                                "Exact nearest-neighbor search scales linearly O(N); ANN trades a tiny drop in recall for millisecond latency.",
                                "HNSW builds a layered proximity graph that is fast in memory, while IVF partitions space into Voronoi clusters.",
                                "Metadata filtering + quantization (PQ/SQ) keep memory footprint manageable at millions of vectors.",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "What is a Vector Database?",
                                    url = "https://aws.amazon.com/what-is/vector-databases/",
                                    kind = ResourceKind.ARTICLE,
                                    source = "AWS",
                                ),
                                LearnResource(
                                    title = "System Design Playlists (Modern & AI Systems)",
                                    url = "https://www.youtube.com/@ByteByteGo/playlists",
                                    kind = ResourceKind.VIDEO,
                                    source = "ByteByteGo",
                                ),
                            ),
                        ),
                        LearnNode(
                            id = "ai-agents",
                            title = "AI Agents & Tool-Using Workflows",
                            subtitle = "Routing, parallelization, tool loops, and safety bounds",
                            topic = Topic.PRODUCT,
                            summary = "Agentic systems let an LLM invoke tools, inspect observations, and iterate toward a goal. In production, predictable workflows often beat unconstrained open-ended loops.",
                            keyPoints = listOf(
                                "Start with composable patterns: prompt chaining, routing, parallel fan-out, and evaluator-optimizer loops.",
                                "Bound every agent loop with max steps, token/cost caps, timeouts, and strict tool schemas.",
                                "Log full traces (prompts, tool calls, latency, tokens) so regressions are reproducible.",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Building Effective Agents",
                                    url = "https://www.anthropic.com/research/building-effective-agents",
                                    kind = ResourceKind.ARTICLE,
                                    source = "Anthropic Engineering",
                                ),
                                LearnResource(
                                    title = "OpenTelemetry Observability Primer",
                                    url = "https://opentelemetry.io/docs/concepts/observability-primer/",
                                    kind = ResourceKind.GUIDE,
                                    source = "OpenTelemetry",
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),

        // ─────────────────────────────────────────────────────────────────────
        // 2. Core Trade-offs & Distributed Theory
        // ─────────────────────────────────────────────────────────────────────
        LearnNode(
            id = "core-tradeoffs",
            title = "Core Trade-offs & Theory",
            subtitle = "Scalability, latency vs throughput, CAP, and consistent hashing",
            topic = Topic.THEORY,
            summary = "Distributed systems obey physical limits: networks drop packets, clocks drift, and single machines saturate. Mastering core trade-offs lets you predict how an architecture behaves under load and failure.",
            keyPoints = listOf(
                "Always measure tail latency (p95, p99), not just averages.",
                "Network partitions are inevitable—design explicitly for consistency vs availability during a split.",
                "Minimize data movement when adding or removing nodes using consistent hashing.",
            ),
            resources = listOf(
                LearnResource(
                    title = "Distributed Systems in One Lesson",
                    url = "https://www.youtube.com/watch?v=Y6Ev8GIlbxc",
                    kind = ResourceKind.VIDEO,
                    source = "Tim Berglund · Devoxx",
                ),
                LearnResource(
                    title = "Distributed Systems 1.1: Introduction",
                    url = "https://www.youtube.com/watch?v=UEAMfLPZZhE",
                    kind = ResourceKind.VIDEO,
                    source = "Martin Kleppmann",
                ),
                LearnResource(
                    title = "MIT 6.824 Distributed Systems Lecture 1",
                    url = "https://www.youtube.com/watch?v=cQP8WApzIQQ",
                    kind = ResourceKind.VIDEO,
                    source = "MIT OpenCourseWare",
                ),
                LearnResource(
                    title = "System Design Primer: Performance vs Scalability & Trade-offs",
                    url = "https://github.com/donnemartin/system-design-primer",
                    kind = ResourceKind.GUIDE,
                    source = "GitHub · Open Source",
                ),
            ),
            children = listOf(
                LearnNode(
                    id = "performance-vs-scalability",
                    title = "Performance vs Scalability",
                    subtitle = "Vertical scaling, horizontal scaling, and bottlenecks",
                    topic = Topic.THEORY,
                    summary = "Performance is how fast a service handles one user; scalability is whether performance holds up as load grows by adding hardware proportionally.",
                    keyPoints = listOf(
                        "Vertical scaling (bigger machine) is simple and avoids distributed coordination, but hits a hardware ceiling and creates a single point of failure.",
                        "Horizontal scaling (more stateless nodes) scales elastically, but pushes complexity into load balancing, state management, and data partitioning.",
                        "Keep application servers stateless by moving sessions and blobs to shared stores.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Horizontal vs. Vertical Scaling",
                            url = "https://www.youtube.com/watch?v=xpDnVSmNFX0",
                            kind = ResourceKind.VIDEO,
                            source = "Gaurav Sen",
                        ),
                        LearnResource(
                            title = "System Design Primer: Scalability",
                            url = "https://github.com/donnemartin/system-design-primer",
                            kind = ResourceKind.GUIDE,
                            source = "GitHub · Open Source",
                        ),
                    ),
                ),
                LearnNode(
                    id = "latency-vs-throughput",
                    title = "Latency vs Throughput",
                    subtitle = "Response time, tail percentiles, and queueing effects",
                    topic = Topic.THEORY,
                    summary = "Latency is the time to finish a single request; throughput is the number of requests completed per unit time. Pushing utilization near 100% causes queues to explode and p99 latency to spike.",
                    keyPoints = listOf(
                        "Batching increases throughput (amortizing I/O overhead) at the cost of slightly higher per-request latency.",
                        "Aim for maximum throughput within an explicit tail-latency SLO (e.g., p99 < 200 ms).",
                        "Fan-out calls amplify tail latency: calling 20 services in parallel means a 1% slow rate hits ~18% of requests.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Distributed Systems in One Lesson",
                            url = "https://www.youtube.com/watch?v=Y6Ev8GIlbxc",
                            kind = ResourceKind.VIDEO,
                            source = "Tim Berglund · Devoxx",
                        ),
                        LearnResource(
                            title = "20 System Design Concepts Explained",
                            url = "https://www.youtube.com/watch?v=i53Gi_K3o7I",
                            kind = ResourceKind.VIDEO,
                            source = "NeetCode",
                        ),
                    ),
                ),
                LearnNode(
                    id = "cap-theorem",
                    title = "Availability, Consistency & CAP",
                    subtitle = "CP vs AP, PACELC, and consistency models",
                    topic = Topic.THEORY,
                    summary = "During a network partition (P), a distributed store must either reject writes/reads to preserve linearizable consistency (CP) or serve potentially stale data to remain available (AP).",
                    keyPoints = listOf(
                        "CAP applies during partitions; PACELC extends it to normal operation—choosing between low latency (L) and strong consistency (C).",
                        "Eventual consistency converges once writes stop; causal and read-your-writes consistency offer stronger user-facing guarantees cheaply.",
                        "Match consistency per workflow: payments need strong consistency, while like counts tolerate brief staleness.",
                    ),
                    diagram = listOf(
                        "Network partition occurs between replicas",
                        "CP choice: block/fail minority side -> no stale reads",
                        "AP choice: accept writes on both sides -> reconcile later",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "What is the CAP Theorem?",
                            url = "https://www.ibm.com/think/topics/cap-theorem",
                            kind = ResourceKind.ARTICLE,
                            source = "IBM Think",
                        ),
                        LearnResource(
                            title = "Martin Kleppmann Distributed Systems Lectures",
                            url = "https://www.youtube.com/@kleppmann/playlists",
                            kind = ResourceKind.VIDEO,
                            source = "Martin Kleppmann",
                        ),
                    ),
                ),
                LearnNode(
                    id = "consistent-hashing",
                    title = "Consistent Hashing",
                    subtitle = "Hash rings, virtual nodes, and minimal key rebalancing",
                    topic = Topic.THEORY,
                    summary = "Modulo hashing (`hash(key) % N`) remaps nearly every key whenever a server joins or leaves. Consistent hashing places both nodes and keys on a ring so only ~K/N keys move on topology changes.",
                    keyPoints = listOf(
                        "Keys map clockwise to the next node on the hash ring.",
                        "Virtual nodes (vnodes) spread each physical host across many ring positions to prevent uneven hotspots and weight stronger machines.",
                        "Used in distributed caches, Dynamo-style databases, and stateful load balancers.",
                    ),
                    diagram = listOf(
                        "Hash key -> position on 0..2^32-1 ring",
                        "Walk clockwise -> first virtual node",
                        "Route request to owning physical host",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "What is CONSISTENT HASHING and Where is it used?",
                            url = "https://www.youtube.com/watch?v=zaRkONvyGr8",
                            kind = ResourceKind.VIDEO,
                            source = "Gaurav Sen",
                        ),
                        LearnResource(
                            title = "Consistent Hashing | Algorithms You Should Know #1",
                            url = "https://www.youtube.com/watch?v=UF9Iqmg94tk",
                            kind = ResourceKind.VIDEO,
                            source = "ByteByteGo",
                        ),
                        LearnResource(
                            title = "Consistent Hashing",
                            url = "https://tom-e-white.com/2007/11/consistent-hashing.html",
                            kind = ResourceKind.ARTICLE,
                            source = "Tom White",
                        ),
                        LearnResource(
                            title = "The Ultimate Guide to Consistent Hashing",
                            url = "https://www.toptal.com/developers/big-data/consistent-hashing",
                            kind = ResourceKind.GUIDE,
                            source = "Toptal",
                        ),
                        LearnResource(
                            title = "Consistent hashing",
                            url = "https://en.wikipedia.org/wiki/Consistent_hashing",
                            kind = ResourceKind.ARTICLE,
                            source = "Wikipedia",
                        ),
                        LearnResource(
                            title = "Consistent Hashing with Bounded Loads",
                            url = "https://research.google/blog/consistent-hashing-with-bounded-loads/",
                            kind = ResourceKind.ARTICLE,
                            source = "Google Research",
                        ),
                        LearnResource(
                            title = "Consistent Hashing and Random Trees (the original paper)",
                            url = "https://www.cs.princeton.edu/courses/archive/fall09/cos518/papers/chash.pdf",
                            kind = ResourceKind.PAPER,
                            source = "Karger et al. · STOC 1997",
                        ),
                        LearnResource(
                            title = "Dynamo: Amazon's Highly Available Key-value Store",
                            url = "https://www.allthingsdistributed.com/files/amazon-dynamo-sosp2007.pdf",
                            kind = ResourceKind.PAPER,
                            source = "Amazon · SOSP 2007",
                        ),
                        LearnResource(
                            title = "A Fast, Minimal Memory, Consistent Hash Algorithm (Jump hash)",
                            url = "https://arxiv.org/abs/1406.2294",
                            kind = ResourceKind.PAPER,
                            source = "Google · arXiv",
                        ),
                    ),
                ),
                LearnNode(
                    id = "availability",
                    title = "Availability & High Availability",
                    subtitle = "Uptime, redundancy, failover, and removing single points of failure",
                    topic = Topic.THEORY,
                    summary = "Availability is the share of time a system answers correctly. High availability comes from redundancy at every layer plus fast, automatic detection and failover, so that no single machine, rack, or zone can take the whole service down.",
                    keyPoints = listOf(
                        "Find and remove single points of failure: one database, one load balancer, one zone, one DNS provider.",
                        "Active-passive failover is simpler; active-active uses spare capacity but needs conflict handling for writes.",
                        "Health checks and timeouts decide how fast you fail over, and so how long users see errors.",
                        "Availability is set by the weakest dependency on the request path, not by the strongest component.",
                    ),
                    diagram = listOf(
                        "Redundant instances in 2+ zones",
                        "Health checks detect a failure",
                        "Traffic shifts to healthy instances",
                        "Repair, then rebalance",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "High availability",
                            url = "https://en.wikipedia.org/wiki/High_availability",
                            kind = ResourceKind.ARTICLE,
                            source = "Wikipedia",
                        ),
                        LearnResource(
                            title = "Embracing Risk",
                            url = "https://sre.google/sre-book/embracing-risk/",
                            kind = ResourceKind.BOOK,
                            source = "Google SRE Book",
                        ),
                    ),
                    children = listOf(
                        LearnNode(
                            id = "availability-in-numbers",
                            title = "Availability in Numbers",
                            subtitle = "The nines, downtime budgets, and series vs parallel components",
                            topic = Topic.THEORY,
                            summary = "Availability targets are written as nines. 99.9% allows about 8.8 hours of downtime a year, 99.99% about 53 minutes. Components in series multiply their availabilities, so chaining services lowers the total; redundant components in parallel raise it.",
                            keyPoints = listOf(
                                "99% = 3.65 days/year, 99.9% = 8.77 hours, 99.99% = 52.6 minutes, 99.999% = 5.26 minutes.",
                                "In series: A_total = A1 × A2. Two 99.9% services in a chain give about 99.8%.",
                                "In parallel: A_total = 1 − (1 − A1) × (1 − A2). Two 99.9% replicas give about 99.9999%.",
                                "Each extra nine costs far more, so pick the target from what users actually need (an SLO), not from habit.",
                            ),
                            diagram = listOf(
                                "Pick an SLO, e.g. 99.95%",
                                "Turn it into a downtime budget",
                                "Multiply dependencies in series",
                                "Add redundancy where the budget breaks",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Table for Service Availability",
                                    url = "https://sre.google/sre-book/availability-table/",
                                    kind = ResourceKind.BOOK,
                                    source = "Google SRE Book",
                                ),
                                LearnResource(
                                    title = "SLA & Uptime calculator",
                                    url = "https://uptime.is/",
                                    kind = ResourceKind.ARTICLE,
                                    source = "uptime.is",
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),

        // ─────────────────────────────────────────────────────────────────────
        // 3. Networking & Building Blocks
        // ─────────────────────────────────────────────────────────────────────
        LearnNode(
            id = "building-blocks",
            title = "Networking & Building Blocks",
            subtitle = "DNS, CDNs, load balancers, reverse proxies, gateways, and protocols",
            topic = Topic.INFRASTRUCTURE,
            summary = "Before a request touches your database, it traverses DNS, edge POPs, load balancers, gateways, and wire protocols. Understanding each hop lets you shave hundreds of milliseconds and absorb traffic spikes safely.",
            keyPoints = listOf(
                "Push static assets and TLS termination as close to the user as possible.",
                "Layer 4 load balancers route fast on TCP/UDP tuples; Layer 7 balancers inspect HTTP paths, headers, and cookies.",
                "Pick communication protocols based on payload shape, directionality, and client constraints.",
            ),
            diagram = listOf(
                "Client -> DNS lookup",
                "Edge CDN / WAF",
                "L4/L7 Load Balancer & API Gateway",
                "Stateless App Fleet",
            ),
            resources = listOf(
                LearnResource(
                    title = "HTTP Overview & Architecture",
                    url = "https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Overview",
                    kind = ResourceKind.GUIDE,
                    source = "MDN Web Docs",
                ),
                LearnResource(
                    title = "What is Load Balancing?",
                    url = "https://aws.amazon.com/what-is/load-balancing/",
                    kind = ResourceKind.ARTICLE,
                    source = "AWS",
                ),
                LearnResource(
                    title = "ByteByteGo Architecture Playlists",
                    url = "https://www.youtube.com/@ByteByteGo/playlists",
                    kind = ResourceKind.VIDEO,
                    source = "ByteByteGo",
                ),
            ),
            children = listOf(
                LearnNode(
                    id = "dns",
                    title = "Domain Name System (DNS)",
                    subtitle = "Recursive resolution, record types, TTLs, and GeoDNS",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "DNS translates human-readable hostnames into IP addresses via a globally cached hierarchy of resolvers, root servers, TLD servers, and authoritative nameservers.",
                    keyPoints = listOf(
                        "Common records: A/AAAA (IPv4/IPv6), CNAME (alias), NS (nameserver), MX (mail), TXT (verification).",
                        "TTL controls cache freshness vs lookup latency; lower TTLs before planned migrations.",
                        "GeoDNS and latency-based routing direct users to the nearest healthy region.",
                    ),
                    diagram = listOf(
                        "Browser/OS Cache -> Recursive Resolver",
                        "Root Nameserver -> TLD (.com) Server",
                        "Authoritative Nameserver -> IP + TTL",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "What is DNS? How DNS Works",
                            url = "https://www.cloudflare.com/learning/dns/what-is-dns/",
                            kind = ResourceKind.ARTICLE,
                            source = "Cloudflare Learning",
                        ),
                        LearnResource(
                            title = "System Design for Beginners (DNS & Networking)",
                            url = "https://www.youtube.com/watch?v=m8Icp_Cid5o",
                            kind = ResourceKind.VIDEO,
                            source = "freeCodeCamp.org",
                        ),
                    ),
                ),
                LearnNode(
                    id = "cdn",
                    title = "Content Delivery Networks (CDN)",
                    subtitle = "Edge POPs, push vs pull caching, invalidation, and origin shield",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "A CDN caches static and cacheable dynamic content at geographically distributed Points of Presence (POPs) so bytes travel across short local links instead of crossing oceans to your origin.",
                    keyPoints = listOf(
                        "Pull CDNs fetch from origin on first miss and cache by `Cache-Control` headers; Push CDNs receive uploads proactively.",
                        "Use content-hashed filenames (e.g., `app.8f3c1.js`) for immutable long TTLs instead of expensive global purges.",
                        "Origin shielding consolidates edge misses through a regional cache layer to protect origin servers.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "What is a CDN?",
                            url = "https://aws.amazon.com/what-is/cdn/",
                            kind = ResourceKind.ARTICLE,
                            source = "AWS",
                        ),
                        LearnResource(
                            title = "What is a CDN? How Edge Caching Works",
                            url = "https://www.cloudflare.com/learning/cdn/what-is-a-cdn/",
                            kind = ResourceKind.ARTICLE,
                            source = "Cloudflare Learning",
                        ),
                    ),
                ),
                LearnNode(
                    id = "load-balancing",
                    title = "Load Balancers & Reverse Proxies",
                    subtitle = "L4 vs L7, health checks, TLS termination, and routing algorithms",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Load balancers distribute incoming traffic across healthy backend instances while reverse proxies shield internal topology, terminate TLS, compress responses, and cache hot assets.",
                    keyPoints = listOf(
                        "Routing strategies: Round Robin, Weighted, Least Connections, Power of Two Choices, and IP/Consistent Hash.",
                        "Active health checks probe `/health` endpoints; passive checks eject backends returning 5xx spikes.",
                        "Run load balancers in active-active or active-passive HA pairs so the balancer itself is never a single point of failure.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "What is Load Balancing?",
                            url = "https://aws.amazon.com/what-is/load-balancing/",
                            kind = ResourceKind.ARTICLE,
                            source = "AWS",
                        ),
                        LearnResource(
                            title = "What is Load Balancing? Algorithms & Types",
                            url = "https://www.cloudflare.com/learning/performance/what-is-load-balancing/",
                            kind = ResourceKind.ARTICLE,
                            source = "Cloudflare Learning",
                        ),
                        LearnResource(
                            title = "What is a Reverse Proxy?",
                            url = "https://www.cloudflare.com/learning/cdn/glossary/reverse-proxy/",
                            kind = ResourceKind.ARTICLE,
                            source = "Cloudflare Learning",
                        ),
                    ),
                ),
                LearnNode(
                    id = "api-gateways",
                    title = "API Gateways & BFF",
                    subtitle = "AuthN/AuthZ, routing, aggregation, and Backends for Frontends",
                    topic = Topic.APIS,
                    summary = "An API Gateway provides a single managed entry point for cross-cutting concerns—authentication, rate limiting, request transformation, and routing—across internal services.",
                    keyPoints = listOf(
                        "Centralizes JWT validation, throttling, CORS, request logging, and protocol translation.",
                        "The Backends-for-Frontends (BFF) pattern gives mobile and web tailored payloads without bloating core services.",
                        "Avoid putting complex domain business logic inside the gateway; keep it thin and horizontally scalable.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Gateway Routing Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/gateway-routing",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                        LearnResource(
                            title = "Backends for Frontends (BFF) Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/backends-for-frontends",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "protocols",
                    title = "Communication Protocols",
                    subtitle = "REST/HTTP, WebSockets, SSE, gRPC, and GraphQL",
                    topic = Topic.APIS,
                    summary = "Selecting the right wire protocol determines serialization efficiency, connection overhead, streaming capability, and client ergonomics.",
                    keyPoints = listOf(
                        "REST over HTTP/2-3 is universal, cache-friendly, and ideal for public APIs.",
                        "gRPC uses Protobuf + HTTP/2 multiplexing for strongly typed, low-latency service-to-service RPCs.",
                        "Use Server-Sent Events (SSE) for one-way server push (feeds, LLM tokens) and WebSockets for low-latency bidirectional chat or games.",
                        "GraphQL prevents over-fetching across complex UI graphs, but requires query depth/complexity limits and DataLoader batching.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "An Overview of HTTP",
                            url = "https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Overview",
                            kind = ResourceKind.GUIDE,
                            source = "MDN Web Docs",
                        ),
                        LearnResource(
                            title = "Introduction to gRPC",
                            url = "https://grpc.io/docs/what-is-grpc/introduction/",
                            kind = ResourceKind.GUIDE,
                            source = "gRPC Official Docs",
                        ),
                        LearnResource(
                            title = "The WebSockets API",
                            url = "https://developer.mozilla.org/en-US/docs/Web/API/WebSockets_API",
                            kind = ResourceKind.GUIDE,
                            source = "MDN Web Docs",
                        ),
                        LearnResource(
                            title = "Introduction to GraphQL",
                            url = "https://graphql.org/learn/",
                            kind = ResourceKind.GUIDE,
                            source = "GraphQL.org",
                        ),
                    ),
                ),
                LearnNode(
                    id = "microservices",
                    title = "Application Layer & Microservices",
                    subtitle = "Separating web and app tiers, service boundaries, and when to split",
                    topic = Topic.PRODUCT,
                    summary = "Moving business logic into its own application layer lets the web tier and the workers scale independently. Microservices take this further: small services that each own one capability and its data, deployed on their own. They buy team autonomy and independent scaling at the cost of network calls, distributed failures, and harder debugging.",
                    keyPoints = listOf(
                        "Split along business capabilities with their own data, not along technical layers.",
                        "Each service owns its database; other services go through its API or events, never its tables.",
                        "Start with a well-structured monolith and extract services when a real scaling or team bottleneck appears.",
                        "Every split adds latency, partial failures, versioning, and the need for tracing.",
                    ),
                    diagram = listOf(
                        "Client -> Web tier",
                        "Web tier -> Application services",
                        "Each service -> its own datastore",
                        "Services talk via APIs or events",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Microservices Architecture Style",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/guide/architecture-styles/microservices",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                        LearnResource(
                            title = "Pattern: Microservice Architecture",
                            url = "https://microservices.io/patterns/microservices.html",
                            kind = ResourceKind.ARTICLE,
                            source = "microservices.io",
                        ),
                    ),
                ),
                LearnNode(
                    id = "service-discovery",
                    title = "Service Discovery",
                    subtitle = "How services find each other's healthy instances",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "In a dynamic system, instances come and go and their addresses change. Service discovery keeps a registry of healthy instances so callers can find them, either by asking the registry themselves (client-side) or by going through a router or load balancer that asks for them (server-side).",
                    keyPoints = listOf(
                        "Instances register on start-up and are removed when health checks fail or their lease expires.",
                        "Client-side discovery: the caller looks up instances and load-balances itself (more control, smarter clients).",
                        "Server-side discovery: a load balancer or DNS name hides the registry (simpler clients).",
                        "The registry is critical infrastructure: run it replicated, and cache lookups so a registry blip doesn't stop traffic.",
                    ),
                    diagram = listOf(
                        "Instance starts -> registers",
                        "Registry tracks health",
                        "Caller or router looks up the service",
                        "Request -> a healthy instance",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Pattern: Server-side service discovery",
                            url = "https://microservices.io/patterns/server-side-discovery.html",
                            kind = ResourceKind.ARTICLE,
                            source = "microservices.io",
                        ),
                        LearnResource(
                            title = "Pattern: Client-side service discovery",
                            url = "https://microservices.io/patterns/client-side-discovery.html",
                            kind = ResourceKind.ARTICLE,
                            source = "microservices.io",
                        ),
                    ),
                ),
            ),
        ),

        // ─────────────────────────────────────────────────────────────────────
        // 4. Databases & Storage
        // ─────────────────────────────────────────────────────────────────────
        LearnNode(
            id = "databases-storage",
            title = "Databases & Storage",
            subtitle = "SQL vs NoSQL, indexing, replication, sharding, and object storage",
            topic = Topic.DATABASES,
            summary = "Stateless servers scale trivially; stateful data stores are where systems succeed or break. Choosing the right storage engine, index layout, and partitioning key shapes your performance ceiling for years.",
            keyPoints = listOf(
                "Choose databases by access pattern and consistency requirements, not hype.",
                "Exhaust indexing, query tuning, caching, and read replicas before taking on sharding complexity.",
                "Store unstructured media blobs in object storage and keep only metadata URLs in your database.",
            ),
            resources = listOf(
                LearnResource(
                    title = "Relational vs Non-Relational Databases",
                    url = "https://aws.amazon.com/compare/the-difference-between-relational-and-non-relational-databases/",
                    kind = ResourceKind.ARTICLE,
                    source = "AWS",
                ),
                LearnResource(
                    title = "Use The Index, Luke! (SQL Indexing Guide)",
                    url = "https://use-the-index-luke.com/",
                    kind = ResourceKind.GUIDE,
                    source = "Markus Winand",
                ),
                LearnResource(
                    title = "What is Database Sharding? (Video)",
                    url = "https://www.youtube.com/watch?v=5faMjKuB9bc",
                    kind = ResourceKind.VIDEO,
                    source = "Gaurav Sen",
                ),
            ),
            children = listOf(
                LearnNode(
                    id = "sql-vs-nosql",
                    title = "SQL vs NoSQL",
                    subtitle = "ACID transactions, document, key-value, wide-column, and graph",
                    topic = Topic.DATABASES,
                    summary = "Relational databases excel at structured data, ad-hoc joins, and ACID transactions. NoSQL families trade joins or strict schemas for horizontal write throughput, flexible documents, or specialized graphs.",
                    keyPoints = listOf(
                        "Default to PostgreSQL/MySQL for relational data, financial ledgers, and evolving query patterns.",
                        "Key-value (Redis, DynamoDB) shines for O(1) lookups by primary key; wide-column (Cassandra) excels at high-write time-series/logs.",
                        "Document stores fit self-contained aggregates; avoid them if your domain needs frequent multi-document joins.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Difference Between Relational and Non-Relational Databases",
                            url = "https://aws.amazon.com/compare/the-difference-between-relational-and-non-relational-databases/",
                            kind = ResourceKind.ARTICLE,
                            source = "AWS",
                        ),
                        LearnResource(
                            title = "System Design Primer: Databases",
                            url = "https://github.com/donnemartin/system-design-primer",
                            kind = ResourceKind.GUIDE,
                            source = "GitHub · Open Source",
                        ),
                    ),
                ),
                LearnNode(
                    id = "indexing",
                    title = "Database Indexing",
                    subtitle = "B-Trees, LSM-Trees, composite indexes, and write amplification",
                    topic = Topic.DATABASES,
                    summary = "Indexes accelerate reads by keeping sorted lookup structures at the expense of extra disk space and slower writes. The engine's on-disk structure (B-Tree vs LSM-Tree) dictates read vs write performance.",
                    keyPoints = listOf(
                        "B-Trees update fixed-size pages in place for predictable read latency (Postgres, InnoDB).",
                        "LSM-Trees append sequentially to a WAL + MemTable and compact SSTables in the background for massive write throughput (RocksDB, Cassandra).",
                        "In a composite index `(a, b)`, column order follows the leftmost-prefix rule; covering indexes avoid table heap lookups.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Use The Index, Luke! — Anatomy of an SQL Index",
                            url = "https://use-the-index-luke.com/",
                            kind = ResourceKind.GUIDE,
                            source = "Markus Winand",
                        ),
                        LearnResource(
                            title = "Martin Kleppmann Lectures (Storage & Distributed Data)",
                            url = "https://www.youtube.com/@kleppmann/playlists",
                            kind = ResourceKind.VIDEO,
                            source = "Martin Kleppmann",
                        ),
                    ),
                ),
                LearnNode(
                    id = "replication",
                    title = "Replication & Read Scaling",
                    subtitle = "Single-leader, multi-leader, leaderless quorums, and replication lag",
                    topic = Topic.DATABASES,
                    summary = "Replication copies data across machines for fault tolerance, geographic locality, and higher read capacity—introducing replication lag and failover trade-offs.",
                    keyPoints = listOf(
                        "Single-leader replication is simplest: all writes go to primary, reads scale across async followers.",
                        "Async replication risks losing recent commits on primary crash and causes stale reads (mitigate with read-your-writes routing).",
                        "Leaderless stores (Dynamo-style) tune durability and freshness using quorum math: `W + R > N`.",
                    ),
                    diagram = listOf(
                        "Write -> Primary DB (WAL commit)",
                        "Stream replication log -> Read Replicas",
                        "Read-your-writes -> Primary; Bulk reads -> Replicas",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Distributed Systems 1.1: Introduction",
                            url = "https://www.youtube.com/watch?v=UEAMfLPZZhE",
                            kind = ResourceKind.VIDEO,
                            source = "Martin Kleppmann",
                        ),
                        LearnResource(
                            title = "MIT 6.824 Distributed Systems Lectures",
                            url = "https://www.youtube.com/@6.824/videos",
                            kind = ResourceKind.VIDEO,
                            source = "MIT OpenCourseWare",
                        ),
                    ),
                ),
                LearnNode(
                    id = "sharding",
                    title = "Sharding & Partitioning",
                    subtitle = "Range vs hash sharding, hot partitions, and cross-shard joins",
                    topic = Topic.DATABASES,
                    summary = "Sharding splits a large dataset horizontally across independent database instances so both storage and write throughput scale beyond a single node.",
                    keyPoints = listOf(
                        "Pick a high-cardinality shard key that aligns with your primary query pattern (e.g., `tenant_id` or `user_id`).",
                        "Hash partitioning spreads writes evenly but breaks range scans; range partitioning supports ranges but risks hot shards.",
                        "Cross-shard joins and distributed transactions are expensive—denormalize or isolate entities per shard.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "What is Database Sharding?",
                            url = "https://aws.amazon.com/what-is/database-sharding/",
                            kind = ResourceKind.ARTICLE,
                            source = "AWS",
                        ),
                        LearnResource(
                            title = "What is DATABASE SHARDING?",
                            url = "https://www.youtube.com/watch?v=5faMjKuB9bc",
                            kind = ResourceKind.VIDEO,
                            source = "Gaurav Sen",
                        ),
                    ),
                ),
                LearnNode(
                    id = "object-storage",
                    title = "Object & Blob Storage",
                    subtitle = "Immutable objects, presigned URLs, lifecycle tiers, and durability",
                    topic = Topic.DATABASES,
                    summary = "Object stores (like S3/GCS) hold arbitrary binary payloads in flat namespaces addressed by keys, delivering high durability (11 nines) at a fraction of block or DB storage cost.",
                    keyPoints = listOf(
                        "Issue short-lived presigned URLs so clients upload and download large media directly without proxying bytes through your API servers.",
                        "Pair object storage with a CDN for global low-latency reads and automatic caching.",
                        "Use lifecycle rules to move cold data automatically to archival storage tiers.",
                    ),
                    diagram = listOf(
                        "Client asks API for presigned upload URL",
                        "Client uploads media directly to Object Storage",
                        "Storage event triggers async thumbnail/transcode worker",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "What is Object Storage?",
                            url = "https://aws.amazon.com/what-is/object-storage/",
                            kind = ResourceKind.ARTICLE,
                            source = "AWS",
                        ),
                    ),
                ),
            ),
        ),

        // ─────────────────────────────────────────────────────────────────────
        // 5. Caching & Asynchronism
        // ─────────────────────────────────────────────────────────────────────
        LearnNode(
            id = "caching-async",
            title = "Caching & Asynchronism",
            subtitle = "Cache patterns, eviction, message queues, Kafka, and idempotency",
            topic = Topic.INFRASTRUCTURE,
            summary = "Caching eliminates redundant work on the read path; asynchronous messaging decouples slow or spiky work from the write path. Together they turn fragile synchronous chains into fast, resilient systems.",
            keyPoints = listOf(
                "Cache data that is read far more often than it changes, and always set a TTL.",
                "Use queues to smooth traffic spikes (load leveling) and isolate failing downstream dependencies.",
                "At-least-once delivery means duplicates will happen—make every consumer idempotent.",
            ),
            resources = listOf(
                LearnResource(
                    title = "Caching Overview & Use Cases",
                    url = "https://aws.amazon.com/caching/",
                    kind = ResourceKind.ARTICLE,
                    source = "AWS",
                ),
                LearnResource(
                    title = "Apache Kafka Introduction",
                    url = "https://kafka.apache.org/intro",
                    kind = ResourceKind.GUIDE,
                    source = "Apache Kafka Docs",
                ),
                LearnResource(
                    title = "Designing Robust and Predictable APIs with Idempotency",
                    url = "https://stripe.com/blog/idempotency",
                    kind = ResourceKind.ARTICLE,
                    source = "Stripe Engineering",
                ),
            ),
            children = listOf(
                LearnNode(
                    id = "caching-strategies",
                    title = "Caching Strategies",
                    subtitle = "Cache-aside, read-through, write-through, and write-behind",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Caching layers (browser, CDN, in-process, distributed Redis) serve hot data from memory in sub-milliseconds—at the cost of keeping cached copies coherent with the source of truth.",
                    keyPoints = listOf(
                        "Cache-aside (lazy loading) is the default: app checks cache, falls back to DB on miss, then populates cache.",
                        "Write-through keeps cache warm and consistent on writes, adding write latency; write-behind batches DB writes asynchronously but risks data loss on crash.",
                        "Defend against thundering herds (cache stampede) using request coalescing (singleflight), jittered TTLs, or probabilistic early refresh.",
                    ),
                    diagram = listOf(
                        "1. App checks Redis cache",
                        "2. Hit -> return in <2 ms",
                        "3. Miss -> query DB -> write to cache with TTL",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Cache-Aside Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/cache-aside",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                        LearnResource(
                            title = "Caching Best Practices",
                            url = "https://aws.amazon.com/caching/best-practices/",
                            kind = ResourceKind.ARTICLE,
                            source = "AWS",
                        ),
                    ),
                ),
                LearnNode(
                    id = "cache-eviction",
                    title = "Eviction Policies & Cache Pitfalls",
                    subtitle = "LRU, LFU, TTLs, penetration, avalanche, and hot keys",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Because RAM is finite, every cache needs an eviction policy and explicit defenses against cold starts, missing-key floods, and single hot keys.",
                    keyPoints = listOf(
                        "LRU evicts the least recently accessed entry; LFU evicts the least frequently accessed (better for skewed Zipf workloads).",
                        "Cache penetration (queries for non-existent IDs) is mitigated with Bloom filters or short-TTL negative caching.",
                        "Cache avalanche (many keys expiring together) is avoided by adding random jitter to TTLs.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Redis Key Eviction Policies",
                            url = "https://redis.io/docs/latest/develop/reference/eviction/",
                            kind = ResourceKind.GUIDE,
                            source = "Redis Docs",
                        ),
                        LearnResource(
                            title = "Caching Best Practices",
                            url = "https://aws.amazon.com/caching/best-practices/",
                            kind = ResourceKind.ARTICLE,
                            source = "AWS",
                        ),
                    ),
                ),
                LearnNode(
                    id = "message-queues",
                    title = "Message Queues & Pub/Sub",
                    subtitle = "Point-to-point queues, fan-out topics, DLQs, and visibility timeouts",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Message queues buffer tasks between producers and worker pools so slow work happens asynchronously, while Pub/Sub fans out a single domain event to multiple independent subscribers.",
                    keyPoints = listOf(
                        "Point-to-point queues deliver each task to one competing worker; Pub/Sub broadcasts to every subscribed service.",
                        "Always attach a Dead-Letter Queue (DLQ) so poison messages don't block healthy work forever.",
                        "Use the transactional outbox pattern when you need atomic DB state update + event publication.",
                    ),
                    diagram = listOf(
                        "API writes work -> Message Queue",
                        "Worker pulls message (visibility timeout)",
                        "Success -> ACK; Max retries exceeded -> DLQ",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "What is a Message Queue?",
                            url = "https://aws.amazon.com/message-queue/",
                            kind = ResourceKind.ARTICLE,
                            source = "AWS",
                        ),
                        LearnResource(
                            title = "What is Pub/Sub Messaging?",
                            url = "https://aws.amazon.com/what-is/pub-sub-messaging/",
                            kind = ResourceKind.ARTICLE,
                            source = "AWS",
                        ),
                    ),
                    children = listOf(
                        LearnNode(
                            id = "claim-check",
                            title = "Claim Check",
                            subtitle = "Send a reference, not the whole payload",
                            topic = Topic.INFRASTRUCTURE,
                            summary = "Message brokers have size limits and get slow with big messages. With a claim check, the sender stores the large payload in blob storage and sends only a small message holding a reference to it. The receiver uses that reference to fetch the payload.",
                            keyPoints = listOf(
                                "Keeps messages small, so the broker stays fast and cheap.",
                                "Lets sensitive data stay in storage with tighter access control than the bus.",
                                "Delete or expire stored payloads after they are processed to avoid orphaned blobs.",
                            ),
                            diagram = listOf(
                                "Store the payload in blob storage",
                                "Send a message with its key",
                                "Consumer reads the key",
                                "Consumer fetches the payload",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Claim Check Pattern",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/claim-check",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                        LearnNode(
                            id = "choreography",
                            title = "Choreography",
                            subtitle = "Services react to events instead of a central orchestrator",
                            topic = Topic.PRODUCT,
                            summary = "In choreography, there is no central coordinator. Each service listens for events, does its part, and publishes new events that trigger the next step. It removes a single bottleneck and keeps services loosely coupled, but the overall flow becomes harder to see and debug.",
                            keyPoints = listOf(
                                "Orchestration: one coordinator calls each step. Choreography: steps react to each other's events.",
                                "Good for simple flows across independent teams; hard to follow once a flow has many steps.",
                                "Use correlation IDs and tracing so a whole business flow can be reconstructed.",
                                "Plan compensating events for steps that fail (the saga pattern).",
                            ),
                            diagram = listOf(
                                "Order service emits OrderPlaced",
                                "Payment reacts -> PaymentDone",
                                "Shipping reacts -> Shipped",
                                "Each step can emit a failure event",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Choreography Pattern",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/choreography",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                        LearnNode(
                            id = "scheduler-agent-supervisor",
                            title = "Scheduler Agent Supervisor",
                            subtitle = "Coordinating multi-step work and recovering from failures",
                            topic = Topic.INFRASTRUCTURE,
                            summary = "This pattern splits a distributed workflow into three roles. The scheduler runs the steps and records their state, agents do each remote step, and a supervisor watches for steps that failed or timed out and retries or undoes them.",
                            keyPoints = listOf(
                                "The state store is the source of truth: every step is recorded before and after it runs.",
                                "The supervisor finds stuck or failed steps by their deadlines and decides whether to retry or compensate.",
                                "Agents must be idempotent, since the supervisor may run a step again.",
                            ),
                            diagram = listOf(
                                "Scheduler records step 1",
                                "Agent calls the remote service",
                                "Supervisor checks deadlines",
                                "Retry or compensate failed steps",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Scheduler Agent Supervisor Pattern",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/scheduler-agent-supervisor",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                        LearnNode(
                            id = "sequential-convoy",
                            title = "Sequential Convoy",
                            subtitle = "Keep order inside a group while processing groups in parallel",
                            topic = Topic.INFRASTRUCTURE,
                            summary = "Some messages must be handled in order, such as all events for one order, but you still want parallelism across orders. Sequential convoy groups related messages by a key (a session or partition) so each group is processed in order by one consumer, while different groups run in parallel.",
                            keyPoints = listOf(
                                "Pick a grouping key such as order ID or user ID; ordering is only guaranteed within a key.",
                                "Uses broker features like message sessions (Service Bus) or partitions (Kafka).",
                                "A slow or poison message blocks its whole group, so add timeouts and dead-lettering.",
                            ),
                            diagram = listOf(
                                "Messages tagged with a group key",
                                "Broker routes a key to one consumer",
                                "Consumer handles them in order",
                                "Other groups run in parallel",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Sequential Convoy Pattern",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/sequential-convoy",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                    ),
                ),
                LearnNode(
                    id = "event-streaming",
                    title = "Event Streaming & Apache Kafka",
                    subtitle = "Append-only logs, partitions, consumer groups, and replayability",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Unlike traditional queues that delete messages on ack, distributed event logs retain ordered streams across partitions so multiple consumer groups can read independently and replay history.",
                    keyPoints = listOf(
                        "Ordering is guaranteed strictly within a single partition—choose partition keys (e.g., `order_id`) deliberately.",
                        "Parallelism inside a consumer group scales up to the number of topic partitions.",
                        "Retention windows allow rebuilding read views, feeding analytics pipelines, and recovering from buggy consumers via offset rewind.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Apache Kafka Introduction & Core Concepts",
                            url = "https://kafka.apache.org/intro",
                            kind = ResourceKind.GUIDE,
                            source = "Apache Kafka Docs",
                        ),
                        LearnResource(
                            title = "Distributed Systems in One Lesson",
                            url = "https://www.youtube.com/watch?v=Y6Ev8GIlbxc",
                            kind = ResourceKind.VIDEO,
                            source = "Tim Berglund · Devoxx",
                        ),
                    ),
                ),
                LearnNode(
                    id = "idempotency-load-leveling",
                    title = "Idempotency & Load Leveling",
                    subtitle = "Idempotency keys, deduplication, and protecting downstream stores",
                    topic = Topic.APIS,
                    summary = "Networks fail ambiguously: a client cannot tell if a timed-out POST succeeded or never arrived. Idempotency keys make retries safe, while queue-based load leveling prevents traffic bursts from crushing databases.",
                    keyPoints = listOf(
                        "Require a client-generated `Idempotency-Key` header on state-mutating endpoints like payments and order creation.",
                        "Persist the key alongside the mutation in the same transaction so retries return the original result instead of double-charging.",
                        "Insert a queue between bursty intake APIs and fixed-capacity writers to drain load at a steady rate.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Designing Robust APIs with Idempotency",
                            url = "https://stripe.com/blog/idempotency",
                            kind = ResourceKind.ARTICLE,
                            source = "Stripe Engineering",
                        ),
                        LearnResource(
                            title = "Queue-Based Load Leveling Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/queue-based-load-leveling",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "background-jobs",
                    title = "Background Jobs",
                    subtitle = "Event-driven and scheduled work outside the request path",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Background jobs do work that shouldn't block a user request: sending email, resizing images, building reports, cleaning up data. They are started by an event (a message on a queue) or by a schedule, run on separate workers, and report results back through a status record, a callback, or a notification.",
                    keyPoints = listOf(
                        "Trigger types: event-driven (a queue message) or schedule-driven (cron-like timers).",
                        "Make jobs idempotent and retry-safe: workers crash, and messages can be delivered twice.",
                        "Give long jobs checkpoints so they can resume instead of starting over.",
                        "Return results via a status endpoint, a callback/webhook, or a push notification.",
                    ),
                    diagram = listOf(
                        "Request enqueues a job",
                        "Worker picks it up",
                        "Worker saves progress and the result",
                        "Client is notified or polls for status",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Best Practices for Background Jobs",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/best-practices/background-jobs",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "async-request-reply",
                    title = "Asynchronous Request-Reply",
                    subtitle = "Accept now, finish later: 202 Accepted plus a status endpoint",
                    topic = Topic.APIS,
                    summary = "When an operation takes longer than a client should wait, the API accepts the request straight away with 202 Accepted and a status URL. The work runs in the background; the client polls the status URL (or gets a callback) until the result is ready.",
                    keyPoints = listOf(
                        "Reply 202 Accepted with a Location header pointing at a status resource.",
                        "The status endpoint returns progress, then a link to the result (often with a 303 redirect).",
                        "Tell clients how long to wait between polls (Retry-After) to avoid hammering the server.",
                        "Prefer callbacks or WebSockets when many clients would otherwise poll.",
                    ),
                    diagram = listOf(
                        "POST /jobs -> 202 + status URL",
                        "Worker processes in the background",
                        "GET /status -> pending … done",
                        "GET the result",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Asynchronous Request-Reply Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/asynchronous-request-reply",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
            ),
        ),

        // ─────────────────────────────────────────────────────────────────────
        // 6. Reliability & Resilience Patterns
        // ─────────────────────────────────────────────────────────────────────
        LearnNode(
            id = "reliability-patterns",
            title = "When Things Go Wrong",
            subtitle = "Rate limiting, circuit breakers, bulkheads, retries, and consensus",
            topic = Topic.THEORY,
            summary = "At scale, partial failures are normal—not exceptional. Resilient architectures shed excess load gracefully, stop cascading failures early, and coordinate state safely when nodes crash.",
            keyPoints = listOf(
                "Every network call needs explicit connect/read timeouts; never wait forever.",
                "Protect shared resources with rate limiters, circuit breakers, and isolated bulkheads.",
                "Avoid retry storms by pairing exponential backoff with random jitter and retry budgets.",
            ),
            resources = listOf(
                LearnResource(
                    title = "Circuit Breaker Pattern",
                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/circuit-breaker",
                    kind = ResourceKind.GUIDE,
                    source = "Microsoft Learn",
                ),
                LearnResource(
                    title = "Rate Limiting Pattern",
                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/rate-limiting-pattern",
                    kind = ResourceKind.GUIDE,
                    source = "Microsoft Learn",
                ),
                LearnResource(
                    title = "The Secret Lives of Data: Raft Consensus (Interactive)",
                    url = "https://thesecretlivesofdata.com/raft/",
                    kind = ResourceKind.GUIDE,
                    source = "Interactive Visualization",
                ),
            ),
            children = listOf(
                LearnNode(
                    id = "rate-limiting",
                    title = "Rate Limiting & Throttling",
                    subtitle = "Token bucket, leaky bucket, sliding window, and HTTP 429",
                    topic = Topic.APIS,
                    summary = "Rate limiters cap request volume per user, IP, or API key to protect backend stability, enforce plan quotas, and blunt abuse or buggy client loops.",
                    keyPoints = listOf(
                        "Token Bucket allows short controlled bursts while enforcing a steady average rate; Leaky Bucket smooths output strictly.",
                        "Sliding Window Counter balances memory efficiency with accuracy across boundary edges.",
                        "Return `429 Too Many Requests` with a `Retry-After` header, and use atomic Redis Lua scripts for distributed counters.",
                    ),
                    diagram = listOf(
                        "Incoming request -> Extract key (user/IP/route)",
                        "Atomic Redis token check",
                        "Tokens available -> Forward; Empty -> HTTP 429 + Retry-After",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Rate Limiting Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/rate-limiting-pattern",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                        LearnResource(
                            title = "Throttling Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/throttling",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "circuit-breaker-bulkhead",
                    title = "Circuit Breaker & Bulkhead",
                    subtitle = "Fast failure, half-open probing, and blast-radius isolation",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Circuit breakers trip open when a downstream dependency fails repeatedly so callers fail fast instead of exhausting threads; bulkheads partition thread pools and connections so one slow dependency cannot sink the whole process.",
                    keyPoints = listOf(
                        "Circuit Breaker states: Closed (normal) -> Open (fail fast) -> Half-Open (probe recovery).",
                        "Bulkheads isolate resource pools per downstream service or tenant to contain blast radius.",
                        "Pair with graceful fallbacks (cached data, degraded UI) when non-critical dependencies trip.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Circuit Breaker Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/circuit-breaker",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                        LearnResource(
                            title = "Bulkhead Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/bulkhead",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "retries-backoff",
                    title = "Retries, Backoff & Jitter",
                    subtitle = "Handling transient faults without triggering retry storms",
                    topic = Topic.APIS,
                    summary = "Transient blips are common, so bounded retries improve reliability—but naive immediate retries across thousands of clients multiply load on an already-struggling server.",
                    keyPoints = listOf(
                        "Only retry idempotent or safely guarded operations on transient errors (timeouts, 429, 502/503/504).",
                        "Use capped exponential backoff with full jitter so clients spread out their retry attempts.",
                        "Retry at one layer (not every hop in a microservice call chain) to avoid exponential retry amplification.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Retry Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/retry",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                        LearnResource(
                            title = "Idempotency & Safe Retries",
                            url = "https://stripe.com/blog/idempotency",
                            kind = ResourceKind.ARTICLE,
                            source = "Stripe Engineering",
                        ),
                    ),
                ),
                LearnNode(
                    id = "consensus-raft",
                    title = "Consensus & Leader Election",
                    subtitle = "Raft, quorums, split-brain prevention, and fencing tokens",
                    topic = Topic.THEORY,
                    summary = "Consensus algorithms like Raft and Paxos let a cluster agree on a single leader and replicated state log even when nodes crash or networks split.",
                    keyPoints = listOf(
                        "A cluster of `2f + 1` nodes tolerates `f` failures while guaranteeing any two majorities overlap.",
                        "Raft splits consensus into Leader Election, Log Replication, and Safety using monotonic term numbers.",
                        "In practice, delegate coordination to battle-tested systems (etcd, ZooKeeper, Consul) and guard shared writes with fencing tokens.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "The Secret Lives of Data: Raft Visualization",
                            url = "https://thesecretlivesofdata.com/raft/",
                            kind = ResourceKind.GUIDE,
                            source = "Interactive Visual Guide",
                        ),
                        LearnResource(
                            title = "The Raft Consensus Algorithm Portal",
                            url = "https://raft.github.io/",
                            kind = ResourceKind.PAPER,
                            source = "raft.github.io",
                        ),
                        LearnResource(
                            title = "Leader Election Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/leader-election",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                        LearnResource(
                            title = "MIT 6.824 Distributed Systems Lectures (Raft)",
                            url = "https://www.youtube.com/@6.824/videos",
                            kind = ResourceKind.VIDEO,
                            source = "MIT OpenCourseWare",
                        ),
                    ),
                ),
                LearnNode(
                    id = "deployment-stamps",
                    title = "Deployment Stamps",
                    subtitle = "Scale out by copying the whole stack as independent units",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "A deployment stamp is a full copy of the application and its data store that serves a group of tenants or a region. You scale by adding stamps instead of growing one giant deployment, which also limits the blast radius of a failure or a bad release to a single stamp.",
                    keyPoints = listOf(
                        "Each stamp is independent: its own compute, data, and limits.",
                        "A global routing layer maps each tenant or user to its stamp.",
                        "Roll out releases stamp by stamp, like a canary.",
                        "Watch for tenant moves between stamps and for keeping stamps' versions in step.",
                    ),
                    diagram = listOf(
                        "Global router -> tenant lookup",
                        "Tenant -> its stamp",
                        "Stamp has full stack + data",
                        "Add a stamp when capacity runs out",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Deployment Stamps Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/deployment-stamp",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "geodes",
                    title = "Geodes",
                    subtitle = "Active-active regions where any region can serve any user",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Geodes deploy identical backends to several regions that all serve traffic at once. Users are routed to the nearest healthy region, and data is replicated between regions, so any region can serve any request. This gives low latency worldwide and survives the loss of a whole region.",
                    keyPoints = listOf(
                        "Route by latency or geography (DNS or anycast front door) with health-based failover.",
                        "Needs a multi-region, multi-writer data store and a clear policy for write conflicts.",
                        "Expect eventual consistency between regions for most data.",
                    ),
                    diagram = listOf(
                        "User -> nearest region",
                        "Any region serves the request",
                        "Data replicates across regions",
                        "Region down -> traffic shifts",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Geode Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/geodes",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
            ),
        ),

        // ─────────────────────────────────────────────────────────────────────
        // 7. Architecture Patterns, Observability & Case Studies
        // ─────────────────────────────────────────────────────────────────────
        LearnNode(
            id = "architecture-observability",
            title = "Patterns, Observability & Practice",
            subtitle = "CQRS, Event Sourcing, Strangler Fig, OpenTelemetry, and case studies",
            topic = Topic.PRODUCT,
            summary = "High-leverage architectural patterns solve recurring evolution problems—scaling reads independently from writes, migrating legacy monoliths safely, and making distributed behavior visible in production.",
            keyPoints = listOf(
                "Start with a modular monolith; split services only when scaling, isolation, or team ownership justifies the network boundary.",
                "Instrument logs, metrics, and distributed traces from day one so p99 regressions have clear root causes.",
                "Practice end-to-end case studies (URL shortener, chat, feed, rate limiter) to connect every building block.",
            ),
            resources = listOf(
                LearnResource(
                    title = "OpenTelemetry Observability Primer",
                    url = "https://opentelemetry.io/docs/concepts/observability-primer/",
                    kind = ResourceKind.GUIDE,
                    source = "OpenTelemetry",
                ),
                LearnResource(
                    title = "Design a Service Like TinyURL",
                    url = "https://www.youtube.com/watch?v=fMZMm_0ZhK4",
                    kind = ResourceKind.VIDEO,
                    source = "Tushar Roy",
                ),
                LearnResource(
                    title = "Hello Interview Case Study Videos",
                    url = "https://www.youtube.com/@hello_interview/videos",
                    kind = ResourceKind.VIDEO,
                    source = "Hello Interview",
                ),
            ),
            children = listOf(
                LearnNode(
                    id = "cqrs-event-sourcing",
                    title = "CQRS & Event Sourcing",
                    subtitle = "Separating read/write models and immutable event logs",
                    topic = Topic.DATABASES,
                    summary = "CQRS separates write models from read-optimized projections; Event Sourcing stores every state transition as an immutable sequence of events instead of overwriting rows in place.",
                    keyPoints = listOf(
                        "CQRS lets you scale and index read views independently (e.g., Postgres for writes + Elasticsearch for search).",
                        "Event Sourcing provides a built-in audit trail and temporal replay, but adds schema evolution and eventual-consistency complexity.",
                        "Use selectively for high-value domains (ledgers, order lifecycles)—not simple CRUD apps.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "CQRS Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/cqrs",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                        LearnResource(
                            title = "Event Sourcing Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/event-sourcing",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "strangler-fig",
                    title = "Strangler Fig & Safe Migration",
                    subtitle = "Incremental monolith decomposition without big-bang rewrites",
                    topic = Topic.PRODUCT,
                    summary = "The Strangler Fig pattern migrates legacy systems incrementally by placing a routing facade in front and shifting one capability at a time to new services.",
                    keyPoints = listOf(
                        "Avoid risky all-at-once rewrites; carve out seams with clear data ownership first.",
                        "Shadow traffic and dual-write validation prove parity before cutting over production traffic.",
                        "Keep rollback instant via feature flags or gateway routing rules.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Strangler Fig Pattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/strangler-fig",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "observability",
                    title = "Observability (Logs, Metrics, Traces)",
                    subtitle = "RED/USE metrics, SLOs, error budgets, and distributed tracing",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Observability lets you ask novel questions about production behavior from external outputs: structured logs, time-series metrics, and distributed traces correlated by trace ID.",
                    keyPoints = listOf(
                        "Track RED metrics for services (Rate, Errors, Duration) and USE for infrastructure (Utilization, Saturation, Errors).",
                        "Propagate `traceparent` headers across HTTP/gRPC/queue hops to visualize critical-path latency in one flamegraph.",
                        "Alert on user-impacting SLO burn rates rather than noisy low-level CPU thresholds.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Observability Primer (Logs, Metrics & Traces)",
                            url = "https://opentelemetry.io/docs/concepts/observability-primer/",
                            kind = ResourceKind.GUIDE,
                            source = "OpenTelemetry",
                        ),
                    ),
                    children = listOf(
                        LearnNode(
                            id = "security-monitoring",
                            title = "Security Monitoring",
                            subtitle = "Detecting attacks, misuse, and suspicious behaviour",
                            topic = Topic.INFRASTRUCTURE,
                            summary = "Security monitoring collects and analyses logs and events to detect intrusions, abuse, and policy violations: failed sign-ins, unusual access patterns, privilege changes, and data exfiltration. The aim is to notice and respond quickly, and to keep an audit trail.",
                            keyPoints = listOf(
                                "Log authentication, authorisation failures, admin actions, and access to sensitive data.",
                                "Never log secrets, tokens, or full personal data; mask what you must keep.",
                                "Alert on anomalies (spikes in failures, new locations) and keep tamper-resistant audit logs.",
                            ),
                            diagram = listOf(
                                "Services emit security events",
                                "Central log store and SIEM",
                                "Rules and anomaly detection",
                                "Alert -> investigate -> respond",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Logging Cheat Sheet",
                                    url = "https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html",
                                    kind = ResourceKind.ARTICLE,
                                    source = "OWASP",
                                ),
                            ),
                        ),
                        LearnNode(
                            id = "usage-monitoring",
                            title = "Usage Monitoring",
                            subtitle = "Who uses which features, how much, and how it trends",
                            topic = Topic.PRODUCT,
                            summary = "Usage monitoring tracks how the system is used: active users, feature adoption, request volumes per customer, and resource consumption. It informs capacity planning, billing and quotas, product decisions, and spotting unusual usage early.",
                            keyPoints = listOf(
                                "Measure per tenant or customer to support billing, quotas, and fair use.",
                                "Track trends over weeks and months for capacity planning, not just live dashboards.",
                                "Aggregate early and respect privacy: keep counts and rollups rather than raw personal data.",
                            ),
                            diagram = listOf(
                                "Emit usage events",
                                "Aggregate per tenant and feature",
                                "Dashboards and trend reports",
                                "Plan capacity, quotas, and pricing",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Best Practices for Monitoring and Diagnostics",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/best-practices/monitoring",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                    ),
                ),
                LearnNode(
                    id = "case-studies",
                    title = "End-to-End Case Studies",
                    subtitle = "Putting building blocks together on real systems",
                    topic = Topic.PRODUCT,
                    summary = "Real fluency comes from combining DNS, caches, queues, sharding, and resilience patterns on concrete products—URL shorteners, news feeds, chat apps, ride-sharing, and search engines.",
                    keyPoints = listOf(
                        "Read-heavy systems (URL shortener, social feed): emphasize caching, CDNs, read replicas, and fan-out trade-offs.",
                        "Write-heavy / real-time systems (chat, telemetry, gaming): emphasize WebSockets, partitioning, LSM stores, and backpressure.",
                        "Transactional systems (payments, ticket booking): emphasize idempotency, locking/leases, and strong consistency.",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "System Design Interview – Step By Step Guide",
                            url = "https://www.youtube.com/watch?v=bUHFg8CZFws",
                            kind = ResourceKind.VIDEO,
                            source = "System Design Interview",
                        ),
                        LearnResource(
                            title = "Design a Service Like TinyURL",
                            url = "https://www.youtube.com/watch?v=fMZMm_0ZhK4",
                            kind = ResourceKind.VIDEO,
                            source = "Tushar Roy",
                        ),
                        LearnResource(
                            title = "System Design Primer: Interview Questions with Solutions",
                            url = "https://github.com/donnemartin/system-design-primer#system-design-interview-questions-with-solutions",
                            kind = ResourceKind.GUIDE,
                            source = "GitHub · Open Source",
                        ),
                        LearnResource(
                            title = "Design a URL Shortener Like Bitly",
                            url = "https://www.hellointerview.com/learn/system-design/problem-breakdowns/bitly",
                            kind = ResourceKind.GUIDE,
                            source = "Hello Interview",
                        ),
                        LearnResource(
                            title = "Design Facebook's News Feed",
                            url = "https://www.hellointerview.com/learn/system-design/problem-breakdowns/fb-news-feed",
                            kind = ResourceKind.GUIDE,
                            source = "Hello Interview",
                        ),
                        LearnResource(
                            title = "Design a Messaging App Like WhatsApp",
                            url = "https://www.hellointerview.com/learn/system-design/problem-breakdowns/whatsapp",
                            kind = ResourceKind.GUIDE,
                            source = "Hello Interview",
                        ),
                        LearnResource(
                            title = "Design a Ticket Booking Site Like Ticketmaster",
                            url = "https://www.hellointerview.com/learn/system-design/problem-breakdowns/ticketmaster",
                            kind = ResourceKind.GUIDE,
                            source = "Hello Interview",
                        ),
                        LearnResource(
                            title = "Design a Web Crawler",
                            url = "https://www.hellointerview.com/learn/system-design/problem-breakdowns/web-crawler",
                            kind = ResourceKind.GUIDE,
                            source = "Hello Interview",
                        ),
                        LearnResource(
                            title = "How Discord Stores Trillions of Messages",
                            url = "https://discord.com/blog/how-discord-stores-trillions-of-messages",
                            kind = ResourceKind.ARTICLE,
                            source = "Discord Engineering",
                        ),
                        LearnResource(
                            title = "How Figma's Databases Team Lived to Tell the Scale",
                            url = "https://www.figma.com/blog/how-figmas-databases-team-lived-to-tell-the-scale/",
                            kind = ResourceKind.ARTICLE,
                            source = "Figma Engineering",
                        ),
                        LearnResource(
                            title = "Real-time Messaging",
                            url = "https://slack.engineering/real-time-messaging/",
                            kind = ResourceKind.ARTICLE,
                            source = "Engineering at Slack",
                        ),
                        LearnResource(
                            title = "Inside the Magic Pocket",
                            url = "https://dropbox.tech/infrastructure/inside-the-magic-pocket",
                            kind = ResourceKind.ARTICLE,
                            source = "Dropbox Tech",
                        ),
                        LearnResource(
                            title = "Scaling Memcache at Facebook",
                            url = "https://www.usenix.org/conference/nsdi13/technical-sessions/presentation/nishtala",
                            kind = ResourceKind.PAPER,
                            source = "Meta · USENIX NSDI 2013",
                        ),
                    ),
                ),
                LearnNode(
                    id = "data-management-patterns",
                    title = "Data Management Patterns",
                    subtitle = "Shaping, copying, and protecting data in distributed systems",
                    topic = Topic.DATABASES,
                    summary = "Data management patterns deal with keeping data consistent, fast to query, and safe when it is spread over many stores and services. Many are covered in their own lessons, such as CQRS, event sourcing, sharding, index tables, static content hosting, and valet keys.",
                    keyPoints = listOf(
                        "Shape read models for the queries you run, separate from how writes are stored.",
                        "Accept eventual consistency where it is safe, and make it visible where it is not.",
                        "Hand out short-lived, scoped access (valet keys) instead of routing big transfers through your servers.",
                    ),
                    diagram = listOf(
                        "Writes -> system of record",
                        "Changes -> read models / caches",
                        "Queries -> the read side",
                        "Keep everything rebuildable",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Cloud Design Patterns",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                    children = listOf(
                        LearnNode(
                            id = "materialized-view",
                            title = "Materialized View",
                            subtitle = "Pre-computed read models for expensive queries",
                            topic = Topic.DATABASES,
                            summary = "A materialized view stores the result of a query, often joined or aggregated, so reads don't have to compute it every time. The view is rebuilt or updated when the source data changes, trading storage and some staleness for very fast reads.",
                            keyPoints = listOf(
                                "Great when the source data is shaped for writes and not for the queries you run.",
                                "Update incrementally from change events, or rebuild on a schedule.",
                                "The view is derived data: you must be able to throw it away and rebuild it.",
                            ),
                            diagram = listOf(
                                "Source tables or events change",
                                "Updater recomputes affected rows",
                                "Materialized view is stored",
                                "Reads hit the view directly",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Materialized View Pattern",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/materialized-view",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                    ),
                ),
                LearnNode(
                    id = "design-implementation-patterns",
                    title = "Design & Implementation Patterns",
                    subtitle = "Structuring components for reuse, consistency, and easy change",
                    topic = Topic.PRODUCT,
                    summary = "These patterns shape how components are built and deployed: helpers that run beside a service, ways to break processing into reusable stages, central configuration, and packing small workloads together. Related lessons cover gateways, BFFs, CQRS, leader election, and the strangler fig.",
                    keyPoints = listOf(
                        "Move cross-cutting concerns (logging, retries, TLS) out of business code.",
                        "Build processing as small, reusable steps that can scale independently.",
                        "Keep configuration outside the deployable, so changes don't need a redeploy.",
                    ),
                    diagram = listOf(
                        "Service + helper processes",
                        "Shared configuration store",
                        "Reusable processing stages",
                        "Consolidate where it saves cost",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Cloud Design Patterns",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                    children = listOf(
                        LearnNode(
                            id = "ambassador",
                            title = "Ambassador",
                            subtitle = "An out-of-process proxy that makes remote calls for a service",
                            topic = Topic.INFRASTRUCTURE,
                            summary = "An ambassador is a helper that sits next to a client and handles its outgoing network calls: retries, circuit breaking, routing, TLS, and monitoring. Legacy or hard-to-change applications get these features without changing their code.",
                            keyPoints = listOf(
                                "Runs beside the client (often as a sidecar container) and proxies its outbound calls.",
                                "Adds a small network hop, so keep it on the same host or pod.",
                                "Useful for legacy apps and for sharing connectivity logic across languages.",
                            ),
                            diagram = listOf(
                                "App -> localhost ambassador",
                                "Ambassador adds retries, TLS, metrics",
                                "Ambassador -> remote service",
                                "Response -> app",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Ambassador Pattern",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/ambassador",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                        LearnNode(
                            id = "sidecar",
                            title = "Sidecar",
                            subtitle = "Helper processes deployed alongside each service instance",
                            topic = Topic.INFRASTRUCTURE,
                            summary = "A sidecar is a separate process or container deployed with each instance of a service and sharing its lifecycle. It provides supporting features such as logging, configuration, proxying, or security, in any language, without bloating the main application. Service meshes put a proxy sidecar next to every service.",
                            keyPoints = listOf(
                                "Shares the host or pod with the main app, so it can use localhost and shared volumes.",
                                "Lets platform features be upgraded separately from application code.",
                                "Costs extra CPU and memory per instance; avoid it for very small or latency-critical services.",
                            ),
                            diagram = listOf(
                                "Pod = app + sidecar",
                                "Sidecar handles logs, proxy, config",
                                "App stays focused on business logic",
                                "Upgrade the sidecar independently",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Sidecar Pattern",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/sidecar",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                        LearnNode(
                            id = "pipes-and-filters",
                            title = "Pipes and Filters",
                            subtitle = "Break processing into independent, reusable stages",
                            topic = Topic.INFRASTRUCTURE,
                            summary = "Pipes and filters splits a complex processing task into a chain of small steps (filters) connected by queues or streams (pipes). Each filter does one thing, can be reused in other pipelines, and can be scaled on its own according to its load.",
                            keyPoints = listOf(
                                "Each filter takes input, transforms it, and passes it on; it shouldn't depend on the others' internals.",
                                "Scale slow filters by adding instances, without touching the fast ones.",
                                "Make filters idempotent and track progress, since a message can be retried mid-pipeline.",
                            ),
                            diagram = listOf(
                                "Source -> Filter A (validate)",
                                "Pipe -> Filter B (transform)",
                                "Pipe -> Filter C (enrich)",
                                "Sink stores the result",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Pipes and Filters Pattern",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/pipes-and-filters",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                        LearnNode(
                            id = "external-config-store",
                            title = "External Configuration Store",
                            subtitle = "Configuration kept outside the deployment package",
                            topic = Topic.INFRASTRUCTURE,
                            summary = "Instead of baking settings into each deployment, services read configuration from a central store. Many instances and services can share settings, and operators can change them without a redeploy, with versioning and access control on who changes what.",
                            keyPoints = listOf(
                                "Cache configuration locally and refresh it, so a store outage doesn't break services.",
                                "Keep secrets in a dedicated secrets vault, not in the general config store.",
                                "Version changes and roll them out gradually, like code.",
                            ),
                            diagram = listOf(
                                "Change a setting in the store",
                                "Services are notified or poll",
                                "Services reload the setting",
                                "Roll back by restoring a version",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "External Configuration Store Pattern",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/external-configuration-store",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                        LearnNode(
                            id = "compute-resource-consolidation",
                            title = "Compute Resource Consolidation",
                            subtitle = "Packing several small workloads onto shared compute",
                            topic = Topic.INFRASTRUCTURE,
                            summary = "Running every small task on its own machine wastes money on idle capacity. This pattern groups tasks with similar scaling, lifetime, and security needs onto the same compute units, raising utilisation and lowering cost and management overhead.",
                            keyPoints = listOf(
                                "Group tasks that scale together and have the same security boundary.",
                                "Watch for noisy neighbours: one busy task can starve the others on the same host.",
                                "Containers and orchestrators make consolidation and isolation easier.",
                            ),
                            diagram = listOf(
                                "Many small tasks",
                                "Group by scaling and security needs",
                                "Run each group on shared compute",
                                "Monitor for contention",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Compute Resource Consolidation Pattern",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/compute-resource-consolidation",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                    ),
                ),
                LearnNode(
                    id = "security-patterns",
                    title = "Security Patterns",
                    subtitle = "Protecting entry points, identities, and data access",
                    topic = Topic.APIS,
                    summary = "Security patterns reduce the attack surface and centralise how identity and access are handled. They include a gatekeeper in front of trusted services, federated identity through an external provider, and short-lived valet keys for direct data access.",
                    keyPoints = listOf(
                        "Validate and sanitise every request at the edge, before it reaches trusted services.",
                        "Delegate sign-in to a dedicated identity provider instead of storing passwords yourself.",
                        "Grant the least privilege needed, for the shortest time.",
                    ),
                    diagram = listOf(
                        "Client -> gatekeeper",
                        "Identity provider issues a token",
                        "Services check the token's claims",
                        "Scoped keys for direct data access",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Architecture design patterns that support security",
                            url = "https://learn.microsoft.com/en-us/azure/well-architected/security/design-patterns",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                    children = listOf(
                        LearnNode(
                            id = "gatekeeper",
                            title = "Gatekeeper",
                            subtitle = "A hardened broker between clients and trusted services",
                            topic = Topic.APIS,
                            summary = "A gatekeeper is a dedicated host that validates and sanitises requests and passes only safe ones to the trusted services behind it. If the gatekeeper is compromised, the attacker still has no direct access to the services, their keys, or their data.",
                            keyPoints = listOf(
                                "The gatekeeper holds no secrets or data access of its own; it only validates and forwards.",
                                "Trusted services accept traffic only from the gatekeeper (private network).",
                                "It adds a hop and must scale and stay available, or it becomes a single point of failure.",
                            ),
                            diagram = listOf(
                                "Client -> gatekeeper",
                                "Validate and sanitise the request",
                                "Forward over a private network",
                                "Trusted service handles it",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Gatekeeper Pattern",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/gatekeeper",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                        LearnNode(
                            id = "federated-identity",
                            title = "Federated Identity",
                            subtitle = "Delegating authentication to a trusted identity provider",
                            topic = Topic.APIS,
                            summary = "With federated identity, applications don't manage user credentials. Users sign in with an external identity provider (a company directory, Google, GitHub), which issues a signed token with claims that the app trusts. Users get single sign-on, and the app avoids storing passwords.",
                            keyPoints = listOf(
                                "Uses standards such as OpenID Connect, OAuth 2.0, and SAML.",
                                "The app checks the token's signature, issuer, audience, and expiry, then uses its claims for access decisions.",
                                "The identity provider becomes critical: plan for its outages and for revoking access.",
                            ),
                            diagram = listOf(
                                "User -> app",
                                "Redirect to identity provider",
                                "Provider issues a signed token",
                                "App checks it and reads the claims",
                            ),
                            resources = listOf(
                                LearnResource(
                                    title = "Federated Identity Pattern",
                                    url = "https://learn.microsoft.com/en-us/azure/architecture/patterns/federated-identity",
                                    kind = ResourceKind.GUIDE,
                                    source = "Microsoft Learn",
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
            LearnNode(
            id = "performance-antipatterns",
            title = "Performance Antipatterns",
            subtitle = "Common design mistakes that make systems slow under load",
            topic = Topic.INFRASTRUCTURE,
            summary = "Performance antipatterns are designs that work fine in testing but fall apart under real load. Most come from doing too much work in the wrong place, too many round trips, or sharing resources badly. Knowing them helps you spot bottlenecks in design reviews and during incidents.",
            keyPoints = listOf(
                "Measure first: load test and profile before changing the design.",
                "Most fixes move work: to the right tier, to the background, or into a cache.",
                "Watch round trips and payload sizes as closely as CPU and memory.",
            ),
            diagram = listOf(
                "Load test and monitor",
                "Find the slow component",
                "Match the symptom to an antipattern",
                "Fix, then measure again",
            ),
            resources = listOf(
                LearnResource(
                    title = "Performance testing and antipatterns",
                    url = "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/",
                    kind = ResourceKind.GUIDE,
                    source = "Microsoft Learn",
                ),
            ),
            children = listOf(
                LearnNode(
                    id = "busy-database",
                    title = "Busy Database",
                    subtitle = "Too much processing pushed into the database",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Putting heavy business logic, formatting, or calculations inside the database (stored procedures, complex SQL) overloads the one component that is hardest to scale. Under load the database becomes the bottleneck for everything.",
                    keyPoints = listOf(
                        "Keep the database for storing and querying data; do formatting and business logic in the application tier.",
                        "Return only the data needed and move heavy calculations to scalable app servers.",
                        "Watch database CPU and query time as load grows.",
                    ),
                    diagram = listOf(
                        "Requests spike",
                        "Stored procedures burn DB CPU",
                        "All queries slow down",
                        "Fix: move logic to the app tier",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Busy Database antipattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/busy-database/",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "busy-frontend",
                    title = "Busy Front End",
                    subtitle = "Heavy work done on the request-handling threads",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "When web servers do long-running or resource-heavy work in the request path, they run out of threads and memory, and every user's request gets slower. Moving that work to background workers keeps the front end responsive.",
                    keyPoints = listOf(
                        "Offload heavy or slow work to a queue and background workers.",
                        "Reply quickly with 202 Accepted and let clients check the status.",
                        "Scale front ends for request volume and workers for job volume, separately.",
                    ),
                    diagram = listOf(
                        "Request triggers heavy work",
                        "Front-end threads are tied up",
                        "Latency rises for everyone",
                        "Fix: queue it for workers",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Busy Front End antipattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/busy-front-end/",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "chatty-io",
                    title = "Chatty I/O",
                    subtitle = "Many tiny requests instead of a few bigger ones",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Making lots of small network or storage calls, such as one database query per item in a loop, adds latency for each round trip and overloads the remote service. Batching and fetching related data together usually fixes it.",
                    keyPoints = listOf(
                        "Watch for N+1 queries: one query for a list, then one per item.",
                        "Batch operations and fetch related data in one call.",
                        "Design APIs around use cases, so clients don't stitch many fine-grained calls together.",
                    ),
                    diagram = listOf(
                        "Loop over 100 items",
                        "100 separate DB calls",
                        "Round-trip latency adds up",
                        "Fix: one batched query",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Chatty I/O antipattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/chatty-io/",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "extraneous-fetching",
                    title = "Extraneous Fetching",
                    subtitle = "Retrieving more data than the operation needs",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Fetching whole tables or every column, and then filtering or aggregating in application code, wastes bandwidth, memory, and database work. Let the database filter, project, and paginate so only the needed data travels.",
                    keyPoints = listOf(
                        "Select only the columns you use, never SELECT * by habit.",
                        "Filter, aggregate, and paginate in the query, not in application code.",
                        "Watch for ORMs that eagerly load large related collections.",
                    ),
                    diagram = listOf(
                        "App requests the whole table",
                        "Megabytes cross the network",
                        "App filters down to 10 rows",
                        "Fix: filter and paginate in SQL",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Extraneous Fetching antipattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/extraneous-fetching/",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "improper-instantiation",
                    title = "Improper Instantiation",
                    subtitle = "Recreating objects that should be shared",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Some objects are designed to be created once and reused, such as HTTP clients, database connection pools, and storage clients. Creating a new one for every request exhausts sockets and connections and adds set-up cost to every call.",
                    keyPoints = listOf(
                        "Create shared clients once (singleton or dependency injection) and reuse them.",
                        "Make sure shared objects are thread-safe before sharing them.",
                        "Symptoms: socket exhaustion, many TIME_WAIT connections, rising latency under load.",
                    ),
                    diagram = listOf(
                        "Each request creates a new client",
                        "New connections and TLS handshakes",
                        "Sockets run out",
                        "Fix: one shared, reused client",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Improper Instantiation antipattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/improper-instantiation/",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "monolithic-persistence",
                    title = "Monolithic Persistence",
                    subtitle = "One datastore for every kind of data",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Putting all data, from transactions and logs to sessions, files, and analytics, into a single database makes its workloads compete. One heavy use slows the critical ones down. Use stores suited to each workload.",
                    keyPoints = listOf(
                        "Separate data by how it is accessed: transactional, caching, logging, files, analytics.",
                        "Keep the main transactional database for the data that needs it.",
                        "Polyglot persistence adds operations work, so split only where it pays off.",
                    ),
                    diagram = listOf(
                        "App writes orders, logs, and blobs",
                        "All hit one database",
                        "Heavy logging slows orders",
                        "Fix: move logs and blobs elsewhere",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Monolithic Persistence antipattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/monolithic-persistence/",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "no-caching",
                    title = "No Caching",
                    subtitle = "Fetching the same data again and again",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "When frequently read, rarely changing data is fetched from the source on every request, the source does repeated work and response times suffer. A cache, with a sensible expiry and invalidation, removes most of that load.",
                    keyPoints = listOf(
                        "Cache data that is read often and changes rarely (cache-aside is a good default).",
                        "Choose expiry times and invalidation based on how stale the data may be.",
                        "Plan for cache failure: the source must survive a cold cache.",
                    ),
                    diagram = listOf(
                        "Every request queries the DB",
                        "Same rows read thousands of times",
                        "DB load and latency rise",
                        "Fix: cache-aside with a TTL",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "No Caching antipattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/no-caching/",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "noisy-neighbor",
                    title = "Noisy Neighbor",
                    subtitle = "One tenant using up shared resources",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "In multi-tenant systems, one tenant's heavy usage can use up shared CPU, I/O, or connections and slow down everyone else on the same resources. Limits, isolation, and monitoring per tenant keep it fair.",
                    keyPoints = listOf(
                        "Measure resource use per tenant so you can see who is noisy.",
                        "Enforce quotas and rate limits per tenant.",
                        "Isolate big tenants (dedicated resources or stamps) when limits aren't enough.",
                    ),
                    diagram = listOf(
                        "Tenant A runs a huge batch",
                        "Shared CPU and I/O saturate",
                        "Tenants B and C slow down",
                        "Fix: per-tenant quotas and isolation",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Noisy Neighbor antipattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/noisy-neighbor/noisy-neighbor",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
                LearnNode(
                    id = "synchronous-io",
                    title = "Synchronous I/O",
                    subtitle = "Blocking threads while waiting on I/O",
                    topic = Topic.INFRASTRUCTURE,
                    summary = "Blocking a thread while it waits for a database, disk, or network call ties up threads that could serve other requests. Under load the server runs out of threads even though the CPU is mostly idle. Asynchronous I/O frees the thread while waiting.",
                    keyPoints = listOf(
                        "Use async/non-blocking APIs for network, disk, and database calls.",
                        "Don't wrap blocking calls in fake-async wrappers; use truly asynchronous APIs.",
                        "Symptom: low CPU but high latency and a growing request queue.",
                    ),
                    diagram = listOf(
                        "Request makes a blocking DB call",
                        "Thread waits, doing nothing",
                        "Thread pool runs dry",
                        "Fix: async I/O frees the thread",
                    ),
                    resources = listOf(
                        LearnResource(
                            title = "Synchronous I/O antipattern",
                            url = "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/synchronous-io/",
                            kind = ResourceKind.GUIDE,
                            source = "Microsoft Learn",
                        ),
                    ),
                ),
            ),
        ),
    )

    val allNodes: List<LearnNode> by lazy {
        buildList {
            fun walk(node: LearnNode) {
                add(node)
                node.children.forEach(::walk)
            }
            roots.forEach(::walk)
        }
    }

    val byId: Map<String, LearnNode> by lazy { allNodes.associateBy { it.id } }

    private val parentById: Map<String, String> by lazy {
        buildMap {
            fun walk(node: LearnNode) {
                node.children.forEach { child ->
                    put(child.id, node.id)
                    walk(child)
                }
            }
            roots.forEach(::walk)
        }
    }

    /** Path from the top-level section down to [nodeId] (inclusive). */
    fun breadcrumb(nodeId: String): List<LearnNode> {
        val chain = mutableListOf<LearnNode>()
        var cursor: String? = nodeId
        while (cursor != null) {
            val node = byId[cursor] ?: break
            chain += node
            cursor = parentById[cursor]
        }
        return chain.asReversed()
    }

    /** All node IDs in the subtree rooted at [node] (including [node] itself). */
    fun subtreeIds(node: LearnNode): Set<String> = buildSet {
        fun walk(n: LearnNode) {
            add(n.id)
            n.children.forEach(::walk)
        }
        walk(node)
    }

    /** Pair of (completedCount, totalCount) across [node] and all its descendants. */
    fun progressOf(node: LearnNode, completed: Set<String>): Pair<Int, Int> {
        val ids = subtreeIds(node)
        val done = ids.count { it in completed }
        return done to ids.size
    }

    /** Pair of (completedCount, totalCount) across the entire Learn curriculum. */
    fun overallProgress(completed: Set<String>): Pair<Int, Int> {
        val total = allNodes.size
        val done = allNodes.count { it.id in completed }
        return done to total
    }

    /** Counts unique (non-video reading resources, video resources) across [node]'s subtree. */
    fun subtreeResourceCounts(node: LearnNode): Pair<Int, Int> {
        val urls = mutableSetOf<String>()
        var reading = 0
        var videos = 0
        fun walk(n: LearnNode) {
            n.resources.forEach { r ->
                if (urls.add(r.url)) {
                    if (r.kind == ResourceKind.VIDEO) videos++ else reading++
                }
            }
            n.children.forEach(::walk)
        }
        walk(node)
        return reading to videos
    }

    /** Case-insensitive search across title, subtitle, summary, key points, and resource titles. */
    fun search(query: String): List<LearnNode> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return roots
        return allNodes.filter { n ->
            n.title.lowercase().contains(q) ||
                n.subtitle.lowercase().contains(q) ||
                n.summary.lowercase().contains(q) ||
                n.keyPoints.any { it.lowercase().contains(q) } ||
                n.resources.any { it.title.lowercase().contains(q) || it.source.lowercase().contains(q) }
        }
    }
}
