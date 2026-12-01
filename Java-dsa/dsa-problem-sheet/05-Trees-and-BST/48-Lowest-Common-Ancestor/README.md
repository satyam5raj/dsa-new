# Pattern 48 · Lowest Common Ancestor

## 1. Understand the concept — what problem does this pattern solve?
The **LCA** of p and q is the deepest node that has both of them in its subtree. It is where the paths `root → p` and `root → q` split, so anything about the **path between two nodes** goes through it:
```
dist(p, q) = depth(p) + depth(q) − 2·depth(lca)
path(p, q) = p ↑ … ↑ lca ↓ … ↓ q
```
```
            3              LCA(5, 1) = 3      LCA(6, 4) = 5      LCA(5, 4) = 5 (a node is its own ancestor)
          /   \
         5     1
        / \   / \
       6   2 0   8
          / \
         7   4
```

## 2. Understand brute force
Record the root-to-p path and the root-to-q path (lists), then walk both from the root until they differ. Or store parent pointers, mark all ancestors of p, and climb from q. Both are O(n) per query, and O(n·q) for many queries.

## 3. Understand optimisation — why the new approach is better
- **Single postorder (binary tree)**: return p or q when found; a node receiving non-null from both sides is the LCA. One pass, no lists.
- **BST**: compare values. Both smaller → go left, both larger → go right, otherwise here. O(h), no recursion needed.
- **Many queries**: **binary lifting**: `up[j][v]` = the 2^j-th ancestor. Jump in powers of two → O(log n) per query after O(n log n) setup. Combine with per-node prefix counts for path aggregates.

## Template
```java
TreeNode lca(TreeNode n, TreeNode p, TreeNode q) {
    if (n == null || n == p || n == q) return n;
    TreeNode L = lca(n.left, p, q), R = lca(n.right, p, q);
    if (L != null && R != null) return n;      // p and q are on different sides
    return L != null ? L : R;
}
```

## Interview talk
> "The LCA is where the two root paths split. In one postorder, each call returns whichever of p or q it found below. If both sides return something, this node is the split point. For a BST I just compare values. For many queries on a static tree, I'd precompute binary lifting."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 235 LCA of a BST](Easy/E01_LcaBST.java) | root paths + compare → value comparison, iterative O(h) |
| Medium | [M01 · LC 236 LCA of a Binary Tree](Medium/M01_LcaBinaryTree.java) | root paths → parent map + ancestor set → single postorder |
| Medium | [M02 · LC 1123 LCA of Deepest Leaves](Medium/M02_LcaDeepestLeaves.java) | find deepest leaves + pairwise LCA → (height, node) postorder |
| Medium | [M03 · LC 2096 Step-By-Step Directions](Medium/M03_StepByStepDirections.java) | BFS on tree-as-graph → two root paths, strip common prefix |
| Hard | [H01 · LC 1483 Kth Ancestor of a Tree Node](Hard/H01_KthAncestor.java) | walk k parents O(k) → binary lifting O(log k) |
| Hard | [H02 · LC 2846 Min Edge Weight Equilibrium Queries](Hard/H02_EdgeWeightEquilibrium.java) | walk each path + count → prefix counts from root + binary-lifting LCA |
