# Pattern 67 · Connected Components

## 1. Understand the concept — what problem does this pattern solve?
A **connected component** is a maximal group of nodes that can all reach each other (undirected). Questions:
- how many groups (provinces, rooms, networks)?
- how big is each group (for pair counting, extra cables)?
- which groups have a property (closed islands = don't touch the border; complete components = every pair connected)?

```
0 — 1     3        components: {0,1,2}, {3}, {4,5}
 \ /               count = 3, sizes = 3, 1, 2
  2       4 — 5    unreachable pairs = Σ size_i · (n − size_i) / 2
```
Three interchangeable tools: **DFS**, **BFS**, **Union-Find**. Union-Find shines when edges arrive one by one or when you need sizes and counts quickly.

## 2. Understand brute force
Test reachability between every pair (O(n²·(V+E))), or recount everything after each edge.

## 3. Understand optimisation — why the new approach is better
One traversal labels all components in O(V + E). Then use counts and sizes:
- operations to connect a network = components − 1 (if there are at least n − 1 cables);
- stones removable = stones − components (stones in the same row or column are one component);
- a component is complete iff `edges == k(k−1)/2` for its k nodes.

## Template
```java
int[] parent = new int[n]; int[] size = new int[n]; int comps = n;
int find(int x) { while (parent[x] != x) x = parent[x] = parent[parent[x]]; return x; }
boolean union(int a, int b) {
    a = find(a); b = find(b);
    if (a == b) return false;
    if (size[a] < size[b]) { int t = a; a = b; b = t; }
    parent[b] = a; size[a] += size[b]; comps--;
    return true;
}
```

## Interview talk
> "These are connected components. I'll label them once with DFS or union-find in O(V + E) and then answer from component counts and sizes, instead of checking connectivity pair by pair."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 547 Number of Provinces](Easy/E01_NumberOfProvinces.java) | DFS on the matrix → union-find |
| Easy | [E02 · CSES 1192 Counting Rooms](Easy/E02_CountingRooms.java) | flood fill per room (DFS / BFS) |
| Medium | [M01 · LC 1319 Network Connected](Medium/M01_MakeConnected.java) | components − 1 (with the cable check) via DFS / UF |
| Medium | [M02 · LC 1254 Number of Closed Islands](Medium/M02_ClosedIslands.java) | DFS each island checking the border → sink border islands first |
| Medium | [M03 · LC 1020 Number of Enclaves](Medium/M03_NumberOfEnclaves.java) | per-cell reachability → flood from the border |
| Medium | [M04 · LC 2316 Count Unreachable Pairs](Medium/M04_UnreachablePairs.java) | pairwise reachability → component sizes, running sum |
| Hard | [H01 · LC 947 Most Stones Removed](Hard/H01_MostStonesRemoved.java) | DFS over stone pairs O(n²) → union rows with columns |
| Hard | [H02 · LC 2685 Count Complete Components](Hard/H02_CompleteComponents.java) | check every pair inside a component → count nodes and edges |
