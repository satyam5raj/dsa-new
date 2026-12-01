# Pattern 74 · Bellman-Ford

## 1. Understand the concept — what problem does this pattern solve?
Shortest paths when Dijkstra's assumptions break:
- **negative edge weights** (Dijkstra may settle a node too early);
- **"at most k edges"** limits (Dijkstra optimises distance, not edge count);
- **negative-cycle detection** (arbitrage, infinite score).

**Relax every edge, V − 1 times.** After round i, every shortest path that uses ≤ i edges is correct. A shortest simple path has at most V − 1 edges, so V − 1 rounds suffice. If round V can still improve something, a negative cycle is reachable.
```
round 1: paths with ≤ 1 edge correct
round 2: paths with ≤ 2 edges correct
…
round V: any improvement ⇒ negative cycle
```
For "at most k edges", run exactly k rounds and **relax from a copy of the previous round**, so that one round can't chain several edges.

## 2. Understand brute force
Enumerate all paths up to a length limit (exponential), or run Dijkstra on states (node, edges used), which is O(k·E log(kV)) and needs care.

## 3. Understand optimisation — why the new approach is better
Bellman-Ford is O(V·E), simple, and handles negatives. Stop early when a round changes nothing. **SPFA** (queue-based Bellman-Ford) only re-relaxes nodes whose distance changed, which is often much faster in practice (same worst case).

## Template
```java
long[] d = new long[n]; Arrays.fill(d, INF); d[src] = 0;
for (int i = 0; i < n - 1; i++) {
    boolean changed = false;
    for (int[] e : edges) if (d[e[0]] != INF && d[e[0]] + e[2] < d[e[1]]) { d[e[1]] = d[e[0]] + e[2]; changed = true; }
    if (!changed) break;
}
// one more round: any improvement → negative cycle reachable from src
```

## Interview talk
> "Weights can be negative (or there's an edge-count limit), so Dijkstra is out. Bellman-Ford relaxes all edges V − 1 times; after round i, all shortest paths with up to i edges are correct. An improvement in an extra round means a negative cycle. It's O(V·E)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 743 Network Delay Time](Easy/E01_NetworkDelayTime.java) *(revisited)* | Bellman-Ford with early stop vs SPFA |
| Medium | [M01 · LC 787 Cheapest Flights Within K Stops](Medium/M01_CheapestFlightsKStops.java) | DFS over paths → k+1 rounds of Bellman-Ford → BFS by stops |
| Medium | [M02 · CSES 1673 High Score](Medium/M02_HighScore.java) | — → longest path via negated Bellman-Ford + "cycle on a 1→n route" check |
| Hard | [H01 · CSES 1197 Cycle Finding](Hard/H01_CycleFinding.java) | — → Bellman-Ford from a virtual source, rebuild the cycle via parents |
