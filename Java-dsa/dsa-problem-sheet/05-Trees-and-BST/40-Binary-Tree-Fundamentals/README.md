# Pattern 40 · Binary Tree Fundamentals

## 1. Understand the concept — what problem does this pattern solve?
A binary tree is recursive: a node plus a left tree plus a right tree. Almost every tree question becomes:
> **"If I knew the answer for the left subtree and the right subtree, how would I get the answer for this node?"**

```
            1             depth(1) = 1 + max(depth(2), depth(3))
          /   \           depth(2) = 1 + max(depth(4), depth(null))
         2     3          depth(null) = 0          ← base case
        /
       4
```
Three things to decide every time:
1. **Base case**: what does `null` return? (0, true, null, an empty list…)
2. **What to return upward**: one number? a pair (height, balanced)? a state (covered / has camera)?
3. **Combine**: how the node uses its children's answers (and, sometimes, a global best updated on the way).

Two pointers into two trees at once (Same Tree, Symmetric Tree) is the same idea with a pair of nodes.

## 2. Understand brute force
Recompute things repeatedly: call `height()` inside every node (O(n²)), compare a subtree with every node using a full traversal each time, copy values into arrays and rebuild, or try every subset of nodes (cameras).

## 3. Understand optimisation — why the new approach is better
- **One post-order pass** that returns everything the parent needs → O(n).
- **Use the shape**: a complete tree's perfect subtrees have 2^h − 1 nodes (Count Complete Tree Nodes in O(log² n)).
- **Reuse existing pointers** (`next`, Morris-style rewiring) for O(1) extra space.
- **Return a state, not a value** (cameras: 0 = needs cover, 1 = has camera, 2 = covered) → greedy DP.

## Template
```java
Result solve(TreeNode node) {
    if (node == null) return BASE;
    Result L = solve(node.left), R = solve(node.right);
    return combine(node, L, R);        // optionally update a global answer here
}
```

## Interview talk
> "I'll define what the recursive call returns for a subtree, handle null, then combine the two children's results at the node. Each node is visited once, so it's O(n) time and O(h) stack."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 104 Maximum Depth](Easy/E01_MaxDepth.java) | BFS count levels → recursion 1 + max → iterative DFS stack |
| Easy | [E02 · LC 100 Same Tree](Easy/E02_SameTree.java) | serialize both + compare → simultaneous recursion |
| Easy | [E03 · LC 226 Invert Binary Tree](Easy/E03_InvertTree.java) | build a mirrored copy → in-place swap recursion → BFS swap |
| Easy | [E04 · LC 101 Symmetric Tree](Easy/E04_SymmetricTree.java) | invert a copy + Same Tree → mirror recursion → queue of pairs |
| Medium | [M01 · LC 572 Subtree of Another Tree](Medium/M01_SubtreeOfAnotherTree.java) | Same Tree at every node → serialize + KMP → Merkle hashing |
| Medium | [M02 · LC 222 Count Complete Tree Nodes](Medium/M02_CountCompleteTreeNodes.java) | count all O(n) → perfect-subtree heights O(log² n) |
| Medium | [M03 · LC 116 Populating Next Right Pointers](Medium/M03_PopulatingNextRight.java) | BFS queue → use existing next pointers, O(1) space |
| Medium | [M04 · LC 114 Flatten to Linked List](Medium/M04_FlattenToLinkedList.java) | preorder list + relink → reverse-preorder recursion → Morris O(1) |
| Hard | [H01 · LC 297 Serialize and Deserialize](Hard/H01_SerializeDeserialize.java) | level-order with nulls → preorder with null markers |
| Hard | [H02 · LC 968 Binary Tree Cameras](Hard/H02_BinaryTreeCameras.java) | all subsets → tree DP with 3 states → greedy post-order |
