# Stage 5 · Mixed Test — identify the pattern yourself

These 10 problems use patterns 40–51 (and earlier stages). The pattern isn't named. For each one:
1. Read the problem on LeetCode.
2. **Write down the pattern and the signal** that gave it away.
3. Write the brute force, then the optimized version.
4. Then open the solution file. Its header names the pattern and explains each approach.

| # | Problem | Your guess |
|---|---|---|
| 1 | [LC 1161 · Maximum Level Sum of a Binary Tree](https://leetcode.com/problems/maximum-level-sum-of-a-binary-tree/) | |
| 2 | [LC 951 · Flip Equivalent Binary Trees](https://leetcode.com/problems/flip-equivalent-binary-trees/) | |
| 3 | [LC 1339 · Maximum Product of Splitted Binary Tree](https://leetcode.com/problems/maximum-product-of-splitted-binary-tree/) | |
| 4 | [LC 2385 · Amount of Time for Binary Tree to Be Infected](https://leetcode.com/problems/amount-of-time-for-binary-tree-to-be-infected/) | |
| 5 | [LC 1305 · All Elements in Two Binary Search Trees](https://leetcode.com/problems/all-elements-in-two-binary-search-trees/) | |
| 6 | [LC 1609 · Even Odd Tree](https://leetcode.com/problems/even-odd-tree/) | |
| 7 | [LC 1530 · Number of Good Leaf Nodes Pairs](https://leetcode.com/problems/number-of-good-leaf-nodes-pairs/) | |
| 8 | [LC 2416 · Sum of Prefix Scores of Strings](https://leetcode.com/problems/sum-of-prefix-scores-of-strings/) | |
| 9 | [LC 1026 · Maximum Difference Between Node and Ancestor](https://leetcode.com/problems/maximum-difference-between-node-and-ancestor/) | |
| 10 | [LC 1382 · Balance a Binary Search Tree](https://leetcode.com/problems/balance-a-binary-search-tree/) | |

<details><summary>Answer key (open after you've tried)</summary>

| # | Pattern | Signal |
|---|---|---|
| 1 | Level order traversal | "level" + aggregate per level |
| 2 | Binary tree recursion (two trees in lockstep) | Same Tree, but children may be swapped at any node |
| 3 | Postorder subtree sums | cutting an edge = one subtree vs the rest; need every subtree's sum |
| 4 | Tree → graph + BFS | spread from a node in all directions, including up to the parent |
| 5 | Inorder + merge two sorted lists | BST inorder is sorted; two sorted streams |
| 6 | Level order traversal | conditions depend on the level's parity and left-to-right order |
| 7 | Postorder returning distance counts | pairs of leaves meet at their LCA; distance ≤ 10 is tiny |
| 8 | Trie with pass-through counts | score = how many words share each prefix |
| 9 | Top-down DFS carrying min/max | best difference with an ancestor depends only on the path's min and max |
| 10 | Inorder + build balanced from sorted (Pattern 49) | sorted values → middle as root |

</details>

Solutions: `X01_…java` to `X10_…java` in this folder.
