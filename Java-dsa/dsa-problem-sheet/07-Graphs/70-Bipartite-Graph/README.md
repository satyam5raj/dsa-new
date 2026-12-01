# Pattern 70 · Bipartite Graph

## 1. Understand the concept — what problem does this pattern solve?
A graph is **bipartite** if its nodes can be split into two groups so that every edge goes **between** the groups. In other words, it can be **2-coloured**. Equivalent: **no odd-length cycle**.
```
1 — 2                 colour 1 red, 2 blue, 3 red, 4 blue  ✓
|   |
4 — 3      add edge 1—3 → triangle 1-2-3 (odd cycle) → impossible
```
Uses: split people into two teams with dislikes across, schedule into two shifts, check whether a constraint graph has an odd conflict. Related idea: **greedy colouring** when the maximum degree is small (k + 1 colours always suffice for max degree k).

## 2. Understand brute force
Try all 2ⁿ assignments of groups and check every edge, which is O(2ⁿ · E).

## 3. Understand optimisation — why the new approach is better
BFS/DFS colouring: colour a start node 0 and its neighbours 1, and so on. The colour of every node in a component is **forced** by the start, so one pass decides everything: O(V + E). A neighbour with the same colour is a conflict (odd cycle).
Union-find variant: all neighbours of u go in one set, which must not contain u.
**BFS layers** also give the longest "group chain" in a bipartite component (the max number of groups = eccentricity + 1).

## Template
```java
int[] color = new int[n]; Arrays.fill(color, -1);
for (int s = 0; s < n; s++) if (color[s] == -1) {
    color[s] = 0; Deque<Integer> q = new ArrayDeque<>(List.of(s));
    while (!q.isEmpty()) { int u = q.poll();
        for (int v : adj.get(u)) {
            if (color[v] == -1) { color[v] = 1 - color[u]; q.add(v); }
            else if (color[v] == color[u]) return false;      // odd cycle
        } }
}
return true;
```

## Interview talk
> "Bipartite means 2-colourable. I colour each uncoloured component with BFS, alternating colours along edges. Since the start's colour forces all the others, any edge between same-coloured nodes means an odd cycle and the answer is no. O(V + E)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · CSES 1668 Building Teams](Easy/E01_BuildingTeams.java) | all 2ⁿ splits → BFS 2-colouring |
| Medium | [M01 · LC 785 Is Graph Bipartite?](Medium/M01_IsBipartite.java) | 2ⁿ splits → BFS colouring → union-find |
| Medium | [M02 · LC 886 Possible Bipartition](Medium/M02_PossibleBipartition.java) | dislike graph 2-colouring (DFS) |
| Medium | [M03 · LC 1042 Flower Planting No Adjacent](Medium/M03_FlowerPlanting.java) | backtracking over colours → greedy (degree ≤ 3, 4 colours) |
| Hard | [H01 · LC 2493 Max Number of Groups](Hard/H01_MagnificentSets.java) | — → bipartite check + BFS from every node per component |
