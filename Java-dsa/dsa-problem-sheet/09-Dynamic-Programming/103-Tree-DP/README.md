# Pattern 103 · Tree DP

## 1. Understand the concept — what problem does this pattern solve?
The answer for a subtree depends only on the answers of its children. So you run a **post-order DFS** that returns a small **tuple of states** per node:

| Problem | State returned by `dfs(node)` |
|---|---|
| Diameter | height (longest downward path); update a global with `h1 + h2` |
| House Robber III | (best if node robbed, best if not) |
| Tree Matching | (best if node unmatched, best if matched with a child) |
| Distribute Coins | coins − nodes in the subtree (the excess that must cross the parent edge) |
| Cameras | NOT_COVERED / COVERED / HAS_CAMERA |
| Longest path with different adjacent characters | longest valid downward chain; combine the top two children |

Pattern: **combine the children's states into the parent's state, and record a "path through this node" answer globally** when a path can bend at the node.

## 2. Understand brute force
Try every subset of nodes (robbed, matched, camera'd): 2ⁿ. Or, for path problems, start a DFS from every node: O(n²).

## 3. Understand optimisation — why the new approach is better
Each node is visited once and does O(children) work, so the total is **O(n)**. The tuple carries exactly the information the parent needs about the child ("was the child taken?"), which is what lets the parent decide without re-examining the subtree.

General trees (CSES) use adjacency lists. Root the tree anywhere (say node 1) and track the parent. For deep trees (n = 2·10⁵) use an **iterative** DFS order, because Java recursion would overflow.

## Template
```java
int[] dfs(Node v) {                      // returns {stateA, stateB}
    int[] res = base(v);
    for (Node c : children(v)) {
        int[] r = dfs(c);
        res = combine(res, r);           // e.g. take = v.val + Σ skip_c ; skip = Σ max(take_c, skip_c)
    }
    global = Math.max(global, pathThrough(v));
    return res;
}
```

## Interview talk
> "I'll do a post-order DFS where each node returns a pair: the best for its subtree when the node is used, and when it isn't. A parent that is used forces its children to be unused. Otherwise each child picks its better option. It's one pass, O(n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 543 Diameter of Binary Tree](Easy/E01_DiameterOfBinaryTree.java) *(revisited)* | height from every node O(n²) → one DFS |
| Easy | [E02 · CSES 1131 Tree Diameter](Easy/E02_TreeDiameter.java) | BFS from every node → two BFS → DP top-two depths |
| Medium | [M01 · LC 337 House Robber III](Medium/M01_HouseRobberIII.java) | grandchildren recursion → memo → (rob, skip) pair |
| Medium | [M02 · LC 979 Distribute Coins in Binary Tree](Medium/M02_DistributeCoins.java) *(revisited)* | edge flows recomputed per edge → excess DP |
| Medium | [M03 · CSES 1130 Tree Matching](Medium/M03_TreeMatching.java) | edge subsets → (free, matched) DP → greedy from the leaves |
| Hard | [H01 · LC 968 Binary Tree Cameras](Hard/H01_BinaryTreeCameras.java) *(revisited)* | node subsets → 3-state DP |
| Hard | [H02 · LC 2246 Longest Path With Different Adjacent Characters](Hard/H02_LongestPathDifferentChars.java) *(revisited)* | DFS from every node → top-two chains |
