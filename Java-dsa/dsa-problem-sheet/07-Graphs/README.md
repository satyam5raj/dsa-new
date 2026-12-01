# Stage 7 — Graphs

| # | Pattern | Easy | Medium | Hard | One-line idea |
|---|---|---|---|---|---|
| 64 | [Graph Representation](64-Graph-Representation/) | 3 | 4 | 1 | edge list → adjacency list; degrees answer structural questions |
| 65 | [DFS](65-DFS/) | 2 | 5 | 2 | flood fill / regions; start from the border; memoise on DAGs |
| 66 | [BFS](66-BFS/) | 2 | 4 | 4 | unweighted shortest path over well-designed states |
| 67 | [Connected Components](67-Connected-Components/) | 2 | 4 | 2 | label components once, answer from counts and sizes |
| 68 | [Cycle Detection](68-Cycle-Detection/) | 2 | 4 | 3 | undirected: parent / DSU; directed: 3 colours / Kahn; functional: timestamps |
| 69 | [Multi-source BFS](69-Multi-source-BFS/) | 1 | 4 | 3 | all sources at distance 0 in one BFS |
| 70 | [Bipartite Graph](70-Bipartite-Graph/) | 1 | 3 | 1 | 2-colouring; an odd cycle breaks it |
| 71 | [Topological Sort](71-Topological-Sort/) | 1 | 4 | 3 | Kahn's in-degree queue; DP in topo order |
| 72 | [Union Find](72-Union-Find/) | 2 | 4 | 3 | path compression + union by size; merge via shared keys |
| 73 | [Dijkstra](73-Dijkstra/) | 1 | 4 | 3 | min-heap on distance, non-negative weights; any monotone cost |
| 74 | [Bellman-Ford](74-Bellman-Ford/) | 1 | 2 | 1 | V−1 relaxation rounds; negative cycles; k-edge limits |
| 75 | [Floyd-Warshall](75-Floyd-Warshall/) | 1 | 3 | 1 | all pairs via intermediate k; works for reachability and ratios |
| 76 | [Minimum Spanning Tree](76-Minimum-Spanning-Tree/) | 1 | 2 | 2 | cut property; virtual nodes; exclude/force edges |
| 77 | [Kruskal and Prim](77-Kruskal-and-Prim/) | 1 | 2 | 1 | sorted edges + DSU vs heap/array growth; offline threshold queries |
| 78 | [0-1 BFS](78-0-1-BFS/) | 1 | 2 | 1 | deque: 0-edges to the front, 1-edges to the back |
| 79 | [Strongly Connected Components](79-Strongly-Connected-Components/) | 1 | 2 | 1 | Kosaraju / Tarjan; condensation is a DAG |
| 80 | [Bridges and Articulation Points](80-Bridges-and-Articulation-Points/) | 1 | 3 | 1 | Tarjan low-link; iterative for deep graphs |
| 81 | [Eulerian Path and Circuit](81-Eulerian-Path-and-Circuit/) | 1 | 2 | 2 | degree conditions + Hierholzer |
| 99 | [Mixed Test](99-Mixed-Test/) | 10 unlabeled problems | | | identify the pattern yourself |

Problems from CSES and GeeksforGeeks are written as plain functions (no stdin parsing) with the problem restated in my own words. Their tests use the official samples plus random cross-checks.

Several problems repeat across patterns (Course Schedule, Redundant Connection, Evaluate Division, Network Delay Time…). The repeat files show that pattern's view and link to the full write-up.

Run the whole stage: `../run-all.sh 07-Graphs`
