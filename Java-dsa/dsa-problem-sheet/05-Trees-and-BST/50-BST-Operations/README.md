# Pattern 50 · BST Operations

## 1. Understand the concept — what problem does this pattern solve?
A **Binary Search Tree** keeps `left < node < right` for every subtree. That one rule turns the tree into a decision structure: at each node you know which side your value is on, so search, insert and delete only follow **one root-to-leaf path**, O(h). (h = log n when balanced, n when skewed.)

```
           8               search 6:  8 → left (6 < 8) → 3 → right (6 > 3) → 6 ✓
         /   \             insert 7:  8 → 3 → 6 → right of 6 is null → attach
        3     10
       / \      \          delete 3 (two children): replace with its inorder
      1   6      14        successor (smallest in its right subtree) = 4, then
         / \               delete 4 from that subtree
        4   7
```
The inorder walk is sorted (Pattern 42), so "greater sum", "two sum" and "range" problems also lean on BST order.

## 2. Understand brute force
Ignore the ordering: traverse the whole tree (O(n)) to search, dump the values into an array and rebuild after every change, or check BST validity separately for every subtree (O(n²)).

## 3. Understand optimisation — why the new approach is better
- **Follow one path** for search/insert/delete → O(h) instead of O(n).
- **Prune whole subtrees** using bounds (trim: if node < low, the whole left subtree is out too).
- **Reverse inorder** (right, node, left) visits values in decreasing order → running "sum of greater keys" in one pass.
- **Two pointers on the sorted order** via two BST iterators → Two Sum in O(h) extra space.
- **Postorder returning (isBST, min, max, sum)** checks every subtree's validity in one pass.

## Template
```java
TreeNode insert(TreeNode n, int v) {
    if (n == null) return new TreeNode(v);
    if (v < n.val) n.left = insert(n.left, v); else n.right = insert(n.right, v);
    return n;
}
TreeNode delete(TreeNode n, int key) {
    if (n == null) return null;
    if (key < n.val) n.left = delete(n.left, key);
    else if (key > n.val) n.right = delete(n.right, key);
    else {
        if (n.left == null) return n.right;
        if (n.right == null) return n.left;
        TreeNode s = n.right; while (s.left != null) s = s.left;   // inorder successor
        n.val = s.val;
        n.right = delete(n.right, s.val);
    }
    return n;
}
```

## Interview talk
> "Because it's a BST I only ever go down one side: if the key is smaller I go left, if larger right. That makes each operation O(h). For deletion with two children, I copy in the inorder successor and delete it from the right subtree, where it has at most one child."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 700 Search in a BST](Easy/E01_SearchBST.java) | full traversal O(n) → follow one path O(h), iterative |
| Easy | [E02 · LC 653 Two Sum IV (BST)](Easy/E02_TwoSumBST.java) | all pairs → hash set → inorder array + two pointers → two BST iterators O(h) space |
| Medium | [M01 · LC 701 Insert into a BST](Medium/M01_InsertBST.java) | rebuild from sorted values → recursive path → iterative O(1) space |
| Medium | [M02 · LC 450 Delete Node in a BST](Medium/M02_DeleteNodeBST.java) | rebuild without the key → successor replacement O(h) |
| Medium | [M03 · LC 669 Trim a BST](Medium/M03_TrimBST.java) | re-insert survivors in preorder O(n·h) → recursive pruning O(n) → iterative O(1) |
| Medium | [M04 · LC 538 Convert BST to Greater Tree](Medium/M04_ConvertBSTToGreaterTree.java) | per node sum of larger values O(n²) → reverse inorder running sum → Morris |
| Hard | [H01 · LC 1373 Maximum Sum BST in Binary Tree](Hard/H01_MaxSumBST.java) | validate every subtree O(n²) → postorder (isBST, min, max, sum) O(n) |
