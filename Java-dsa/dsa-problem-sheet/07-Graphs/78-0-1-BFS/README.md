# Pattern 78 · 0-1 BFS

## 1. Understand the concept — what problem does this pattern solve?
Shortest paths where every edge costs **0 or 1**: walking free versus paying to remove an obstacle, following an arrow free versus paying to change it, staying in a lane free versus a side jump. Dijkstra works, but a **deque** gives the same order in linear time:
- edge of weight **0** → push the neighbour to the **front** (same distance as now);
- edge of weight **1** → push to the **back** (distance + 1).

The deque always holds nodes of at most two consecutive distances, sorted, so it behaves like Dijkstra's heap with O(1) operations.
```
deque: [d d d | d+1 d+1]      pop front (distance d)
 0-edge → front (still d)     1-edge → back (d+1)
```

## 2. Understand brute force
Dijkstra with a heap (O(E log V)) or Bellman-Ford (O(VE)). Plain BFS is wrong here, because it treats 0-edges as costing 1.

## 3. Understand optimisation — why the new approach is better
O(V + E) with a deque, with no log factor and very simple code. Like Dijkstra, a node may be pushed more than once. Skip it when its popped distance is stale.
Related twist: **time-dependent waiting** (Minimum Time to Visit a Cell) breaks the 0/1 structure, so use Dijkstra with a parity adjustment.

## Template
```java
int[] dist = …INF; dist[src] = 0;
Deque<Integer> dq = new ArrayDeque<>(List.of(src));
while (!dq.isEmpty()) {
    int u = dq.pollFirst();
    for (Edge e : adj(u)) {
        int nd = dist[u] + e.w;                       // w ∈ {0, 1}
        if (nd < dist[e.v]) {
            dist[e.v] = nd;
            if (e.w == 0) dq.addFirst(e.v); else dq.addLast(e.v);
        }
    }
}
```

## Interview talk
> "Edge costs are only 0 or 1, so instead of a heap I use a deque. Zero-cost moves go to the front and unit-cost moves to the back. The deque stays sorted by distance, giving Dijkstra's order in O(V + E)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1824 Minimum Sideway Jumps](Easy/E01_MinSidewayJumps.java) | Dijkstra on (point, lane) → 0-1 BFS → DP over points |
| Medium | [M01 · LC 2290 Min Obstacle Removal](Medium/M01_MinObstacleRemoval.java) | Dijkstra → 0-1 BFS (obstacle = 1, empty = 0) |
| Medium | [M02 · LC 1368 Min Cost to Make a Valid Path](Medium/M02_MinCostValidPath.java) | Dijkstra → 0-1 BFS (follow arrow = 0, change = 1) |
| Hard | [H01 · LC 2577 Min Time to Visit a Cell](Hard/H01_MinTimeVisitCell.java) | BFS over (cell, time) → Dijkstra with parity waiting |
