# Pattern 49 · Tree Construction

## 1. Understand the concept — what problem does this pattern solve?
Rebuilding a tree from a description: a sorted array, two traversals, an array with a "max splits it" rule, or a string. The idea is always:
> **Find the root, split the input into "left part" and "right part", build each part recursively.**

```
preorder  [3 | 9 | 20 15 7]        root = first of preorder = 3
inorder   [9 | 3 | 15 20 7]        3's position in inorder splits left {9} and right {15 20 7}
```
| Input | Where's the root? | How to split |
|---|---|---|
| sorted array → balanced BST | middle element | halves |
| preorder + inorder | preorder[first] | index of root in inorder |
| inorder + postorder | postorder[last] | index of root in inorder |
| preorder + postorder | preorder[first]; left root = preorder[1] | its index in postorder (not unique) |
| array, "max is root" | the maximum | left/right of the max |

## 2. Understand brute force
Search for the root's position with a linear scan each time (O(n²) on skewed trees), and copy subarrays with `Arrays.copyOfRange` at every level (extra O(n) per call).

## 3. Understand optimisation — why the new approach is better
- **Index map** value → inorder index: O(1) split → O(n) total.
- **Pass index bounds** instead of copying arrays.
- **Shared pointer into preorder/postorder**: consume roots in order. The recursion order (left first for preorder; right first for postorder) keeps it aligned.
- **Monotonic stack** builds the "max tree" (a Cartesian tree) in O(n).
- **Memoised ranges** reuse subtrees when generating all structures (Unique BSTs II).

## Template
```java
int pre = 0; Map<Integer,Integer> pos;           // value -> inorder index
TreeNode build(int lo, int hi) {                  // inorder range
    if (lo > hi) return null;
    TreeNode root = new TreeNode(preorder[pre++]);
    int m = pos.get(root.val);
    root.left = build(lo, m - 1);
    root.right = build(m + 1, hi);
    return root;
}
```

## Interview talk
> "The first preorder value is the root. Its index in the inorder array tells me how many nodes are on the left. I keep a hashmap from value to inorder index so each split is O(1), and a running pointer into preorder so I never copy arrays. O(n) time and space."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 108 Sorted Array to BST](Easy/E01_SortedArrayToBST.java) | insert one by one (skewed) → middle as root recursion |
| Easy | [E02 · LC 606 Construct String from Binary Tree](Easy/E02_Tree2Str.java) | string concatenation → StringBuilder preorder |
| Medium | [M01 · LC 105 Preorder + Inorder](Medium/M01_BuildFromPreIn.java) | linear search + array copies O(n²) → index map + bounds O(n) → stack O(n) |
| Medium | [M02 · LC 106 Inorder + Postorder](Medium/M02_BuildFromInPost.java) | linear search O(n²) → index map, consume postorder from the end |
| Medium | [M03 · LC 889 Preorder + Postorder](Medium/M03_BuildFromPrePost.java) | linear search O(n²) → index map O(n) → pointer walk O(n) |
| Medium | [M04 · LC 654 Maximum Binary Tree](Medium/M04_MaximumBinaryTree.java) | find max recursively O(n²) → monotonic stack O(n) |
| Hard | [H01 · LC 95 Unique BSTs II](Hard/H01_UniqueBSTsII.java) | all permutations inserted + dedupe → recursion on root choice → memoised ranges |
| Hard | [H02 · LC 1028 Recover Tree From Preorder](Hard/H02_RecoverTreeFromPreorder.java) *(revisited)* | depth-tagged construction |
