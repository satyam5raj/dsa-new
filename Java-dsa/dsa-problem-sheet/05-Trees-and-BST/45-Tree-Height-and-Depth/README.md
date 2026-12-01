# Pattern 45 · Tree Height and Depth

## 1. Understand the concept — what problem does this pattern solve?
Two measurements that sound alike but flow in opposite directions:

| | Definition | Direction | Computed by |
|---|---|---|---|
| **Depth** of a node | edges/nodes from the **root** down to it | top-down | pass `depth + 1` to children (preorder/BFS) |
| **Height** of a node | edges/nodes from it down to its **deepest leaf** | bottom-up | `1 + max(h(left), h(right))` (postorder) |

```
          1        depth 0, height 3
         / \
        2   3      depth 1; height(2) = 2, height(3) = 1
       /
      4            depth 2, height 1
```
Questions like "deepest leaves", "minimum depth", "smallest subtree containing all deepest nodes", "height after removing a subtree" are all about combining these two numbers.

## 2. Understand brute force
Recompute heights or depths from scratch inside a loop: `height()` for every node, a fresh DFS for every query, or one pass to find the max depth followed by a second pass to collect nodes at that depth.

## 3. Understand optimisation — why the new approach is better
- Return height from the same postorder that needs it (no recomputation).
- BFS answers "shallowest leaf" and "last level" questions **as soon as the level is reached**.
- Return a **pair** (height, answer node) to solve "subtree with all deepest nodes" in one pass.
- Precompute per node: depth, height, and the best height **outside** each subtree (from the top) → answer many removal queries in O(1) each.

## Template
```java
// bottom-up height
int height(TreeNode n) { return n == null ? 0 : 1 + Math.max(height(n.left), height(n.right)); }
// top-down depth
void walk(TreeNode n, int depth) { if (n == null) return; use(n, depth); walk(n.left, depth + 1); walk(n.right, depth + 1); }
```

## Interview talk
> "Depth goes down from the root, so I pass it as a parameter; height comes up from the leaves, so I return it. When I need both, I compute heights in one postorder and depths in one preorder, then combine."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 104 Maximum Depth](Easy/E01_MaxDepth.java) *(revisited)* | top-down depth vs bottom-up height |
| Easy | [E02 · LC 111 Minimum Depth](Easy/E02_MinDepth.java) | naive min (wrong with one child) → correct recursion → BFS first leaf |
| Easy | [E03 · LC 559 N-ary Max Depth](Easy/E03_NaryMaxDepth.java) | recursion over children → BFS levels |
| Medium | [M01 · LC 1302 Deepest Leaves Sum](Medium/M01_DeepestLeavesSum.java) | two passes (depth, then sum) → one DFS with reset → BFS last level |
| Medium | [M02 · LC 865 Smallest Subtree with All Deepest](Medium/M02_SubtreeWithAllDeepest.java) | depth() per node O(n²) → return (height, node) pair O(n) |
| Hard | [H01 · LC 2458 Height After Subtree Removal](Hard/H01_HeightAfterRemovalQueries.java) | recompute per query O(n·q) → depth + height + best-outside precompute O(n + q) |
