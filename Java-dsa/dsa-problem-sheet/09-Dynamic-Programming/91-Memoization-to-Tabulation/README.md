# Pattern 91 · Memoization → Tabulation

## 1. Understand the concept — what problem does this pattern solve?
Memoization is **top-down**: start at the big problem and recurse, caching on the way. Tabulation is **bottom-up**: fill a table from the base cases upward, in an order where every dependency is already filled.
```
memo:  solve(n) → solve(n-1) → … → base      (recursion stack, cache lookups)
table: dp[0], dp[1], …, dp[n]                (plain loop)
```
Both compute the same states with the same recurrence. They differ only in the order of evaluation.

## 2. Understand brute force
Plain recursion (exponential), then the memoized recursion from Pattern 90. Memo is correct, but:
- deep recursion can overflow the stack (n = 10⁵);
- every call pays function-call and cache-check overhead;
- you can't easily drop old rows to save space.

## 3. Understand optimisation — why the new approach is better
The conversion recipe:
1. **Table shape** = the memo's shape (`dp[i]`, `dp[i][j]`).
2. **Base cases** become the initial cells.
3. **Loop order**: if `solve(i)` calls `solve(i+1)`, fill i from high to low. If it calls `solve(i-1)`, fill low to high. For 2-D, make sure both dependencies (e.g. `dp[i-1][j]` and `dp[i][j-1]`) are already filled.
4. The **answer cell** is the memo's initial call.

Tabulation needs no recursion and has a tight loop, and it opens the door to space optimisation (Pattern 92). Memo can win when only a few states are reachable.

## Template
```java
int[] dp = new int[n + 1];
dp[0] = base;
for (int i = 1; i <= n; i++)
    dp[i] = combine(dp[i - 1], dp[i - 2], ...);   // the same recurrence as the memo
return dp[n];
```

## Interview talk
> "Here's the memoized recursion; to make it iterative I fill the same table in dependency order. dp[i] depends on smaller indices, so I loop upward. Same O(n·k) time, no recursion depth, and now I can see that only the last row is used."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 746 Min Cost Climbing Stairs](Easy/E01_MinCostClimbingStairs.java) | recursion → memo → table → two vars |
| Easy | [E02 · LC 118 Pascal's Triangle](Easy/E02_PascalsTriangle.java) | recursive C(r,c) → memo → row-by-row table |
| Medium | [M01 · LC 64 Minimum Path Sum](Medium/M01_MinimumPathSum.java) | recursion → memo (r,c) → 2-D table → 1 row |
| Medium | [M02 · LC 322 Coin Change](Medium/M02_CoinChange.java) | recursion → memo on amount → table / BFS |
| Medium | [M03 · LC 91 Decode Ways](Medium/M03_DecodeWays.java) | recursion → memo on i → table → two vars |
| Hard | [H01 · LC 1143 Longest Common Subsequence](Hard/H01_LongestCommonSubsequence.java) | recursion → memo (i,j) → 2-D table |
| Hard | [H02 · LC 32 Longest Valid Parentheses](Hard/H02_LongestValidParentheses.java) *(revisited)* | check every substring → stack → dp[i] table |
