# HLD Design Sheet — concepts → code-it exercises → interview problems

A checklist for high-level (system) design interviews. You learn each concept, **prove you understand it by coding a tiny simulation**, then use it inside full system designs.

| Tier | Goal | How to use it |
|---|---|---|
| 🟢 Easy | Build familiarity | Formulas and single mechanisms. Code it in < 30 lines. |
| 🟡 Medium | Learn variations | One component with state and edge cases (timeouts, ordering, failures). |
| 🔴 Hard | Apply without hints | Several mechanisms interacting: consensus, transactions, recovery. |

**Why code a system-design concept?** "Consistent hashing moves few keys" is a claim. Removing a node in 40 lines of code and *counting* the moved keys is understanding. Each exercise below is a small class or function you can write in JS (or Java) with a few hand-written test cases.

Related courses in this repo: [Java-dsa/Networking](Java-dsa/Networking) · [Java-dsa/OS](Java-dsa/OS) · LLD sheet: [lld-design.md](lld-design.md)

Tick `[ ]` → `[x]` as you go.

## Contents
- [Part 1 — The HLD interview framework](#part-1--the-hld-interview-framework)
- [Part 2 — Concepts + code-it exercises](#part-2--concepts--code-it-exercises)
- [Part 3 — Classic HLD interview problems](#part-3--classic-hld-interview-problems)
- [Part 4 — Suggested study order](#part-4--suggested-study-order)

---

# Part 1 — The HLD interview framework

| Step | Time (45–60 min) | What you produce |
|---|---|---|
| 1. Requirements | 5 min | Functional (core features, max 3–4) and non-functional (scale, latency, availability vs consistency, durability). State what's out of scope. |
| 2. Estimation | 5 min | QPS (peak = 2–3× average), storage per year, bandwidth, cache size. Only the numbers that change the design. |
| 3. API | 5 min | 3–6 endpoints with request/response, pagination, idempotency keys. |
| 4. Data model | 5 min | Entities, access patterns → SQL or NoSQL, partition key, indexes. |
| 5. High-level design | 10 min | Boxes: clients → CDN → LB → services → cache → DB / queue / blob store. Walk one read and one write. |
| 6. Deep dives | 15 min | The 2–3 hardest parts: hot keys, fan-out, consistency, failure handling. |
| 7. Trade-offs & wrap-up | 5 min | Bottlenecks, single points of failure, monitoring, what you'd do next. |

### Numbers to know

| Thing | Rough value |
|---|---|
| L1 cache / RAM read | 1 ns / 100 ns |
| SSD random read | ~100 µs |
| Same-datacenter round trip | ~0.5 ms |
| Cross-continent round trip | ~150 ms |
| 1 day | ~86,400 s ≈ 10⁵ s |
| 1M requests/day | ≈ 12 QPS |
| Single well-tuned DB node | ~5–10k simple QPS |
| Single Redis node | ~100k ops/s |
| Availability 99.9% / 99.99% | ~8.8 h / ~53 min downtime per year |

---

# Part 2 — Concepts + code-it exercises

Each section: **concepts to explain** in an interview, then **exercises** to code.

## 1. Core Concepts

**Know:** availability vs reliability · latency vs throughput · vertical vs horizontal scaling · CAP and PACELC · consistency models (strong, eventual, read-your-writes, monotonic) · SPOF and failure domains · MTBF/MTTR, RTO/RPO.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Compute end-to-end availability for components in series and in parallel. | 🟢 | Why redundancy multiplies the nines and chains divide them. |
| [ ] | Apply Little's Law (L = λ·W) to find concurrency, arrival rate or wait time. | 🟢 | Sizing thread pools and connection pools. |
| [ ] | From MTBF, MTTR and an RTO/RPO target, decide whether a setup meets the target. | 🟢 | Recovery targets in numbers. |
| [ ] | Amdahl's Law: maximum speedup given the parallel fraction and core count. | 🟢 | Why adding machines stops helping. |
| [ ] | Given per-tier capacity and traffic, find the first bottleneck and the headroom. | 🟡 | Capacity planning. |
| [ ] | Consistent hashing ring with virtual nodes: remove a node and list the keys that move. | 🟡 | Only ~1/N keys move vs ~all with `hash % N`. |
| [ ] | Simulate a network partition with N, R, W: which side can still read/write? | 🟡 | CAP in action; quorum overlap R + W > N. |
| [ ] | Given a deployment map (hosts, racks, zones), find single points of failure. | 🟡 | Failure-domain thinking. |
| [ ] | Check a sequence of client reads/writes against read-your-writes and monotonic reads. | 🟡 | Session consistency guarantees. |

## 2. Networking

**Know:** OSI/TCP-IP layers · TCP vs UDP · handshake, flow and congestion control · HTTP/1.1 vs 2 vs 3 · TLS · DNS resolution · CDN · forward vs reverse proxy · WebSockets / SSE / long polling.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Resolve a DNS name through a chain of CNAME records; detect loops. | 🟢 | How DNS records chain. |
| [ ] | DNS cache that honours each record's TTL. | 🟡 | TTL-based expiry. |
| [ ] | Compute the 16-bit one's-complement Internet checksum of a packet. | 🟡 | How IP/TCP detect corruption. |
| [ ] | Longest-prefix match: route an IP against a CIDR routing table. | 🟡 | Routers and bit masks (trie bonus). |
| [ ] | Decide whether a shared cache (CDN) may store and reuse an HTTP response from its headers. | 🟡 | Cache-Control, private vs public, max-age vs s-maxage. |
| [ ] | Match request paths to reverse-proxy routes (exact, prefix, wildcard; most specific wins). | 🟡 | How Nginx/Envoy pick an upstream. |
| [ ] | Reassemble out-of-order, overlapping TCP segments into a byte stream. | 🟡 | Sequence numbers + interval merging. |

## 3. Load Balancing

**Know:** L4 vs L7 · health checks · round robin, weighted, least connections, least response time, consistent hashing, power of two choices · sticky sessions · connection draining.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Smooth weighted round robin (weights 5,1,1 → spread, not bursty). | 🟡 | Nginx's algorithm. |
| [ ] | Least-outstanding-requests balancer with start/finish events. | 🟡 | Tracking in-flight state. |
| [ ] | Pick a backend by exponentially weighted moving average (EWMA) of latency. | 🟡 | Adaptive balancing. |
| [ ] | Power of two random choices. | 🟡 | Near-optimal balance with O(1) state lookups. |
| [ ] | Drain a backend: stop new work, finish in-flight, then remove (state machine). | 🟡 | Zero-downtime deploys. |

## 4. API Fundamentals

**Know:** REST vs GraphQL vs gRPC · idempotency · pagination (offset vs cursor) · versioning · API gateway · authN vs authZ, OAuth 2.0, JWT · rate limiting algorithms.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Idempotency-key store: same key returns the stored response; conflicting body is rejected. | 🟢 | Safe retries for payments. |
| [ ] | Validate a JWT's `exp`, `nbf`, `iat` with clock-skew leeway. | 🟢 | Token time checks and boundaries. |
| [ ] | Token bucket rate limiter. | 🟡 | Bursts + steady refill. |
| [ ] | Sliding-window-log rate limiter. | 🟡 | Exact limits; memory cost. |
| [ ] | API gateway routing with method + path templates (`/users/{id}`). | 🟡 | Route matching precedence. |
| [ ] | Stable cursor pagination over a list that changes between pages. | 🟡 | Why offset pagination skips/duplicates. |
| [ ] | GraphQL DataLoader: batch and dedupe keys requested in one tick. | 🟡 | Fixing N+1 queries. |
| [ ] | Score a GraphQL query's cost (depth × list sizes) and reject expensive ones. | 🟡 | Protecting a GraphQL API. |
| [ ] | Propagate a gRPC deadline across hops and cancel when it expires. | 🟡 | Deadline budgets. |
| [ ] | Encode/decode a Protobuf varint. | 🟡 | Wire formats and bit packing. |
| [ ] | Check whether a Protobuf schema change is backward/forward compatible. | 🔴 | Schema evolution rules. |
| [ ] | Hierarchical quotas (org → team → user) consumed atomically. | 🔴 | Multi-level rate limiting. |
| [ ] | Refresh-token rotation that revokes the whole family on reuse. | 🔴 | Detecting stolen tokens. |

## 5. Communication Patterns (Messaging)

**Know:** sync vs async · queues vs pub/sub vs streams (SQS, RabbitMQ, Kafka) · at-most/at-least/exactly-once · ordering and partitions · consumer groups and offsets · DLQ · retries with exponential backoff + jitter · webhooks · CDC.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Classify each message outcome as success, retry, or dead-letter given a max-attempts policy. | 🟢 | DLQ semantics. |
| [ ] | Idempotent consumer: skip already-processed message IDs. | 🟢 | Making at-least-once safe. |
| [ ] | Queue visibility timeout: hidden on receive, reappears if not deleted in time. | 🟡 | SQS semantics. |
| [ ] | Delayed priority queue: messages become ready at a time, highest priority first. | 🟡 | Heaps for scheduling. |
| [ ] | Commit only the contiguous prefix of acknowledged offsets. | 🟡 | Kafka offset commits with parallel processing. |
| [ ] | Topic subscriptions with wildcards (`orders.*`, `logs.#`). | 🟡 | MQTT/RabbitMQ routing. |
| [ ] | Long-poll resume from a cursor (binary search the event log). | 🟡 | Reliable change feeds. |
| [ ] | Apply CDC events per key by version, with deletes as tombstones; ignore stale events. | 🟡 | Out-of-order replication. |
| [ ] | Webhook retry schedule with exponential backoff, jitter and a give-up deadline. | 🟡 | Retry policies. |

## 6. Caching

**Know:** where to cache (client, CDN, app, DB) · cache-aside, read-through, write-through, write-back · eviction (LRU, LFU, TTL) · invalidation · stampede/thundering herd · hot keys · Redis vs Memcached.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | LRU cache with TTL. | 🟢 | Eviction + expiry (see [Java-dsa/LLD cache](Java-dsa/LLD/06-Cache-LRU-LFU)). |
| [ ] | Apply invalidation events with versions, ignoring older ones. | 🟡 | Ordering-safe invalidation. |
| [ ] | Request coalescing (single-flight): concurrent misses for a key share one backend fetch. | 🟡 | Preventing cache stampedes. |
| [ ] | Cache-aside vs write-through simulation: count stale reads under concurrent writes. | 🟡 | Why invalidate, not update, on writes. |

## 7. Databases

**Know:** SQL vs NoSQL (key-value, document, wide-column, graph) · ACID · isolation levels and anomalies · indexes (B-tree, LSM, hash, inverted) · WAL · MVCC · time-series and vector databases · full-text search.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | B-tree node split: which key is promoted, what goes left and right. | 🟡 | How B-tree indexes grow. |
| [ ] | Inverted index with TF-IDF ranking. | 🟡 | How search engines rank. |
| [ ] | Positional index phrase queries ("new york"). | 🟡 | Phrase search. |
| [ ] | Top-k nearest vectors by cosine similarity. | 🟡 | Vector DB basics. |
| [ ] | Delta-of-delta encoding of time-series timestamps. | 🟡 | Time-series compression (Gorilla). |
| [ ] | Crash recovery from a WAL: which transactions to redo and which to undo. | 🟡 | Durability. |
| [ ] | Merge two sorted SSTables (newest wins, drop tombstones). | 🔴 | LSM compaction (two pointers). |
| [ ] | Merge k SSTables. | 🔴 | K-way merge in storage engines. |
| [ ] | MVCC: is a row version visible to a snapshot? | 🔴 | Snapshot isolation. |
| [ ] | Conflict-serializability check with a precedence graph (cycle = not serializable). | 🔴 | Isolation theory as a graph problem. |
| [ ] | Versioned KV store with TTL and compare-and-set. | 🔴 | Optimistic concurrency. |
| [ ] | Point-in-time recovery: replay WAL from a checkpoint up to time T. | 🔴 | Backups and PITR. |

## 8. Database Scaling Techniques

**Know:** replication (leader-follower, multi-leader, leaderless) and lag · read replicas · sharding (hash, range, directory) and resharding · connection pooling · denormalisation · materialized views · query planning, composite and covering indexes · compression.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Run-length encoding. | 🟢 | Columnar compression basics. |
| [ ] | Dictionary encoding for a low-cardinality column. | 🟡 | How column stores shrink data. |
| [ ] | Can a query use a composite index (leftmost-prefix rule)? | 🟡 | Index design. |
| [ ] | Hash-shard key distribution and hottest-shard load. | 🟡 | Skew and hot partitions. |
| [ ] | Count keys that move when resharding from N to M shards (mod vs consistent hashing). | 🟡 | Migration cost. |
| [ ] | Scatter-gather: merge top-k from every shard. | 🟡 | K-way merge across shards. |
| [ ] | Keyset pagination with a compound key `(created_at, id)`. | 🟡 | Fast deep pagination. |
| [ ] | Connection pool with a waiting queue and timeouts. | 🟡 | Pool sizing and fairness. |
| [ ] | Incrementally update a materialized view (count/sum per group) from change events. | 🟡 | Precomputed reads. |
| [ ] | Route reads to a replica only if it has caught up with the session's last write. | 🔴 | Read-your-writes with replicas. |
| [ ] | Split a key range into k contiguous shards minimising the max load. | 🔴 | Range partitioning (binary search on answer). |
| [ ] | Classify a query plan as index seek, scan or covering. | 🔴 | Reading EXPLAIN. |
| [ ] | Pick the cheapest left-deep join order (small n, backtracking). | 🔴 | How query optimisers think. |

## 9. Storage Systems

**Know:** block vs file vs object storage · HDFS/GFS design · replication vs erasure coding · S3 multipart upload and versioning · blob + metadata separation.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Rack-aware replica placement (no two replicas on one rack). | 🟡 | HDFS placement policy. |
| [ ] | Recover one lost block from XOR parity. | 🟡 | RAID/erasure coding basics. |
| [ ] | For a (k data + m parity) stripe, report readable / degraded / lost and storage overhead. | 🟡 | Erasure coding vs 3× replication. |
| [ ] | Multipart upload: parts arrive out of order or retried; complete only when all are present. | 🟡 | Idempotent large uploads. |
| [ ] | Object versioning with delete markers. | 🔴 | S3 versioning semantics. |

## 10. Distributed System Concepts

**Know:** failure detection · leader election · distributed locks and fencing · logical clocks (Lamport, vector, hybrid) · gossip · CRDTs · quorums · Raft and Paxos · split brain.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Heartbeat failure detector with timeouts. | 🟢 | Suspecting dead nodes. |
| [ ] | Lamport clock on send/receive. | 🟡 | Ordering without wall clocks. |
| [ ] | Vector clock compare (before / after / concurrent) and update on receive. | 🟡 | Causality. |
| [ ] | Bully-algorithm leader election. | 🟡 | Simple election. |
| [ ] | Elect a leader only on the side of a partition that holds a majority. | 🟡 | Avoiding split brain. |
| [ ] | Reject writes carrying a stale fencing token. | 🟡 | Safe distributed locks. |
| [ ] | Merge G-Counters (and then PN-Counters). | 🟡 | CRDTs and eventual consistency. |
| [ ] | Simulate gossip spread: rounds until every node knows. | 🟡 | O(log n) dissemination. |
| [ ] | Quorum read with read-repair of stale replicas. | 🟡 | Dynamo-style reads. |
| [ ] | Raft commit index from followers' matchIndex. | 🟡 | Replicated logs. |
| [ ] | Raft joint consensus: a decision needs majorities of both old and new configs. | 🟡 | Membership changes. |
| [ ] | Hybrid logical clock update. | 🔴 | Clocks in CockroachDB/Spanner-style systems. |
| [ ] | Lease lock with expiry + fencing tokens. | 🔴 | Locks that survive pauses. |
| [ ] | Operational transform for concurrent inserts/deletes at positions. | 🔴 | Google-Docs-style editing. |
| [ ] | Paxos acceptor (prepare/promise/accept). | 🔴 | Consensus from first principles. |

## 11. Distributed Transactions

**Know:** 2PC and its blocking problem · 3PC · sagas (orchestration vs choreography) and compensation · transactional outbox · idempotency across services · reconciliation.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Decide a 2PC outcome from participant votes and timeouts. | 🟢 | Commit only if all vote yes. |
| [ ] | Outbox relay: pick unpublished events in commit order. | 🟢 | Reliable event publishing. |
| [ ] | 3PC participant state machine. | 🟡 | Non-blocking commit (in theory). |
| [ ] | Show how a partition can make 3PC decide differently on two sides. | 🟡 | Why 3PC isn't used in practice. |
| [ ] | Saga compensation order for the steps completed before a failure. | 🟡 | Undo in reverse. |
| [ ] | Saga retries with a limit before compensating. | 🟡 | Retry vs compensate. |
| [ ] | Outbox checkpoint that only advances past contiguous published events. | 🟡 | Safe checkpoints. |
| [ ] | Outbox retries with backoff and a DLQ. | 🟡 | Failure handling. |
| [ ] | Reconcile transaction outcomes across two services' ledgers. | 🟡 | Detecting drift. |
| [ ] | Consumer that applies outbox events idempotently and in per-aggregate order. | 🔴 | Exactly-once effects. |
| [ ] | Idempotent reservation service driven by saga commands (reserve / confirm / cancel). | 🔴 | Saga participant design. |

## 12. Probabilistic and Spatial Data Structures

**Know:** Bloom filter · Count-Min sketch · HyperLogLog · MinHash/LSH · geohash · quadtree · R-tree.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Bloom filter with k hash functions; measure the false-positive rate. | 🟢 | "Definitely not / maybe" membership. |
| [ ] | Count-Min sketch frequency estimates. | 🟡 | Counting in fixed memory. |
| [ ] | HyperLogLog: estimate distinct count and merge two sketches. | 🟡 | Cardinality at scale. |
| [ ] | Geohash encode/decode. | 🟡 | Proximity as string prefixes. |
| [ ] | Quadtree insert and count points per quadrant. | 🟡 | Adaptive spatial indexing. |
| [ ] | R-tree style bounding-box overlap query. | 🟡 | Rectangle indexes. |
| [ ] | Heavy hitters from a stream with Count-Min + a heap. | 🔴 | Top-k trending. |
| [ ] | Geohash neighbour cells. | 🔴 | "Nearby drivers" edge cases. |
| [ ] | MinHash + LSH candidate pairs for near-duplicate documents. | 🔴 | Similarity search. |

## 13. Microservices

**Know:** monolith vs microservices · service discovery · API gateway and BFF · circuit breaker, bulkhead, timeout, retry · sidecar / service mesh · strangler fig migration.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Circuit breaker (closed → open → half-open). | 🟡 | Failing fast. |
| [ ] | Bulkhead: per-dependency concurrency limits with rejection. | 🟡 | Isolating failures. |
| [ ] | BFF that calls services in parallel and returns partial data with fallbacks. | 🟡 | Graceful degradation. |
| [ ] | Service registry with leases and heartbeats. | 🟡 | Discovery. |
| [ ] | Sidecar log shipper with batching and checkpoints (at-least-once). | 🟡 | Sidecar pattern. |
| [ ] | Strangler fig router: sticky hash-based percentage rollout to the new service. | 🟡 | Incremental migration. |

## 14. Big Data Processing

**Know:** batch vs stream · MapReduce · Spark · Kafka Streams/Flink · windows (tumbling, sliding, session) · watermarks and late data · ETL vs ELT · data lake / lakehouse.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | ETL pipeline: extract → transform (filter/map) → load, with bad-row handling. | 🟢 | Pipeline stages. |
| [ ] | MapReduce word count (map, shuffle, reduce). | 🟢 | The MapReduce model. |
| [ ] | Detect reducer skew from key distribution. | 🟡 | Why one reducer takes forever. |
| [ ] | Tumbling-window aggregation. | 🟡 | Fixed windows. |
| [ ] | Session windows with an inactivity gap. | 🟡 | User sessions. |
| [ ] | Stream dedup with a TTL'd seen-set. | 🟡 | Bounded-memory dedup. |
| [ ] | Replay CDC into a materialized view idempotently. | 🟡 | Rebuilding read models. |
| [ ] | Compact adjacent small files into target-size files. | 🟡 | Small-files problem. |
| [ ] | Optimistic lakehouse commits (retry on version conflict). | 🔴 | Delta/Iceberg commit protocol. |

## 15. Deployment Patterns

**Know:** rolling · blue-green · canary · feature flags · rollbacks · infrastructure as code.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Decide promote/rollback for a canary from error rate and latency vs baseline. | 🟢 | Canary analysis. |
| [ ] | Sticky feature-flag bucketing by hashing user ID. | 🟢 | Consistent percentage rollouts. |
| [ ] | Ordered feature-flag rules (allow-list → attribute rules → percentage). | 🟡 | Flag rule engines. |
| [ ] | Canary health over sliding windows (must stay healthy N windows). | 🟡 | Avoiding noisy decisions. |
| [ ] | Validate a blue-green cutover trace (no traffic to an unhealthy colour). | 🟡 | Safe traffic switching. |
| [ ] | Validate a rolling deployment against max-unavailable / max-surge. | 🟡 | Kubernetes rollout rules. |

## 16. Observability

**Know:** logs, metrics, traces · RED and USE methods · SLI/SLO/SLA and error budgets · percentiles vs averages · cardinality · alerting and dedup · sampling.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Check that a correlation ID propagates through every hop of a request log. | 🟢 | Context propagation. |
| [ ] | Nearest-rank p50/p95/p99 latency. | 🟡 | Why averages lie. |
| [ ] | Aggregate histogram buckets across instances and estimate a quantile. | 🟡 | Prometheus histograms. |
| [ ] | Counter rate across process restarts (counter resets). | 🟡 | `rate()` semantics. |
| [ ] | Alert that fires only if a condition holds for a duration ("for: 5m"). | 🟡 | Flappy-alert prevention. |
| [ ] | Alert dedup and grouping. | 🟡 | Paging hygiene. |
| [ ] | Cap metric label cardinality. | 🟡 | Keeping metrics affordable. |
| [ ] | Log pipeline with bounded buffer and backpressure/drop policy. | 🟡 | Overload behaviour. |
| [ ] | Detect structured-log schema drift. | 🟡 | Data quality. |
| [ ] | Redact sensitive fields in nested JSON logs. | 🟡 | Privacy. |
| [ ] | Build a service dependency map from spans. | 🟡 | Tracing → architecture. |
| [ ] | Tail-based sampling: keep traces with errors or high latency. | 🟡 | Sampling strategies. |
| [ ] | Exclusive (self) time per span. | 🔴 | Interval arithmetic in traces. |
| [ ] | Critical path of a trace tree. | 🔴 | What to optimise first. |

## 17. Security

**Know:** authN vs authZ · OAuth 2.0 / OIDC · RBAC vs ABAC · encryption in transit and at rest, envelope encryption, KMS · secrets management and rotation · OWASP top 10 · DDoS protection.

| ✓ | Exercise | Tier | What it teaches |
|---|---|---|---|
| [ ] | Effective RBAC permissions with role inheritance (bitmask). | 🟡 | Authorization checks. |
| [ ] | Enforce separation of duty (one user can't hold conflicting roles). | 🟡 | Compliance rules. |
| [ ] | Blast radius of a compromised key in an envelope-encryption key graph. | 🟡 | Key hierarchy design. |
| [ ] | Zero-downtime credential rotation (dual-valid window state machine). | 🟡 | Secret rotation. |

---

# Part 3 — Classic HLD interview problems

For each: do the full 7-step framework. The **Deep dive** column is what interviewers push on.

### 🟢 Easy

| ✓ | System | Key components | Deep dive |
|---|---|---|---|
| [ ] | URL Shortener | ID generator (base62), KV store, cache, redirects | ID generation without collisions; hot links; analytics. |
| [ ] | Pastebin | Blob store, metadata DB, CDN, expiry job | Large objects; TTL cleanup. |
| [ ] | Rate Limiter (distributed) | Gateway middleware, Redis, Lua/atomic ops | Algorithm choice; race conditions across nodes. |
| [ ] | Key-Value Store (single region) | Consistent hashing, replication, quorums | N/R/W tuning; hinted handoff. |
| [ ] | Notification Service | Queue, workers per channel, templates, preferences | Retries, dedup, provider failover. |
| [ ] | Unique ID Generator | Snowflake (time + machine + sequence) | Clock skew; ordering. |

### 🟡 Medium

| ✓ | System | Key components | Deep dive |
|---|---|---|---|
| [ ] | News Feed (Twitter/Instagram) | Post service, fan-out workers, feed cache, graph | Push vs pull fan-out; celebrities. |
| [ ] | Chat (WhatsApp/Slack) | WebSocket gateways, message store, presence, push | Delivery/read receipts; ordering; offline sync. |
| [ ] | Search Autocomplete | Trie / prefix index, aggregation pipeline, cache | Top-k per prefix; freshness. |
| [ ] | Web Crawler | URL frontier, fetchers, dedup (Bloom), parser, politeness | Politeness per host; dedup; traps. |
| [ ] | Distributed Cache | Sharding, replication, eviction, client library | Hot keys; stampede; consistency with DB. |
| [ ] | Distributed Message Queue (Kafka-like) | Brokers, partitions, replication, consumer groups | Ordering; durability; rebalancing. |
| [ ] | Distributed Job Scheduler | Scheduler, DB of jobs, workers, leases | Exactly-once execution; time zones; retries. |
| [ ] | Proximity Service (Yelp) | Geo index (geohash/quadtree), business DB, cache | Radius search; dense areas. |
| [ ] | Ticketmaster / Booking | Inventory, seat holds with TTL, payments | No double booking; flash-sale traffic. |
| [ ] | Metrics & Monitoring (Prometheus-like) | Collectors, time-series DB, query, alerting | Write volume; downsampling; cardinality. |
| [ ] | Payment System | Payment service, PSP adapters, ledger, reconciliation | Idempotency; double-entry ledger; retries. |
| [ ] | File Sync (Dropbox/Google Drive) | Chunking, metadata DB, blob store, sync service | Delta sync; conflict resolution. |

### 🔴 Hard

| ✓ | System | Key components | Deep dive |
|---|---|---|---|
| [ ] | Video Streaming (YouTube/Netflix) | Upload, transcoding pipeline, CDN, metadata | Adaptive bitrate; CDN strategy; view counts. |
| [ ] | Ride Hailing (Uber) | Location ingest, geo index, matching, trip state | Real-time matching; surge; location write volume. |
| [ ] | Google Docs | OT/CRDT service, WebSockets, document store | Concurrent edits; cursors; offline. |
| [ ] | Stock Exchange | Gateway, sequencer, matching engine, market data | Latency; determinism; fairness. |
| [ ] | Distributed Database (Spanner/Dynamo-like) | Partitioning, replication, consensus, transactions | Consistency model; clocks; rebalancing. |
| [ ] | Ad Click Aggregation | Stream ingestion, windowed aggregation, OLAP store | Exactly-once counting; late events; reconciliation. |
| [ ] | Top-K / Trending | Stream, Count-Min + heap, time windows | Approximation vs exactness; sliding windows. |
| [ ] | Global Email Service (Gmail) | SMTP ingress, storage, search index, spam | Storage at scale; search; deliverability. |
| [ ] | Online Multiplayer Game / Leaderboard | Game servers, sorted sets, matchmaking | Real-time leaderboard at scale; cheating. |
| [ ] | Digital Wallet / Bank Transfers | Ledger, sagas/outbox, event sourcing | Correctness under failure; audit. |

---

# Part 4 — Suggested study order

| Week | Focus | Do |
|---|---|---|
| 1 | Framework + Core Concepts + Networking | Part 1, sections 1–2. Code every 🟢. |
| 2 | Load balancing, APIs, Caching | Sections 3, 4, 6. Then design URL Shortener + Rate Limiter end to end. |
| 3 | Messaging + Databases | Sections 5, 7. Design Notification Service and News Feed. |
| 4 | Scaling data + Storage | Sections 8–9. Design Distributed Cache, File Sync, Web Crawler. |
| 5 | Distributed systems + transactions | Sections 10–11. Design KV Store, Payment System, Ticketmaster. |
| 6 | Data structures, microservices, big data | Sections 12–14. Design Proximity Service, Ad Click Aggregation. |
| 7 | Deployment, observability, security | Sections 15–17. Design Metrics & Monitoring. |
| 8+ | Hard systems + mocks | Part 3 🔴, 45 min each, out loud. Score yourself on requirements · estimation · design · deep dive · trade-offs. |
