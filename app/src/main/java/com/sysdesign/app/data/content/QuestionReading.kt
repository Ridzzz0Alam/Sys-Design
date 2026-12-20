package com.sysdesign.app.data.content

import com.sysdesign.app.data.model.LearnNode

/** The Learn topic to read after each question ("Read more" under the explanation). */
object QuestionReading {

    private val nodeByQuestion: Map<String, String> = mapOf(
        // Databases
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
        // Infrastructure
        "in01" to "load-balancing",            // balancing algorithms
        "in02" to "cdn",                       // static assets
        "in03" to "cache-eviction",            // cache stampede
        "in04" to "message-queues",            // queue in front of the transcoder
        "in05" to "caching-strategies",        // write-through
        "in06" to "circuit-breaker-bulkhead",  // circuit breaker
        "in07" to "idempotency-load-leveling", // scaling on queue depth
        "in08" to "strangler-fig",             // canary rollout
        "in09" to "load-balancing",            // layer 7 routing
        "in10" to "observability",             // tracing
        "in11" to "performance-vs-scalability",// stateless servers scale out
        "in12" to "reliability-patterns",      // multi-region failover
        // APIs
        "ap01" to "idempotency-load-leveling", // idempotency keys
        "ap02" to "rate-limiting",             // HTTP 429
        "ap03" to "api-gateways",              // backends for frontends
        "ap04" to "rate-limiting",             // token bucket
        "ap05" to "protocols",                 // WebSockets
        "ap06" to "protocols",                 // backward-compatible REST
        "ap07" to "protocols",                 // cursor pagination
        "ap08" to "caching-strategies",        // cache the slow dependency
        "ap09" to "api-gateways",              // API gateway
        "ap10" to "api-gateways",              // webhook signatures
        "ap11" to "protocols",                 // gRPC
        "ap12" to "rate-limiting",             // shared rate-limit counters
        // Distributed theory
        "th01" to "cap-theorem",               // AP during a partition
        "th02" to "consensus-raft",            // majority quorums
        "th03" to "replication",               // R + W > N
        "th04" to "consensus-raft",            // Raft
        "th05" to "core-tradeoffs",            // clocks and ordering
        "th06" to "idempotency-load-leveling", // exactly-once = at-least-once + dedupe
        "th07" to "reliability-patterns",      // saga / compensating transactions
        "th08" to "consensus-raft",            // split brain
        "th09" to "cap-theorem",               // eventual consistency
        "th10" to "cap-theorem",               // CRDTs and consistency models
        "th11" to "consensus-raft",            // fencing tokens
        "th12" to "cap-theorem",               // PACELC
        // Product design
        "pr01" to "case-studies",              // URL shortener
        "pr02" to "case-studies",              // news feed fan-out
        "pr03" to "event-streaming",           // ordered partitions per conversation
        "pr04" to "case-studies",              // typeahead
        "pr05" to "indexing",                  // geospatial index
        "pr06" to "message-queues",            // notification fan-out
        "pr07" to "caching-strategies",        // buffered counters (write-behind)
        "pr08" to "object-storage",            // multipart / presigned uploads
        "pr09" to "sql-vs-nosql",              // sorted sets in a key-value store
        "pr10" to "case-studies",              // crawler dedupe
        "pr11" to "idempotency-load-leveling", // queue / waiting room for a surge
        "pr12" to "databases-storage",         // time-series rollups
    )

    fun nodeFor(questionId: String): LearnNode? = nodeByQuestion[questionId]?.let { LearnLibrary.byId[it] }

    val mappedQuestionIds: Set<String> get() = nodeByQuestion.keys
}
