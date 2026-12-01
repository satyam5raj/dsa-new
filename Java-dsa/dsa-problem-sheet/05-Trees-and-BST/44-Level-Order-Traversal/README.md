# Pattern 44 · Level Order Traversal

## 1. Understand the concept — what problem does this pattern solve?
Anything **per level** (row) of a tree: lists by level, averages, rightmost node, zigzag, width, cousins (same depth), nodes at distance k, vertical columns. BFS with a queue visits nodes in order of depth; **snapshot the queue size** at the start of each round and you process exactly one level.

```
        3                 queue: [3]            → level 0: 3
       / \                queue: [9, 20]        → level 1: 9 20
      9   20              queue: [15, 7]        → level 2: 15 7
         /  \
        15   7
```

## 2. Understand brute force
- Compute the height H, then for each depth d run a DFS that collects nodes at depth d → O(n·H) (O(n²) on a chain).
- Or one DFS that stores (depth, value) pairs, then sort/group — works, but loses the natural left-to-right order unless you're careful.

## 3. Understand optimisation — why the new approach is better
- One BFS, O(n) time, O(width) memory; levels fall out of the queue-size snapshot.
- A DFS passing `depth` (appending to `levels[depth]`) is also O(n) and is sometimes simpler (right side view: first node seen at each depth when visiting right first).
- Tree → graph conversion (parent pointers) turns "distance k from a target" into a plain BFS.
- Positions as heap indices (`2i`, `2i+1`), renormalised per level, give widths without overflow.

## Template
```java
Deque<TreeNode> q = new ArrayDeque<>();
if (root != null) q.add(root);
while (!q.isEmpty()) {
    int size = q.size();                 // nodes on this level
    for (int i = 0; i < size; i++) {
        TreeNode n = q.poll();
        // process n (i == 0 → leftmost, i == size-1 → rightmost)
        if (n.left != null) q.add(n.left);
        if (n.right != null) q.add(n.right);
    }
}
```

## Interview talk
> "This is per-level, so BFS. At the start of each round the queue holds exactly one level; I read its size and pop that many nodes, pushing their children for the next round. O(n) time, O(width) space."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 102 Level Order](Easy/E01_LevelOrder.java) | DFS per depth O(n·h) → BFS with size snapshot → DFS with depth |
| Easy | [E02 · LC 637 Average of Levels](Easy/E02_AverageOfLevels.java) | collect levels then average → running sum per level |
| Easy | [E03 · LC 993 Cousins in Binary Tree](Easy/E03_CousinsInBinaryTree.java) | two DFS for depth + parent → one BFS with early stop |
| Medium | [M01 · LC 103 Zigzag Level Order](Medium/M01_ZigzagLevelOrder.java) | level order + reverse odd levels → deque insert front/back |
| Medium | [M02 · LC 199 Right Side View](Medium/M02_RightSideView.java) | full levels, take last → BFS last per level → DFS right-first |
| Medium | [M03 · LC 662 Maximum Width](Medium/M03_MaxWidth.java) | fill nulls level by level (exponential) → heap indices, renormalised |
| Medium | [M04 · LC 863 All Nodes Distance K](Medium/M04_AllNodesDistanceK.java) | distance via LCA for every node → parent map + BFS |
| Hard | [H01 · LC 987 Vertical Order Traversal](Hard/H01_VerticalOrderTraversal.java) | collect (col,row,val) + sort → BFS buckets + sort per column |
| Hard | [H02 · LC 2471 Min Ops to Sort Each Level](Hard/H02_MinOpsSortLevels.java) | BFS + simulate swaps → BFS + permutation cycles |
