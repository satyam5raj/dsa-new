# Pattern 101 · Grid DP

## 1. Understand the concept — what problem does this pattern solve?
You move through a grid in a **restricted direction**: right/down, down to one of three neighbours, or down a triangle. The cell's position is the state, and its value combines the cells you could have come from:
```
dp[r][c] = cell(r, c) ⊕ combine(dp[r-1][c], dp[r][c-1])          right/down moves
dp[r][c] = cell(r, c) + min(dp[r-1][c-1], dp[r-1][c], dp[r-1][c+1])  falling path
```
Harder variations:
- **fill backwards** when the constraint depends on the future. In Dungeon Game, HP must stay ≥ 1 all along the path, so compute "HP needed from here" starting at the princess.
- **two walkers at once** (Cherry Pickup I/II). Move both in the same step so a shared cell is counted once. The state is `(step, r1, r2)` or `(row, c1, c2)`.
- **shape DP** (Maximal Square): `dp = 1 + min(up, left, up-left)` is the side of the largest square ending here.

## 2. Understand brute force
Enumerate every path: C(m+n−2, m−1) for right/down moves, 3^rows for falling paths. For two walkers, the brute force is the product of their path counts.

## 3. Understand optimisation — why the new approach is better
Each cell is computed once from O(1) neighbours, so it's **O(m·n)**. Only the previous row is read, so a single row is enough. For two walkers there are O(n³) states with 9 transitions each, instead of (paths)².

Questions to settle before coding:
- Which direction does information flow? Forward for counts and sums, backward for "minimum needed to survive".
- What do blocked cells and borders give: 0, ∞ or −∞?
- Are there shared cells (two walkers)? Then count them once.

## Template
```java
int[] dp = new int[n];
for (int r = 0; r < m; r++)
    for (int c = 0; c < n; c++)
        dp[c] = grid[r][c] + best(dp[c] /* up */, c > 0 ? dp[c - 1] : INF /* left */);
```

## Interview talk
> "Each cell can only be reached from a couple of neighbours, so its best value is its own cost plus the best of those. I fill row by row, keeping one row. For constraints like 'never drop below 1 HP' I go backwards from the goal, because what I need depends on what comes after."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 62 Unique Paths](Easy/E01_UniquePaths.java) *(revisited)* | path count table |
| Easy | [E02 · LC 118 Pascal's Triangle](Easy/E02_PascalsTriangle.java) *(revisited)* | triangle grid = path counts |
| Medium | [M01 · LC 63 Unique Paths II](Medium/M01_UniquePathsII.java) | DFS → table with obstacles → one row |
| Medium | [M02 · LC 64 Minimum Path Sum](Medium/M02_MinimumPathSum.java) *(revisited)* | table + rebuilding the path |
| Medium | [M03 · LC 120 Triangle](Medium/M03_Triangle.java) | all paths → top-down → bottom-up one row |
| Medium | [M04 · LC 221 Maximal Square](Medium/M04_MaximalSquare.java) | check every square → 1 + min(3 neighbours) |
| Medium | [M05 · LC 931 Minimum Falling Path Sum](Medium/M05_MinFallingPathSum.java) | 3^n paths → row-by-row dp |
| Hard | [H01 · LC 174 Dungeon Game](Hard/H01_DungeonGame.java) | all paths → binary search + forward check → backward dp |
| Hard | [H02 · LC 741 Cherry Pickup](Hard/H02_CherryPickup.java) | greedy two trips ✗ / all path pairs → two walkers dp[k][r1][r2] |
| Hard | [H03 · LC 1463 Cherry Pickup II](Hard/H03_CherryPickupII.java) | 9^rows → dp[row][c1][c2] |
