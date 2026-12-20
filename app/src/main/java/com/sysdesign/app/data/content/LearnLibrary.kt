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
