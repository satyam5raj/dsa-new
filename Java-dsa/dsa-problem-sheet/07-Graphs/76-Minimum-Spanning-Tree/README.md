# Pattern 76 · Minimum Spanning Tree

## 1. Understand the concept — what problem does this pattern solve?
"Connect **everything** at **minimum total cost**": roads, cables, pipes, points. A spanning tree of n nodes uses exactly n − 1 edges and no cycle. The **minimum** one is found greedily thanks to the **cut property**: for any split of the nodes into two sides, the cheapest edge crossing the split belongs to some MST.

| Algorithm | Idea | Cost | Best for |
|---|---|---|---|
| **Kruskal** | sort edges; add an edge if it joins two different components (DSU) | O(E log E) | sparse edge lists |
| **Prim** | grow one tree; always add the cheapest edge leaving it (heap or O(n²) scan) | O(E log V) / O(V²) | dense graphs, implicit complete graphs |

```
edges by weight: (a,b,1) (b,c,2) (a,c,3) (c,d,4)
Kruskal: take 1 ✓, 2 ✓, 3 ✗ (a,c already joined), 4 ✓ → total 7
```
Tricks: a **virtual node** turns "build a well here for cost w" into an edge; **include/exclude** an edge and recompute the MST to classify edges as critical or pseudo-critical.

## 2. Understand brute force
Try every subset of n − 1 edges and keep the cheapest that connects everything. That is C(E, n−1), which is hopeless beyond tiny graphs.

## 3. Understand optimisation — why the new approach is better
The greedy choice is provably safe (cut property), so a sort plus a DSU, or a heap, finds the optimum in near-linear time. For complete geometric graphs (all pairs of points), O(n²) Prim avoids materialising n² edges in a heap.

## Template (Kruskal)
```java
Arrays.sort(edges, (a, b) -> a[2] - b[2]);
long total = 0; int used = 0;
for (int[] e : edges) if (union(e[0], e[1])) { total += e[2]; if (++used == n - 1) break; }
return used == n - 1 ? total : -1;          // -1: graph not connected
```

## Interview talk
> "We need to connect all nodes as cheaply as possible, which is an MST. Kruskal sorts the edges and takes each edge that joins two different components, using union-find. By the cut property this greedy choice is always safe. It's O(E log E). For a dense or implicit complete graph, I'd use Prim's O(V²) version."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · CSES 1675 Road Reparation](Easy/E01_RoadReparation.java) | all edge subsets → Kruskal |
| Medium | [M01 · LC 1584 Min Cost to Connect All Points](Medium/M01_MinCostConnectPoints.java) | Kruskal on n² edges → O(n²) array Prim |
| Medium | [M02 · LC 1135 Connecting Cities With Minimum Cost](Medium/M02_ConnectingCities.java) | Kruskal with connectivity check |
| Hard | [H01 · LC 1168 Optimize Water Distribution](Hard/H01_OptimizeWater.java) | try well subsets → virtual node + MST |
| Hard | [H02 · LC 1489 Critical and Pseudo-Critical Edges](Hard/H02_CriticalPseudoCritical.java) | enumerate all MSTs → exclude/force each edge + Kruskal |
