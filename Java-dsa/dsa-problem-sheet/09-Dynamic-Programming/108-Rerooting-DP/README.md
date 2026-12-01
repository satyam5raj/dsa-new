# Pattern 108 · Rerooting DP

## 1. Understand the concept — what problem does this pattern solve?
Some tree questions ask for an answer **for every node as the root**: the farthest distance from each node, the sum of distances from each node, the reversals needed if each node is the root, the guesses that are correct for each root. Running a full DFS per root costs O(n²).

**Rerooting** does it in two passes:
1. **Down pass** (post-order from an arbitrary root): compute subtree values such as `size[v]` and `down[v]`.
2. **Up pass** (pre-order): **move the root from a parent p to a child c** and update the answer in O(1):
   ```
   sum of distances:  ans[c] = ans[p] − size[c] + (n − size[c])
                      (c's subtree gets 1 closer, everyone else gets 1 farther)
   edge reversals:    ans[c] = ans[p] + (edge p→c points down ? +1 : −1)
   farthest node:     up[c] = 1 + max(up[p], best down-branch of p not going through c)  → keep the top two
   ```

## 2. Understand brute force
Root the tree at every node and run a full DFS or BFS each time: O(n²). With n = 2·10⁵ that's 4·10¹⁰.

## 3. Understand optimisation — why the new approach is better
Moving the root across one edge changes only that edge's direction. Every other parent–child relationship stays the same, so the new answer is the old one plus a correction that depends on that single edge. That gives O(n) total. For "max" style quantities, store the **best and second-best** child values, so removing one child's contribution is still O(1).

Use iterative BFS orders (forward for the up pass, reverse for the down pass) to avoid recursion overflow on deep trees.

## Template
```java
// order = BFS order from root 0, parent[] filled
for (int i = n - 1; i >= 0; i--) { int v = order[i]; /* down[v] from children */ }
ans[0] = fullAnswerAtRoot;
for (int i = 1; i < n; i++)     { int c = order[i], p = parent[c]; ans[c] = shift(ans[p], c); }
```

## Interview talk
> "Computing from every root is O(n²). Instead I compute the answer for one root, then see how it changes when the root moves to a neighbour. Only the edge between them flips, so the update is O(1) given subtree sizes. A second pass spreads the answer to every node in O(n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · CSES 1132 Tree Distances I](Easy/E01_TreeDistancesI.java) | BFS from each node → two diameter BFS → rerooting (top-two) |
| Medium | [M01 · LC 310 Minimum Height Trees](Medium/M01_MinHeightTrees.java) *(revisited)* | height from every root → rerooting heights |
| Medium | [M02 · LC 2858 Minimum Edge Reversals So Every Node Is Reachable](Medium/M02_MinEdgeReversals.java) | DFS per root → reroot ±1 |
| Hard | [H01 · LC 834 Sum of Distances in Tree](Hard/H01_SumOfDistances.java) | BFS per node → sizes + reroot |
| Hard | [H02 · LC 2581 Count Number of Possible Root Nodes](Hard/H02_PossibleRoots.java) | count guesses per root → reroot ±1 per guess edge |
| Hard | [H03 · CSES 1133 Tree Distances II](Hard/H03_TreeDistancesII.java) | BFS per node → sizes + reroot (long sums) |
