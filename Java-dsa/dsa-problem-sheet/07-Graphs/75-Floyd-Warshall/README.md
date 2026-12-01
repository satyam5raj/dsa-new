# Pattern 75 · Floyd-Warshall

## 1. Understand the concept — what problem does this pattern solve?
**All-pairs** shortest paths (or reachability, best ratios, cheapest conversions) when n is small (≤ ~400). Dynamic programming over the set of allowed **intermediate** nodes:
```
dist_k[i][j] = min(dist_{k-1}[i][j], dist_{k-1}[i][k] + dist_{k-1}[k][j])
"either the best i→j path avoids node k, or it goes i→k→j"
```
Done in place with three loops, **k outermost**:
```java
for k: for i: for j: d[i][j] = min(d[i][j], d[i][k] + d[k][j]);
```
The same triple loop works on other "semirings": boolean OR/AND for reachability, max/min for bottleneck paths, and products for ratio chains.

## 2. Understand brute force
Run Dijkstra or BFS from every node (n × single-source), or enumerate paths. Per-source Dijkstra is O(n·E log n), often comparable, but Floyd is shorter to write, handles negative edges (no negative cycles), and answers O(1) queries afterwards.

## 3. Understand optimisation — why the new approach is better
O(n³) time, O(n²) memory, then any pair in O(1). For a dense graph with many queries it beats repeated searches. A diagonal `d[i][i] < 0` afterwards reveals negative cycles.

## Template
```java
long[][] d = new long[n][n];
for (long[] row : d) Arrays.fill(row, INF);
for (int i = 0; i < n; i++) d[i][i] = 0;
for (int[] e : edges) d[e[0]][e[1]] = Math.min(d[e[0]][e[1]], e[2]);
for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++)
    if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
```

## Interview talk
> "n is small and I need distances between many pairs, so I'll use Floyd-Warshall: allow intermediate nodes one at a time; each step asks whether going through k improves i → j. O(n³) once, then O(1) per query, and it works for reachability or ratios with the same loops."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · CSES 1672 Shortest Routes II](Easy/E01_ShortestRoutesII.java) | Dijkstra per query → Floyd once + O(1) queries |
| Medium | [M01 · LC 1334 City With Smallest Neighbors](Medium/M01_FindTheCity.java) | Dijkstra from each city → Floyd |
| Medium | [M02 · LC 1462 Course Schedule IV](Medium/M02_CourseScheduleIV.java) *(revisited)* | boolean Floyd = transitive closure |
| Medium | [M03 · LC 399 Evaluate Division](Medium/M03_EvaluateDivision.java) *(revisited)* | Floyd on ratio products |
| Hard | [H01 · LC 2976 Min Cost to Convert String I](Hard/H01_MinCostConvertString.java) | Dijkstra per character pair → 26-node Floyd |
