# Stage 9 — Dynamic Programming

| # | Pattern | Easy | Medium | Hard | One-line idea |
|---|---|---|---|---|---|
| 90 | [Recursion → Memoization](90-Recursion-to-Memoization/) | 3 | 3 | 2 | write the recursion, notice repeated states, cache them |
| 91 | [Memoization → Tabulation](91-Memoization-to-Tabulation/) | 2 | 3 | 2 | fill the same table bottom-up in dependency order |
| 92 | [Space Optimisation](92-Space-Optimisation/) | 2 | 3 | 2 | keep only the rows you read; save the diagonal before overwriting |
| 93 | [1D DP](93-1D-DP/) | 3 | 5 | 2 | dp[i] from the last decision at i; many problems reduce to House Robber or Decode Ways |
| 94 | [0/1 Knapsack](94-01-Knapsack/) | 2 | 4 | 2 | (item, capacity); one array with capacity going **down** |
| 95 | [Unbounded Knapsack](95-Unbounded-Knapsack/) | 1 | 4 | 2 | items reusable → capacity going **up** |
| 96 | [Subset Sum](96-Subset-Sum/) | 1 | 3 | 2 | reachable sums (bool / count / bitset); meet in the middle for big values |
| 97 | [Coin Change](97-Coin-Change/) | 2 | 3 | 2 | loop order decides combinations (coins outer) vs orderings (amount outer) |
| 98 | [LIS](98-LIS/) | 1 | 4 | 3 | best chain ending at i; patience sorting for O(n log n) |
| 99 | [LCS](99-LCS/) | 1 | 5 | 2 | prefix pairs; many "make equal / palindrome" problems are LCS + a formula |
| 100 | [Edit Distance](100-Edit-Distance/) | 1 | 3 | 3 | (i, j) table with diagonal / up / left moves; write the base row and column first |
| 101 | [Grid DP](101-Grid-DP/) | 2 | 5 | 3 | cell from its neighbours; go backwards for survival constraints; two walkers at once |
| 102 | [String DP](102-String-DP/) | 1 | 3 | 3 | isPal table / centre expansion; partition DP over prefixes |
| 103 | [Tree DP](103-Tree-DP/) | 2 | 3 | 2 | post-order returning a small state tuple; bend paths at each node |
| 104 | [State Machine DP](104-State-Machine-DP/) | 1 | 4 | 4 | draw the modes and arrows; one value per mode per step |
| 105 | [Bitmask DP](105-Bitmask-DP/) | 1 | 4 | 5 | n ≤ 20 → the used-set as a mask; (mask, last) for paths |
| 106 | [Digit DP](106-Digit-DP/) | 1 | 2 | 5 | build numbers digit by digit with tight / started / property state |
| 107 | [Probability DP](107-Probability-DP/) | 1 | 3 | 2 | push probability mass forward or average outcomes backward |
| 108 | [Rerooting DP](108-Rerooting-DP/) | 1 | 2 | 3 | answer for one root, then shift the root across each edge in O(1) |
| 999 | [Mixed Test](999-Mixed-Test/) | 11 unlabeled problems | | | identify the pattern yourself (folder is `999` because 99 = LCS) |

**How every DP file is laid out:** the plain recursion first (the brute force, and the random-test oracle), then memo, then table, then space or other improvements where they exist. Defining the **state in one sentence** is the hard part; the code follows from it.

Problems from CSES and GeeksforGeeks are written as plain functions (no stdin parsing) with the problem restated in my own words. Their tests use the official samples plus random cross-checks. Hamiltonian Flights uses my own small example instead.

Many classics repeat across patterns: Fibonacci, Climbing Stairs, House Robber, Coin Change, LCS, Edit Distance, LPS and others. Each repeat file shows that pattern's view (memo vs table vs one row vs reconstruction) and links to the full write-ups.

Run the whole stage: `../run-all.sh 09-Dynamic`
