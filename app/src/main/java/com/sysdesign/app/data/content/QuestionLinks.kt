package com.sysdesign.app.data.content

import com.sysdesign.app.data.model.LearnResource
import com.sysdesign.app.data.model.ResourceKind
import com.sysdesign.app.data.model.ResourceKind.ARTICLE
import com.sysdesign.app.data.model.ResourceKind.BOOK
import com.sysdesign.app.data.model.ResourceKind.GUIDE
import com.sysdesign.app.data.model.ResourceKind.OFFICIAL
import com.sysdesign.app.data.model.ResourceKind.OPEN_SOURCE
import com.sysdesign.app.data.model.ResourceKind.PAPER

/**
 * One or two hand-picked links per question, about exactly what that question asks.
 * The broader topic lists stay in Learn ([QuestionReading] says which topic goes with which question).
 */
object QuestionLinks {

    private val byQuestion: Map<String, List<LearnResource>> = mapOf(
        // Databases
        "db01" to listOf(
            link("Column order in concatenated indexes", "https://use-the-index-luke.com/sql/where-clause/the-equals-operator/concatenated-keys", ARTICLE, "Use The Index, Luke"),
            link("Indexing ORDER BY to avoid a sort", "https://use-the-index-luke.com/sql/sorting-grouping/indexed-order-by", ARTICLE, "Use The Index, Luke"),
        ),
        "db02" to listOf(
            link("Working with read replicas", "https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/USER_ReadRepl.html", OFFICIAL, "AWS"),
        ),
        "db03" to listOf(
            link("Eventually consistent: read-your-writes and friends", "https://www.allthingsdistributed.com/2008/12/eventually_consistent.html", ARTICLE, "All Things Distributed"),
            link("Read your writes", "https://jepsen.io/consistency/models/read-your-writes", ARTICLE, "Jepsen"),
        ),
        "db04" to listOf(
            link("Consistent hashing, with the modulo problem explained", "https://tom-e-white.com/2007/11/consistent-hashing.html", ARTICLE, "Tom White"),
        ),
        "db05" to listOf(
            link("Transaction isolation levels", "https://www.postgresql.org/docs/current/transaction-iso.html", OFFICIAL, "PostgreSQL"),
        ),
        "db06" to listOf(
            link("Row-level locks and SELECT FOR UPDATE", "https://www.postgresql.org/docs/current/explicit-locking.html#LOCKING-ROWS", OFFICIAL, "PostgreSQL"),
        ),
        "db07" to listOf(
            link("Denormalization in Azure Cosmos DB data modeling", "https://learn.microsoft.com/en-us/azure/cosmos-db/modeling-data", OFFICIAL, "Microsoft"),
        ),
        "db08" to listOf(
            link("RocksDB overview: an LSM storage engine", "https://github.com/meta/rocksdb/wiki/RocksDB-Overview", OPEN_SOURCE, "RocksDB"),
        ),
        "db09" to listOf(
            link("Paging through results without OFFSET", "https://use-the-index-luke.com/no-offset", ARTICLE, "Use The Index, Luke"),
        ),
        "db10" to listOf(
            link("Write-ahead logging (WAL)", "https://www.postgresql.org/docs/current/wal-intro.html", OFFICIAL, "PostgreSQL"),
        ),
        "db11" to listOf(
            link("EXPIRE: key expiry and TTL refresh", "https://redis.io/docs/latest/commands/expire/", OFFICIAL, "Redis"),
        ),
        "db12" to listOf(
            link("Write sharding to spread hot partition keys", "https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/bp-partition-key-sharding.html", OFFICIAL, "AWS"),
        ),
        "db13" to listOf(
            link("Transactional outbox pattern", "https://microservices.io/patterns/data/transactional-outbox.html", ARTICLE, "microservices.io"),
            link("Outbox event router", "https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html", OFFICIAL, "Debezium"),
        ),
        "db14" to listOf(
            link("Pooling modes and features", "https://www.pgbouncer.org/features.html", OFFICIAL, "PgBouncer"),
        ),
        "db15" to listOf(
            link("CQRS pattern", "https://learn.microsoft.com/en-us/azure/architecture/patterns/cqrs", GUIDE, "Microsoft"),
        ),
        "db16" to listOf(
            link("The problem with using a UUID primary key in MySQL", "https://planetscale.com/blog/the-problem-with-using-a-uuid-primary-key-in-mysql", ARTICLE, "PlanetScale"),
            link("RFC 9562: UUID version 7", "https://www.rfc-editor.org/rfc/rfc9562.html#name-uuid-version-7", PAPER, "IETF"),
        ),
        "db17" to listOf(
            link("HNSW and IVFFlat vs exact search", "https://github.com/pgvector/pgvector#indexing", OPEN_SOURCE, "pgvector"),
            link("Hierarchical Navigable Small Worlds explained", "https://www.pinecone.io/learn/series/faiss/hnsw/", ARTICLE, "Pinecone"),
        ),
        "db18" to listOf(
            link("Global vs local secondary indexes", "https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/SecondaryIndexes.html", OFFICIAL, "AWS"),
        ),
        "db19" to listOf(
            link("Routine vacuuming and dead rows", "https://www.postgresql.org/docs/current/routine-vacuuming.html", OFFICIAL, "PostgreSQL"),
        ),
        "db20" to listOf(
            link("Partial indexes", "https://www.postgresql.org/docs/current/indexes-partial.html", OFFICIAL, "PostgreSQL"),
        ),
        "db21" to listOf(
            link("Noisy neighbor antipattern", "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/noisy-neighbor/noisy-neighbor", GUIDE, "Microsoft"),
        ),
        "db22" to listOf(
            link("Living without atomic clocks", "https://www.cockroachlabs.com/blog/living-without-atomic-clocks/", ARTICLE, "Cockroach Labs"),
            link("Life of Spanner reads and writes", "https://docs.cloud.google.com/spanner/docs/whitepapers/life-of-reads-and-writes", OFFICIAL, "Google Cloud"),
        ),
        "db23" to listOf(
            link("Index-only scans and covering indexes", "https://www.postgresql.org/docs/current/indexes-index-only-scans.html", OFFICIAL, "PostgreSQL"),
        ),
        "db24" to listOf(
            link("Write stalls", "https://github.com/meta/rocksdb/wiki/Write-Stalls", OPEN_SOURCE, "RocksDB"),
        ),

        // Infrastructure
        "in01" to listOf(
            link("Choosing a load-balancing method", "https://docs.f5.com/nginx/admin-guide/load-balancer/http-load-balancer/", OFFICIAL, "NGINX"),
            link("Load balancing, animated", "https://samwho.dev/load-balancing/", ARTICLE, "Sam Rose"),
        ),
        "in02" to listOf(
            link("Content delivery networks", "https://web.dev/articles/content-delivery-networks", ARTICLE, "web.dev"),
        ),
        "in03" to listOf(
            link("Cache stampede", "https://en.wikipedia.org/wiki/Cache_stampede", ARTICLE, "Wikipedia"),
        ),
        "in04" to listOf(
            link("Queue-based load leveling pattern", "https://learn.microsoft.com/en-us/azure/architecture/patterns/queue-based-load-leveling", GUIDE, "Microsoft"),
        ),
        "in05" to listOf(
            link("Caching strategies: lazy loading and write-through", "https://docs.aws.amazon.com/AmazonElastiCache/latest/dg/Strategies.html", GUIDE, "AWS"),
        ),
        "in06" to listOf(
            link("Circuit breaker pattern", "https://learn.microsoft.com/en-us/azure/architecture/patterns/circuit-breaker", GUIDE, "Microsoft"),
            link("Bulkhead pattern", "https://learn.microsoft.com/en-us/azure/architecture/patterns/bulkhead", GUIDE, "Microsoft"),
        ),
        "in07" to listOf(
            link("Scaling workers on queue backlog", "https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-using-sqs-queue.html", OFFICIAL, "AWS"),
        ),
        "in08" to listOf(
            link("Canary release", "https://martinfowler.com/bliki/CanaryRelease.html", ARTICLE, "Martin Fowler"),
            link("Canarying releases", "https://sre.google/workbook/canarying-releases/", BOOK, "Google SRE Workbook"),
        ),
        "in09" to listOf(
            link("Application Load Balancer (layer 7) overview", "https://docs.aws.amazon.com/elasticloadbalancing/latest/application/introduction.html", OFFICIAL, "AWS"),
        ),
        "in10" to listOf(
            link("Traces and spans", "https://opentelemetry.io/docs/concepts/signals/traces/", OFFICIAL, "OpenTelemetry"),
        ),
        "in11" to listOf(
            link("Stateless processes", "https://12factor.net/processes", ARTICLE, "The Twelve-Factor App"),
        ),
        "in12" to listOf(
            link("Disaster recovery options, from backup to active/active", "https://docs.aws.amazon.com/whitepapers/latest/disaster-recovery-workloads-on-aws/disaster-recovery-options-in-the-cloud.html", GUIDE, "AWS"),
        ),
        "in13" to listOf(
            link("Kafka consumer groups and partitions", "https://docs.confluent.io/kafka/design/consumer-design.html", OFFICIAL, "Confluent"),
        ),
        "in14" to listOf(
            link("Dead-letter queues in SQS", "https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dead-letter-queues.html", OFFICIAL, "AWS"),
        ),
        "in15" to listOf(
            link("Claim-check pattern", "https://learn.microsoft.com/en-us/azure/architecture/patterns/claim-check", GUIDE, "Microsoft"),
        ),
        "in16" to listOf(
            link("Reducing scope of impact with cell-based architecture", "https://docs.aws.amazon.com/wellarchitected/latest/reducing-scope-of-impact-with-cell-based-architecture/what-is-a-cell-based-architecture.html", GUIDE, "AWS"),
        ),
        "in17" to listOf(
            link("What is Istio? Sidecars and service mesh", "https://istio.io/latest/docs/overview/what-is-istio/", OFFICIAL, "Istio"),
            link("Sidecar pattern", "https://learn.microsoft.com/en-us/azure/architecture/patterns/sidecar", GUIDE, "Microsoft"),
        ),
        "in18" to listOf(
            link("Using load shedding to avoid overload", "https://builder.aws.com/content/3Eun1EEyX6p2e3VYNyRLSJzLuMV/using-load-shedding-to-avoid-overload", GUIDE, "Amazon Builders' Library"),
        ),
        "in19" to listOf(
            link("DNS \"propagation\" is actually caches expiring", "https://jvns.ca/blog/2021/12/06/dns-doesn-t-propagate/", ARTICLE, "Julia Evans"),
        ),
        "in20" to listOf(
            link("Sequential convoy pattern", "https://learn.microsoft.com/en-us/azure/architecture/patterns/sequential-convoy", GUIDE, "Microsoft"),
        ),
        "in21" to listOf(
            link("External configuration store pattern", "https://learn.microsoft.com/en-us/azure/architecture/patterns/external-configuration-store", GUIDE, "Microsoft"),
        ),
        "in22" to listOf(
            link("Timeouts, retries, and backoff with jitter", "https://builder.aws.com/content/3EumjoZascWd1oZiEgL8ORlv3qE/timeouts-retries-and-backoff-with-jitter", GUIDE, "Amazon Builders' Library"),
            link("Caching best practices: TTLs and the thundering herd", "https://aws.amazon.com/caching/best-practices/", GUIDE, "AWS"),
        ),
        "in23" to listOf(
            link("Geode pattern", "https://learn.microsoft.com/en-us/azure/architecture/patterns/geodes", GUIDE, "Microsoft"),
        ),
        "in24" to listOf(
            link("Strangler fig application", "https://martinfowler.com/bliki/StranglerFigApplication.html", ARTICLE, "Martin Fowler"),
        ),

        // APIs
        "ap01" to listOf(
            link("Idempotent requests", "https://docs.stripe.com/api/idempotent_requests", OFFICIAL, "Stripe"),
            link("Designing robust APIs with idempotency", "https://stripe.com/blog/idempotency", ARTICLE, "Stripe"),
        ),
        "ap02" to listOf(
            link("429 Too Many Requests", "https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status/429", OFFICIAL, "MDN"),
        ),
        "ap03" to listOf(
            link("Backends for frontends", "https://samnewman.io/patterns/architectural/bff/", ARTICLE, "Sam Newman"),
        ),
        "ap04" to listOf(
            link("Scaling your API with rate limiters", "https://stripe.com/blog/rate-limiters", ARTICLE, "Stripe"),
            link("Token bucket", "https://en.wikipedia.org/wiki/Token_bucket", ARTICLE, "Wikipedia"),
        ),
        "ap05" to listOf(
            link("The WebSocket API", "https://developer.mozilla.org/en-US/docs/Web/API/WebSockets_API", OFFICIAL, "MDN"),
        ),
        "ap06" to listOf(
            link("AIP-180: Backwards compatibility", "https://google.aip.dev/180", GUIDE, "Google AIP"),
        ),
        "ap07" to listOf(
            link("Evolving API pagination at Slack", "https://slack.engineering/evolving-api-pagination-at-slack/", ARTICLE, "Slack Engineering"),
        ),
        "ap08" to listOf(
            link("Asynchronous request-reply pattern", "https://learn.microsoft.com/en-us/azure/architecture/patterns/asynchronous-request-reply", GUIDE, "Microsoft"),
        ),
        "ap09" to listOf(
            link("API gateway pattern", "https://microservices.io/patterns/apigateway.html", ARTICLE, "microservices.io"),
        ),
        "ap10" to listOf(
            link("Verifying webhook signatures and preventing replays", "https://docs.stripe.com/webhooks#replay-attacks", OFFICIAL, "Stripe"),
        ),
        "ap11" to listOf(
            link("Introduction to gRPC and Protocol Buffers", "https://grpc.io/docs/what-is-grpc/introduction/", OFFICIAL, "gRPC"),
            link("Compare gRPC services with HTTP APIs", "https://learn.microsoft.com/en-us/aspnet/core/grpc/comparison", OFFICIAL, "Microsoft"),
        ),
        "ap12" to listOf(
            link("INCR: the shared rate-limiter pattern", "https://redis.io/docs/latest/commands/incr/", OFFICIAL, "Redis"),
        ),
        "ap13" to listOf(
            link("Using server-sent events", "https://developer.mozilla.org/en-US/docs/Web/API/Server-sent_events/Using_server-sent_events", OFFICIAL, "MDN"),
        ),
        "ap14" to listOf(
            link("Exponential backoff and jitter", "https://aws.amazon.com/blogs/architecture/exponential-backoff-and-jitter/", ARTICLE, "AWS Architecture Blog"),
        ),
        "ap15" to listOf(
            link("DataLoader: batching and caching", "https://github.com/graphql/dataloader", OPEN_SOURCE, "GraphQL"),
            link("Solving the N+1 problem with DataLoader", "https://www.graphql-js.org/docs/n1-dataloader/", OFFICIAL, "GraphQL.js"),
        ),
        "ap16" to listOf(
            link("HTTP caching: ETag and revalidation", "https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Caching", OFFICIAL, "MDN"),
            link("Keeping things fresh with stale-while-revalidate", "https://web.dev/articles/stale-while-revalidate", ARTICLE, "web.dev"),
        ),
        "ap17" to listOf(
            link("Request hedging", "https://grpc.io/docs/guides/request-hedging/", OFFICIAL, "gRPC"),
            link("The Tail at Scale", "https://research.google/pubs/the-tail-at-scale/", PAPER, "Google Research"),
        ),
        "ap18" to listOf(
            link("What are refresh tokens and how to use them securely", "https://auth0.com/blog/refresh-tokens-what-are-they-and-when-to-use-them/", ARTICLE, "Auth0"),
        ),
        "ap19" to listOf(
            link("Counting things: sliding-window rate limiting at scale", "https://blog.cloudflare.com/counting-things-a-lot-of-different-things/", ARTICLE, "Cloudflare"),
        ),
        "ap20" to listOf(
            link("Deadlines and deadline propagation", "https://grpc.io/docs/guides/deadlines/", OFFICIAL, "gRPC"),
        ),
        "ap21" to listOf(
            link("Federated identity pattern", "https://learn.microsoft.com/en-us/azure/architecture/patterns/federated-identity", GUIDE, "Microsoft"),
        ),
        "ap22" to listOf(
            link("Extraneous fetching antipattern", "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/extraneous-fetching/", GUIDE, "Microsoft"),
        ),
        "ap23" to listOf(
            link("Improper instantiation antipattern", "https://learn.microsoft.com/en-us/azure/architecture/antipatterns/improper-instantiation/", GUIDE, "Microsoft"),
        ),
        "ap24" to listOf(
            link("Addressing cascading failures: retry amplification", "https://sre.google/sre-book/addressing-cascading-failures/", BOOK, "Google SRE Book"),
        ),

        // Distributed theory
        "th01" to listOf(
            link("Please stop calling databases CP or AP", "https://martin.kleppmann.com/2015/05/11/please-stop-calling-databases-cp-or-ap.html", ARTICLE, "Martin Kleppmann"),
            link("Dynamo: the always-writeable shopping cart", "https://www.allthingsdistributed.com/2007/10/amazons_dynamo.html", PAPER, "Amazon"),
        ),
        "th02" to listOf(
            link("Failure tolerance by cluster size", "https://etcd.io/docs/v3.5/faq/", OFFICIAL, "etcd"),
        ),
        "th03" to listOf(
            link("Eventually consistent: N, R and W quorums", "https://www.allthingsdistributed.com/2008/12/eventually_consistent.html", ARTICLE, "All Things Distributed"),
        ),
        "th04" to listOf(
            link("The Raft consensus algorithm, visualised", "https://raft.github.io/", ARTICLE, "The Raft site"),
        ),
        "th05" to listOf(
            link("The trouble with timestamps", "https://aphyr.com/posts/299-the-trouble-with-timestamps", ARTICLE, "Aphyr"),
        ),
        "th06" to listOf(
            link("You cannot have exactly-once delivery", "https://bravenewgeek.com/you-cannot-have-exactly-once-delivery/", ARTICLE, "Brave New Geek"),
        ),
        "th07" to listOf(
            link("Saga pattern", "https://microservices.io/patterns/data/saga.html", ARTICLE, "microservices.io"),
        ),
        "th08" to listOf(
            link("Split-brain", "https://en.wikipedia.org/wiki/Split-brain_(computing)", ARTICLE, "Wikipedia"),
        ),
        "th09" to listOf(
            link("Eventually consistent, by Werner Vogels", "https://www.allthingsdistributed.com/2008/12/eventually_consistent.html", ARTICLE, "All Things Distributed"),
        ),
        "th10" to listOf(
            link("About CRDTs", "https://crdt.tech/", ARTICLE, "crdt.tech"),
            link("Local-first software", "https://www.inkandswitch.com/essay/local-first/", ARTICLE, "Ink & Switch"),
        ),
        "th11" to listOf(
            link("How to do distributed locking: fencing tokens", "https://martin.kleppmann.com/2016/02/08/how-to-do-distributed-locking.html", ARTICLE, "Martin Kleppmann"),
        ),
        "th12" to listOf(
            link("Problems with CAP, and the PACELC proposal", "https://dbmsmusings.blogspot.com/2010/04/problems-with-cap-and-yahoos-little.html", ARTICLE, "Daniel Abadi"),
        ),
        "th13" to listOf(
            link("Consistency models map", "https://jepsen.io/consistency/models", ARTICLE, "Jepsen"),
            link("Linearizability", "https://jepsen.io/consistency/models/linearizable", ARTICLE, "Jepsen"),
        ),
        "th14" to listOf(
            link("Two-phase commit: the blocking problem", "https://en.wikipedia.org/wiki/Two-phase_commit_protocol", ARTICLE, "Wikipedia"),
        ),
        "th15" to listOf(
            link("Dynamo-style token ring and virtual nodes", "https://cassandra.apache.org/doc/latest/cassandra/architecture/dynamo.html", OFFICIAL, "Apache Cassandra"),
        ),
        "th16" to listOf(
            link("Anti-entropy repair", "https://cassandra.apache.org/doc/latest/cassandra/managing/operating/repair.html", OFFICIAL, "Apache Cassandra"),
            link("Merkle tree", "https://en.wikipedia.org/wiki/Merkle_tree", ARTICLE, "Wikipedia"),
        ),
        "th17" to listOf(
            link("Hinted handoff", "https://cassandra.apache.org/doc/latest/cassandra/managing/operating/hints.html", OFFICIAL, "Apache Cassandra"),
        ),
        "th18" to listOf(
            link("Gossip protocol", "https://developer.hashicorp.com/consul/docs/concept/gossip", OFFICIAL, "HashiCorp Consul"),
            link("SWIM: scalable membership protocol", "https://www.cs.cornell.edu/projects/Quicksilver/public_pdfs/SWIM.pdf", PAPER, "Cornell"),
        ),
        "th19" to listOf(
            link("Saga: choreography vs orchestration", "https://learn.microsoft.com/en-us/azure/architecture/patterns/saga", GUIDE, "Microsoft"),
        ),
        "th20" to listOf(
            link("Hybrid logical clocks", "https://muratbuffalo.blogspot.com/2014/07/hybrid-logical-clocks.html", ARTICLE, "Murat Demirbas"),
        ),
        "th21" to listOf(
            link("Availability table", "https://sre.google/sre-book/availability-table/", BOOK, "Google SRE Book"),
        ),
        "th22" to listOf(
            link("Availability with hard and redundant dependencies", "https://docs.aws.amazon.com/wellarchitected/latest/reliability-pillar/availability.html", GUIDE, "AWS"),
        ),
        "th23" to listOf(
            link("Global tables: how conflicts are resolved", "https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/V2globaltables_HowItWorks.html", OFFICIAL, "AWS"),
            link("Replication and conflict model", "https://docs.couchdb.org/en/stable/replication/conflicts.html", OFFICIAL, "Apache CouchDB"),
        ),
        "th24" to listOf(
            link("Byzantine fault", "https://en.wikipedia.org/wiki/Byzantine_fault", ARTICLE, "Wikipedia"),
        ),

        // Product design
        "pr01" to listOf(
            link("Design a URL shortener like Bitly", "https://www.hellointerview.com/learn/system-design/problem-breakdowns/bitly", ARTICLE, "Hello Interview"),
        ),
        "pr02" to listOf(
            link("Design a news feed: fan-out and celebrities", "https://www.hellointerview.com/learn/system-design/problem-breakdowns/fb-news-feed", ARTICLE, "Hello Interview"),
        ),
        "pr03" to listOf(
            link("Design WhatsApp", "https://www.hellointerview.com/learn/system-design/problem-breakdowns/whatsapp", ARTICLE, "Hello Interview"),
        ),
        "pr04" to listOf(
            link("Trie, the prefix tree", "https://en.wikipedia.org/wiki/Trie", ARTICLE, "Wikipedia"),
        ),
        "pr05" to listOf(
            link("Geospatial indexes", "https://redis.io/docs/latest/develop/data-types/geospatial/", OFFICIAL, "Redis"),
            link("H3: a hexagonal geospatial index", "https://h3geo.org/docs/", OFFICIAL, "H3"),
        ),
        "pr06" to listOf(
            link("Best practices when sending FCM messages at scale", "https://firebase.google.com/docs/cloud-messaging/scale-fcm", OFFICIAL, "Firebase"),
        ),
        "pr07" to listOf(
            link("Distributed counters: sharding a hot count", "https://firebase.google.com/docs/firestore/solutions/counters", OFFICIAL, "Firebase"),
        ),
        "pr08" to listOf(
            link("Multipart upload overview", "https://docs.aws.amazon.com/AmazonS3/latest/userguide/mpuoverview.html", OFFICIAL, "AWS"),
            link("Uploading with pre-signed URLs", "https://docs.aws.amazon.com/AmazonS3/latest/userguide/PresignedUrlUploadObject.html", OFFICIAL, "AWS"),
        ),
        "pr09" to listOf(
            link("Sorted sets for leaderboards", "https://redis.io/docs/latest/develop/data-types/sorted-sets/", OFFICIAL, "Redis"),
        ),
        "pr10" to listOf(
            link("Bloom filters, interactive", "https://www.jasondavies.com/bloomfilter/", ARTICLE, "Jason Davies"),
            link("Bloom filters, animated", "https://samwho.dev/bloom-filters/", ARTICLE, "Sam Rose"),
        ),
        "pr11" to listOf(
            link("How a virtual waiting room works", "https://developers.cloudflare.com/waiting-room/about/", OFFICIAL, "Cloudflare"),
            link("Design Ticketmaster", "https://www.hellointerview.com/learn/system-design/problem-breakdowns/ticketmaster", ARTICLE, "Hello Interview"),
        ),
        "pr12" to listOf(
            link("Recording rules: precomputing queries", "https://prometheus.io/docs/prometheus/latest/configuration/recording_rules/", OFFICIAL, "Prometheus"),
            link("Downsampling old metrics with the compactor", "https://thanos.io/tip/components/compact.md/", OFFICIAL, "Thanos"),
        ),
        "pr13" to listOf(
            link("Contextual retrieval: BM25 plus embeddings", "https://www.anthropic.com/research/contextual-retrieval", ARTICLE, "Anthropic"),
        ),
        "pr14" to listOf(
            link("Continuous batching for LLM inference", "https://www.anyscale.com/blog/continuous-batching-llm-inference", ARTICLE, "Anyscale"),
            link("Chunked prefill and serving optimisation", "https://docs.vllm.ai/en/stable/configuration/optimization/", OFFICIAL, "vLLM"),
        ),
        "pr15" to listOf(
            link("Building effective agents", "https://www.anthropic.com/research/building-effective-agents", ARTICLE, "Anthropic"),
            link("LLM06: Excessive agency", "https://genai.owasp.org/llmrisk/llm062025-excessive-agency/", GUIDE, "OWASP"),
        ),
        "pr16" to listOf(
            link("Snowflake ID layout", "https://en.wikipedia.org/wiki/Snowflake_ID", ARTICLE, "Wikipedia"),
        ),
        "pr17" to listOf(
            link("Books: an immutable double-entry accounting database", "https://developer.squareup.com/blog/books-an-immutable-double-entry-accounting-database-service/", ARTICLE, "Square"),
        ),
        "pr18" to listOf(
            link("SQS visibility timeout", "https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-visibility-timeout.html", OFFICIAL, "AWS"),
        ),
        "pr19" to listOf(
            link("Adaptive bitrate streaming", "https://en.wikipedia.org/wiki/Adaptive_bitrate_streaming", ARTICLE, "Wikipedia"),
        ),
        "pr20" to listOf(
            link("Presence without a database", "https://phoenix.hexdocs.pm/presence.html", OFFICIAL, "Phoenix"),
        ),
        "pr21" to listOf(
            link("Deduplication by key", "https://nightlies.apache.org/flink/flink-docs-stable/docs/sql/reference/queries/deduplication/", OFFICIAL, "Apache Flink"),
            link("Design an ad click aggregator", "https://www.hellointerview.com/learn/system-design/problem-breakdowns/ad-click-aggregator", ARTICLE, "Hello Interview"),
        ),
        "pr22" to listOf(
            link("What is a feature store?", "https://docs.feast.dev/", OFFICIAL, "Feast"),
        ),
        "pr23" to listOf(
            link("How Figma's multiplayer technology works", "https://www.figma.com/blog/how-figmas-multiplayer-technology-works/", ARTICLE, "Figma"),
        ),
        "pr24" to listOf(
            link("Interview delivery framework", "https://www.hellointerview.com/learn/system-design/in-a-hurry/delivery", ARTICLE, "Hello Interview"),
        ),
    )

    val questionIds: Set<String> get() = byQuestion.keys

    fun forQuestion(questionId: String): List<LearnResource> = byQuestion[questionId].orEmpty()

    private fun link(title: String, url: String, kind: ResourceKind, source: String) =
        LearnResource(title, url, kind, source)
}
