# Data Structures, Algorithms & Computer Science — the complete roadmap

This is the deep-understanding companion to [dsa.md](dsa.md) (study order + 300 problems), [ml-algo.md](ml-algo.md) and [AI.md](AI.md).

The idea is the same as in ML and AI. **You don't memorise thousands of problems. You learn a few dozen data structures and patterns, understand *why* they work, recognise which one a problem needs, and combine them.**

| Real problem | Data structure / pattern |
|---|---|
| "Have I seen this before?" in O(1) | Hash Set |
| Autocomplete a search box | Trie (+ heap for top-k) |
| Longest substring without repeats | Sliding Window + Hash Map |
| Next greater element / stock span | Monotonic Stack |
| Smallest capacity that ships in D days | Binary Search on the Answer |
| Task order with dependencies (build systems) | Topological Sort |
| Cheapest route between cities | Dijkstra (heap) |
| Are these two users in the same network? | Union-Find |
| Sum over any range with point updates | Fenwick / Segment Tree |
| Cache with eviction | Hash Map + Doubly Linked List (LRU) |
| Count distinct visitors over billions of events | HyperLogLog |
| Database index on `created_at` | B+ Tree |
| Write-heavy key-value store | LSM Tree |
| Minimum edits between two strings (diff) | Dynamic Programming (Edit Distance / LCS) |

> **Legend:** ★ marks **deep-level** material that goes beyond interview coding: internals, proofs, production implementations, or advanced topics. Learn the unmarked items first, then come back for the ★ items.

---

## Contents

1. [The landscape](#1-the-landscape)
2. [Foundations: complexity, memory and correctness](#2-foundations-complexity-memory-and-correctness)
3. [Data structure families (D1–D16)](#3-data-structure-families)
4. [Algorithmic pattern families (P1–P28)](#4-algorithmic-pattern-families)
5. [Algorithm design paradigms and proof techniques](#5-algorithm-design-paradigms-and-proof-techniques)
6. [Data structures inside real systems ★](#6-data-structures-inside-real-systems-)
7. [Computer science fundamentals (CS1–CS9)](#7-computer-science-fundamentals)
8. [Software development and engineering (SE1–SE10)](#8-software-development-and-engineering)
9. [Recommended learning sequence](#9-recommended-learning-sequence)
10. [How to recognise which pattern to use](#10-how-to-recognise-which-pattern-to-use)
11. [How to study a topic deeply](#11-how-to-study-a-topic-deeply)
12. [Interview method and common mistakes](#12-interview-method-and-common-mistakes)
13. [Where to practise in this repo](#13-where-to-practise-in-this-repo)
14. [Progress checklist](#14-progress-checklist)

---

## 1. The landscape

```
                     Discrete maths + logic + probability
                                     │
                    Models of computation and complexity
                                     │
            ┌────────────────────────┴────────────────────────┐
     Data structures                                     Algorithms
  (how data is organised)                       (how problems are solved)
            └────────────────────────┬────────────────────────┘
                          Problem-solving patterns
                                     │
        ┌───────────────┬────────────┼─────────────┬──────────────┐
   Architecture        OS        Networking     Databases     Compilers
        └───────────────┴────────────┼─────────────┴──────────────┘
                           Distributed systems
                                     │
               Software engineering: design, testing, delivery
                                     │
                    Production systems (LLD → HLD → ops)
```

| Layer | Core question | Where DSA shows up |
|---|---|---|
| Data structures | How do I store data so the operations I need are cheap? | Everything |
| Algorithms | What steps solve the problem, and how fast? | Everything |
| Architecture | Why is the same O(n) loop 10× faster on an array than a linked list? | Cache lines, locality |
| Operating systems | How do processes share CPU, memory and files? | Run queues (trees/heaps), page tables (radix trees), LRU |
| Networking | How do bytes cross the world reliably? | Routing tables (tries), shortest paths, sliding windows |
| Databases | How do I store, index and query data durably? | B+ trees, LSM trees, hash joins, external sort |
| Compilers | How does source code become machine code? | ASTs, graphs, DAGs, register allocation (graph colouring) |
| Distributed systems | How do many machines agree and scale? | Consistent hashing, Merkle trees, vector clocks, CRDTs |
| Software engineering | How do teams build correct, maintainable systems? | Choosing the right abstraction |

---

## 2. Foundations: complexity, memory and correctness

### 2A. Asymptotic analysis

| Concept | What it means |
|---|---|
| Big-O / Ω / Θ | Upper / lower / tight bound on growth |
| ★ little-o / little-ω | Strictly smaller / larger growth |
| Best / average / worst case | Depends on the input distribution |
| Amortised analysis | Average cost per operation over a **worst-case sequence** (dynamic array append = O(1)) |
| ★ Aggregate / accounting / potential methods | The three ways to prove amortised bounds |
| Expected (randomised) time | Average over the algorithm's own randomness (quickselect, treap) |
| Space complexity | Extra memory, **including the recursion stack** |
| Output-sensitive complexity | Depends on the answer size (report all k matches: O(n + k)) |
| Recurrences | T(n) = aT(n/b) + f(n) |
| Master Theorem | Solves divide-and-conquer recurrences |
| ★ Akra–Bazzi | Unequal splits |
| ★ Recursion tree / substitution method | Solving recurrences by hand |
| ★ Lower bounds | Comparison sorting Ω(n log n), element distinctness, adversary arguments |

**Growth order to memorise:** O(1) < O(α(n)) < O(log n) < O(√n) < O(n) < O(n log n) < O(n²) < O(n³) < O(2ⁿ) < O(n!)

### 2B. The machine model (★ why Big-O isn't the whole story)

| Concept | Why it matters |
|---|---|
| RAM model | The model Big-O assumes: every memory access costs the same |
| ★ Memory hierarchy | Registers ~0.3 ns, L1 ~1 ns, L2 ~4 ns, L3 ~15 ns, RAM ~100 ns, SSD ~100 µs, network round-trip ~0.5–150 ms |
| ★ Cache lines (64 bytes) and spatial locality | Arrays beat linked lists and trees in practice |
| ★ Temporal locality | Recently used data is likely in cache |
| ★ Branch prediction | Sorted data can make loops faster; branchless code |
| ★ External-memory (I/O) model | Count block transfers B, not operations; this is why databases use B-trees |
| ★ Cache-oblivious algorithms | Good on every cache level without knowing sizes (van Emde Boas layout) |
| ★ Word-RAM, integer sorting | Radix sort beats Ω(n log n) because it doesn't compare |
| Integer overflow | `mid = lo + (hi - lo) / 2`; use `long` for products and sums |
| ★ Floating point (IEEE 754) | 0.1 + 0.2 ≠ 0.3; compare with epsilon, or use integers/BigDecimal for money |

### 2C. Correctness

| Technique | Use it to |
|---|---|
| Loop invariants | Prove a loop correct (initialisation, maintenance, termination) |
| Mathematical induction | Prove recursive algorithms correct |
| ★ Strong induction / structural induction | Trees, recursive data |
| Proof by contradiction | Greedy choices, lower bounds |
| ★ Exchange argument | Greedy correctness: swap the optimal solution towards yours |
| ★ Cut / cycle property | MST correctness |
| Optimal substructure + overlapping subproblems | When DP applies |
| ★ Termination via a decreasing measure | Every loop/recursion has a quantity that strictly decreases |
| Edge-case reasoning | Empty, single element, duplicates, negatives, overflow, cycles, disconnected |

### 2D. Recursion fundamentals

Call stack and stack frames · base case and recursive case · recursion tree · head vs tail recursion · ★ tail-call optimisation (not guaranteed in Java/JS) · converting recursion to iteration with an explicit stack · stack-overflow limits (~10⁴ frames by default in Java, ~10⁴ in Node.js) · memoisation.

---

## 3. Data structure families

For each structure, learn four things: **operations + complexity, how it's implemented, when to use it, and how real libraries implement it.**

### D1 — Arrays and Dynamic Arrays

| Operation | Static array | Dynamic array |
|---|---|---|
| Access by index | O(1) | O(1) |
| Append | — | O(1) amortised (grow ×1.5 or ×2) |
| Insert/delete at position | O(n) | O(n) |
| Search (unsorted / sorted) | O(n) / O(log n) | O(n) / O(log n) |

| Concept | Notes |
|---|---|
| Contiguous memory, row-major vs column-major | Why `grid[i][j]` loops should iterate j inside |
| Dynamic array growth | Java `ArrayList` ×1.5, C++ `vector` ×2 (GCC), Python `list` ~×1.125 |
| 2-D arrays / matrices | Grid traversal, directions arrays, rotation, spiral order |
| ★ Jagged arrays | Java `int[][]` is an array of arrays (not contiguous) |
| Circular buffer | Fixed array + head/tail mod capacity (Java `ArrayDeque`) |
| ★ Bit arrays / bitsets | 64 booleans per word (Java `BitSet`) |
| ★ Gap buffer, Rope, Piece table | Text-editor structures (VS Code uses a piece tree) |
| ★ JS arrays in V8 | "Elements kinds": packed SMI → double → generic; holes de-optimise |

### D2 — Strings

| Concept | Notes |
|---|---|
| Immutability | Java/JS strings are immutable: `s += c` in a loop is O(n²) |
| String builders | `StringBuilder` / array join: O(n) total |
| Character encodings | ASCII, ★ UTF-8 (variable length), ★ UTF-16 (Java/JS `char` is a UTF-16 code unit, so emojis take 2) |
| Frequency arrays | `int[26]` / `int[128]` instead of a hash map |
| Interning / string pool | Java `String.intern()`, literal pooling |
| ★ Hashing strings | Polynomial rolling hash (Rabin-Karp) |
| ★ Suffix structures | Suffix array, LCP array, suffix automaton, suffix tree |

### D3 — Linked Lists

| Variant | Notes |
|---|---|
| Singly linked list | O(1) insert after a known node; O(n) access |
| Doubly linked list | O(1) removal given the node (LRU cache) |
| Circular linked list | Round-robin scheduling, Josephus |
| Sentinel / dummy nodes | Remove head special cases |
| ★ Skip list | Probabilistic levels: expected O(log n) search (Redis sorted sets, Java `ConcurrentSkipListMap`) |
| ★ XOR linked list, unrolled linked list | Memory/cache-friendly variants |
| ★ Intrusive lists | Node pointers live inside the object (Linux kernel `list_head`) |

Why linked lists lose in practice: every node is a cache miss, plus per-node object overhead (~16+ bytes header in Java).

### D4 — Stacks, Queues and Deques

| Structure | Operations | Implementation |
|---|---|---|
| Stack (LIFO) | push / pop / peek O(1) | Array (Java `ArrayDeque`, **not** legacy `Stack`) |
| Queue (FIFO) | offer / poll O(1) | Circular array or linked list |
| Deque | Both ends O(1) | Circular array |
| Monotonic Stack | Next greater/smaller in O(n) total | Stack kept sorted |
| Monotonic Deque | Sliding-window max/min in O(n) total | Deque kept sorted |
| Min Stack | O(1) getMin | Pairs (value, current min) |
| ★ Queue with two stacks | O(1) amortised | Functional queues |
| ★ Lock-free queues, ring buffers | Michael–Scott queue, LMAX Disruptor | Concurrency |
| ★ Blocking / bounded queues | Producer–consumer backpressure | Java `ArrayBlockingQueue`, RabbitMQ queues |

### D5 — Hash Tables

| Operation | Average | Worst |
|---|---|---|
| Insert / lookup / delete | O(1) | O(n) (★ O(log n) per bucket in Java 8+ when treeified) |

| Concept | Notes |
|---|---|
| Hash function | Deterministic, fast, spreads keys uniformly |
| `equals()` / `hashCode()` contract | Equal objects must have equal hashes; never mutate a key |
| Load factor and resizing | Java `HashMap`: 0.75, capacity power of 2, rehash doubles |
| Separate chaining | Buckets hold lists (Java `HashMap`) |
| Open addressing | Linear / quadratic probing, double hashing (Python `dict`) |
| ★ Robin Hood hashing, Swiss tables | Modern high-performance tables (Rust `HashMap`, Abseil) |
| ★ Cuckoo hashing | Worst-case O(1) lookup with two tables |
| ★ Java 8 treeification | Bucket becomes a red-black tree beyond 8 entries (when capacity ≥ 64) |
| ★ Hash flooding / HashDoS | Attacker-chosen collisions; defended by randomised seeds (SipHash) |
| Ordered hash maps | Java `LinkedHashMap` (★ LRU via `accessOrder` + `removeEldestEntry`), JS `Map` keeps insertion order |
| Hash Set / Multiset / Counter | Membership and frequency counting |
| ★ Consistent hashing | Distribute keys across servers with minimal remapping |
| ★ Perfect / minimal perfect hashing | Static key sets with no collisions |

### D6 — Trees (general and binary)

| Concept | Notes |
|---|---|
| Terminology | Root, leaf, height, depth, degree, subtree, ancestor |
| Binary tree types | Full, complete, perfect, balanced, degenerate (skewed) |
| Traversals | Preorder, inorder, postorder (DFS); level order (BFS) |
| ★ Iterative traversals | Explicit stack; ★ Morris traversal (O(1) space) |
| Representations | Node pointers; array (heap-style, children 2i+1, 2i+2); parent array; adjacency list |
| Serialisation | Preorder with null markers, level order |
| Construction | From preorder + inorder, postorder + inorder |
| Lowest Common Ancestor | Recursive; ★ binary lifting O(log n); ★ Euler tour + RMQ O(1) |
| N-ary trees | File systems, DOM, org charts |
| ★ Expression trees / ASTs | Compilers, calculators |
| ★ Tree diameter, centre, centroid | Two BFS passes; centroid decomposition |

### D7 — Binary Search Trees and Balanced Trees

| Tree | Guarantee | Used in |
|---|---|---|
| BST (unbalanced) | O(h), worst O(n) | Teaching |
| AVL tree | Height ≤ 1.44 log n; strict balance, faster lookups | In-memory indexes |
| Red-black tree | Height ≤ 2 log n; fewer rotations on update | Java `TreeMap`/`TreeSet`, C++ `std::map`, ★ Linux scheduler run queue, epoll |
| ★ Treap | BST by key + heap by random priority; expected O(log n) | Competitive programming, implicit treaps |
| ★ Splay tree | Amortised O(log n); recently used nodes move to the root | Caches, ropes |
| ★ Scapegoat, AA, weight-balanced trees | Alternative balancing schemes | Functional languages |
| B-tree / ★ B+ tree | Wide nodes, O(log_B n) disk reads; B+ keeps data in linked leaves | Databases, file systems |
| ★ Order-statistic tree | k-th smallest, rank in O(log n) | Augmented trees |
| ★ Interval tree | All intervals overlapping a point/range | Calendars, genomics |
| ★ Augmented trees in general | Store subtree size/sum/max at each node | Range queries |

Operations to master: insert, delete (three cases), search, floor/ceiling, predecessor/successor, k-th smallest, range query, validate BST, ★ rotations.

### D8 — Heaps and Priority Queues

| Operation | Binary heap |
|---|---|
| peek | O(1) |
| push / pop | O(log n) |
| build heap (heapify) | **O(n)**, not O(n log n) |
| decrease-key | O(log n) with an index map |

| Concept | Notes |
|---|---|
| Min-heap / max-heap | Array-based complete binary tree |
| Sift up / sift down | The two core operations |
| Heap sort | O(n log n), in place, not stable |
| Top-K | Heap of size k: O(n log k) |
| Two heaps | Running median |
| K-way merge | Heap of k list heads |
| Indexed priority queue | Decrease-key for Dijkstra/Prim |
| ★ d-ary heap | Shallower; better cache behaviour |
| ★ Binomial, Fibonacci, pairing heaps | Faster meld/decrease-key (Fibonacci: O(1) amortised decrease-key) |
| ★ Lazy deletion | Mark-and-skip instead of removing from the middle |
| ★ Timer wheels / hierarchical timing wheels | O(1) timers (Kafka, Netty, Linux) |

Java `PriorityQueue` is a binary min-heap; `remove(Object)` is O(n).

### D9 — Tries and String Trees

| Structure | What it does |
|---|---|
| Trie (prefix tree) | Insert/search/prefix in O(L) |
| Array children vs hash-map children | Speed vs memory trade-off |
| Bitwise (binary) trie | Maximum XOR pair, XOR queries |
| ★ Compressed trie / radix tree / Patricia trie | Merges single-child chains (Linux page cache, routers, HTTP routers) |
| ★ Ternary search tree | Memory-efficient trie |
| ★ Aho–Corasick | Trie + failure links: match many patterns at once |
| ★ Suffix trie / suffix tree | All substrings; Ukkonen O(n) construction |
| ★ DAWG / suffix automaton | Compact automaton over all substrings |

### D10 — Graphs

| Representation | Space | Edge check | Iterate neighbours | Use when |
|---|---|---|---|---|
| Adjacency list | O(V + E) | O(deg) | O(deg) | Sparse graphs (most cases) |
| Adjacency matrix | O(V²) | O(1) | O(V) | Dense graphs, Floyd–Warshall |
| Edge list | O(E) | O(E) | O(E) | Kruskal, Bellman–Ford |
| Implicit graph | O(1) | — | Generated on the fly | Grids, state spaces, word ladders |
| ★ CSR (compressed sparse row) | O(V + E) | O(log deg) | O(deg), cache-friendly | Large static graphs |

Graph types: directed/undirected, weighted/unweighted, cyclic/acyclic (DAG), connected/disconnected, bipartite, trees and forests, multigraphs, ★ planar, ★ functional graphs (out-degree 1), ★ hypergraphs.

### D11 — Disjoint Set Union (Union-Find)

| Concept | Notes |
|---|---|
| find / union | Near O(1): O(α(n)) amortised with both optimisations |
| Path compression | Point nodes straight at the root |
| Union by rank / size | Attach the smaller tree under the larger |
| Component count and sizes | Maintained during unions |
| ★ Weighted / potential DSU | Store offsets to the parent (equations, parity) |
| ★ DSU with rollback | Undo unions (offline dynamic connectivity) |
| ★ Proof sketch for α(n) | Inverse Ackermann; ≤ 4 for any practical n |

Uses: connected components, Kruskal's MST, cycle detection in undirected graphs, accounts merge, percolation, image segmentation.

### D12 — Range-Query Structures

| Structure | Build | Query | Update | Best for |
|---|---|---|---|---|
| Prefix sum array | O(n) | O(1) | O(n) | Static range sums |
| 2-D prefix sum | O(nm) | O(1) | O(nm) | Static submatrix sums |
| Difference array | O(n) | — | O(1) range add (apply at end) | Many range updates, one read |
| Sparse table | O(n log n) | **O(1)** min/max/gcd | — | Static idempotent queries |
| Fenwick tree (BIT) | O(n) | O(log n) prefix | O(log n) point | Prefix sums, inversion counts |
| Segment tree | O(n) | O(log n) | O(log n) | Any associative op (sum, min, gcd, custom merge) |
| Segment tree + lazy propagation | O(n) | O(log n) | O(log n) range | Range update + range query |
| ★ Sqrt decomposition / Mo's algorithm | O(n) | O(√n) | O(√n) | Offline queries, awkward ops |
| ★ Persistent segment tree | O(n log n) | O(log n) | O(log n), new version | Queries on past versions, k-th in range |
| ★ Merge sort tree, wavelet tree | O(n log n) | O(log² n) / O(log n) | — | Order statistics in ranges |
| ★ 2-D BIT / segment tree of segment trees | — | O(log² n) | O(log² n) | 2-D dynamic queries |

### D13 — Probabilistic and Streaming Structures ★

| Structure | What it does | Used in |
|---|---|---|
| Bloom filter | "Definitely not / probably yes" membership, no false negatives | DB SSTable lookups, caches, CDNs |
| Counting Bloom / Cuckoo filter | Supports deletion | Networking, caches |
| Count-Min Sketch | Approximate frequencies in sublinear space | Heavy hitters, rate limiting |
| HyperLogLog | Distinct count with ~1% error in ~12 KB | Redis `PFCOUNT`, analytics |
| MinHash / LSH | Approximate set similarity / near-duplicate detection | Dedup, recommendations |
| Reservoir sampling | Uniform k samples from a stream of unknown length | Logging, sampling |
| t-digest / KLL sketch | Approximate quantiles (p99 latency) | Monitoring |
| Skip list | Probabilistic balanced ordered structure | Redis, LevelDB memtable |

### D14 — Persistent, Immutable and Functional Structures ★

Path copying · fat nodes · persistent arrays · Hash Array Mapped Tries (HAMT: Clojure/Scala maps, Immutable.js) · Okasaki's purely functional queues · zippers · structural sharing (React state, Git objects) · copy-on-write.

### D15 — Concurrent Data Structures ★

| Structure | Idea | Example |
|---|---|---|
| Lock striping / fine-grained locks | Lock per bucket/segment | Old `ConcurrentHashMap` |
| CAS-based (lock-free) | Compare-and-swap retries | `ConcurrentHashMap` (Java 8+), `AtomicLong` |
| Lock-free stack/queue | Treiber stack, Michael–Scott queue | `ConcurrentLinkedQueue` |
| Concurrent skip list | Lock-free ordered map | `ConcurrentSkipListMap` |
| Copy-on-write collections | Cheap reads, expensive writes | `CopyOnWriteArrayList` |
| Ring buffer with sequences | Single-writer principle, no locks | LMAX Disruptor |
| ★ ABA problem, memory ordering, false sharing | What makes lock-free code hard | Padding, versioned pointers |
| ★ Read-Copy-Update (RCU) | Readers never block | Linux kernel |

### D16 — External-Memory and Storage Structures ★

| Structure | What it does | Used in |
|---|---|---|
| B+ tree | Read-optimised ordered index; high fan-out | PostgreSQL, MySQL InnoDB, SQLite |
| LSM tree | Write-optimised: memtable → sorted SSTables → compaction | RocksDB, Cassandra, LevelDB, ScyllaDB |
| Write-ahead log (WAL) | Append-only durability log | Every database, Kafka (log as the data structure) |
| Hash index | O(1) point lookups on disk | Bitcask, Postgres hash index |
| Inverted index | term → posting list | Elasticsearch/Lucene, Postgres GIN |
| R-tree / quadtree / geohash | Spatial indexes | PostGIS, maps, ride-hailing |
| Bitmap index / roaring bitmaps | Compressed sets of integers | Analytics engines, Lucene |
| Columnar storage | Column-at-a-time layout + compression | Parquet, ClickHouse, Redshift |
| Merkle tree | Hash tree for verifying/comparing data | Git, Cassandra anti-entropy, blockchains |
| ★ Fractal tree / Bε-tree | Buffered B-tree: fast writes and reads | TokuDB |

---

## 4. Algorithmic pattern families

Each pattern: the **signal** in the problem, the **core idea**, and the typical complexity.

### P1 — Hashing and Frequency Counting

| Variant | Signal | Idea |
|---|---|---|
| Lookup / complement | "pair with sum", "seen before" | Store what you need to find (Two Sum) |
| Frequency map | anagrams, majority, duplicates | Count, then compare counts |
| Canonical key grouping | group anagrams/isomorphic strings | Map items to a normalised key (sorted string, count signature) |
| Prefix sum + hash map | "subarray sum equals k", count subarrays | Count earlier prefix sums: `sum - k` |
| Index map | first/last occurrence, distances | Value → index |
| ★ Rolling hash | substring equality in O(1) | Polynomial hash with modulus (watch collisions; use double hashing) |
| ★ Boyer–Moore majority vote | majority in O(1) space | Cancel out pairs |

### P2 — Two Pointers

| Variant | Signal | Example |
|---|---|---|
| Opposite ends | sorted array, pair/triplet, palindrome | Two Sum II, 3Sum, Container With Most Water |
| Same direction (read/write) | in-place filter/compact | Remove duplicates, move zeroes |
| Fast and slow | cycle, middle, k-th from end | Floyd cycle detection, find duplicate number |
| Two sequences | merge, intersection, subsequence check | Merge sorted arrays, is-subsequence |
| Partitioning | three-way split | Dutch National Flag, sort colours |
| ★ Why it works | Each step provably discards candidates that can't be the answer | Pointer moves are monotonic → O(n) |

### P3 — Sliding Window

| Variant | Signal | Idea |
|---|---|---|
| Fixed size k | "every window of size k" | Add right, remove left |
| Variable: longest valid | "longest substring with at most …" | Expand right; shrink left while invalid |
| Variable: shortest valid | "minimum window containing …" | Expand until valid; shrink while still valid |
| Count subarrays | "number of subarrays with at most K" | `atMost(K) − atMost(K−1)` trick |
| Window + monotonic deque | window max/min | Deque of indices |
| ★ When it fails | Negative numbers break "shrinking reduces the sum" monotonicity | Use prefix sums + hash map/deque instead |

Template (variable, longest):
```java
int best = 0;
for (int left = 0, right = 0; right < n; right++) {
    add(a[right]);
    while (!valid()) remove(a[left++]);
    best = Math.max(best, right - left + 1);
}
```

### P4 — Prefix Sums and Difference Arrays

1-D prefix sum · 2-D prefix sum (inclusion–exclusion) · prefix XOR · prefix counts per character · prefix product (product except self) · difference array for range updates · 2-D difference array · ★ prefix sums modulo k (divisible subarrays) · ★ prefix min/max from both sides (trapping rain water).

### P5 — Sorting

| Algorithm | Time (avg / worst) | Space | Stable | Notes |
|---|---|---|---|---|
| Bubble / Selection / Insertion | O(n²) | O(1) | B, I: yes | Insertion is fast for small or nearly sorted input |
| Merge sort | O(n log n) / O(n log n) | O(n) | Yes | External sorting, linked lists, inversion count |
| Quick sort | O(n log n) / O(n²) | O(log n) | No | Fastest in practice; random pivot |
| Heap sort | O(n log n) / O(n log n) | O(1) | No | Guaranteed bound, poor cache use |
| Counting sort | O(n + k) | O(k) | Yes | Small integer ranges |
| Radix sort | O(d(n + b)) | O(n + b) | Yes | Integers, fixed-length strings |
| Bucket sort | O(n) avg | O(n) | Yes | Uniformly distributed data |
| ★ Timsort | O(n log n), O(n) on runs | O(n) | Yes | Python, Java objects, V8 `Array.prototype.sort` |
| ★ Dual-pivot quicksort | O(n log n) | O(log n) | No | Java primitive arrays |
| ★ Introsort / pdqsort | O(n log n) worst | O(log n) | No | C++ `std::sort` / Rust, Go |
| ★ External merge sort | O(n log n) I/O-aware | Disk | Yes | Sorting data larger than RAM |

Related patterns: custom comparators (★ must be transitive and consistent, or Timsort throws), sort + sweep, sort + two pointers, sort by one key then greedy, cyclic sort (values 1..n), counting inversions, ★ stable sort for multi-key ordering, ★ partial sort / nth_element.

### P6 — Binary Search

| Variant | Signal |
|---|---|
| Exact match | sorted array |
| Lower / upper bound | first ≥ x, first > x, insert position |
| First/last true (predicate search) | monotone yes/no condition |
| Rotated sorted array | one half is always sorted |
| Search on the answer | "minimise the maximum", "smallest capacity/speed/days" |
| Peak finding | compare with the neighbour |
| 2-D matrix search | flatten index, or staircase from a corner |
| Median of two sorted arrays | partition search on the smaller array |
| ★ Binary search on real numbers | fixed iteration count instead of `lo < hi` |
| ★ Ternary search | unimodal functions |
| ★ Exponential (galloping) search | unbounded/infinite arrays; used inside Timsort |
| ★ Parallel binary search | many offline queries at once |

Universal template ("first index where `ok(i)` is true"):
```java
int lo = 0, hi = n;            // answer in [lo, hi]
while (lo < hi) {
    int mid = lo + (hi - lo) / 2;
    if (ok(mid)) hi = mid; else lo = mid + 1;
}
return lo;
```

### P7 — Monotonic Stack and Monotonic Queue

Next/previous greater or smaller element · stock span · daily temperatures · largest rectangle in a histogram · maximal rectangle · trapping rain water · sum of subarray minimums (contribution technique) · remove k digits / smallest subsequence · sliding window maximum (deque) · ★ shortest subarray with sum ≥ k (deque over prefix sums) · ★ DP optimisation with a monotonic queue.

**Why O(n):** each element is pushed once and popped at most once.

### P8 — Linked List Techniques

Dummy head · reversal (iterative and recursive) · reverse in k-groups · reverse between positions · fast/slow pointers (middle, cycle, cycle start) · merge two/k sorted lists · remove n-th from end · reorder list · palindrome list · intersection of two lists · copy list with random pointer (hash map or interleaving) · add numbers as lists · ★ LRU/LFU cache design · ★ flattening multilevel lists.

### P9 — Recursion, Divide and Conquer

| Pattern | Examples |
|---|---|
| Split → solve → combine | Merge sort, quick sort |
| Reduce problem size | Power(x, n) by squaring, binary search |
| Tree recursion | Height, diameter, balanced check, path sums |
| Counting during merge | Inversion count, reverse pairs, count of smaller numbers after self |
| ★ Closest pair of points | O(n log n) strip argument |
| ★ Karatsuba / Strassen | Faster multiplication of integers / matrices |
| ★ Fast Fourier Transform (FFT / NTT) | Polynomial multiplication in O(n log n) |
| ★ Median of medians | Deterministic O(n) selection |
| Quickselect | Expected O(n) k-th element |

### P10 — Backtracking

| Problem type | Pattern |
|---|---|
| Subsets / power set | Include or exclude each element |
| Permutations | Swap or used[] array |
| Combinations / combination sum | Start index; reuse or not |
| Handling duplicates | Sort + skip `i > start && a[i] == a[i-1]` |
| Partitioning | Palindrome partitioning, restore IP addresses |
| Constraint placement | N-Queens, Sudoku |
| Grid search | Word search (mark/unmark) |
| Generate valid strings | Parentheses, letter combinations |
| ★ Pruning | Sort + break early, bounds, feasibility checks |
| ★ Bitmask state | Faster used-sets for n ≤ 20 |
| ★ Meet in the middle | Split into halves: O(2^(n/2)) |

Template: **choose → explore → un-choose**. Time is usually O(branches^depth × work per leaf).

### P11 — Graph Traversal (BFS / DFS)

| Pattern | Use |
|---|---|
| DFS (recursive/iterative) | Reachability, components, path existence |
| BFS | Shortest path in **unweighted** graphs, level order |
| Multi-source BFS | Rotting oranges, distance to nearest 0, walls and gates |
| Grid as a graph | Islands, flood fill, surrounded regions |
| Connected components | DFS/BFS or Union-Find |
| Cycle detection (undirected) | Parent tracking or DSU |
| Cycle detection (directed) | Three colours (white/grey/black) or Kahn's count |
| Bipartite check | Two-colouring with BFS/DFS |
| Clone graph | DFS + hash map old → new |
| BFS on states | Word ladder, open the lock, sliding puzzle |
| ★ Bidirectional BFS | Search from both ends: O(b^(d/2)) |
| ★ 0-1 BFS | Edge weights 0 or 1, deque, O(V + E) |
| ★ Bitmask BFS | Shortest path visiting all nodes (state = node + visited mask) |

### P12 — Topological Sort and DAGs

Kahn's algorithm (BFS on in-degrees) · DFS post-order reversal · course schedule (cycle detection) · alien dictionary · parallel courses / minimum semesters (level-by-level Kahn) · ★ longest path in a DAG (DP in topological order) · ★ counting paths in a DAG · ★ lexicographically smallest order (min-heap instead of queue) · ★ build systems, package managers, spreadsheet recalculation.

### P13 — Shortest Paths

| Algorithm | Graph | Time | Notes |
|---|---|---|---|
| BFS | Unweighted | O(V + E) | |
| 0-1 BFS | Weights 0/1 | O(V + E) | Deque |
| Dijkstra | Non-negative weights | O((V + E) log V) | Heap; skip stale entries |
| Bellman–Ford | Negative weights | O(VE) | Detects negative cycles |
| ★ SPFA | Negative weights | O(VE) worst | Queue-based Bellman–Ford |
| Floyd–Warshall | All pairs | O(V³) | DP over intermediate nodes |
| ★ Johnson's | All pairs, sparse, negative edges | O(VE log V) | Reweighting + Dijkstra |
| DAG shortest path | DAG | O(V + E) | Relax in topological order |
| ★ A\* | With heuristic | Depends on h | See [AI.md](AI.md) |
| Constrained shortest path | "at most k stops" | O(k·E) | Bellman–Ford for k rounds, or state = (node, stops) |

★ **Why Dijkstra fails with negative edges:** it finalises a node when it's popped, assuming no later path can be cheaper.

### P14 — Minimum Spanning Tree and Union-Find patterns

Kruskal (sort edges + DSU, O(E log E)) · Prim (heap, O(E log V)) · ★ cut and cycle properties · ★ Borůvka · min cost to connect all points · redundant connection · number of provinces · accounts merge · ★ critical and pseudo-critical edges · ★ minimum bottleneck path.

### P15 — Advanced Graph Algorithms ★

| Algorithm | What it solves | Time |
|---|---|---|
| Tarjan / Kosaraju | Strongly connected components | O(V + E) |
| Tarjan bridges and articulation points | Critical connections | O(V + E) |
| Hierholzer | Eulerian path/circuit (reconstruct itinerary) | O(E) |
| 2-SAT | Boolean constraints with 2 literals per clause (via SCC) | O(V + E) |
| Edmonds–Karp / Dinic | Maximum flow / minimum cut | O(VE²) / O(V²E) |
| Hopcroft–Karp | Maximum bipartite matching | O(E√V) |
| Hungarian algorithm | Minimum-cost assignment | O(n³) |
| Min-cost max-flow | Flow with costs | Varies |
| Binary lifting | k-th ancestor, LCA | O(n log n) build, O(log n) query |
| Euler tour | Subtree → contiguous range | O(n) |
| Heavy-light decomposition | Path queries on trees | O(log² n) per query |
| Centroid decomposition | Path counting on trees | O(n log n) |
| Graph colouring (greedy, bipartite) | Register allocation, scheduling | NP-hard in general |
| Travelling Salesman (bitmask DP) | Exact for n ≤ ~20 | O(n² 2ⁿ) |

### P16 — Greedy

| Pattern | Examples |
|---|---|
| Sort then pick | Activity selection, non-overlapping intervals (sort by end) |
| Track the reachable frontier | Jump game I/II |
| Running balance | Gas station, ★ minimum number of refuelling stops (with heap) |
| Greedy + heap | Task scheduler, meeting rooms II, IPO, reorganise string |
| Two-pass greedy | Candy, trapping rain water |
| Huffman coding | Merge the two smallest repeatedly |
| Fractional knapsack | Best value/weight ratio first |
| ★ Exchange-argument proof | Show any optimal solution can be transformed into the greedy one |
| ★ Matroids | The theory of when greedy is optimal |
| ★ When greedy fails | 0/1 knapsack, coin change with arbitrary coins → use DP |

### P17 — Dynamic Programming

**The method:** define the state → write the recurrence → set base cases → choose the evaluation order → optimise space. Path: brute-force recursion → memoisation (top-down) → tabulation (bottom-up) → space optimisation.

| DP family | Classic problems |
|---|---|
| 1-D linear | Climbing stairs, house robber, decode ways, min cost climbing stairs |
| Kadane-style | Maximum subarray, maximum product subarray |
| 2-D grid | Unique paths, minimum path sum, dungeon game |
| 0/1 knapsack | Subset sum, partition equal subset, target sum |
| Unbounded knapsack | Coin change (min coins / number of ways), rod cutting |
| LIS | Longest increasing subsequence (O(n²) and O(n log n) patience sorting), Russian dolls |
| Two strings | LCS, edit distance, distinct subsequences, interleaving string |
| Palindromes | Longest palindromic substring/subsequence, palindrome partitioning II |
| Interval DP | Burst balloons, matrix chain multiplication, min cost to cut a stick |
| State machine | Stock buy/sell with cooldown, fees, k transactions |
| Tree DP | House robber III, max path sum, tree diameter |
| ★ Rerooting DP | Sum of distances in tree (answer for every root) |
| Bitmask DP | TSP, assign tasks, partition into k equal subsets |
| ★ Digit DP | Count numbers in [L, R] with a digit property |
| ★ Probability / expected-value DP | Knight probability, soup servings |
| Game DP (minimax) | Stone game, predict the winner |
| Counting DP | Number of ways (mod 10⁹+7) |
| ★ DP on DAGs / graphs | Longest path, paths count |
| ★ Wildcard / regex matching | `*` and `.` handling |

★ **DP optimisations:** prefix-sum transitions, monotonic-queue optimisation, convex hull trick, divide-and-conquer DP, Knuth optimisation, SOS (sum over subsets) DP, matrix exponentiation for linear recurrences.

### P18 — Intervals and Sweep Line

Merge intervals · insert interval · interval intersection · non-overlapping intervals · meeting rooms I/II (sort starts and ends, or min-heap of end times) · minimum arrows to burst balloons · employee free time · ★ sweep line with events (+1 at start, −1 at end) · ★ skyline problem (sweep + max-heap / TreeMap) · ★ calendar booking with TreeMap · ★ rectangle area union (sweep + segment tree).

### P19 — Heap / Top-K patterns

Top-K frequent (heap or ★ bucket sort O(n)) · K closest points · K-th largest (heap O(n log k) or quickselect O(n) average) · merge k sorted lists · smallest range covering k lists · find median from a data stream (two heaps) · ★ sliding window median (two heaps + lazy deletion, or TreeMap) · task scheduling · ★ Dijkstra-style "best first" exploration (K-th smallest in a sorted matrix, K pairs with smallest sums).

### P20 — Trie patterns

Implement trie · word search II (trie + backtracking) · replace words · longest word in dictionary · autocomplete / search suggestions · ★ maximum XOR of two numbers (binary trie) · ★ stream of characters (reversed trie) · ★ word squares.

### P21 — Bit Manipulation

| Trick | Use |
|---|---|
| `x & 1`, `x >> k & 1` | Test bits |
| `x & (x - 1)` | Clear the lowest set bit; power-of-two test; count bits (Kernighan) |
| `x & -x` | Isolate the lowest set bit (Fenwick tree) |
| XOR properties | `a ^ a = 0`: single number, missing number, swap |
| Masks as sets | Subset enumeration `for (s = mask; s > 0; s = (s - 1) & mask)` |
| Shifts and signs | `>>` vs `>>>` in Java/JS; two's complement |
| ★ Gray code, bit reversal | Encoding, FFT |
| ★ Popcount, leading/trailing zeros | `Integer.bitCount`, `Long.numberOfTrailingZeros` |

### P22 — Math and Number Theory

GCD/LCM (Euclid, ★ extended Euclid) · primes (trial division O(√n), Sieve of Eratosthenes O(n log log n), ★ linear sieve, ★ segmented sieve) · prime factorisation · modular arithmetic (+, −, ×; `(a % m + m) % m`) · fast exponentiation O(log n) · ★ modular inverse (Fermat when m is prime) · combinatorics nCr (Pascal's triangle, factorials + inverses) · ★ Catalan numbers · ★ inclusion–exclusion · ★ Chinese Remainder Theorem · ★ Euler's totient · ★ Miller–Rabin primality · ★ matrix exponentiation · geometry of grids (Manhattan, Chebyshev distances) · reservoir sampling · Fisher–Yates shuffle · ★ probability and expected value.

### P23 — String Algorithms

| Algorithm | What it does | Time |
|---|---|---|
| Brute-force matching | Try every position | O(nm) |
| KMP | Prefix function (LPS); no backtracking in the text | O(n + m) |
| Z-algorithm | Longest prefix match at every position | O(n + m) |
| Rabin–Karp | Rolling hash | O(n + m) expected |
| ★ Boyer–Moore / Horspool | Skip ahead using bad-character rules (`grep`) | Sublinear on average |
| Manacher | All palindromic substrings | O(n) |
| Expand around centre | Longest palindrome (simpler) | O(n²) |
| ★ Aho–Corasick | Many patterns at once | O(n + m + matches) |
| ★ Suffix array + LCP | Distinct substrings, longest repeated substring | O(n log n) |
| ★ Suffix automaton | Substring queries | O(n) |
| ★ Minimum rotation (Booth) | Canonical cyclic form | O(n) |
| Edit distance / LCS | Diff tools (★ Myers diff in Git) | O(nm) |

### P24 — Range Queries (applied)

Static sums → prefix sums · static min/max → sparse table · point update + range sum → Fenwick · range update + range query → lazy segment tree · count of smaller elements → Fenwick over compressed values · ★ coordinate compression · ★ offline queries sorted by endpoint · ★ Mo's algorithm.

### P25 — Matrix and Grid patterns

Traversal with direction arrays · spiral order · rotate image (transpose + reverse) · set matrix zeroes (O(1) space marker trick) · search in a sorted matrix · game of life (in-place state encoding) · island counting · shortest path in a grid (BFS / 0-1 BFS / Dijkstra) · ★ DP on grids · ★ 2-D prefix sums · ★ maximal square/rectangle.

### P26 — Design and Data-Structure Composition

| Design | Composition |
|---|---|
| LRU cache | Hash map + doubly linked list |
| LFU cache | Hash map + frequency → linked list + min-frequency pointer |
| Min stack / max stack | Stack + auxiliary stack (★ max stack with pop-max: TreeMap + DLL) |
| Insert/delete/getRandom O(1) | Array + hash map (swap with last) |
| Time-based key-value store | Hash map + sorted list + binary search |
| Twitter / news feed | Hash maps + heap merge of k timelines |
| Hit counter / rate limiter | Queue or circular buffer; ★ token bucket, sliding-window log/counter |
| Iterators | Flatten nested list, peeking iterator, BST iterator (stack) |
| ★ Snapshot array | Per-index version lists + binary search |
| ★ In-memory file system | Trie of path segments |
| ★ Autocomplete system | Trie + per-node top-k |

### P27 — Randomised Algorithms ★

Random pivot quicksort/quickselect · reservoir sampling · Fisher–Yates shuffle · random pick with weight (prefix sums + binary search) · ★ Monte Carlo vs Las Vegas algorithms · ★ hashing with random seeds · ★ skip lists and treaps · ★ Karger's min cut · ★ Freivalds' matrix check · ★ randomised rounding.

### P28 — Computational Geometry ★

Orientation via the cross product · segment intersection · point in polygon (ray casting) · polygon area (shoelace formula) · convex hull (Graham scan, Andrew's monotone chain) · closest pair of points · rotating calipers · line sweep for intersections · ★ k-d trees for nearest neighbours.

---

## 5. Algorithm design paradigms and proof techniques

| Paradigm | Core idea | Proof tool | Typical failure mode |
|---|---|---|---|
| Brute force / exhaustive search | Try everything | Trivially correct | Exponential time |
| Divide and conquer | Split into independent subproblems | Induction + recurrence | Subproblems overlap → use DP |
| Dynamic programming | Reuse overlapping subproblems | Optimal substructure | Wrong state definition |
| Greedy | Locally best choice | Exchange argument / matroid | Counterexample exists |
| Backtracking | Build incrementally, abandon dead ends | Completeness of the search | No pruning |
| Branch and bound | Backtracking + bounds | Bound validity | Weak bounds |
| Randomised | Use randomness for expected performance | Probability, expectation | Adversarial inputs (if the seed is predictable) |
| Reduction | Transform into a known problem | Correctness of the mapping | Lossy transformation |
| Incremental / online | Process input one item at a time | Invariant after each item | Need to see the future |
| ★ Approximation | Provably near-optimal for NP-hard problems | Approximation ratio | — |
| ★ Parameterised / FPT | Exponential only in a small parameter k | Kernelisation | — |
| ★ Streaming / sketching | One pass, little memory | Error bounds | — |

### Complexity theory ★

| Concept | Meaning |
|---|---|
| P | Solvable in polynomial time |
| NP | Solutions verifiable in polynomial time |
| NP-complete | In NP and every NP problem reduces to it (SAT, 3-SAT, vertex cover, Hamiltonian cycle, subset sum, 0/1 knapsack decision, graph colouring, TSP decision) |
| NP-hard | At least as hard as NP-complete; may not be in NP (TSP optimisation, halting problem) |
| Pseudo-polynomial | Polynomial in the numeric value, not its bit length (knapsack DP O(nW)) |
| Reductions | How you prove hardness |
| Approximation algorithms | Vertex cover 2-approx, metric TSP (Christofides 1.5), greedy set cover (ln n) |
| Decidability | Halting problem, Rice's theorem |

**Practical rule:** if a problem smells NP-hard and n is large, look for constraints (small k, a tree structure, bounded values), use DP over a small dimension, or approximate/heuristic search.

---

## 6. Data structures inside real systems ★

Knowing where structures live in real software is what turns DSA into engineering intuition.

| System | Structure inside |
|---|---|
| Java `HashMap` | Array of buckets; linked lists → red-black trees at 8; resize ×2 at 0.75 load |
| Java `TreeMap` / C++ `std::map` | Red-black tree |
| Java `ArrayDeque` | Circular resizable array |
| Java `PriorityQueue` | Binary heap in an array |
| Java `LinkedHashMap` | Hash table + doubly linked list (LRU-ready) |
| Java `ConcurrentHashMap` | CAS + per-bin locking, treeified bins |
| V8 objects | Hidden classes (shapes) + inline caches; dictionary mode when shapes churn |
| V8 `Map` / `Set` | Deterministic ordered hash tables |
| Node.js event loop | Phases with queues; timers in a heap; libuv |
| Python `dict` | Open addressing + compact insertion-ordered entries array |
| Redis | Hash tables with incremental rehashing, skip lists (sorted sets), listpacks, HyperLogLog, streams (radix tree) |
| PostgreSQL | B-tree (Lehman–Yao B-link), heap files, WAL, GIN (inverted index), GiST, BRIN |
| MySQL InnoDB | Clustered B+ tree on the primary key |
| RocksDB / Cassandra | LSM tree, Bloom filters per SSTable, skip-list memtable |
| Elasticsearch / Lucene | Inverted index, FSTs for terms, roaring bitmaps, BKD trees for numbers |
| Kafka | Append-only partitioned log + sparse offset index |
| Git | Content-addressed DAG of commits; Merkle trees of blobs/trees; packfiles with deltas |
| Linux kernel | Red-black trees (scheduler, memory areas), radix/XArray (page cache), hash tables, RCU lists |
| File systems | B-trees (Btrfs, NTFS, APFS), extent trees, journals |
| Routers | Longest-prefix match with tries |
| Compilers | ASTs, control-flow graphs, SSA form, interference graphs (register allocation = graph colouring) |
| Browsers | DOM tree, CSSOM, render tree, layer tree |
| React | Fiber tree (linked tree), reconciliation diffing heuristics |
| Databases' query planners | Join order via DP, hash join (hash table), sort-merge join, nested loop |
| Load balancers / caches | Consistent hashing rings, LRU/LFU, ★ W-TinyLFU (Caffeine) |
| Blockchains | Merkle trees, Patricia–Merkle tries |
| Maps / ride-hailing | Geohash, quadtrees, S2/H3 cells, contraction hierarchies for routing |

---

## 7. Computer science fundamentals

These are what "deep understanding" rests on. Each links DSA to the system around it.

### CS1 — Discrete Mathematics

Sets, relations, functions · propositional and predicate logic · proof techniques (direct, contradiction, induction) · combinatorics (permutations, combinations, pigeonhole, inclusion–exclusion) · recurrences · graph theory · number theory (modular arithmetic, primes) · probability (expectation, linearity of expectation, independence) · ★ generating functions · ★ asymptotics.

### CS2 — Theory of Computation ★

Finite automata (DFA/NFA) and regular expressions · context-free grammars and pushdown automata · Turing machines · decidability and the halting problem · complexity classes (P, NP, PSPACE) · ★ why regex backtracking can be exponential (ReDoS).

### CS3 — Computer Architecture

| Topic | Key ideas |
|---|---|
| Data representation | Binary, two's complement, IEEE 754 floats, endianness |
| CPU | Instruction cycle, pipelining, superscalar, branch prediction, ★ out-of-order execution |
| Memory hierarchy | Registers, L1/L2/L3 caches, RAM, disk; cache lines; locality |
| Caches | Direct-mapped / set-associative, write-back vs write-through, ★ cache coherence (MESI), ★ false sharing |
| Virtual memory | Pages, TLB, page tables (★ multi-level radix tree), page faults |
| Parallelism | Multicore, SIMD, ★ GPUs (why ML loves matrices) |
| ★ Memory models | Reordering, happens-before, `volatile` and atomics |
| I/O | Interrupts, DMA, buses, SSD vs HDD characteristics |

### CS4 — Operating Systems

| Topic | Key ideas | DSA link |
|---|---|---|
| Processes and threads | PCB, context switch, user vs kernel mode, system calls | — |
| CPU scheduling | FCFS, SJF, round robin, priority, MLFQ, ★ CFS/EEVDF | Queues, heaps, red-black trees |
| Synchronisation | Race conditions, mutexes, semaphores, monitors, condition variables | — |
| Classic problems | Producer–consumer, readers–writers, dining philosophers | Bounded queues |
| Deadlock | Coffman conditions, prevention, avoidance (Banker's), detection | Cycle detection in wait-for graphs |
| Memory management | Paging, segmentation, ★ buddy allocator, slab allocator | Free lists, bitmaps, buddy trees |
| Page replacement | FIFO, LRU, Clock, ★ ARC | LRU = hash map + linked list |
| File systems | Inodes, directories, journaling, ★ copy-on-write FS | Trees, B-trees, extents |
| I/O models | Blocking, non-blocking, ★ select/poll/epoll/kqueue/io_uring | epoll uses a red-black tree + ready list |
| ★ Containers | Namespaces, cgroups | — |

### CS5 — Computer Networking

| Layer / Topic | Key ideas | DSA link |
|---|---|---|
| Models | OSI vs TCP/IP layers | — |
| Link / Physical | Ethernet, MAC, ARP, switches | Hash table (MAC table) |
| Network | IP, subnetting/CIDR, NAT, ICMP, routing (★ OSPF = Dijkstra, ★ BGP = path vector, RIP = Bellman–Ford) | Shortest paths, longest-prefix-match tries |
| Transport | TCP (handshake, reliability, ★ sliding window, flow control, congestion control: slow start, AIMD, ★ CUBIC/BBR), UDP | Sliding window, queues |
| Application | DNS (hierarchical tree + caching), HTTP/1.1, HTTP/2 (multiplexing), HTTP/3 (QUIC), WebSockets, gRPC | Trees, caches |
| Security | TLS handshake, certificates, PKI, ★ public-key crypto basics | Hashing |
| Performance | Latency vs bandwidth, RTT, head-of-line blocking, CDNs, keep-alive, connection pooling | — |

### CS6 — Databases

| Topic | Key ideas | DSA link |
|---|---|---|
| Relational model | Tables, keys, normalisation (1NF–BCNF), ★ denormalisation trade-offs | — |
| SQL | Joins, group by, window functions, subqueries, CTEs | — |
| Indexing | B+ tree, hash, composite (leftmost prefix), covering, partial, ★ GIN/GiST | Trees, hashing |
| Query processing | ★ Query planner, nested-loop / hash / sort-merge joins, cost-based optimisation | DP for join order, external sort |
| Transactions | ACID, isolation levels, anomalies (dirty read, non-repeatable read, phantom, ★ write skew) | — |
| Concurrency control | Locking (2PL), ★ MVCC (Postgres, InnoDB), optimistic vs pessimistic | Version chains |
| Storage | Pages, buffer pool (LRU variants), WAL, checkpoints, ★ LSM vs B-tree trade-offs | LRU, logs |
| NoSQL | Key-value, document, wide-column, graph, time-series; when to use each | Hash, LSM, graphs |
| Scaling | Replication (leader–follower, multi-leader, leaderless), sharding, partition keys, ★ hot partitions | Consistent hashing |

### CS7 — Programming Languages and Compilers

| Topic | Key ideas |
|---|---|
| Paradigms | Imperative, OOP, functional, declarative, reactive |
| Type systems | Static vs dynamic, strong vs weak, generics, ★ variance, ★ type inference |
| Memory management | Stack vs heap, manual, reference counting, tracing GC (★ mark-sweep, generational, G1/ZGC, V8 Orinoco) |
| Compilation pipeline | Lexing (DFA) → parsing (CFG → AST) → semantic analysis → IR → optimisation → code generation |
| ★ Optimisations | Constant folding, inlining, dead-code elimination, loop unrolling, escape analysis |
| Runtimes | Interpreters, bytecode VMs (JVM), JIT compilation (HotSpot C1/C2, V8 Ignition/TurboFan) |
| Concurrency models | Threads, event loops, coroutines, ★ virtual threads (Java 21), actors |
| ★ Closures and scope | Lexical environments, how closures capture variables |

### CS8 — Distributed Systems

| Topic | Key ideas | DSA link |
|---|---|---|
| Fundamentals | Partial failure, network partitions, the 8 fallacies of distributed computing | — |
| Time and order | Clock skew, Lamport clocks, ★ vector clocks, ★ hybrid logical clocks | Partial orders |
| CAP and PACELC | Consistency vs availability under partitions; latency vs consistency otherwise | — |
| Consistency models | Linearisable, sequential, causal, eventual, read-your-writes | — |
| Replication | Leader-based, quorum (R + W > N), ★ anti-entropy with Merkle trees | Merkle trees |
| Consensus | ★ Paxos, Raft (leader election, log replication), ZooKeeper/etcd | Replicated logs |
| Partitioning | Hash vs range partitioning, consistent hashing, rebalancing | Hash rings, sorted ranges |
| Distributed transactions | 2PC, ★ 3PC, sagas, outbox pattern, idempotency keys | — |
| Messaging | Queues vs logs (RabbitMQ vs Kafka), delivery semantics (at-most/at-least/effectively-once) | Queues, logs |
| ★ CRDTs | Conflict-free replicated data types (collaborative editing) | Semilattices, G-Counters, OR-Sets |
| Failure detection | Heartbeats, ★ gossip protocols, ★ phi-accrual | — |
| ★ Rate limiting & load shedding | Token bucket, leaky bucket, sliding-window counters | Queues, counters |

### CS9 — Security Fundamentals

CIA triad · hashing vs encryption vs encoding · symmetric (AES) vs asymmetric (RSA, ECC) cryptography · password storage (bcrypt/scrypt/Argon2, salts) · ★ HMAC and digital signatures · TLS · authentication vs authorisation · sessions, JWT, OAuth 2.0, OIDC · OWASP Top 10 (injection, broken access control, XSS, CSRF, SSRF) · least privilege · secrets management · ★ timing attacks and constant-time comparison.

---

## 8. Software development and engineering

DSA makes code fast. These make it **correct, maintainable and operable**.

### SE1 — Programming language mastery (Java and JavaScript/TypeScript for you)

| Area | Java | JavaScript / TypeScript |
|---|---|---|
| Collections | `List`, `Set`, `Map`, `Deque`, `PriorityQueue`, `TreeMap` | `Array`, `Map`, `Set`, `WeakMap`, typed arrays |
| Missing structures | — | No built-in heap or ordered map: write a binary heap; ★ know the trade-offs |
| Equality | `equals`/`hashCode`, `compareTo` | `===`, SameValueZero in `Map`, object keys are by reference |
| Numbers | `int`/`long` overflow, `BigInteger` | All numbers are float64 (safe ints ≤ 2⁵³ − 1), `BigInt` |
| Concurrency | Threads, executors, `CompletableFuture`, virtual threads | Event loop, promises, async/await, worker threads |
| Memory | JVM heap, generational GC, ★ object header overhead | V8 heap, hidden classes, ★ memory leaks via closures/listeners |
| Streams/functional | Streams, lambdas, records, sealed types | Higher-order functions, iterators/generators |

### SE2 — Object-Oriented Design and LLD

Encapsulation, abstraction, inheritance, polymorphism · composition over inheritance · SOLID · DRY, KISS, YAGNI · ★ coupling and cohesion · interfaces vs abstract classes · UML class/sequence diagrams · **design patterns:**

| Category | Patterns |
|---|---|
| Creational | Singleton, Factory Method, Abstract Factory, Builder, Prototype |
| Structural | Adapter, Decorator, Facade, Proxy, Composite, Bridge, Flyweight |
| Behavioural | Strategy, Observer, Command, State, Template Method, Iterator, Chain of Responsibility, Visitor, Mediator, Memento |
| ★ Modern / architectural | Dependency injection, repository, unit of work, CQRS, event sourcing, hexagonal (ports and adapters), clean architecture |

Practise with [lld-design.md](lld-design.md): parking lot, elevator, LRU cache, rate limiter, splitwise, BookMyShow, chess.

### SE3 — System Design (HLD)

Requirements (functional, non-functional, ★ back-of-the-envelope estimation) · APIs (REST, gRPC, GraphQL, pagination, idempotency) · load balancing · caching (cache-aside, write-through, write-back, eviction, ★ stampede protection) · databases (SQL vs NoSQL, indexing, replication, sharding) · message queues and streams · CDNs · consistency and availability trade-offs · rate limiting · search · observability · ★ failure modes and graceful degradation.

Practise with [hld-design.md](hld-design.md): URL shortener, news feed, chat, notification system, rate limiter, distributed cache, ride-hailing, payments.

### SE4 — Concurrency and Parallelism

Threads vs processes · race conditions and critical sections · locks, read-write locks, ★ lock-free (CAS) · deadlock, livelock, starvation · thread pools and executors · futures/promises · async I/O and event loops · producer–consumer with bounded queues · ★ memory visibility (`volatile`, happens-before) · ★ Amdahl's law · ★ idempotency and retries · ★ actor model.

### SE5 — Testing

Testing pyramid (unit → integration → end-to-end) · test doubles (mocks, stubs, fakes, spies) · TDD · ★ property-based testing (great for DSA: generate random inputs and compare with a brute-force solution) · ★ fuzzing · contract testing · load/performance testing · mutation testing · code coverage (and its limits).

**DSA habit:** stress-test every optimal solution against your brute-force solution on thousands of random small inputs.

### SE6 — Debugging, Profiling and Performance

Reproduce → isolate → hypothesise → verify · debuggers and breakpoints · logging · ★ profilers (async-profiler, JFR, Chrome DevTools, `clinic.js`, flame graphs) · ★ heap dumps and leak analysis · benchmarking (★ JMH; warm-up and JIT effects) · measure before optimising · ★ latency percentiles (p50/p95/p99) over averages.

### SE7 — Version Control and Collaboration

Git internals (★ blobs, trees, commits as a DAG; refs; packfiles) · branching strategies (trunk-based, GitFlow) · merge vs rebase · conflict resolution · `bisect` (binary search over history!) · code review practice · semantic versioning · conventional commits.

### SE8 — Build, Delivery and Operations

Build tools (Maven/Gradle, npm/pnpm, ★ dependency resolution = graph + topological sort) · CI/CD pipelines · containers (Docker) · orchestration basics (Kubernetes) · infrastructure as code · configuration and secrets · deployment strategies (blue-green, canary, rolling, feature flags) · ★ database migrations without downtime.

### SE9 — Observability and Reliability

Logs, metrics, traces (★ OpenTelemetry) · RED and USE methods · SLIs, SLOs, error budgets · alerting · incident response and postmortems · ★ circuit breakers, bulkheads, timeouts, retries with exponential backoff + jitter · chaos engineering.

### SE10 — Code Quality and Craft

Naming · small functions · clear boundaries and modules · refactoring (★ Fowler's catalogue) · code smells · technical debt · documentation (READMEs, ADRs) · API design · error handling (exceptions vs result types) · ★ defensive programming vs assertions · reading other people's code (★ open-source source reading: `java.util`, Redis, SQLite).

---

## 9. Recommended learning sequence

Later stages depend on earlier ones. The DSA stages mirror [dsa.md](dsa.md); the ★ sub-items add depth.

**Stage 1 — Foundations**
1. Time and space complexity, Big-O, amortised analysis
2. Recursion and the call stack
3. Arrays and strings
4. Hash maps and hash sets
5. Frequency counting
6. Two pointers
7. Prefix sums and difference arrays
8. Sliding window (fixed and variable)
9. Kadane's algorithm
10. Sorting fundamentals
    - ★ Memory hierarchy and cache locality
    - ★ Loop invariants and proving simple algorithms correct
    - ★ How `HashMap` and `ArrayList` work internally (implement both)

**Stage 2 — Core data structures**

11. Linked lists (reversal, fast/slow pointers, dummy nodes)
12. Stacks and queues
13. Monotonic stack and monotonic queue
14. Binary search (classic, bounds, on the answer)
15. Cyclic sort and in-place marking
    - ★ Implement a dynamic array, a circular deque and a hash map with chaining from scratch

**Stage 3 — Sorting, searching, divide and conquer**

16. Merge sort, quick sort, quickselect
17. Counting, bucket and radix sort
18. Dutch National Flag
19. Divide and conquer (inversion count, power by squaring)
20. K-way merge
    - ★ Stability, Timsort, comparison-sort lower bound
    - ★ Master theorem

**Stage 4 — Recursion and backtracking**

21. Subsets, permutations, combinations
22. Combination sum and duplicates handling
23. Constraint problems (N-Queens, Sudoku, word search)
24. Pruning
    - ★ Meet in the middle, bitmask states

**Stage 5 — Trees**

25. Traversals (recursive, iterative, level order)
26. Height, diameter, balance, path sums
27. Lowest common ancestor
28. Tree construction and serialisation
29. BST operations and validation
30. Tries
    - ★ AVL/red-black rotations (understand, implement one)
    - ★ Morris traversal, binary lifting

**Stage 6 — Heaps, intervals and design**

31. Heaps (implement one), top-K, two heaps
32. Merge/insert/overlapping intervals, meeting rooms
33. LRU and LFU cache
34. Min stack, time-based key-value store, randomised set
    - ★ Sweep line with events
    - ★ Heapify is O(n): understand the proof

**Stage 7 — Graphs**

35. Representations
36. DFS and BFS, connected components, grids
37. Cycle detection, bipartite graphs
38. Multi-source BFS, 0-1 BFS
39. Topological sort
40. Union-Find
41. Dijkstra, Bellman–Ford, Floyd–Warshall
42. MST (Kruskal, Prim)
43. SCC, bridges and articulation points
44. Eulerian paths
    - ★ Max flow / bipartite matching
    - ★ Why Dijkstra needs non-negative weights

**Stage 8 — Greedy**

45. Greedy fundamentals and interval scheduling
46. Jump game, gas station
47. Greedy with sorting and heaps
48. Huffman coding
    - ★ Exchange arguments; when greedy fails

**Stage 9 — Dynamic programming**

49. Recursion → memoisation → tabulation → space optimisation
50. 1-D DP
51. Knapsack (0/1, unbounded), subset sum, coin change
52. LIS, LCS, edit distance
53. Grid DP and string DP
54. Interval DP
55. State-machine DP
56. Tree DP and rerooting
57. Bitmask DP
58. Digit DP and probability DP
    - ★ DP optimisations (monotonic queue, convex hull trick, divide and conquer)

**Stage 10 — Advanced algorithms**

59. Bit manipulation
60. Number theory (GCD, sieve, modular arithmetic, fast power, nCr)
61. String matching (KMP, Z, Rabin–Karp, Manacher)
62. Fenwick tree, segment tree, lazy propagation, sparse table
63. Line sweep and computational geometry basics
64. Meet in the middle, reservoir sampling
    - ★ Suffix arrays, Aho–Corasick
    - ★ HLD / centroid decomposition (competitive programming only)

**Stage 11 — Computer science depth** ★

65. Computer architecture and memory hierarchy
66. Operating systems (processes, scheduling, memory, concurrency)
67. Networking (TCP/IP, HTTP, DNS, TLS)
68. Databases (indexes, transactions, MVCC, query plans)
69. Compilers and runtimes (JVM, V8, garbage collection)
70. Theory of computation and NP-completeness
71. Distributed systems (replication, consensus, partitioning)
72. Probabilistic structures (Bloom filter, HyperLogLog, Count-Min)

**Stage 12 — Engineering and design**

73. OOP, SOLID and design patterns
74. Low-level design problems
75. Concurrency in Java and Node.js
76. Testing (unit, integration, property-based)
77. High-level system design
78. Observability, reliability and performance engineering
79. Reading production source code (Java collections, Redis, SQLite)

---

## 10. How to recognise which pattern to use

### 10A. From the problem statement

| Signal in the problem | Pattern to consider |
|---|---|
| Sorted array / "find pair or triplet" | Two pointers, binary search |
| Contiguous subarray/substring with a condition | Sliding window |
| Subarray sum equals k (negatives allowed) | Prefix sum + hash map |
| Many range-sum queries | Prefix sums (static) / Fenwick or segment tree (dynamic) |
| Many range updates, one final read | Difference array |
| "Next greater/smaller", spans, histograms | Monotonic stack |
| Sliding window max/min | Monotonic deque |
| "Minimise the maximum" / "smallest X such that …" | Binary search on the answer |
| Top-K, K-th largest, "most frequent K" | Heap (or quickselect / bucket sort) |
| Running median | Two heaps |
| Merge K sorted things | Heap (K-way merge) |
| Overlapping intervals, schedules | Sort + sweep / merge intervals / min-heap of ends |
| Linked list cycle or middle | Fast and slow pointers |
| All combinations/subsets/permutations | Backtracking |
| Grid with islands / regions | DFS/BFS or Union-Find |
| Shortest path, unweighted | BFS |
| Shortest path, weights 0/1 | 0-1 BFS |
| Shortest path, non-negative weights | Dijkstra |
| Negative weights / "at most K edges" | Bellman–Ford |
| All-pairs distances, n ≤ 400 | Floyd–Warshall |
| Dependencies / ordering / prerequisites | Topological sort |
| Dynamic connectivity, "same group?" | Union-Find |
| Connect everything at minimum cost | MST |
| Prefix search / autocomplete / word dictionary | Trie |
| Maximum XOR | Binary trie |
| "Number of ways", "min/max cost", choices that overlap | Dynamic programming |
| Two strings, compare/align/transform | 2-D string DP |
| Choose items under a capacity | Knapsack DP |
| n ≤ 20 and subsets matter | Bitmask DP / backtracking |
| Count numbers in [L, R] with a digit property | Digit DP |
| Two players playing optimally | Minimax DP / game theory |
| Locally optimal choice seems safe and provable | Greedy |
| Pattern search in text | KMP / Z / Rabin–Karp |
| Palindromes | Expand around centre / Manacher / DP |
| Find the single/missing number, subsets as integers | Bit manipulation (XOR, masks) |
| Values in range 1..n in an array of size n | Cyclic sort / index marking |
| O(1) get/put with eviction | Hash map + doubly linked list |
| Stream too large to store | Reservoir sampling, sketches (HyperLogLog, Count-Min) |
| "Design" a structure with several O(1)/O(log n) operations | Compose structures (P26) |
| Ordered keys with floor/ceiling queries | TreeMap / balanced BST |

### 10B. From the constraints (the most reliable hint)

Assume roughly 10⁸ simple operations per second.

| n | Acceptable complexity | Likely approach |
|---|---|---|
| ≤ 10–12 | O(n!) | Permutations, brute force |
| ≤ 20–25 | O(2ⁿ · n) | Subsets, bitmask DP, backtracking |
| ≤ 40 | O(2^(n/2)) | Meet in the middle |
| ≤ 100–500 | O(n³) | Floyd–Warshall, interval DP |
| ≤ 2,000–5,000 | O(n²) | 2-D DP, all pairs |
| ≤ 10⁵–10⁶ | O(n log n) or O(n) | Sorting, heaps, binary search, two pointers, sliding window, segment tree |
| ≤ 10⁸ | O(n), tiny constant | Single pass, sieve |
| ≥ 10⁹ | O(log n) or O(1) | Binary search on the answer, maths, matrix exponentiation |

### 10C. From the operations you need

| Needed operations | Structure |
|---|---|
| Lookup by key | Hash map |
| Lookup + ordered iteration / floor / ceiling | TreeMap (balanced BST) |
| Repeated min/max extraction | Heap |
| Min/max over a sliding window | Monotonic deque |
| LIFO / matching brackets / undo | Stack |
| FIFO / level order | Queue |
| Both ends | Deque |
| Prefix queries on strings | Trie |
| Range sum with updates | Fenwick / segment tree |
| Set membership with tiny memory, false positives OK | Bloom filter |
| Ordered data on disk | B+ tree |
| Heavy writes on disk | LSM tree |

---

## 11. How to study a topic deeply

Use this **depth ladder** for every data structure and pattern. Interview level is roughly steps 1–4; deep understanding is 1–8.

| Step | Question to answer |
|---|---|
| 1. Use | Can I use the library version correctly (Java/JS)? |
| 2. Recognise | Which problem signals point to it? |
| 3. Implement | Can I write it from scratch without notes? |
| 4. Analyse | What are the time/space costs of each operation, and why? |
| 5. Prove ★ | Why is it correct? (invariant, induction, exchange argument) |
| 6. Compare ★ | Versus alternatives: trade-offs in time, memory, cache behaviour, simplicity |
| 7. Internals ★ | How do Java, V8, Redis, Postgres or Linux implement it? |
| 8. Extend ★ | Variants, augmentations, concurrent/persistent/disk versions |

**Per-problem routine** (same as the solution notes in this repo):
1. Restate the problem and clarify constraints and edge cases.
2. Brute force with complexity.
3. Find the bottleneck → pick the pattern that removes it.
4. Better solution → optimal solution, each with complexity.
5. Dry-run on a small example; test edge cases.
6. ★ Stress-test against the brute force with random inputs.
7. Write a one-line "pattern takeaway" to revise later.
8. Revisit with spaced repetition (1 day, 1 week, 1 month).

---

## 12. Interview method and common mistakes

### Interview method

| Phase | What to do |
|---|---|
| Clarify (2–3 min) | Input sizes, value ranges, duplicates, negatives, empty input, expected output format |
| Examples | Walk through the given one; make an edge case |
| Brute force | State it and its complexity, even if you won't code it |
| Optimise | Name the bottleneck and the pattern that fixes it |
| Code | Clean names, helper functions, no premature micro-optimisation |
| Test | Dry-run; edge cases; fix bugs calmly |
| Analyse | Final time and space complexity, including the recursion stack |

### Common mistakes

- Off-by-one errors in binary search and windows: **write the invariant down**.
- Integer overflow in sums, products and `mid`.
- Modifying a collection while iterating over it.
- Mutable objects as hash keys; missing `equals`/`hashCode`.
- Comparing `Integer` objects with `==` in Java (only cached −128..127 work).
- Using `Arrays.asList` / JS `sort()` without a comparator (JS sorts numbers as strings!).
- Forgetting the visited set in graph search (infinite loops) or marking visited too late in BFS (duplicates in the queue).
- Dijkstra with negative edges; not skipping stale heap entries.
- Recursion depth overflow on 10⁵-node linked lists/trees: convert to iteration.
- DP state that doesn't capture everything the future depends on.
- Greedy without a proof (find a counterexample first).
- Counting the output size as extra space (or forgetting the recursion stack).

---

## 13. Where to practise in this repo

| Topic | Location |
|---|---|
| Study order + 300 interview problems | [dsa.md](dsa.md) |
| Full problem sheet | [dsa-problem-sheet.md](dsa-problem-sheet.md), solutions in [Java-dsa/dsa-problem-sheet](Java-dsa/dsa-problem-sheet) |
| LeetCode list | [leetcode.md](leetcode.md) |
| Topic-by-topic Java DSA course | [Java-dsa/DSA](Java-dsa/DSA) |
| Maths foundations | [Java-dsa/Maths](Java-dsa/Maths) |
| Core Java, JVM internals, multithreading | [Java-dsa/Core-Java](Java-dsa/Core-Java), [Java-dsa/JVM-Internals](Java-dsa/JVM-Internals), [Java-dsa/Multithreading](Java-dsa/Multithreading) |
| OOP and LLD | [Java-dsa/OOP](Java-dsa/OOP), [Java-dsa/LLD](Java-dsa/LLD), [lld-design.md](lld-design.md) |
| HLD / system design | [Java-dsa/HLD](Java-dsa/HLD), [hld-design.md](hld-design.md) |
| Operating systems | [Java-dsa/OS](Java-dsa/OS) |
| Networking | [Java-dsa/Networking](Java-dsa/Networking) |
| Spring Boot | [Java-dsa/Spring-Boot](Java-dsa/Spring-Boot) |
| ML and AI roadmaps | [ml-algo.md](ml-algo.md), [AI.md](AI.md) |

Gaps this roadmap exposes (no course in this repo yet): databases internals (CS6), compilers and runtimes (CS7), distributed systems theory (CS8), probabilistic/streaming structures (D13), concurrent data structures (D15) and computational geometry (P28).

---

## 14. Progress checklist

Tick an item only when you can implement it from scratch, explain its complexity and correctness, and recognise it in a new problem.

**Foundations**
- [ ] Complexity analysis (incl. amortised and recurrences)
- [ ] Recursion and the call stack
- [ ] Correctness: invariants and induction
- [ ] ★ Memory hierarchy and cache effects

**Data structures**
- [ ] Arrays and dynamic arrays
- [ ] Strings
- [ ] Linked lists
- [ ] Stacks, queues, deques
- [ ] Hash tables
- [ ] Trees and traversals
- [ ] BSTs and balanced trees
- [ ] Heaps
- [ ] Tries
- [ ] Graphs
- [ ] Union-Find
- [ ] Range-query structures (Fenwick, segment tree, sparse table)
- [ ] ★ Probabilistic and streaming structures
- [ ] ★ Persistent and functional structures
- [ ] ★ Concurrent structures
- [ ] ★ Storage structures (B+ tree, LSM, WAL, inverted index)

**Patterns**
- [ ] Hashing and frequency counting
- [ ] Two pointers
- [ ] Sliding window
- [ ] Prefix sums and difference arrays
- [ ] Sorting
- [ ] Binary search (incl. on the answer)
- [ ] Monotonic stack and queue
- [ ] Linked list techniques
- [ ] Divide and conquer
- [ ] Backtracking
- [ ] BFS / DFS
- [ ] Topological sort
- [ ] Shortest paths
- [ ] MST and Union-Find patterns
- [ ] ★ Advanced graphs (SCC, bridges, flows, LCA)
- [ ] Greedy
- [ ] Dynamic programming (all families)
- [ ] Intervals and sweep line
- [ ] Heap / top-K
- [ ] Trie patterns
- [ ] Bit manipulation
- [ ] Math and number theory
- [ ] String algorithms
- [ ] Matrix and grid patterns
- [ ] Design / composition problems
- [ ] ★ Randomised algorithms
- [ ] ★ Computational geometry
- [ ] ★ Complexity theory (P, NP, reductions, approximation)

**Computer science**
- [ ] Discrete mathematics
- [ ] ★ Theory of computation
- [ ] Computer architecture
- [ ] Operating systems
- [ ] Networking
- [ ] Databases
- [ ] Programming languages and runtimes
- [ ] Distributed systems
- [ ] Security fundamentals

**Software engineering**
- [ ] Java and JS/TS mastery
- [ ] OOP, SOLID, design patterns, LLD
- [ ] System design (HLD)
- [ ] Concurrency
- [ ] Testing
- [ ] Debugging and profiling
- [ ] Git internals and collaboration
- [ ] Build, delivery and operations
- [ ] Observability and reliability
- [ ] Code quality and refactoring

**Final advice:** depth beats breadth. For each pattern, solve 5–10 problems until you can **see** the pattern from the problem statement, then implement the underlying structure from scratch, then read how a real system uses it. Treat the four roadmaps as one catalogue:
1. **DSA (this file + [dsa.md](dsa.md)):** how to solve computational problems efficiently.
2. **CS fundamentals (Section 7):** how the machine, OS, network and database underneath actually work.
3. **ML ([ml-algo.md](ml-algo.md)):** how machines discover patterns in data.
4. **AI ([AI.md](AI.md)):** how machines search, reason, plan, generate and act.
