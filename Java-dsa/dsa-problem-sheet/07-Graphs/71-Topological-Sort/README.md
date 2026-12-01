# Pattern 71 · Topological Sort

## 1. Understand the concept — what problem does this pattern solve?
Order the nodes of a **DAG** so every edge u → v has u before v: prerequisites before courses, ingredients before recipes, letters by the alien order. If no such order exists, the graph has a cycle.

**Kahn's algorithm (BFS on in-degrees):**
```
in-degree: how many prerequisites remain
queue all nodes with in-degree 0 → pop one, output it, decrement its successors,
queue any successor that drops to 0. If output < n → cycle.
```
**DFS post-order:** finish a node after all its successors; the reverse of the finish order is a topological order.

Extras that ride on the same pass:
- **longest path / earliest finish time** in a DAG (process in topo order and relax);
- **transitive closure** for queries "is a a prerequisite of b?";
- **two-level ordering** (sort groups, then items within groups).

## 2. Understand brute force
Try permutations until one respects every edge (n!), or repeatedly scan all nodes for one with no remaining prerequisites (O(V·(V + E))).

## 3. Understand optimisation — why the new approach is better
Kahn processes each node and edge once: O(V + E). A min-heap instead of a queue gives the lexicographically smallest order. DP along the order gives longest paths, finish times and reachability in the same complexity (reachability sets cost O(V²/64) with bitsets).

## Template
```java
int[] indeg = new int[n];
for (int[] e : edges) { adj.get(e[0]).add(e[1]); indeg[e[1]]++; }
Deque<Integer> q = new ArrayDeque<>();
for (int i = 0; i < n; i++) if (indeg[i] == 0) q.add(i);
List<Integer> order = new ArrayList<>();
while (!q.isEmpty()) { int u = q.poll(); order.add(u); for (int v : adj.get(u)) if (--indeg[v] == 0) q.add(v); }
// order.size() < n → cycle
```

## Interview talk
> "Dependencies form a directed graph, and I need an order that respects every edge. With Kahn's algorithm I repeatedly take nodes that have no unmet prerequisites. If I can't take all of them, there's a cycle. It's O(V + E), and the same order lets me compute longest paths or finish times by relaxing edges as I go."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · CSES 1679 Course Schedule](Easy/E01_CourseScheduleOrder.java) | permutations → Kahn → DFS post-order |
| Medium | [M01 · LC 207 Course Schedule](Medium/M01_CourseSchedule.java) *(revisited)* | Kahn count vs colours |
| Medium | [M02 · LC 210 Course Schedule II](Medium/M02_CourseScheduleII.java) | repeated scans → Kahn → DFS reverse post-order |
| Medium | [M03 · LC 1462 Course Schedule IV](Medium/M03_CourseScheduleIV.java) | DFS per query → topo order + reachability bitsets → Floyd–Warshall |
| Medium | [M04 · LC 2115 All Possible Recipes](Medium/M04_FindAllRecipes.java) | repeated passes until stable → Kahn on ingredients |
| Hard | [H01 · LC 269 Alien Dictionary](Hard/H01_AlienDictionary.java) | permutations of letters → edges from adjacent words + Kahn |
| Hard | [H02 · LC 2050 Parallel Courses III](Hard/H02_ParallelCoursesIII.java) | DFS longest path without memo → Kahn with earliest finish times |
| Hard | [H03 · LC 1203 Sort Items by Groups](Hard/H03_SortItemsByGroups.java) | — → two-level topological sort |
