# Pattern 64 · Graph Representation

## 1. Understand the concept — what problem does this pattern solve?
Graph problems arrive as **edge lists**, **adjacency matrices**, grids, or implicit rules. Step one is always to turn the input into a structure you can walk:

| Representation | Memory | "neighbours of u" | "is (u,v) an edge?" | Use when |
|---|---|---|---|---|
| Edge list `[[u,v],…]` | O(E) | O(E) scan | O(E) | input format, Kruskal |
| Adjacency list `List<List<Integer>>` | O(V+E) | O(deg u) | O(deg u) | almost always |
| Adjacency matrix `boolean[V][V]` | O(V²) | O(V) | O(1) | dense graphs, small V |
| Degree arrays `in[], out[]` | O(V) | — | — | many questions need only these |

```
edges [[0,1],[0,2],[1,2],[2,3]]     adj: 0 → [1,2]   1 → [0,2]   2 → [0,1,3]   3 → [2]
                                    degree: 0:2  1:2  2:3  3:1
```
Degrees alone answer many questions: a star's centre, the town judge (in = n−1, out = 0), nodes nobody points to (sources), leaves (degree 1).

## 2. Understand brute force
Answer every query by rescanning the edge list (O(E) per neighbour lookup), or test reachability/properties by trying all paths.

## 3. Understand optimisation — why the new approach is better
Build the adjacency list once (O(V+E)), and every traversal then costs O(V+E). Use degree counts when the question is about **structure** rather than **paths**. Use a weighted adjacency list for relationships such as ratios (a/b = 2 ⇒ edge a→b with weight 2, b→a with weight ½).

## Template
```java
List<List<Integer>> adj = new ArrayList<>();
for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }   // undirected
int[] indeg = new int[n];
for (int[] e : edges) indeg[e[1]]++;                                           // directed
```

## Interview talk
> "First I'll build an adjacency list from the edge list, which is O(V + E). For this question, in- and out-degrees are enough, so I don't need a traversal. For reachability I'd run BFS or DFS over the adjacency list."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1791 Center of Star Graph](Easy/E01_FindCenter.java) | degree counts → compare the first two edges O(1) |
| Easy | [E02 · LC 997 Find the Town Judge](Easy/E02_TownJudge.java) | check every candidate against all trusts → in/out degree → single score |
| Easy | [E03 · LC 1971 Find if Path Exists](Easy/E03_ValidPath.java) | scan edges repeatedly → adjacency list + BFS/DFS → union-find |
| Medium | [M01 · LC 133 Clone Graph](Medium/M01_CloneGraph.java) | — → DFS with old→new map → BFS |
| Medium | [M02 · LC 841 Keys and Rooms](Medium/M02_KeysAndRooms.java) | repeated sweeps → DFS/BFS from room 0 |
| Medium | [M03 · LC 1557 Min Vertices to Reach All Nodes](Medium/M03_MinVertices.java) | reachability from every subset → in-degree zero nodes |
| Medium | [M04 · LC 399 Evaluate Division](Medium/M04_EvaluateDivision.java) | weighted graph + DFS per query → weighted union-find |
| Hard | [H01 · LC 310 Minimum Height Trees](Hard/H01_MinHeightTrees.java) | BFS from every node O(n²) → peel leaves layer by layer O(n) |
