# Pattern 93 · 1D DP

## 1. Understand the concept — what problem does this pattern solve?
The state is a **single index**: "the best/count for the prefix ending at i", or "for the suffix starting at i". Each `dp[i]` looks back a **fixed small number** of steps (i−1, i−2), or over a **bounded window** (the last k characters, the last few digits).
```
House Robber:  dp[i] = max(dp[i-1], dp[i-2] + nums[i])
Decode Ways:   dp[i] = (one digit ok ? dp[i-1] : 0) + (two digits ok ? dp[i-2] : 0)
Word Break:    ok[j] = OR over word lengths L of (ok[j-L] && s[j-L..j) ∈ dict)
Counting Bits: bits[i] = bits[i >> 1] + (i & 1)
```
Many problems **reduce** to a known 1D DP. Delete and Earn turns into House Robber over values, and House Robber II is two House Robber runs.

## 2. Understand brute force
Recursion over the choice at each index (take/skip, a 1- or 2-character piece, which word comes next). That's exponential.

## 3. Understand optimisation — why the new approach is better
There are n states and each does O(1) or O(window) work, so the total is O(n) or O(n·k). When dp[i] only reads a constant number of previous cells, the space drops to O(1) (Pattern 92).

Steps for a new problem:
1. What does `dp[i]` mean, in words? Use a prefix or suffix.
2. What is the **last decision** that produced position i?
3. What are the base cases (empty prefix)? Where is the answer: `dp[n]`, or the max over all i?

## Template
```java
long[] dp = new long[n + 1];
dp[0] = BASE;
for (int i = 1; i <= n; i++)
    for (each last move m that is valid at i)
        dp[i] = combine(dp[i], dp[i - len(m)] ⊕ value(m));
return dp[n];
```

## Interview talk
> "Let dp[i] be the answer for the first i elements. The last piece is one of a few choices, each pointing back to a smaller prefix, so dp[i] combines those. That's linear, and since I only look back two steps, constant space."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 70 Climbing Stairs](Easy/E01_ClimbingStairs.java) *(revisited)* | recursion → dp[i] → generalised step sets |
| Easy | [E02 · LC 746 Min Cost Climbing Stairs](Easy/E02_MinCostClimbingStairs.java) *(revisited)* | recursion → dp[i] |
| Easy | [E03 · LC 338 Counting Bits](Easy/E03_CountingBits.java) | popcount each → dp[i>>1] → dp[i & (i−1)] |
| Medium | [M01 · LC 198 House Robber](Medium/M01_HouseRobber.java) *(revisited)* | take/skip recursion → dp[i] |
| Medium | [M02 · LC 213 House Robber II](Medium/M02_HouseRobberII.java) *(revisited)* | two linear runs |
| Medium | [M03 · LC 740 Delete and Earn](Medium/M03_DeleteAndEarn.java) | simulate the game → bucket values + House Robber |
| Medium | [M04 · LC 91 Decode Ways](Medium/M04_DecodeWays.java) *(revisited)* | recursion → dp over prefixes |
| Medium | [M05 · LC 139 Word Break](Medium/M05_WordBreak.java) *(revisited)* | recursion → ok[j] over prefixes |
| Hard | [H01 · LC 639 Decode Ways II](Hard/H01_DecodeWaysII.java) | expand every '*' → dp with multiplicities |
| Hard | [H02 · LC 1416 Restore The Array](Hard/H02_RestoreTheArray.java) | recursion → dp[i] over ≤ 10-digit windows |
