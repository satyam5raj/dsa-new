# Pattern 68 · Cycle Detection

## 1. Understand the concept — what problem does this pattern solve?
Does the graph contain a cycle? Which edge closes it, which nodes lie on it, and how long is it? The method depends on the graph type:

| Graph | Method | Cycle found when… |
|---|---|---|
| **Undirected** | DFS with parent | a neighbour is visited and isn't the node we came from |
| **Undirected** | Union-Find | an edge joins two nodes already in the same set |
| **Directed** | 3-colour DFS (white/grey/black) | an edge reaches a **grey** node (on the current path) |
| **Directed** | Kahn's topological sort | some nodes never reach in-degree 0 |
| **Functional** (out-degree 1) | follow pointers with timestamps / Floyd | you revisit a node in the current walk |

```
directed:  0 → 1 → 2           DFS(0): grey {0}, grey {0,1}, grey {0,1,2}
                ↖___↙            2 → 1 and 1 is grey → cycle 1 → 2 → 1
```

## 2. Understand brute force
For every edge, remove it and test whether its endpoints are still connected; or enumerate paths looking for one that returns to its start (exponential).

## 3. Understand optimisation — why the new approach is better
- One DFS or one union-find pass: O(V + E).
- **Colours** separate "on the current path" (grey) from "fully explored" (black). Black nodes are proven safe, so they're never re-explored.
- **Functional graphs** (each node has one outgoing edge): every component is one cycle with trees hanging into it. Walk each node once with visit-time stamps to find every cycle and its length in O(n).
- Kahn's leftover nodes (in-degree never reaching 0) are exactly the nodes that lie on, or lead into, cycles.

## Template
```java
int[] color = new int[n];                 // 0 white, 1 grey (on stack), 2 black (done)
boolean hasCycle(int u) {
    color[u] = 1;
    for (int v : adj.get(u)) {
        if (color[v] == 1) return true;                 // back edge
        if (color[v] == 0 && hasCycle(v)) return true;
    }
    color[u] = 2;
    return false;
}
```

## Interview talk
> "For a directed graph I use three colours: grey means on the current DFS path. An edge into a grey node closes a cycle. Black nodes are fully explored and safe, so each node is processed once, O(V + E). For an undirected graph, union-find flags the first edge whose endpoints are already connected."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 141 Linked List Cycle](Easy/E01_LinkedListCycle.java) *(revisited)* | a list is a functional graph: visited set vs Floyd |
| Easy | [E02 · CSES 1669 Round Trip](Easy/E02_RoundTrip.java) | try every edge removal → DFS with parent, rebuild the cycle |
| Medium | [M01 · LC 207 Course Schedule](Medium/M01_CourseSchedule.java) | DFS from every node without memo → 3-colour DFS → Kahn |
| Medium | [M02 · LC 684 Redundant Connection](Medium/M02_RedundantConnection.java) | remove each edge + connectivity test → union-find |
| Medium | [M03 · LC 802 Find Eventual Safe States](Medium/M03_EventualSafeStates.java) | DFS per node → 3-colour memo → reverse-graph Kahn |
| Medium | [M04 · LC 1559 Detect Cycles in 2D Grid](Medium/M04_DetectCyclesGrid.java) | DFS with parent cell → union-find on equal neighbours |
| Hard | [H01 · LC 2360 Longest Cycle in a Graph](Hard/H01_LongestCycle.java) | walk from every node O(n²) → timestamps per walk O(n) |
| Hard | [H02 · LC 685 Redundant Connection II](Hard/H02_RedundantConnectionII.java) | remove each edge + validate tree → two candidates + union-find |
| Hard | [H03 · LC 2127 Max Employees Invited](Hard/H03_MaxEmployeesInvited.java) | try seatings → functional graph: max(big cycle, Σ 2-cycles + arms) |
