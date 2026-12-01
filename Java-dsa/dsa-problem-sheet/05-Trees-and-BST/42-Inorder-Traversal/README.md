# Pattern 42 · Inorder Traversal

## 1. Understand the concept — what problem does this pattern solve?
**Inorder = left, node, right.** On a **BST** it visits the values in **sorted order**. A BST question asking for "sorted", "k-th smallest", "minimum difference", "is it valid?" or "two nodes were swapped" is really asking about the sorted sequence. You can read that sequence by walking the tree, without building an array.

```
        4            inorder: 1 2 3 4 6      ← sorted because it's a BST
       / \
      2   6          keep a `prev` pointer while walking:
     / \             every visit compares the current node with prev
    1   3
```

## 2. Understand brute force
Dump the inorder into an array (or worse, collect all values and sort them), then solve the array problem. O(n) extra space, and you can't stop early.

## 3. Understand optimisation — why the new approach is better
- **Carry `prev` during the walk**: compare neighbours on the fly (min diff, validity, modes, swapped nodes) → O(h) space.
- **Stop early**: iterative inorder with a stack can stop at the k-th node → O(h + k).
- **Lazy iterator**: keep only the left spine on a stack → `next()` amortised O(1), O(h) memory.
- **Morris inorder**: thread predecessors → O(1) space.

## Template
```java
Deque<TreeNode> st = new ArrayDeque<>();
TreeNode cur = root, prev = null;
while (cur != null || !st.isEmpty()) {
    while (cur != null) { st.push(cur); cur = cur.left; }   // go all the way left
    cur = st.pop();
    visit(prev, cur);                                        // sorted order on a BST
    prev = cur;
    cur = cur.right;
}
```

## Interview talk
> "Because it's a BST, an inorder walk gives sorted order. I'll keep a pointer to the previous node and compare as I go, so I don't need the array, and I can stop as soon as I have the answer."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 94 Inorder Traversal](Easy/E01_InorderTraversal.java) | recursion → stack → Morris O(1) |
| Easy | [E02 · LC 530 Min Absolute Difference in BST](Easy/E02_MinAbsDifferenceBST.java) | all pairs → sorted array → inorder with prev |
| Easy | [E03 · LC 501 Find Mode in BST](Easy/E03_FindModeBST.java) | hash map counts → inorder run-length, O(1) extra |
| Medium | [M01 · LC 98 Validate BST](Medium/M01_ValidateBST.java) | check every subtree's min/max O(n²) → bounds recursion → inorder prev |
| Medium | [M02 · LC 230 Kth Smallest in BST](Medium/M02_KthSmallestBST.java) | full inorder list → early-stop stack → subtree sizes for repeated queries |
| Medium | [M03 · LC 173 BST Iterator](Medium/M03_BSTIterator.java) | flatten to a list → lazy stack of the left spine |
| Hard | [H01 · LC 99 Recover BST](Hard/H01_RecoverBST.java) | sort values + rewrite → inorder find two violations → Morris O(1) |
