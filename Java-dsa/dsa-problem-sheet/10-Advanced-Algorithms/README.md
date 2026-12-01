# Stage 10 — Advanced Algorithms

| # | Pattern | Easy | Medium | Hard | One-line idea |
|---|---|---|---|---|---|
| 109 | [Bit Manipulation](109-Bit-Manipulation/) | 4 | 5 | 2 | think per bit: XOR cancels pairs, x & −x splits, per-bit counts, binary trie |
| 110 | [GCD, LCM and Number Theory](110-GCD-LCM-Number-Theory/) | 3 | 3 | 3 | Euclid, Bézout, inclusion–exclusion + binary search for the N-th multiple |
| 111 | [Modular Arithmetic](111-Modular-Arithmetic/) | 2 | 4 | 2 | reduce every step; fast power; Fermat for exponents and inverses |
| 112 | [Prime Sieve](112-Prime-Sieve/) | 2 | 3 | 2 | Eratosthenes, smallest-prime-factor table, "for each d, walk its multiples" |
| 113 | [KMP](113-KMP/) | 2 | 3 | 3 | prefix function: borders, periods, linear matching (even on tree paths) |
| 114 | [Rabin-Karp](114-Rabin-Karp/) | 1 | 2 | 3 | rolling hash (double modulus) + binary search on length |
| 115 | [Z Algorithm](115-Z-Algorithm/) | 1 | 2 | 2 | z[i] = LCP(s, s[i..]); suffix-equals-prefix in one pass |
| 116 | [Fenwick Tree](116-Fenwick-Tree/) | 2 | 3 | 3 | prefix sums under updates; index by value to count pairs |
| 117 | [Segment Tree](117-Segment-Tree/) | 2 | 2 | 3 | any associative merge; descend to the first fit; covered-length sweeps |
| 118 | [Lazy Propagation](118-Lazy-Propagation/) | 1 | 2 | 3 | range updates via tags (add / assign / flip / progressions); dynamic nodes |
| 119 | [Sparse Table](119-Sparse-Table/) | 1 | 2 | 2 | O(1) idempotent range queries; binary lifting; binary search on monotone ranges |
| 120 | [Line Sweep](120-Line-Sweep/) | 2 | 4 | 3 | sort events, maintain an active set; mind the tie order |
| 121 | [Computational Geometry](121-Computational-Geometry/) | 3 | 4 | 4 | integer cross products, shoelace, monotone-chain hull, exact keys |
| 122 | [Meet in the Middle](122-Meet-in-the-Middle/) | 1 | 2 | 2 | split n ≤ 40 into halves of 2^(n/2), combine with hashing / sorting |
| 123 | [Reservoir Sampling](123-Reservoir-Sampling/) | 2 | 4 | 2 | uniform picks: reservoir, Fisher–Yates, prefix weights, rejection, remapping |
| 999 | [Mixed Test](999-Mixed-Test/) | 10 unlabeled problems | | | identify the pattern yourself |

**Testing notes for this stage:** randomized problems (Pattern 123) are tested with fixed seeds. Each test checks that every output is valid and that frequencies stay within 5σ of the expected counts. Hash-based solutions use two moduli. Geometry stays in exact integer arithmetic, with doubles only for final areas.

Problems from CSES and GeeksforGeeks are written as plain functions (no stdin parsing) with the problem restated in my own words. Their tests use the official samples (or clearly labelled worked examples) plus random cross-checks against a brute force.

Several problems repeat across patterns (LC 28 through KMP, Rabin-Karp and Z; Range Sum Query through Fenwick and Segment Tree; LC 2447 through GCD and Sparse Table; Rectangle Area II through Segment Tree and Line Sweep). Each repeat file shows that pattern's angle and links to the other write-ups.

Run the whole stage: `../run-all.sh 10-Advanced`
