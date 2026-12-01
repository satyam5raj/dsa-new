# Pattern 79 · Strongly Connected Components

## 1. Understand the concept — what problem does this pattern solve?
In a **directed** graph, a strongly connected component (SCC) is a maximal set of nodes where **every node reaches every other**. Collapsing each SCC to one node gives the **condensation**, which is always a **DAG**. That lets you apply DAG techniques (topological order, DP) to graphs with cycles.
```
1 → 2 → 3 → 1   (SCC A = {1,2,3})        condensation:  A → B
        ↓                                                   
        4 ⇄ 5   (SCC B = {4,5})
```
Two classic linear-time algorithms:
- **Kosaraju**: (1) DFS and record finish order; (2) on the **reversed** graph, DFS in decreasing finish order. Each DFS tree is one SCC.
- **Tarjan**: one DFS with discovery times and `low` links; a node with `low == disc` roots an SCC, popped from a stack.

## 2. Understand brute force
For every pair (u, v), test whether u reaches v and v reaches u (n BFS runs → O(n·(n + m))), then group the nodes.

## 3. Understand optimisation — why the new approach is better
Kosaraju and Tarjan are O(n + m). With the condensation:
- "is the whole graph strongly connected?" means one SCC;
- "max coins collectable" becomes a longest-path DP on the condensed DAG, with node weight = coins in the SCC.

## Template (Kosaraju, iterative-friendly idea)
```java
order = finishOrderDFS(graph);                 // pass 1
for (int v : reverse(order)) if (comp[v] == -1) { dfsAssign(reversedGraph, v, nextId++); }   // pass 2
```

## Interview talk
> "Mutual reachability in a directed graph means strongly connected components. Kosaraju runs one DFS to get finishing order, then DFSs the reversed graph in reverse finishing order, and each tree is an SCC. Contracting SCCs gives a DAG, where I can do topological DP."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · GFG Kosaraju (count SCCs)](Easy/E01_KosarajuSCC.java) | pairwise reachability → Kosaraju → Tarjan |
| Medium | [M01 · CSES 1682 Flight Routes Check](Medium/M01_FlightRoutesCheck.java) | BFS from every city → BFS from 1 forward + reversed |
| Medium | [M02 · CSES 1683 Planets and Kingdoms](Medium/M02_PlanetsAndKingdoms.java) | reachability matrix → Kosaraju labels |
| Hard | [H01 · CSES 1686 Coin Collector](Hard/H01_CoinCollector.java) | DFS over walks → SCC condensation + DAG DP |
