# Pattern 95 · Unbounded Knapsack

## 1. Understand the concept — what problem does this pattern solve?
This is the knapsack again, but **each item can be used any number of times**: coins, rod pieces, square numbers, ticket types, digits.
```
0/1:        dp[i][c] = max(dp[i-1][c], dp[i-1][c-w] + v)     // after taking, move to the NEXT item
unbounded:  dp[i][c] = max(dp[i-1][c], dp[i][c-w]   + v)     // after taking, STAY on the same item
```
The single difference is that `dp[i]` replaces `dp[i-1]` in the "take" branch.

## 2. Understand brute force
Recursion: at capacity c, try every item that fits and recurse on c − w. This is exponential, and it also counts orderings more than once unless you fix the item order.

## 3. Understand optimisation — why the new approach is better
With one array, loop capacity **upward**. Then `dp[c - w]` may already include the current item, which is exactly what "reuse allowed" means. Time is O(n·C).

**Combinations vs permutations** (when counting ways):
- items in the **outer** loop and capacity in the inner loop → each multiset counted once (Coin Change II);
- capacity in the **outer** loop and items in the inner loop → every ordering counted (Combination Sum IV, Pattern 97).

Some problems also have a math shortcut: Integer Break uses as many 3s as possible, and Perfect Squares follows Lagrange's four-square theorem.

## Template
```java
int[] dp = new int[C + 1];           // fill with ±∞ / 0 / 1 depending on max/min/count
for (int[] item : items)
    for (int c = item.w; c <= C; c++) // UPWARD: the item can be reused
        dp[c] = best(dp[c], dp[c - item.w] + item.v);
```

## Interview talk
> "Items can repeat, so after taking one I stay on the same item. In the 1-D array that means iterating capacity upward, so dp[c − w] can already include this item. If I'm counting combinations, items go in the outer loop so each multiset is counted once."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · GFG Rod Cutting](Easy/E01_RodCutting.java) | try every first cut → dp over length |
| Medium | [M01 · LC 322 Coin Change](Medium/M01_CoinChange.java) *(revisited)* | recursion → unbounded min-knapsack |
| Medium | [M02 · LC 518 Coin Change II](Medium/M02_CoinChangeII.java) | recursion with index → 2-D → 1-D (coins outer) |
| Medium | [M03 · LC 279 Perfect Squares](Medium/M03_PerfectSquares.java) | recursion → dp → BFS → four-square theorem |
| Medium | [M04 · LC 343 Integer Break](Medium/M04_IntegerBreak.java) | recursion → dp → greedy threes |
| Hard | [H01 · LC 1449 Form Largest Integer With Digits That Add up to Target](Hard/H01_LargestNumberWithCost.java) | enumerate digit multisets → max-count dp + greedy rebuild |
| Hard | [H02 · LC 983 Minimum Cost For Tickets](Hard/H02_MinCostTickets.java) | recursion over days → dp over calendar days |
