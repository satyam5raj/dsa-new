# Pattern 73 · Dijkstra

## 1. Understand the concept — what problem does this pattern solve?
Shortest paths from one source when edges have **non-negative weights** (BFS only works when every weight is 1). Dijkstra always settles the unsettled node with the **smallest tentative distance**. With non-negative weights no later path can be shorter, so that distance is final.

```
      1        A settled (0) → B = 1, C = 4
  A ─────▶ B   B settled (1) → C = min(4, 1 + 2) = 3
  │        │   C settled (3)
 4│        │2
  ▼        ▼
  C ◀──────┘
```
With a min-heap of (dist, node) and lazy skipping of stale entries, it runs in O((V + E) log V).

Generalisations with the same skeleton:
- **any monotone path cost**: max edge on the path (minimum effort), product of probabilities (max-heap), time-dependent costs;
- **counting shortest paths**: `ways[v] += ways[u]` when equal, reset when better;
- **multiple Dijkstras** (from src1, src2, and from dest on the reversed graph) to combine paths through a meeting node.

## 2. Understand brute force
Try all paths (exponential), or Bellman-Ford relaxation O(V·E), or pick the minimum unsettled node by scanning (O(V²), which is fine for dense graphs).

## 3. Understand optimisation — why the new approach is better
The heap finds the next node in O(log V), so the total is O((V + E) log V). Skip a popped entry whose distance is larger than the recorded one (lazy deletion), so you never need decrease-key.

## Template
```java
long[] dist = new long[n]; Arrays.fill(dist, Long.MAX_VALUE); dist[src] = 0;
PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
pq.add(new long[]{0, src});
while (!pq.isEmpty()) {
    long[] top = pq.poll(); int u = (int) top[1];
    if (top[0] > dist[u]) continue;                       // stale
    for (int[] e : adj.get(u)) {                          // e = {v, w}
        long nd = dist[u] + e[1];
        if (nd < dist[e[0]]) { dist[e[0]] = nd; pq.add(new long[]{nd, e[0]}); }
    }
}
```

## Interview talk
> "Weights are non-negative, so Dijkstra applies. I keep a min-heap of tentative distances. The smallest one popped is final because any other route would go through a node at least that far away, and edges can't decrease the total. Stale heap entries are skipped, which gives O((V + E) log V)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · CSES 1671 Shortest Routes I](Easy/E01_ShortestRoutesI.java) | Bellman-Ford O(VE) → array Dijkstra O(V²) → heap Dijkstra |
| Medium | [M01 · LC 743 Network Delay Time](Medium/M01_NetworkDelayTime.java) | Bellman-Ford → Dijkstra → Floyd for all pairs |
| Medium | [M02 · LC 1631 Path With Minimum Effort](Medium/M02_MinimumEffortPath.java) | binary search + BFS → Dijkstra on max edge → Kruskal-style DSU |
| Medium | [M03 · LC 1514 Path with Maximum Probability](Medium/M03_MaxProbability.java) | Bellman-Ford → max-heap Dijkstra on products |
| Medium | [M04 · LC 1976 Number of Ways to Arrive](Medium/M04_CountWaysToArrive.java) | enumerate shortest paths → Dijkstra + ways counting |
| Hard | [H01 · LC 778 Swim in Rising Water](Hard/H01_SwimInRisingWater.java) | binary search + DFS → Dijkstra on max height → DSU by height |
| Hard | [H02 · LC 882 Reachable Nodes in Subdivided Graph](Hard/H02_ReachableSubdivided.java) | expand all new nodes + BFS → Dijkstra on original nodes |
| Hard | [H03 · LC 2203 Min Weighted Subgraph With Required Paths](Hard/H03_MinWeightedSubgraph.java) | try meeting nodes with repeated Dijkstra → three Dijkstras total |
