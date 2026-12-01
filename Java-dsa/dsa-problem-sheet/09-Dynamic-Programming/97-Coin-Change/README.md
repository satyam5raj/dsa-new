# Pattern 97 · Coin Change

## 1. Understand the concept — what problem does this pattern solve?
Make an amount from denominations. Four questions come up, and each has a slightly different DP:

| Question | Recurrence | Loop order |
|---|---|---|
| fewest coins | `dp[a] = min(dp[a], dp[a-c] + 1)` | any |
| # **ordered** sequences (1+2 ≠ 2+1) | `dp[a] += dp[a-c]` | **amount outer**, coins inner |
| # **combinations** (multisets) | `dp[a] += dp[a-c]` | **coins outer**, amount inner (upward) |
| limited copies of each coin | bounded knapsack: for each type, try 0..count copies | types outer, amount downward |

The ordered/unordered difference is the classic interview trap. Same recurrence, but swapping the loops changes what gets counted.

## 2. Understand brute force
Recursion over the next coin, which is exponential. Without a coin index it also counts every ordering, so it gives the wrong answer for "combinations".

## 3. Understand optimisation — why the new approach is better
Each amount is a state, and there are k transitions per state, so it's O(k·amount). For bounded counts it's O(Σ count·amount). The loop order **decides the semantics**:
- coins outer: after processing coin c, `dp[a]` only uses coins ≤ c, which forces one canonical order per multiset;
- amount outer: at every amount every coin may come last, so all orders are counted.

Greedy (always take the largest coin) works only for "canonical" coin systems like 1/5/10/25. It fails on [1,3,4] for 6.

## Template
```java
// combinations
dp[0] = 1;
for (int c : coins) for (int a = c; a <= x; a++) dp[a] += dp[a - c];
// ordered sequences
dp[0] = 1;
for (int a = 1; a <= x; a++) for (int c : coins) if (c <= a) dp[a] += dp[a - c];
```

## Interview talk
> "First I ask whether order matters. If it doesn't, coins go in the outer loop so each multiset is built in one fixed order. If it does, amount goes outside and any coin can be the last one. For the minimum count the order doesn't matter."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · CSES 1634 Minimizing Coins](Easy/E01_MinimizingCoins.java) | recursion → dp[amount] |
| Easy | [E02 · CSES 1635 Coin Combinations I](Easy/E02_CoinCombinationsI.java) | recursion → amount-outer dp (ordered) |
| Medium | [M01 · LC 322 Coin Change](Medium/M01_CoinChange.java) *(revisited)* | dp + rebuilding the coins used |
| Medium | [M02 · LC 518 Coin Change II](Medium/M02_CoinChangeII.java) *(revisited)* | memo (i, a) → coins-outer dp |
| Medium | [M03 · CSES 1636 Coin Combinations II](Medium/M03_CoinCombinationsII.java) | recursion with index → coins-outer dp (unordered) |
| Hard | [H01 · LC 2585 Number of Ways to Earn Points](Hard/H01_WaysToEarnPoints.java) | recursion → bounded knapsack count |
| Hard | [H02 · LC 377 Combination Sum IV](Hard/H02_CombinationSumIV.java) *(revisited)* | ordered count = amount-outer dp |
