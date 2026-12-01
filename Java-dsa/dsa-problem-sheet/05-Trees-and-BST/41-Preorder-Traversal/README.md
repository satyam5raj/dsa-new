# Pattern 41 · Preorder Traversal

## 1. Understand the concept — what problem does this pattern solve?
**Preorder = node, then left, then right.** You handle a node *before* its children, so it fits whenever information flows **top-down**: copying or serializing a tree, building paths from the root, passing bounds or depth down, or reading a tree back from a stream in which each parent appears before its children.

```
        1            preorder: 1 2 4 5 3
       / \           the root comes first → a stream can be read back recursively:
      2   3          read root, then "the rest of left subtree", then right subtree
     / \
    4   5
```

## 2. Understand brute force
Recursion is already O(n), so the "brute" side here is usually:
- building the output list by concatenating children's lists (O(n·h) copying),
- re-scanning the input to find where each subtree ends (O(n²) for BST from preorder),
- materialising the whole tree when only counting is needed (verify serialization).

## 3. Understand optimisation — why the new approach is better
- **Explicit stack**: push right then left → same order, no recursion depth limit.
- **Morris traversal**: thread the rightmost node of the left subtree back to the current node → O(1) extra space.
- **Bounds instead of searching**: build a BST from preorder with an upper bound per call → each value consumed once, O(n).
- **Slots counting**: a preorder string is valid iff the number of open child slots never hits zero early and ends at zero; no tree needed.

## Template
```java
void preorder(TreeNode root) {
    Deque<TreeNode> st = new ArrayDeque<>();
    if (root != null) st.push(root);
    while (!st.isEmpty()) {
        TreeNode n = st.pop();
        visit(n);
        if (n.right != null) st.push(n.right);   // right first so left is popped first
        if (n.left != null) st.push(n.left);
    }
}
```

## Interview talk
> "I need the parent before its children, so it's preorder. Recursively it's visit, left, right; iteratively I push right then left. If they want O(1) space, Morris traversal threads the tree temporarily."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 144 Preorder Traversal](Easy/E01_PreorderTraversal.java) | list concatenation → recursion with one list → stack → Morris |
| Easy | [E02 · LC 589 N-ary Preorder](Easy/E02_NaryPreorder.java) | recursion → stack pushing children in reverse |
| Easy | [E03 · LC 257 Binary Tree Paths](Easy/E03_BinaryTreePaths.java) *(revisited)* | top-down path building |
| Medium | [M01 · LC 1008 BST from Preorder](Medium/M01_BstFromPreorder.java) | insert one by one → split by search → upper-bound recursion O(n) → monotonic stack |
| Medium | [M02 · LC 331 Verify Preorder Serialization](Medium/M02_VerifyPreorderSerialization.java) | stack collapsing "x # #" → slot counting O(1) |
| Medium | [M03 · LC 114 Flatten to Linked List](Medium/M03_FlattenToLinkedList.java) *(revisited)* | preorder list → stack-based in place |
| Hard | [H01 · LC 1028 Recover Tree From Preorder](Hard/H01_RecoverTreeFromPreorder.java) | parse to (depth, val) + recursion → single-pass stack of the current path |
| Hard | [H02 · LC 297 Serialize and Deserialize](Hard/H02_SerializeDeserialize.java) *(revisited)* | preorder with null markers, iterative version |
