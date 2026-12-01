# Pattern 80 · Bridges and Articulation Points

## 1. Understand the concept — what problem does this pattern solve?
Single points of failure in an **undirected** network:
- a **bridge** is an edge whose removal disconnects the graph (critical connection, necessary road);
- an **articulation point** (cut vertex) is a node whose removal disconnects it (necessary city).

**Tarjan's low-link** finds both in one DFS:
```
disc[u] = DFS discovery time
low[u]  = smallest disc reachable from u's subtree using tree edges + ONE back edge
tree edge u → v is a BRIDGE           iff  low[v] >  disc[u]   (v's subtree can't climb back to u or above)
u (not root) is an ARTICULATION POINT iff  low[v] >= disc[u]  for some child v
root is an articulation point         iff  it has ≥ 2 DFS children
```

## 2. Understand brute force
Remove each edge (or vertex) and test connectivity with BFS/DFS: O(E·(V + E)) or O(V·(V + E)).

## 3. Understand optimisation — why the new approach is better
One DFS computes all `low` values in O(V + E). Careful details:
- skip only the **edge** to the parent (by edge id), not every edge to the parent's node, so parallel edges are handled;
- use an iterative DFS for very deep graphs (10⁵ nodes).

Grid shortcut (Min Days to Disconnect Island): the answer is always 0, 1 or 2. Corner cells have at most 2 neighbours, so removing 2 always works. Check 0 (already disconnected), then whether any single land cell is an articulation point.

## Template
```java
void dfs(int u, int parentEdge) {
    disc[u] = low[u] = timer++;
    for (int[] e : adj.get(u)) {                     // e = {v, edgeId}
        if (e[1] == parentEdge) continue;
        if (disc[e[0]] == -1) {
            dfs(e[0], e[1]);
            low[u] = Math.min(low[u], low[e[0]]);
            if (low[e[0]] > disc[u]) bridges.add(e[1]);
        } else low[u] = Math.min(low[u], disc[e[0]]);
    }
}
```

## Interview talk
> "Removing one edge or node at a time and re-checking connectivity is quadratic. Tarjan's DFS tracks for each node the earliest discovery time its subtree can reach through one back edge. If a child's subtree can't reach above the current node, that tree edge is a bridge. If it can't reach strictly above, the node is a cut vertex. One pass, O(V + E)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · GFG Articulation Point I](Easy/E01_ArticulationPoints.java) | remove each vertex + DFS → Tarjan low-link |
| Medium | [M01 · LC 1192 Critical Connections](Medium/M01_CriticalConnections.java) | remove each edge + DFS → Tarjan bridges |
| Medium | [M02 · CSES 2076 Necessary Roads](Medium/M02_NecessaryRoads.java) | iterative Tarjan bridges (deep graphs) |
| Medium | [M03 · CSES 2077 Necessary Cities](Medium/M03_NecessaryCities.java) | iterative Tarjan articulation points |
| Hard | [H01 · LC 1568 Min Days to Disconnect Island](Hard/H01_MinDaysDisconnect.java) | try 1 and 2 removals → answer ≤ 2 + articulation point check |
