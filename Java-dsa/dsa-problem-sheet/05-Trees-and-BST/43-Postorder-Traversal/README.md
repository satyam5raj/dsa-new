# Pattern 43 · Postorder Traversal

## 1. Understand the concept — what problem does this pattern solve?
**Postorder = left, right, node.** The children are finished before the parent, so information flows **bottom-up**. Use it whenever a node's answer depends on its subtrees' answers: height, balance, subtree sums, subtree signatures, deleting nodes, moving coins, max path through a node.

```
        1           postorder: 4 5 2 3 1
       / \          node 2 knows h(4), h(5) before computing h(2);
      2   3         node 1 knows h(2), h(3) before computing h(1)
     / \
    4   5
```
The usual shape: each call **returns** a small summary of its subtree and may update a **global answer** using both children's summaries (a path that bends at this node).

## 2. Understand brute force
Call a helper (height, sum, serialize) separately for every node → each subtree is recomputed by each ancestor → O(n²) on skewed trees.

## 3. Understand optimisation — why the new approach is better
Return the helper's value from the same recursion. One post-order pass computes every subtree's summary exactly once → O(n). Examples:
- Balanced: return height, or −1 for "already unbalanced" (early exit).
- Duplicate subtrees: return an **id** for each subtree shape (id = map(left id, val, right id)) instead of rebuilding strings → O(n).
- Max path sum: return the best *downward* path; update the global with `left + node + right`.

## Template
```java
int post(TreeNode n) {
    if (n == null) return BASE;
    int L = post(n.left), R = post(n.right);
    best = Math.max(best, combineThrough(n, L, R));   // answer that bends here
    return extendUp(n, L, R);                         // what the parent can use
}
```
Iterative postorder: do preorder with "node, right, left" and reverse the output, or use one stack with a `lastVisited` pointer.

## Interview talk
> "A node needs results from both subtrees first, so it's postorder. Each call returns X for its subtree; at each node I combine the two children's X, update the global answer, and return X for the parent. Every node is processed once: O(n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 145 Postorder Traversal](Easy/E01_PostorderTraversal.java) | recursion → two stacks / reversed preorder → one stack with lastVisited |
| Easy | [E02 · LC 590 N-ary Postorder](Easy/E02_NaryPostorder.java) | recursion → stack + reverse |
| Easy | [E03 · LC 110 Balanced Binary Tree](Easy/E03_BalancedBinaryTree.java) | height() at every node O(n²) → return height or −1, O(n) |
| Medium | [M01 · LC 1110 Delete Nodes and Return Forest](Medium/M01_DeleteNodesReturnForest.java) | repeated delete + rescans → one postorder pass |
| Medium | [M02 · LC 652 Find Duplicate Subtrees](Medium/M02_FindDuplicateSubtrees.java) | compare all pairs → serialize strings O(n²) → integer subtree ids O(n) |
| Medium | [M03 · LC 979 Distribute Coins](Medium/M03_DistributeCoins.java) | simulate moves → excess flow per edge in postorder |
| Hard | [H01 · LC 124 Binary Tree Max Path Sum](Hard/H01_MaxPathSum.java) | every pair of nodes → best-downward-gain postorder |
| Hard | [H02 · LC 968 Binary Tree Cameras](Hard/H02_BinaryTreeCameras.java) *(revisited)* | iterative postorder with state codes |
