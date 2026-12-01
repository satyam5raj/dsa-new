# Pattern 65 · DFS

## 1. Understand the concept — what problem does this pattern solve?
**Depth-first search** goes as deep as possible along one branch, then backtracks. It answers:
- **reachability / flood fill**: which cells or nodes connect to this one?
- **region properties**: size, perimeter, whether a region touches the border;
- **path-based memoisation**: the longest path from a cell (DFS + memo when the moves form a DAG).

```
grid (1 = land):          dfs(0,0) → (0,1) → (1,1) → … all of island A marked
1 1 0 0                   next unvisited land (2,2) starts island B
0 1 0 0
0 0 1 1
```
Mark cells **as soon as you visit them** (or before pushing them) so each cell is processed once. For a grid, the "graph" is implicit: neighbours are the 4 directions.

## 2. Understand brute force
Restart a search from every cell for every question (O((RC)²)), or explore every simple path (exponential) when only reachability or a memoisable value is needed.

## 3. Understand optimisation — why the new approach is better
- One visited mark per cell → every flood fill is O(R·C) total.
- **Reverse the question**: instead of "which cells reach the ocean?", start **from the ocean/border** and walk uphill/inward (Pacific Atlantic, Surrounded Regions).
- **Memoise** when the moves form a DAG (strictly increasing paths): each cell's answer is computed once.
- **Label regions once** (id → size), then answer "what if I flip this cell?" by summing distinct neighbouring labels.
- Use an explicit stack for very large grids to avoid StackOverflow.

## Template
```java
void dfs(int[][] g, int r, int c) {
    if (r < 0 || r >= g.length || c < 0 || c >= g[0].length || g[r][c] != 1) return;
    g[r][c] = 2;                                   // mark visited
    dfs(g, r + 1, c); dfs(g, r - 1, c); dfs(g, r, c + 1); dfs(g, r, c - 1);
}
```

## Interview talk
> "Each region is a connected component of the implicit grid graph. I scan the cells, and from every unvisited land cell I run DFS that marks the whole region. Every cell is visited once, so it's O(R·C) time and O(R·C) worst-case stack. For border-related questions I start the DFS from the border instead."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 733 Flood Fill](Easy/E01_FloodFill.java) | repeated sweeps → DFS recursion → iterative stack |
| Easy | [E02 · LC 463 Island Perimeter](Easy/E02_IslandPerimeter.java) | DFS counting water edges → counting formula 4·land − 2·shared |
| Medium | [M01 · LC 200 Number of Islands](Medium/M01_NumberOfIslands.java) | DFS per unvisited land → BFS → union-find |
| Medium | [M02 · LC 695 Max Area of Island](Medium/M02_MaxAreaOfIsland.java) | DFS returning size |
| Medium | [M03 · LC 130 Surrounded Regions](Medium/M03_SurroundedRegions.java) | DFS from every 'O' region checking the border → DFS from the border |
| Medium | [M04 · LC 417 Pacific Atlantic Water Flow](Medium/M04_PacificAtlantic.java) | DFS from every cell → reverse DFS from both oceans |
| Medium | [M05 · LC 1306 Jump Game III](Medium/M05_JumpGameIII.java) | BFS → DFS with visited marking |
| Hard | [H01 · LC 329 Longest Increasing Path in a Matrix](Hard/H01_LongestIncreasingPath.java) | DFS from every cell (exponential) → DFS + memo O(RC) → topological peel |
| Hard | [H02 · LC 827 Making A Large Island](Hard/H02_MakingLargeIsland.java) | flip each 0 and recount O((RC)²) → label islands once + neighbour ids |
