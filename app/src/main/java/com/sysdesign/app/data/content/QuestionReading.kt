package com.sysdesign.app.data.content

import com.sysdesign.app.data.model.LearnNode

/** The Learn topic to read after each question ("Read more" under the explanation), plus reverse lookup for Learn quizzes. */
object QuestionReading {

    private val nodeByQuestion: Map<String, String> = mapOf(
        // Databases (db01..db24)
        "db01" to "indexing",                  // composite index
        "db02" to "replication",               // read replicas
        "db03" to "replication",               // read-your-writes on async replicas
        "db04" to "consistent-hashing",        // hash % N reshuffles almost everything
        "db05" to "sql-vs-nosql",              // isolation levels
        "db06" to "sql-vs-nosql",              // double booking: transactions and locks
        "db07" to "databases-storage",         // denormalization
        "db08" to "indexing",                  // LSM-trees
        "db09" to "indexing",                  // keyset pagination
        "db10" to "sql-vs-nosql",              // write-ahead log and durability
        "db11" to "sql-vs-nosql",              // key-value store with TTL
        "db12" to "sharding",                  // hot shard
        "db13" to "event-streaming",           // transactional outbox + CDC
        "db14" to "busy-database",             // PgBouncer connection pooling
        "db15" to "cqrs-event-sourcing",       // CQRS + materialized views
        "db16" to "indexing",                  // UUIDv7 vs UUIDv4 B-tree fragmentation
        "db17" to "ai-vector-dbs",             // ANN (HNSW / IVF) vector search
        "db18" to "sharding",                  // local vs global secondary indexes
        "db19" to "busy-database",             // MVCC dead tuples / autovacuum
        "db20" to "indexing",                  // partial index
        "db21" to "noisy-neighbor",            // multi-tenant isolation
        "db22" to "replication",               // distributed SQL consensus latency
        "db23" to "indexing",                  // covering index (INCLUDE)
        "db24" to "databases-storage",         // LSM compaction storms

        // Infrastructure (in01..in24)
        "in01" to "load-balancing",            // least outstanding requests
        "in02" to "cdn",                       // static assets at CDN
        "in03" to "cache-eviction",            // cache stampede
        "in04" to "message-queues",            // queue load leveling
        "in05" to "caching-strategies",        // write-through
        "in06" to "circuit-breaker-bulkhead",  // circuit breaker + bulkhead
        "in07" to "idempotency-load-leveling", // scaling on queue depth
        "in08" to "strangler-fig",             // canary rollout
        "in09" to "load-balancing",            // layer 7 routing
        "in10" to "observability",             // distributed tracing
        "in11" to "performance-vs-scalability",// stateless servers scale out
        "in12" to "reliability-patterns",      // multi-region failover
        "in13" to "event-streaming",           // Kafka partitions & consumer parallelism
        "in14" to "message-queues",            // DLQ & poison pills
        "in15" to "claim-check",               // claim check pattern
        "in16" to "deployment-stamps",         // cell-based / deployment stamps
        "in17" to "sidecar",                   // sidecar / service mesh proxy
        "in18" to "reliability-patterns",      // load shedding / CoDel
        "in19" to "dns",                       // DNS TTL failover lag
        "in20" to "sequential-convoy",         // sequential convoy ordering
        "in21" to "external-config-store",     // external configuration store
        "in22" to "caching-strategies",        // TTL jitter / cache avalanche
        "in23" to "geodes",                    // Geode active-active pattern
        "in24" to "strangler-fig",             // strangler fig migration

        // APIs (ap01..ap24)
        "ap01" to "idempotency-load-leveling", // idempotency keys
        "ap02" to "rate-limiting",             // HTTP 429 + Retry-After
        "ap03" to "api-gateways",              // BFF / GraphQL
        "ap04" to "rate-limiting",             // token bucket capacity
        "ap05" to "protocols",                 // WebSockets
        "ap06" to "protocols",                 // backward-compatible REST
        "ap07" to "protocols",                 // cursor pagination
        "ap08" to "async-request-reply",       // 202 Accepted async request-reply
        "ap09" to "api-gateways",              // API gateway
        "ap10" to "gatekeeper",                // webhook HMAC verification
        "ap11" to "protocols",                 // gRPC & Protobuf
        "ap12" to "rate-limiting",             // shared rate-limit counters
        "ap13" to "protocols",                 // SSE for LLM token streaming
        "ap14" to "retries-backoff",           // exponential backoff + jitter
        "ap15" to "chatty-io",                 // GraphQL DataLoader N+1
        "ap16" to "caching-strategies",        // HTTP ETag + stale-while-revalidate
        "ap17" to "latency-vs-throughput",     // hedged requests / tail latency
        "ap18" to "security-patterns",         // short-lived JWT + rotating refresh tokens
        "ap19" to "rate-limiting",             // sliding window counter
        "ap20" to "reliability-patterns",      // deadline propagation
        "ap21" to "federated-identity",        // federated identity (OIDC / SAML)
        "ap22" to "extraneous-fetching",       // unbounded list / extraneous fetching
        "ap23" to "improper-instantiation",    // HttpClient improper instantiation
        "ap24" to "retries-backoff",           // retry amplification storm

        // Distributed Theory (th01..th24)
        "th01" to "cap-theorem",               // AP during a partition
        "th02" to "consensus-raft",            // majority quorums
        "th03" to "replication",               // R + W > N
        "th04" to "consensus-raft",            // Raft
        "th05" to "core-tradeoffs",            // clocks and ordering
        "th06" to "idempotency-load-leveling", // at-least-once + idempotent consumers
        "th07" to "reliability-patterns",      // saga compensating transactions
        "th08" to "consensus-raft",            // split brain
        "th09" to "cap-theorem",               // eventual consistency
        "th10" to "cap-theorem",               // CRDTs
        "th11" to "consensus-raft",            // fencing tokens
        "th12" to "cap-theorem",               // PACELC
        "th13" to "cap-theorem",               // linearizability vs causal consistency
        "th14" to "consensus-raft",            // 2PC coordinator blocking
        "th15" to "consistent-hashing",        // virtual nodes (vnodes)
        "th16" to "replication",               // Merkle trees anti-entropy
        "th17" to "replication",               // hinted handoff / sloppy quorum
        "th18" to "service-discovery",         // gossip / SWIM failure detection
        "th19" to "choreography",              // choreography vs orchestration sagas
        "th20" to "core-tradeoffs",            // Hybrid Logical Clocks
        "th21" to "availability-in-numbers",   // five nines math
        "th22" to "availability",              // serial vs parallel availability
        "th23" to "replication",               // multi-leader write conflicts
        "th24" to "consensus-raft",            // CFT vs BFT

        // Product Design (pr01..pr24)
        "pr01" to "case-studies",              // URL shortener
        "pr02" to "case-studies",              // news feed hybrid fan-out
        "pr03" to "event-streaming",           // chat per-conversation sequence
        "pr04" to "case-studies",              // typeahead trie
        "pr05" to "indexing",                  // geospatial index (H3/S2/geohash)
        "pr06" to "message-queues",            // notification fan-out
        "pr07" to "caching-strategies",        // buffered viral counters
        "pr08" to "object-storage",            // multipart pre-signed uploads
        "pr09" to "sql-vs-nosql",              // Redis sorted set leaderboard
        "pr10" to "case-studies",              // web crawler Bloom filter
        "pr11" to "idempotency-load-leveling", // virtual waiting room
        "pr12" to "materialized-view",         // time-series rollups
        "pr13" to "ai-rag",                    // hybrid RAG retrieval (BM25 + vector + RRF)
        "pr14" to "system-design-ai-era",      // LLM serving: continuous batching & PagedAttention
        "pr15" to "ai-agents",                 // AI agent guardrails & budgets
        "pr16" to "case-studies",              // Snowflake unique ID generator
        "pr17" to "data-management-patterns",  // double-entry immutable payment ledger
        "pr18" to "background-jobs",           // distributed delayed job scheduler
        "pr19" to "cdn",                       // HLS/DASH live adaptive streaming
        "pr20" to "caching-strategies",        // ephemeral chat presence in Redis TTL
        "pr21" to "event-streaming",           // ad click stream deduplication (Flink)
        "pr22" to "materialized-view",         // real-time fraud online feature store
        "pr23" to "case-studies",              // OT vs CRDT collaborative editor
        "pr24" to "approaching-system-design", // first 5-7 min interview methodology
    )

    fun nodeFor(questionId: String): LearnNode? = nodeByQuestion[questionId]?.let { LearnLibrary.byId[it] }

    /** Questions directly mapped to [nodeId] or any descendant Learn topic under it. */
    fun questionIdsForSubtree(nodeId: String): Set<String> {
        val root = LearnLibrary.byId[nodeId] ?: return emptySet()
        val ids = mutableSetOf<String>()
        fun collect(n: LearnNode) {
            ids += n.id
            n.children.forEach(::collect)
        }
        collect(root)
        return nodeByQuestion.entries.filter { it.value in ids }.map { it.key }.toSet()
    }

    val mappedQuestionIds: Set<String> get() = nodeByQuestion.keys
}
