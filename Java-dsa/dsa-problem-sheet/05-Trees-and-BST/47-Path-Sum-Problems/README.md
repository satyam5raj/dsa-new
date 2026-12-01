# Pattern 47 · Path Sum Problems

## 1. Understand the concept — what problem does this pattern solve?
Questions about values **along root-to-node paths**: does a root-to-leaf path sum to X? list such paths; build numbers from digits along a path; count nodes that are the max on their path; count paths with a given sum that start anywhere.

The key move is to **carry state down** (top-down / preorder):
```
            5   (sum 5)            each child receives the parent's running state:
           / \                     running sum, number so far, max so far,
     (9)  4   8  (13)              digit-parity bitmask ...
         /
  (20) 11
```
For paths that may start **anywhere** above the current node, reuse the array trick from Pattern 7: a **prefix-sum map** of the sums on the current root path.
```
count += freq[running − target]     // a path ending here starts after some ancestor
```

## 2. Understand brute force
- Collect every root-to-leaf path as a list, then evaluate each list (O(n·h)).
- For "any start" sums: start a fresh DFS at every node (O(n·h), O(n²) when skewed).

## 3. Understand optimisation — why the new approach is better
- Carry the running value in a parameter: O(1) work per node, no path copies.
- Prefix-sum hashmap along the current path (add on entry, remove on exit = backtracking) → O(n) for any-start paths.
- Bitmask of digit parities (toggle with XOR) → palindrome checks in O(1).

## Template
```java
void dfs(TreeNode n, long running, Map<Long,Integer> seen) {
    if (n == null) return;
    running += n.val;
    count += seen.getOrDefault(running - target, 0);
    seen.merge(running, 1, Integer::sum);          // add on the way down
    dfs(n.left, running, seen); dfs(n.right, running, seen);
    seen.merge(running, -1, Integer::sum);         // remove on the way back (backtrack)
}
```

## Interview talk
> "I'll pass the running sum down from the root, so each node does O(1) work. For paths that can start anywhere, I keep a hashmap of prefix sums on the current root path. A path ending here sums to target when running − target was a prefix earlier on the path, and I remove each prefix when I backtrack."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 112 Path Sum](Easy/E01_PathSum.java) | list all paths then sum → carry remaining target → iterative stack |
| Easy | [E02 · LC 1022 Sum of Root-to-Leaf Binary Numbers](Easy/E02_SumRootToLeafBinary.java) | build path strings + parse → carry value·2 + bit |
| Medium | [M01 · LC 113 Path Sum II](Medium/M01_PathSumII.java) | copy path at every node → backtracking one list |
| Medium | [M02 · LC 437 Path Sum III](Medium/M02_PathSumIII.java) | DFS from every node O(n·h) → prefix-sum map O(n) |
| Medium | [M03 · LC 129 Sum Root to Leaf Numbers](Medium/M03_SumRootToLeafNumbers.java) | strings → carry number·10 + digit → iterative stack |
| Medium | [M04 · LC 1448 Count Good Nodes](Medium/M04_CountGoodNodes.java) | check every ancestor per node → carry the max |
| Medium | [M05 · LC 1457 Pseudo-Palindromic Paths](Medium/M05_PseudoPalindromicPaths.java) | count array per leaf → parity bitmask XOR |
| Hard | [H01 · LC 124 Max Path Sum](Hard/H01_MaxPathSum.java) *(revisited)* | why carrying a sum down isn't enough → bottom-up gains |
