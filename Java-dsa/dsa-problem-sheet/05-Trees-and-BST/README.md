# Stage 5 — Trees and BST

| # | Pattern | Easy | Medium | Hard | One-line idea |
|---|---|---|---|---|---|
| 40 | [Binary Tree Fundamentals](40-Binary-Tree-Fundamentals/) | 4 | 4 | 2 | answer for a node = combine(answer(left), answer(right)); null is the base case |
| 41 | [Preorder Traversal](41-Preorder-Traversal/) | 3 | 3 | 2 | node before children: top-down info, serialize, rebuild from a stream |
| 42 | [Inorder Traversal](42-Inorder-Traversal/) | 3 | 3 | 1 | BST inorder is sorted; compare with `prev` while walking |
| 43 | [Postorder Traversal](43-Postorder-Traversal/) | 3 | 3 | 2 | children first: return a subtree summary, update a global |
| 44 | [Level Order Traversal](44-Level-Order-Traversal/) | 3 | 4 | 2 | BFS with a queue-size snapshot = one level per round |
| 45 | [Tree Height and Depth](45-Tree-Height-and-Depth/) | 3 | 2 | 1 | depth flows down (parameter), height flows up (return value) |
| 46 | [Diameter and Balanced Trees](46-Diameter-and-Balanced-Trees/) | 2 | 2 | 2 | return one arm, record left + right arms at the bend |
| 47 | [Path Sum Problems](47-Path-Sum-Problems/) | 2 | 5 | 1 | carry the running value down; prefix-sum map for any-start paths |
| 48 | [Lowest Common Ancestor](48-Lowest-Common-Ancestor/) | 1 | 3 | 2 | where root paths split; postorder, BST compare, or binary lifting |
| 49 | [Tree Construction](49-Tree-Construction/) | 2 | 4 | 2 | find the root, split the input, recurse; index maps make it O(n) |
| 50 | [BST Operations](50-BST-Operations/) | 2 | 4 | 1 | follow one path: O(h) search/insert/delete; successor for deletion |
| 51 | [Trie](51-Trie/) | 2 | 5 | 3 | shared prefixes as paths; counts on nodes; binary trie for XOR |
| 99 | [Mixed Test](99-Mixed-Test/) | 10 unlabeled problems | | | identify the pattern yourself |

All files share the same `TreeNode` helpers (`tree(...)` builds from LeetCode's level-order format, `level(...)` prints it back), included at the bottom of each file so every file runs on its own.

Several problems repeat across patterns (Max Path Sum, Cameras, Serialize, Flatten…). The repeat files are short and show that pattern's view (often an iterative version); they link to the full write-up.

Run the whole stage: `../run-all.sh 05-Trees-and-BST`
