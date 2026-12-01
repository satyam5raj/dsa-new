# Pattern 77 · Kruskal and Prim

## 1. Understand the concept — what problem does this pattern solve?
Two ways to build a minimum spanning tree, and the **edge-sorting + DSU** idea reused beyond MSTs.

| | Kruskal | Prim |
|---|---|---|
| Grows | a **forest** that merges | **one tree** from a start node |
| Picks | globally cheapest edge that joins two components | cheapest edge leaving the tree |
| Needs | sorted edge list + DSU | adjacency + heap (or O(V²) arrays) |
| Shines | sparse graphs, offline edge processing | dense / implicit complete graphs |

**Offline queries with thresholds** (Edge Length Limited Paths): sort the edges and the queries by limit, add edges below each query's limit to a DSU, then answer `find(p) == find(q)`. This is Kruskal's sweep used for something other than an MST.

## 2. Understand brute force
Per query, BFS over the edges below the limit (O(Q·(V + E))), or for MSTs, enumerate subsets.

## 3. Understand optimisation — why the new approach is better
Sorting once lets both MSTs and threshold queries add edges **monotonically**: a DSU never needs to undo anything, so the total is O((E + Q) log) instead of Q full searches.

## Template (Prim with a heap)
```java
boolean[] in = new boolean[n]; long total = 0; int taken = 0;
PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);   // {weight, node}
pq.add(new int[]{0, start});
while (!pq.isEmpty() && taken < n) {
    int[] t = pq.poll(); if (in[t[1]]) continue;
    in[t[1]] = true; total += t[0]; taken++;
    for (int[] e : adj.get(t[1])) if (!in[e[0]]) pq.add(new int[]{e[1], e[0]});
}
```

## Interview talk
> "Both are greedy and correct by the cut property. Kruskal sorts edges and merges components with union-find. Prim grows one tree, always taking the cheapest edge leaving it. With sorted queries, the Kruskal sweep also answers 'connected using only edges below x' offline."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1584 Min Cost to Connect All Points](Easy/E01_MinCostConnectPoints.java) *(revisited)* | Kruskal vs Prim side by side |
| Medium | [M01 · LC 1135 Connecting Cities](Medium/M01_ConnectingCities.java) *(revisited)* | heap Prim with connectivity check |
| Medium | [M02 · LC 1697 Edge Length Limited Paths](Medium/M02_EdgeLengthLimitedPaths.java) | BFS per query → offline sort + DSU sweep |
| Hard | [H01 · LC 1489 Critical / Pseudo-Critical Edges](Hard/H01_CriticalPseudoCritical.java) *(revisited)* | Prim-based check vs Kruskal-based |
