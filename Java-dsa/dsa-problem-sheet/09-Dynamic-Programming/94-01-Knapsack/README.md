# Pattern 94 · 0/1 Knapsack

## 1. Understand the concept — what problem does this pattern solve?
Each item can be **taken at most once**. Taking it uses some of a limited **capacity** (weight, budget, count of 0s and 1s, number of members) and gives some value. You want the best value or the number of ways.

State: `dp[i][c]` = the best using the first i items with capacity c:
```
dp[i][c] = max( dp[i-1][c],                         // skip item i
                dp[i-1][c - w[i]] + v[i] )          // take it (if it fits)
```
Many problems are knapsacks in disguise:
- partition into equal halves → can a subset reach S/2?
- assign + or − signs → count the subsets with sum (S + target)/2;
- smash stones → split into two groups as close as possible.

## 2. Understand brute force
Try all 2ⁿ subsets, or recurse on take/skip for each item. That's exponential in n.

## 3. Understand optimisation — why the new approach is better
The state is (item index, remaining capacity), so there are n·C states with O(1) work each. That's O(n·C) instead of O(2ⁿ). (It's *pseudo*-polynomial: fast when C is small.)

**One-row trick**: iterate capacity **from high to low**. Then `dp[c - w]` still holds the previous item's row, so each item is used at most once. (Going low to high would let an item be reused, which is the unbounded knapsack of Pattern 95.)

Multi-dimensional capacity (474: zeros *and* ones) gives `dp[a][b]`, with both loops going downward. "At least P profit" is handled by capping the profit dimension at P (879). Two-sided problems keep the **difference** as the state (956).

## Template
```java
int[] dp = new int[C + 1];
for (int i = 0; i < n; i++)
    for (int c = C; c >= w[i]; c--)              // DOWNWARD: each item once
        dp[c] = Math.max(dp[c], dp[c - w[i]] + v[i]);
return dp[C];
```

## Interview talk
> "Each item is taken or not, and the only thing that matters for the future is the capacity left. So the state is (item, capacity), O(n·C). With one array I loop capacity downward so the same item isn't counted twice."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · GFG 0-1 Knapsack](Easy/E01_Knapsack01.java) | subsets → 2-D table → 1 row downward |
| Easy | [E02 · CSES 1158 Book Shop](Easy/E02_BookShop.java) | subsets → 1-row knapsack on price |
| Medium | [M01 · LC 416 Partition Equal Subset Sum](Medium/M01_PartitionEqualSubsetSum.java) | subsets → boolean knapsack to S/2 → BitSet shift |
| Medium | [M02 · LC 494 Target Sum](Medium/M02_TargetSum.java) | 2ⁿ sign choices → memo (i, sum) → count subsets = (S+T)/2 |
| Medium | [M03 · LC 1049 Last Stone Weight II](Medium/M03_LastStoneWeightII.java) | every smash order → reachable subset sums near S/2 |
| Medium | [M04 · LC 474 Ones and Zeroes](Medium/M04_OnesAndZeroes.java) | subsets → 2-D capacity knapsack |
| Hard | [H01 · LC 879 Profitable Schemes](Hard/H01_ProfitableSchemes.java) | subsets → dp[members][min(profit, P)] |
| Hard | [H02 · LC 956 Tallest Billboard](Hard/H02_TallestBillboard.java) | 3ⁿ assignments → dp over the height difference |
