# Pattern 69 · Multi-source BFS

## 1. Understand the concept — what problem does this pattern solve?
"For every cell, the distance to the **nearest** source" (nearest 0, nearest land, nearest thief, rotting time from all rotten oranges at once). Instead of running BFS from each cell, **put all sources in the queue at distance 0** and run one BFS. It behaves like a single BFS from a virtual super-source connected to every real source.

```
sources S at distance 0:      S . . S          0 1 1 0
one BFS spreads rings     →   . . . .    →     1 2 2 1
from all of them at once      . . . .          2 3 3 2
```
The first time a cell is reached, it's by its nearest source.

## 2. Understand brute force
Run a BFS from every cell to find its nearest source (O((RC)²)), or BFS from every source and take minima (O(#sources · RC)).

## 3. Understand optimisation — why the new approach is better
One BFS over all cells, O(R·C). Extensions:
- **simultaneous spreads** (rotting, fire vs player): BFS the hazard first to get its arrival times, then BFS the player only into cells it reaches strictly earlier;
- **max-min paths** (safest path): multi-source BFS for distances, then binary search the answer with a BFS check, or use a max-heap Dijkstra;
- **shortest bridge**: flood one island as the sources, then BFS outward until the other island.

## Template
```java
Deque<int[]> q = new ArrayDeque<>();
for (cells) if (isSource) { dist[r][c] = 0; q.add(new int[]{r, c}); } else dist[r][c] = -1;
while (!q.isEmpty()) {
    int[] p = q.poll();
    for (int[] d : DIRS) {
        int a = p[0] + d[0], b = p[1] + d[1];
        if (inside(a, b) && dist[a][b] == -1) { dist[a][b] = dist[p[0]][p[1]] + 1; q.add(new int[]{a, b}); }
    }
}
```

## Interview talk
> "Every cell wants its distance to the nearest source, so I start one BFS with all sources already in the queue at distance 0. BFS order guarantees each cell is first reached from its closest source, so it's one O(R·C) pass instead of one BFS per cell."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 994 Rotting Oranges](Easy/E01_RottingOranges.java) | simulate minute by minute O((RC)²) → multi-source BFS |
| Medium | [M01 · LC 542 01 Matrix](Medium/M01_ZeroOneMatrix.java) | BFS per cell → multi-source BFS → two-pass DP |
| Medium | [M02 · LC 1162 As Far from Land as Possible](Medium/M02_AsFarFromLand.java) | nearest land per water cell → multi-source BFS from land |
| Medium | [M03 · LC 1765 Map of Highest Peak](Medium/M03_HighestPeak.java) | — → heights = BFS distance from water |
| Medium | [M04 · LC 286 Walls and Gates](Medium/M04_WallsAndGates.java) | BFS per gate → all gates at once |
| Hard | [H01 · LC 934 Shortest Bridge](Hard/H01_ShortestBridge.java) | all pairs of island cells → flood island 1, BFS to island 2 |
| Hard | [H02 · LC 2812 Find the Safest Path](Hard/H02_SafestPath.java) | try all paths → BFS distances + binary search → max-heap Dijkstra |
| Hard | [H03 · CSES 1194 Monsters](Hard/H03_Monsters.java) | — → monsters' BFS times, then player BFS on strictly earlier cells |
