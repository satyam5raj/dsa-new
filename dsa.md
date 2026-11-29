**Stage 1 — Foundations**

1. Time and Space Complexity
2. Array Traversal
3. String Manipulation
4. Hash Map and Hash Set
5. Frequency Counting
6. Two Pointers
7. Prefix Sum
8. Difference Array
9. Sliding Window — Fixed Size
10. Sliding Window — Variable Size
11. Kadane's Algorithm
12. Sorting Fundamentals

    **Stage 2 — Core data structures**
13. Linked List
14. Fast and Slow Pointers
15. In-place Linked List Reversal
16. Stack
17. Monotonic Stack
18. Queue and Deque
19. Monotonic Queue
20. Binary Search
21. Binary Search on Answer
22. Cyclic Sort
23. In-place Array Marking

    **Stage 3 — Sorting and searching**
24. Merge Sort
25. Quick Sort
26. Quick Select
27. Counting Sort
28. Bucket Sort
29. Dutch National Flag
30. Divide and Conquer
31. K-way Merge

    **Stage 4 — Recursion and backtracking**
32. Recursion Fundamentals
33. Subsets
34. Subsequences
35. Permutations
36. Combinations
37. Combination Sum
38. Backtracking with Constraints
39. Pruning

    **Stage 5 — Trees and BST**
40. Binary Tree Fundamentals
41. Preorder Traversal
42. Inorder Traversal
43. Postorder Traversal
44. Level Order Traversal
45. Tree Height and Depth
46. Diameter and Balanced Trees
47. Path Sum Problems
48. Lowest Common Ancestor
49. Tree Construction
50. BST Operations
51. Trie

    **Stage 6 — Heaps and intervals**
52. Min Heap and Max Heap
53. Top K Elements
54. Two Heaps
55. K-way Merge
56. Merge Intervals
57. Insert Intervals
58. Overlapping Intervals
59. Meeting Rooms
60. LRU Cache
61. LFU Cache
62. Min Stack
63. Time-Based Key-Value Store

    **Stage 7 — Graphs**
64. Graph Representation
65. DFS
66. BFS
67. Connected Components
68. Cycle Detection
69. Multi-source BFS
70. Bipartite Graph
71. Topological Sort
72. Union Find
73. Dijkstra
74. Bellman-Ford
75. Floyd-Warshall
76. Minimum Spanning Tree
77. Kruskal and Prim
78. 0-1 BFS
79. Strongly Connected Components
80. Bridges and Articulation Points
81. Eulerian Path and Circuit

    **Stage 8 — Greedy**
82. Greedy Fundamentals
83. Activity Selection
84. Interval Scheduling
85. Jump Game
86. Gas Station
87. Huffman Coding
88. Greedy with Sorting
89. Greedy with Heap

    **Stage 9 — Dynamic Programming**
90. Recursion to Memoization
91. Memoization to Tabulation
92. Space Optimisation
93. 1D DP
94. 0/1 Knapsack
95. Unbounded Knapsack
96. Subset Sum
97. Coin Change
98. LIS
99. LCS
100. Edit Distance
101. Grid DP
102. String DP
103. Tree DP
104. State Machine DP
105. Bitmask DP
106. Digit DP
107. Probability DP
108. Rerooting DP

     **Stage 10 — Advanced algorithms**
109. Bit Manipulation
110. GCD, LCM and Number Theory
111. Modular Arithmetic
112. Prime Sieve
113. KMP
114. Rabin-Karp
115. Z Algorithm
116. Fenwick Tree
117. Segment Tree
118. Lazy Propagation
119. Sparse Table
120. Line Sweep
121. Computational Geometry
122. Meet in the Middle
123. Reservoir Sampling



## Problems
# DSA 300 — Top-Tier Interview Sheet

300 LeetCode problems across 22 topics, aimed at Google, Meta, Atlassian, Apple and similar product companies.

- **Core** (245): do these first. **Stretch** (55): only after every Core problem is done.
- 🔒 = LeetCode Premium (8 problems).
- Tick `[ ]` → `[x]` when solved. Re-solve each one about 7 days later without looking at your old code.

## Topics

| # | Topic | Problems | Core | Stretch |
|---|---|---|---|---|
| 1 | [Arrays & Hashing](#arrays-hashing) | 21 | 21 | 0 |
| 2 | [Two Pointers](#two-pointers) | 12 | 12 | 0 |
| 3 | [Sliding Window](#sliding-window) | 13 | 11 | 2 |
| 4 | [Prefix Sum](#prefix-sum) | 10 | 9 | 1 |
| 5 | [Stack & Monotonic Stack](#stack-monotonic-stack) | 16 | 13 | 3 |
| 6 | [Binary Search](#binary-search) | 18 | 15 | 3 |
| 7 | [Linked List](#linked-list) | 14 | 14 | 0 |
| 8 | [Intervals](#intervals) | 10 | 7 | 3 |
| 9 | [Heap / Priority Queue](#heap-priority-queue) | 14 | 11 | 3 |
| 10 | [Binary Trees](#binary-trees) | 26 | 24 | 2 |
| 11 | [BST](#bst) | 8 | 7 | 1 |
| 12 | [Trie](#trie) | 7 | 5 | 2 |
| 13 | [Backtracking](#backtracking) | 16 | 12 | 4 |
| 14 | [Graphs: BFS / DFS](#graphs-bfs-dfs) | 18 | 14 | 4 |
| 15 | [Graphs: Topo Sort, Union Find, Shortest Path](#graphs-topo-sort-union-find-shortest-path) | 18 | 13 | 5 |
| 16 | [Greedy](#greedy) | 14 | 10 | 4 |
| 17 | [DP: 1D](#dp-1d) | 14 | 14 | 0 |
| 18 | [DP: 2D, Grid & Strings](#dp-2d-grid-strings) | 16 | 13 | 3 |
| 19 | [DP: Knapsack, LIS, State & Interval](#dp-knapsack-lis-state-interval) | 14 | 6 | 8 |
| 20 | [Bit Manipulation](#bit-manipulation) | 6 | 4 | 2 |
| 21 | [Math](#math) | 5 | 3 | 2 |
| 22 | [Design](#design) | 10 | 7 | 3 |
| | **Total** | **300** | **245** | **55** |

---

## Arrays & Hashing

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 1 | [Two Sum](https://leetcode.com/problems/two-sum/) | 1 | Easy | Core |
| [ ] | 2 | [Contains Duplicate](https://leetcode.com/problems/contains-duplicate/) | 217 | Easy | Core |
| [ ] | 3 | [Valid Anagram](https://leetcode.com/problems/valid-anagram/) | 242 | Easy | Core |
| [ ] | 4 | [Majority Element](https://leetcode.com/problems/majority-element/) | 169 | Easy | Core |
| [ ] | 5 | [Verifying an Alien Dictionary](https://leetcode.com/problems/verifying-an-alien-dictionary/) | 953 | Easy | Core |
| [ ] | 6 | [Group Anagrams](https://leetcode.com/problems/group-anagrams/) | 49 | Medium | Core |
| [ ] | 7 | [Top K Frequent Elements](https://leetcode.com/problems/top-k-frequent-elements/) | 347 | Medium | Core |
| [ ] | 8 | [Product of Array Except Self](https://leetcode.com/problems/product-of-array-except-self/) | 238 | Medium | Core |
| [ ] | 9 | [Valid Sudoku](https://leetcode.com/problems/valid-sudoku/) | 36 | Medium | Core |
| [ ] | 10 | [Longest Consecutive Sequence](https://leetcode.com/problems/longest-consecutive-sequence/) | 128 | Medium | Core |
| [ ] | 11 | [Encode and Decode Strings](https://leetcode.com/problems/encode-and-decode-strings/) 🔒 | 271 | Medium | Core |
| [ ] | 12 | [Majority Element II](https://leetcode.com/problems/majority-element-ii/) | 229 | Medium | Core |
| [ ] | 13 | [Rotate Image](https://leetcode.com/problems/rotate-image/) | 48 | Medium | Core |
| [ ] | 14 | [Spiral Matrix](https://leetcode.com/problems/spiral-matrix/) | 54 | Medium | Core |
| [ ] | 15 | [Set Matrix Zeroes](https://leetcode.com/problems/set-matrix-zeroes/) | 73 | Medium | Core |
| [ ] | 16 | [Rotate Array](https://leetcode.com/problems/rotate-array/) | 189 | Medium | Core |
| [ ] | 17 | [Insert Delete GetRandom O(1)](https://leetcode.com/problems/insert-delete-getrandom-o1/) | 380 | Medium | Core |
| [ ] | 18 | [Next Permutation](https://leetcode.com/problems/next-permutation/) | 31 | Medium | Core |
| [ ] | 19 | [Find All Duplicates in an Array](https://leetcode.com/problems/find-all-duplicates-in-an-array/) | 442 | Medium | Core |
| [ ] | 20 | [Find the Duplicate Number](https://leetcode.com/problems/find-the-duplicate-number/) | 287 | Medium | Core |
| [ ] | 21 | [First Missing Positive](https://leetcode.com/problems/first-missing-positive/) | 41 | Hard | Core |

---

## Two Pointers

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 22 | [Valid Palindrome](https://leetcode.com/problems/valid-palindrome/) | 125 | Easy | Core |
| [ ] | 23 | [Valid Palindrome II](https://leetcode.com/problems/valid-palindrome-ii/) | 680 | Easy | Core |
| [ ] | 24 | [Move Zeroes](https://leetcode.com/problems/move-zeroes/) | 283 | Easy | Core |
| [ ] | 25 | [Merge Sorted Array](https://leetcode.com/problems/merge-sorted-array/) | 88 | Easy | Core |
| [ ] | 26 | [Squares of a Sorted Array](https://leetcode.com/problems/squares-of-a-sorted-array/) | 977 | Easy | Core |
| [ ] | 27 | [Two Sum II - Input Array Is Sorted](https://leetcode.com/problems/two-sum-ii-input-array-is-sorted/) | 167 | Medium | Core |
| [ ] | 28 | [3Sum](https://leetcode.com/problems/3sum/) | 15 | Medium | Core |
| [ ] | 29 | [3Sum Closest](https://leetcode.com/problems/3sum-closest/) | 16 | Medium | Core |
| [ ] | 30 | [4Sum](https://leetcode.com/problems/4sum/) | 18 | Medium | Core |
| [ ] | 31 | [Container With Most Water](https://leetcode.com/problems/container-with-most-water/) | 11 | Medium | Core |
| [ ] | 32 | [Sort Colors](https://leetcode.com/problems/sort-colors/) | 75 | Medium | Core |
| [ ] | 33 | [Trapping Rain Water](https://leetcode.com/problems/trapping-rain-water/) | 42 | Hard | Core |

---

## Sliding Window

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 34 | [Best Time to Buy and Sell Stock](https://leetcode.com/problems/best-time-to-buy-and-sell-stock/) | 121 | Easy | Core |
| [ ] | 35 | [Longest Substring Without Repeating Characters](https://leetcode.com/problems/longest-substring-without-repeating-characters/) | 3 | Medium | Core |
| [ ] | 36 | [Longest Repeating Character Replacement](https://leetcode.com/problems/longest-repeating-character-replacement/) | 424 | Medium | Core |
| [ ] | 37 | [Permutation in String](https://leetcode.com/problems/permutation-in-string/) | 567 | Medium | Core |
| [ ] | 38 | [Find All Anagrams in a String](https://leetcode.com/problems/find-all-anagrams-in-a-string/) | 438 | Medium | Core |
| [ ] | 39 | [Minimum Size Subarray Sum](https://leetcode.com/problems/minimum-size-subarray-sum/) | 209 | Medium | Core |
| [ ] | 40 | [Max Consecutive Ones III](https://leetcode.com/problems/max-consecutive-ones-iii/) | 1004 | Medium | Core |
| [ ] | 41 | [Fruit Into Baskets](https://leetcode.com/problems/fruit-into-baskets/) | 904 | Medium | Core |
| [ ] | 42 | [Minimum Operations to Reduce X to Zero](https://leetcode.com/problems/minimum-operations-to-reduce-x-to-zero/) | 1658 | Medium | Core |
| [ ] | 43 | [Minimum Window Substring](https://leetcode.com/problems/minimum-window-substring/) | 76 | Hard | Core |
| [ ] | 44 | [Sliding Window Maximum](https://leetcode.com/problems/sliding-window-maximum/) | 239 | Hard | Core |
| [ ] | 45 | [Subarrays with K Different Integers](https://leetcode.com/problems/subarrays-with-k-different-integers/) | 992 | Hard | Stretch |
| [ ] | 46 | [Substring with Concatenation of All Words](https://leetcode.com/problems/substring-with-concatenation-of-all-words/) | 30 | Hard | Stretch |

---

## Prefix Sum

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 47 | [Range Sum Query - Immutable](https://leetcode.com/problems/range-sum-query-immutable/) | 303 | Easy | Core |
| [ ] | 48 | [Find Pivot Index](https://leetcode.com/problems/find-pivot-index/) | 724 | Easy | Core |
| [ ] | 49 | [Subarray Sum Equals K](https://leetcode.com/problems/subarray-sum-equals-k/) | 560 | Medium | Core |
| [ ] | 50 | [Contiguous Array](https://leetcode.com/problems/contiguous-array/) | 525 | Medium | Core |
| [ ] | 51 | [Continuous Subarray Sum](https://leetcode.com/problems/continuous-subarray-sum/) | 523 | Medium | Core |
| [ ] | 52 | [Subarray Sums Divisible by K](https://leetcode.com/problems/subarray-sums-divisible-by-k/) | 974 | Medium | Core |
| [ ] | 53 | [Range Sum Query 2D - Immutable](https://leetcode.com/problems/range-sum-query-2d-immutable/) | 304 | Medium | Core |
| [ ] | 54 | [Corporate Flight Bookings](https://leetcode.com/problems/corporate-flight-bookings/) | 1109 | Medium | Core |
| [ ] | 55 | [Car Pooling](https://leetcode.com/problems/car-pooling/) | 1094 | Medium | Core |
| [ ] | 56 | [Shortest Subarray with Sum at Least K](https://leetcode.com/problems/shortest-subarray-with-sum-at-least-k/) | 862 | Hard | Stretch |

---

## Stack & Monotonic Stack

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 57 | [Valid Parentheses](https://leetcode.com/problems/valid-parentheses/) | 20 | Easy | Core |
| [ ] | 58 | [Min Stack](https://leetcode.com/problems/min-stack/) | 155 | Medium | Core |
| [ ] | 59 | [Evaluate Reverse Polish Notation](https://leetcode.com/problems/evaluate-reverse-polish-notation/) | 150 | Medium | Core |
| [ ] | 60 | [Decode String](https://leetcode.com/problems/decode-string/) | 394 | Medium | Core |
| [ ] | 61 | [Simplify Path](https://leetcode.com/problems/simplify-path/) | 71 | Medium | Core |
| [ ] | 62 | [Asteroid Collision](https://leetcode.com/problems/asteroid-collision/) | 735 | Medium | Core |
| [ ] | 63 | [Minimum Remove to Make Valid Parentheses](https://leetcode.com/problems/minimum-remove-to-make-valid-parentheses/) | 1249 | Medium | Core |
| [ ] | 64 | [Basic Calculator II](https://leetcode.com/problems/basic-calculator-ii/) | 227 | Medium | Core |
| [ ] | 65 | [Daily Temperatures](https://leetcode.com/problems/daily-temperatures/) | 739 | Medium | Core |
| [ ] | 66 | [Next Greater Element II](https://leetcode.com/problems/next-greater-element-ii/) | 503 | Medium | Core |
| [ ] | 67 | [Car Fleet](https://leetcode.com/problems/car-fleet/) | 853 | Medium | Core |
| [ ] | 68 | [Remove K Digits](https://leetcode.com/problems/remove-k-digits/) | 402 | Medium | Core |
| [ ] | 69 | [Sum of Subarray Minimums](https://leetcode.com/problems/sum-of-subarray-minimums/) | 907 | Medium | Stretch |
| [ ] | 70 | [Largest Rectangle in Histogram](https://leetcode.com/problems/largest-rectangle-in-histogram/) | 84 | Hard | Core |
| [ ] | 71 | [Maximal Rectangle](https://leetcode.com/problems/maximal-rectangle/) | 85 | Hard | Stretch |
| [ ] | 72 | [Basic Calculator](https://leetcode.com/problems/basic-calculator/) | 224 | Hard | Stretch |

---

## Binary Search

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 73 | [Binary Search](https://leetcode.com/problems/binary-search/) | 704 | Easy | Core |
| [ ] | 74 | [Search Insert Position](https://leetcode.com/problems/search-insert-position/) | 35 | Easy | Core |
| [ ] | 75 | [Find First and Last Position of Element in Sorted Array](https://leetcode.com/problems/find-first-and-last-position-of-element-in-sorted-array/) | 34 | Medium | Core |
| [ ] | 76 | [Search in Rotated Sorted Array](https://leetcode.com/problems/search-in-rotated-sorted-array/) | 33 | Medium | Core |
| [ ] | 77 | [Find Minimum in Rotated Sorted Array](https://leetcode.com/problems/find-minimum-in-rotated-sorted-array/) | 153 | Medium | Core |
| [ ] | 78 | [Find Peak Element](https://leetcode.com/problems/find-peak-element/) | 162 | Medium | Core |
| [ ] | 79 | [Search a 2D Matrix](https://leetcode.com/problems/search-a-2d-matrix/) | 74 | Medium | Core |
| [ ] | 80 | [Search a 2D Matrix II](https://leetcode.com/problems/search-a-2d-matrix-ii/) | 240 | Medium | Core |
| [ ] | 81 | [Single Element in a Sorted Array](https://leetcode.com/problems/single-element-in-a-sorted-array/) | 540 | Medium | Core |
| [ ] | 82 | [Time Based Key-Value Store](https://leetcode.com/problems/time-based-key-value-store/) | 981 | Medium | Core |
| [ ] | 83 | [Kth Smallest Element in a Sorted Matrix](https://leetcode.com/problems/kth-smallest-element-in-a-sorted-matrix/) | 378 | Medium | Core |
| [ ] | 84 | [Koko Eating Bananas](https://leetcode.com/problems/koko-eating-bananas/) | 875 | Medium | Core |
| [ ] | 85 | [Capacity To Ship Packages Within D Days](https://leetcode.com/problems/capacity-to-ship-packages-within-d-days/) | 1011 | Medium | Core |
| [ ] | 86 | [Minimum Number of Days to Make m Bouquets](https://leetcode.com/problems/minimum-number-of-days-to-make-m-bouquets/) | 1482 | Medium | Core |
| [ ] | 87 | [Magnetic Force Between Two Balls](https://leetcode.com/problems/magnetic-force-between-two-balls/) | 1552 | Medium | Stretch |
| [ ] | 88 | [Split Array Largest Sum](https://leetcode.com/problems/split-array-largest-sum/) | 410 | Hard | Stretch |
| [ ] | 89 | [Median of Two Sorted Arrays](https://leetcode.com/problems/median-of-two-sorted-arrays/) | 4 | Hard | Core |
| [ ] | 90 | [Find K-th Smallest Pair Distance](https://leetcode.com/problems/find-k-th-smallest-pair-distance/) | 719 | Hard | Stretch |

---

## Linked List

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 91 | [Reverse Linked List](https://leetcode.com/problems/reverse-linked-list/) | 206 | Easy | Core |
| [ ] | 92 | [Merge Two Sorted Lists](https://leetcode.com/problems/merge-two-sorted-lists/) | 21 | Easy | Core |
| [ ] | 93 | [Linked List Cycle](https://leetcode.com/problems/linked-list-cycle/) | 141 | Easy | Core |
| [ ] | 94 | [Middle of the Linked List](https://leetcode.com/problems/middle-of-the-linked-list/) | 876 | Easy | Core |
| [ ] | 95 | [Palindrome Linked List](https://leetcode.com/problems/palindrome-linked-list/) | 234 | Easy | Core |
| [ ] | 96 | [Linked List Cycle II](https://leetcode.com/problems/linked-list-cycle-ii/) | 142 | Medium | Core |
| [ ] | 97 | [Remove Nth Node From End of List](https://leetcode.com/problems/remove-nth-node-from-end-of-list/) | 19 | Medium | Core |
| [ ] | 98 | [Add Two Numbers](https://leetcode.com/problems/add-two-numbers/) | 2 | Medium | Core |
| [ ] | 99 | [Reorder List](https://leetcode.com/problems/reorder-list/) | 143 | Medium | Core |
| [ ] | 100 | [Reverse Linked List II](https://leetcode.com/problems/reverse-linked-list-ii/) | 92 | Medium | Core |
| [ ] | 101 | [Copy List with Random Pointer](https://leetcode.com/problems/copy-list-with-random-pointer/) | 138 | Medium | Core |
| [ ] | 102 | [Sort List](https://leetcode.com/problems/sort-list/) | 148 | Medium | Core |
| [ ] | 103 | [Merge k Sorted Lists](https://leetcode.com/problems/merge-k-sorted-lists/) | 23 | Hard | Core |
| [ ] | 104 | [Reverse Nodes in k-Group](https://leetcode.com/problems/reverse-nodes-in-k-group/) | 25 | Hard | Core |

---

## Intervals

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 105 | [Meeting Rooms](https://leetcode.com/problems/meeting-rooms/) 🔒 | 252 | Easy | Core |
| [ ] | 106 | [Merge Intervals](https://leetcode.com/problems/merge-intervals/) | 56 | Medium | Core |
| [ ] | 107 | [Insert Interval](https://leetcode.com/problems/insert-interval/) | 57 | Medium | Core |
| [ ] | 108 | [Non-overlapping Intervals](https://leetcode.com/problems/non-overlapping-intervals/) | 435 | Medium | Core |
| [ ] | 109 | [Minimum Number of Arrows to Burst Balloons](https://leetcode.com/problems/minimum-number-of-arrows-to-burst-balloons/) | 452 | Medium | Core |
| [ ] | 110 | [Interval List Intersections](https://leetcode.com/problems/interval-list-intersections/) | 986 | Medium | Core |
| [ ] | 111 | [Meeting Rooms II](https://leetcode.com/problems/meeting-rooms-ii/) 🔒 | 253 | Medium | Core |
| [ ] | 112 | [Meeting Rooms III](https://leetcode.com/problems/meeting-rooms-iii/) | 2402 | Hard | Stretch |
| [ ] | 113 | [Minimum Interval to Include Each Query](https://leetcode.com/problems/minimum-interval-to-include-each-query/) | 1851 | Hard | Stretch |
| [ ] | 114 | [Employee Free Time](https://leetcode.com/problems/employee-free-time/) 🔒 | 759 | Hard | Stretch |

---

## Heap / Priority Queue

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 115 | [Last Stone Weight](https://leetcode.com/problems/last-stone-weight/) | 1046 | Easy | Core |
| [ ] | 116 | [Kth Largest Element in a Stream](https://leetcode.com/problems/kth-largest-element-in-a-stream/) | 703 | Easy | Core |
| [ ] | 117 | [Kth Largest Element in an Array](https://leetcode.com/problems/kth-largest-element-in-an-array/) | 215 | Medium | Core |
| [ ] | 118 | [K Closest Points to Origin](https://leetcode.com/problems/k-closest-points-to-origin/) | 973 | Medium | Core |
| [ ] | 119 | [Task Scheduler](https://leetcode.com/problems/task-scheduler/) | 621 | Medium | Core |
| [ ] | 120 | [Reorganize String](https://leetcode.com/problems/reorganize-string/) | 767 | Medium | Core |
| [ ] | 121 | [Design Twitter](https://leetcode.com/problems/design-twitter/) | 355 | Medium | Core |
| [ ] | 122 | [Single-Threaded CPU](https://leetcode.com/problems/single-threaded-cpu/) | 1834 | Medium | Core |
| [ ] | 123 | [Find K Pairs with Smallest Sums](https://leetcode.com/problems/find-k-pairs-with-smallest-sums/) | 373 | Medium | Core |
| [ ] | 124 | [Find K Closest Elements](https://leetcode.com/problems/find-k-closest-elements/) | 658 | Medium | Core |
| [ ] | 125 | [Find Median from Data Stream](https://leetcode.com/problems/find-median-from-data-stream/) | 295 | Hard | Core |
| [ ] | 126 | [IPO](https://leetcode.com/problems/ipo/) | 502 | Hard | Stretch |
| [ ] | 127 | [Smallest Range Covering Elements from K Lists](https://leetcode.com/problems/smallest-range-covering-elements-from-k-lists/) | 632 | Hard | Stretch |
| [ ] | 128 | [Minimum Number of Refueling Stops](https://leetcode.com/problems/minimum-number-of-refueling-stops/) | 871 | Hard | Stretch |

---

## Binary Trees

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 129 | [Maximum Depth of Binary Tree](https://leetcode.com/problems/maximum-depth-of-binary-tree/) | 104 | Easy | Core |
| [ ] | 130 | [Invert Binary Tree](https://leetcode.com/problems/invert-binary-tree/) | 226 | Easy | Core |
| [ ] | 131 | [Same Tree](https://leetcode.com/problems/same-tree/) | 100 | Easy | Core |
| [ ] | 132 | [Symmetric Tree](https://leetcode.com/problems/symmetric-tree/) | 101 | Easy | Core |
| [ ] | 133 | [Subtree of Another Tree](https://leetcode.com/problems/subtree-of-another-tree/) | 572 | Easy | Core |
| [ ] | 134 | [Diameter of Binary Tree](https://leetcode.com/problems/diameter-of-binary-tree/) | 543 | Easy | Core |
| [ ] | 135 | [Balanced Binary Tree](https://leetcode.com/problems/balanced-binary-tree/) | 110 | Easy | Core |
| [ ] | 136 | [Path Sum](https://leetcode.com/problems/path-sum/) | 112 | Easy | Core |
| [ ] | 137 | [Binary Tree Level Order Traversal](https://leetcode.com/problems/binary-tree-level-order-traversal/) | 102 | Medium | Core |
| [ ] | 138 | [Binary Tree Zigzag Level Order Traversal](https://leetcode.com/problems/binary-tree-zigzag-level-order-traversal/) | 103 | Medium | Core |
| [ ] | 139 | [Binary Tree Right Side View](https://leetcode.com/problems/binary-tree-right-side-view/) | 199 | Medium | Core |
| [ ] | 140 | [Maximum Width of Binary Tree](https://leetcode.com/problems/maximum-width-of-binary-tree/) | 662 | Medium | Core |
| [ ] | 141 | [Count Good Nodes in Binary Tree](https://leetcode.com/problems/count-good-nodes-in-binary-tree/) | 1448 | Medium | Core |
| [ ] | 142 | [Path Sum II](https://leetcode.com/problems/path-sum-ii/) | 113 | Medium | Core |
| [ ] | 143 | [Path Sum III](https://leetcode.com/problems/path-sum-iii/) | 437 | Medium | Core |
| [ ] | 144 | [Lowest Common Ancestor of a Binary Tree](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/) | 236 | Medium | Core |
| [ ] | 145 | [All Nodes Distance K in Binary Tree](https://leetcode.com/problems/all-nodes-distance-k-in-binary-tree/) | 863 | Medium | Core |
| [ ] | 146 | [Construct Binary Tree from Preorder and Inorder Traversal](https://leetcode.com/problems/construct-binary-tree-from-preorder-and-inorder-traversal/) | 105 | Medium | Core |
| [ ] | 147 | [Flatten Binary Tree to Linked List](https://leetcode.com/problems/flatten-binary-tree-to-linked-list/) | 114 | Medium | Core |
| [ ] | 148 | [Populating Next Right Pointers in Each Node](https://leetcode.com/problems/populating-next-right-pointers-in-each-node/) | 116 | Medium | Core |
| [ ] | 149 | [House Robber III](https://leetcode.com/problems/house-robber-iii/) | 337 | Medium | Core |
| [ ] | 150 | [Amount of Time for Binary Tree to Be Infected](https://leetcode.com/problems/amount-of-time-for-binary-tree-to-be-infected/) | 2385 | Medium | Core |
| [ ] | 151 | [Vertical Order Traversal of a Binary Tree](https://leetcode.com/problems/vertical-order-traversal-of-a-binary-tree/) | 987 | Hard | Stretch |
| [ ] | 152 | [Binary Tree Maximum Path Sum](https://leetcode.com/problems/binary-tree-maximum-path-sum/) | 124 | Hard | Core |
| [ ] | 153 | [Serialize and Deserialize Binary Tree](https://leetcode.com/problems/serialize-and-deserialize-binary-tree/) | 297 | Hard | Core |
| [ ] | 154 | [Binary Tree Cameras](https://leetcode.com/problems/binary-tree-cameras/) | 968 | Hard | Stretch |

---

## BST

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 155 | [Search in a Binary Search Tree](https://leetcode.com/problems/search-in-a-binary-search-tree/) | 700 | Easy | Core |
| [ ] | 156 | [Lowest Common Ancestor of a Binary Search Tree](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-search-tree/) | 235 | Medium | Core |
| [ ] | 157 | [Validate Binary Search Tree](https://leetcode.com/problems/validate-binary-search-tree/) | 98 | Medium | Core |
| [ ] | 158 | [Kth Smallest Element in a BST](https://leetcode.com/problems/kth-smallest-element-in-a-bst/) | 230 | Medium | Core |
| [ ] | 159 | [Insert into a Binary Search Tree](https://leetcode.com/problems/insert-into-a-binary-search-tree/) | 701 | Medium | Core |
| [ ] | 160 | [Delete Node in a BST](https://leetcode.com/problems/delete-node-in-a-bst/) | 450 | Medium | Core |
| [ ] | 161 | [Binary Search Tree Iterator](https://leetcode.com/problems/binary-search-tree-iterator/) | 173 | Medium | Core |
| [ ] | 162 | [Recover Binary Search Tree](https://leetcode.com/problems/recover-binary-search-tree/) | 99 | Medium | Stretch |

---

## Trie

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 163 | [Implement Trie (Prefix Tree)](https://leetcode.com/problems/implement-trie-prefix-tree/) | 208 | Medium | Core |
| [ ] | 164 | [Design Add and Search Words Data Structure](https://leetcode.com/problems/design-add-and-search-words-data-structure/) | 211 | Medium | Core |
| [ ] | 165 | [Search Suggestions System](https://leetcode.com/problems/search-suggestions-system/) | 1268 | Medium | Core |
| [ ] | 166 | [Replace Words](https://leetcode.com/problems/replace-words/) | 648 | Medium | Core |
| [ ] | 167 | [Maximum XOR of Two Numbers in an Array](https://leetcode.com/problems/maximum-xor-of-two-numbers-in-an-array/) | 421 | Medium | Stretch |
| [ ] | 168 | [Word Search II](https://leetcode.com/problems/word-search-ii/) | 212 | Hard | Core |
| [ ] | 169 | [Palindrome Pairs](https://leetcode.com/problems/palindrome-pairs/) | 336 | Hard | Stretch |

---

## Backtracking

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 170 | [Subsets](https://leetcode.com/problems/subsets/) | 78 | Medium | Core |
| [ ] | 171 | [Subsets II](https://leetcode.com/problems/subsets-ii/) | 90 | Medium | Core |
| [ ] | 172 | [Permutations](https://leetcode.com/problems/permutations/) | 46 | Medium | Core |
| [ ] | 173 | [Permutations II](https://leetcode.com/problems/permutations-ii/) | 47 | Medium | Core |
| [ ] | 174 | [Combination Sum](https://leetcode.com/problems/combination-sum/) | 39 | Medium | Core |
| [ ] | 175 | [Combination Sum II](https://leetcode.com/problems/combination-sum-ii/) | 40 | Medium | Core |
| [ ] | 176 | [Letter Combinations of a Phone Number](https://leetcode.com/problems/letter-combinations-of-a-phone-number/) | 17 | Medium | Core |
| [ ] | 177 | [Generate Parentheses](https://leetcode.com/problems/generate-parentheses/) | 22 | Medium | Core |
| [ ] | 178 | [Word Search](https://leetcode.com/problems/word-search/) | 79 | Medium | Core |
| [ ] | 179 | [Palindrome Partitioning](https://leetcode.com/problems/palindrome-partitioning/) | 131 | Medium | Core |
| [ ] | 180 | [Restore IP Addresses](https://leetcode.com/problems/restore-ip-addresses/) | 93 | Medium | Core |
| [ ] | 181 | [Partition to K Equal Sum Subsets](https://leetcode.com/problems/partition-to-k-equal-sum-subsets/) | 698 | Medium | Stretch |
| [ ] | 182 | [N-Queens](https://leetcode.com/problems/n-queens/) | 51 | Hard | Core |
| [ ] | 183 | [Sudoku Solver](https://leetcode.com/problems/sudoku-solver/) | 37 | Hard | Stretch |
| [ ] | 184 | [Remove Invalid Parentheses](https://leetcode.com/problems/remove-invalid-parentheses/) | 301 | Hard | Stretch |
| [ ] | 185 | [Expression Add Operators](https://leetcode.com/problems/expression-add-operators/) | 282 | Hard | Stretch |

---

## Graphs: BFS / DFS

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 186 | [Flood Fill](https://leetcode.com/problems/flood-fill/) | 733 | Easy | Core |
| [ ] | 187 | [Number of Islands](https://leetcode.com/problems/number-of-islands/) | 200 | Medium | Core |
| [ ] | 188 | [Max Area of Island](https://leetcode.com/problems/max-area-of-island/) | 695 | Medium | Core |
| [ ] | 189 | [Clone Graph](https://leetcode.com/problems/clone-graph/) | 133 | Medium | Core |
| [ ] | 190 | [Surrounded Regions](https://leetcode.com/problems/surrounded-regions/) | 130 | Medium | Core |
| [ ] | 191 | [Pacific Atlantic Water Flow](https://leetcode.com/problems/pacific-atlantic-water-flow/) | 417 | Medium | Core |
| [ ] | 192 | [Number of Provinces](https://leetcode.com/problems/number-of-provinces/) | 547 | Medium | Core |
| [ ] | 193 | [Rotting Oranges](https://leetcode.com/problems/rotting-oranges/) | 994 | Medium | Core |
| [ ] | 194 | [01 Matrix](https://leetcode.com/problems/01-matrix/) | 542 | Medium | Core |
| [ ] | 195 | [Walls and Gates](https://leetcode.com/problems/walls-and-gates/) 🔒 | 286 | Medium | Core |
| [ ] | 196 | [Shortest Path in Binary Matrix](https://leetcode.com/problems/shortest-path-in-binary-matrix/) | 1091 | Medium | Core |
| [ ] | 197 | [Open the Lock](https://leetcode.com/problems/open-the-lock/) | 752 | Medium | Core |
| [ ] | 198 | [Shortest Bridge](https://leetcode.com/problems/shortest-bridge/) | 934 | Medium | Core |
| [ ] | 199 | [Word Ladder](https://leetcode.com/problems/word-ladder/) | 127 | Hard | Core |
| [ ] | 200 | [Bus Routes](https://leetcode.com/problems/bus-routes/) | 815 | Hard | Stretch |
| [ ] | 201 | [Shortest Path in a Grid with Obstacles Elimination](https://leetcode.com/problems/shortest-path-in-a-grid-with-obstacles-elimination/) | 1293 | Hard | Stretch |
| [ ] | 202 | [Longest Increasing Path in a Matrix](https://leetcode.com/problems/longest-increasing-path-in-a-matrix/) | 329 | Hard | Stretch |
| [ ] | 203 | [Making A Large Island](https://leetcode.com/problems/making-a-large-island/) | 827 | Hard | Stretch |

---

## Graphs: Topo Sort, Union Find, Shortest Path

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 204 | [Course Schedule](https://leetcode.com/problems/course-schedule/) | 207 | Medium | Core |
| [ ] | 205 | [Course Schedule II](https://leetcode.com/problems/course-schedule-ii/) | 210 | Medium | Core |
| [ ] | 206 | [Find Eventual Safe States](https://leetcode.com/problems/find-eventual-safe-states/) | 802 | Medium | Core |
| [ ] | 207 | [Is Graph Bipartite?](https://leetcode.com/problems/is-graph-bipartite/) | 785 | Medium | Core |
| [ ] | 208 | [Redundant Connection](https://leetcode.com/problems/redundant-connection/) | 684 | Medium | Core |
| [ ] | 209 | [Accounts Merge](https://leetcode.com/problems/accounts-merge/) | 721 | Medium | Core |
| [ ] | 210 | [Satisfiability of Equality Equations](https://leetcode.com/problems/satisfiability-of-equality-equations/) | 990 | Medium | Core |
| [ ] | 211 | [Network Delay Time](https://leetcode.com/problems/network-delay-time/) | 743 | Medium | Core |
| [ ] | 212 | [Path With Minimum Effort](https://leetcode.com/problems/path-with-minimum-effort/) | 1631 | Medium | Core |
| [ ] | 213 | [Cheapest Flights Within K Stops](https://leetcode.com/problems/cheapest-flights-within-k-stops/) | 787 | Medium | Core |
| [ ] | 214 | [Min Cost to Connect All Points](https://leetcode.com/problems/min-cost-to-connect-all-points/) | 1584 | Medium | Core |
| [ ] | 215 | [Evaluate Division](https://leetcode.com/problems/evaluate-division/) | 399 | Medium | Core |
| [ ] | 216 | [Alien Dictionary](https://leetcode.com/problems/alien-dictionary/) 🔒 | 269 | Hard | Core |
| [ ] | 217 | [Parallel Courses III](https://leetcode.com/problems/parallel-courses-iii/) | 2050 | Hard | Stretch |
| [ ] | 218 | [Remove Max Number of Edges to Keep Graph Fully Traversable](https://leetcode.com/problems/remove-max-number-of-edges-to-keep-graph-fully-traversable/) | 1579 | Hard | Stretch |
| [ ] | 219 | [Swim in Rising Water](https://leetcode.com/problems/swim-in-rising-water/) | 778 | Hard | Stretch |
| [ ] | 220 | [Critical Connections in a Network](https://leetcode.com/problems/critical-connections-in-a-network/) | 1192 | Hard | Stretch |
| [ ] | 221 | [Reconstruct Itinerary](https://leetcode.com/problems/reconstruct-itinerary/) | 332 | Hard | Stretch |

---

## Greedy

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 222 | [Jump Game](https://leetcode.com/problems/jump-game/) | 55 | Medium | Core |
| [ ] | 223 | [Jump Game II](https://leetcode.com/problems/jump-game-ii/) | 45 | Medium | Core |
| [ ] | 224 | [Gas Station](https://leetcode.com/problems/gas-station/) | 134 | Medium | Core |
| [ ] | 225 | [Hand of Straights](https://leetcode.com/problems/hand-of-straights/) | 846 | Medium | Core |
| [ ] | 226 | [Valid Parenthesis String](https://leetcode.com/problems/valid-parenthesis-string/) | 678 | Medium | Core |
| [ ] | 227 | [Partition Labels](https://leetcode.com/problems/partition-labels/) | 763 | Medium | Core |
| [ ] | 228 | [Merge Triplets to Form Target Triplet](https://leetcode.com/problems/merge-triplets-to-form-target-triplet/) | 1899 | Medium | Stretch |
| [ ] | 229 | [Queue Reconstruction by Height](https://leetcode.com/problems/queue-reconstruction-by-height/) | 406 | Medium | Stretch |
| [ ] | 230 | [Boats to Save People](https://leetcode.com/problems/boats-to-save-people/) | 881 | Medium | Core |
| [ ] | 231 | [Two City Scheduling](https://leetcode.com/problems/two-city-scheduling/) | 1029 | Medium | Core |
| [ ] | 232 | [Maximum Swap](https://leetcode.com/problems/maximum-swap/) | 670 | Medium | Core |
| [ ] | 233 | [Furthest Building You Can Reach](https://leetcode.com/problems/furthest-building-you-can-reach/) | 1642 | Medium | Core |
| [ ] | 234 | [Candy](https://leetcode.com/problems/candy/) | 135 | Hard | Stretch |
| [ ] | 235 | [Patching Array](https://leetcode.com/problems/patching-array/) | 330 | Hard | Stretch |

---

## DP: 1D

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 236 | [Climbing Stairs](https://leetcode.com/problems/climbing-stairs/) | 70 | Easy | Core |
| [ ] | 237 | [Min Cost Climbing Stairs](https://leetcode.com/problems/min-cost-climbing-stairs/) | 746 | Easy | Core |
| [ ] | 238 | [House Robber](https://leetcode.com/problems/house-robber/) | 198 | Medium | Core |
| [ ] | 239 | [House Robber II](https://leetcode.com/problems/house-robber-ii/) | 213 | Medium | Core |
| [ ] | 240 | [Delete and Earn](https://leetcode.com/problems/delete-and-earn/) | 740 | Medium | Core |
| [ ] | 241 | [Decode Ways](https://leetcode.com/problems/decode-ways/) | 91 | Medium | Core |
| [ ] | 242 | [Word Break](https://leetcode.com/problems/word-break/) | 139 | Medium | Core |
| [ ] | 243 | [Coin Change](https://leetcode.com/problems/coin-change/) | 322 | Medium | Core |
| [ ] | 244 | [Coin Change II](https://leetcode.com/problems/coin-change-ii/) | 518 | Medium | Core |
| [ ] | 245 | [Combination Sum IV](https://leetcode.com/problems/combination-sum-iv/) | 377 | Medium | Core |
| [ ] | 246 | [Perfect Squares](https://leetcode.com/problems/perfect-squares/) | 279 | Medium | Core |
| [ ] | 247 | [Maximum Subarray](https://leetcode.com/problems/maximum-subarray/) | 53 | Medium | Core |
| [ ] | 248 | [Maximum Product Subarray](https://leetcode.com/problems/maximum-product-subarray/) | 152 | Medium | Core |
| [ ] | 249 | [Maximum Sum Circular Subarray](https://leetcode.com/problems/maximum-sum-circular-subarray/) | 918 | Medium | Core |

---

## DP: 2D, Grid & Strings

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 250 | [Unique Paths](https://leetcode.com/problems/unique-paths/) | 62 | Medium | Core |
| [ ] | 251 | [Unique Paths II](https://leetcode.com/problems/unique-paths-ii/) | 63 | Medium | Core |
| [ ] | 252 | [Minimum Path Sum](https://leetcode.com/problems/minimum-path-sum/) | 64 | Medium | Core |
| [ ] | 253 | [Triangle](https://leetcode.com/problems/triangle/) | 120 | Medium | Core |
| [ ] | 254 | [Maximal Square](https://leetcode.com/problems/maximal-square/) | 221 | Medium | Core |
| [ ] | 255 | [Minimum Falling Path Sum](https://leetcode.com/problems/minimum-falling-path-sum/) | 931 | Medium | Core |
| [ ] | 256 | [Longest Common Subsequence](https://leetcode.com/problems/longest-common-subsequence/) | 1143 | Medium | Core |
| [ ] | 257 | [Edit Distance](https://leetcode.com/problems/edit-distance/) | 72 | Medium | Core |
| [ ] | 258 | [Interleaving String](https://leetcode.com/problems/interleaving-string/) | 97 | Medium | Core |
| [ ] | 259 | [Longest Palindromic Substring](https://leetcode.com/problems/longest-palindromic-substring/) | 5 | Medium | Core |
| [ ] | 260 | [Palindromic Substrings](https://leetcode.com/problems/palindromic-substrings/) | 647 | Medium | Core |
| [ ] | 261 | [Longest Palindromic Subsequence](https://leetcode.com/problems/longest-palindromic-subsequence/) | 516 | Medium | Core |
| [ ] | 262 | [Distinct Subsequences](https://leetcode.com/problems/distinct-subsequences/) | 115 | Hard | Stretch |
| [ ] | 263 | [Regular Expression Matching](https://leetcode.com/problems/regular-expression-matching/) | 10 | Hard | Core |
| [ ] | 264 | [Wildcard Matching](https://leetcode.com/problems/wildcard-matching/) | 44 | Hard | Stretch |
| [ ] | 265 | [Dungeon Game](https://leetcode.com/problems/dungeon-game/) | 174 | Hard | Stretch |

---

## DP: Knapsack, LIS, State & Interval

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 266 | [Longest Increasing Subsequence](https://leetcode.com/problems/longest-increasing-subsequence/) | 300 | Medium | Core |
| [ ] | 267 | [Number of Longest Increasing Subsequence](https://leetcode.com/problems/number-of-longest-increasing-subsequence/) | 673 | Medium | Stretch |
| [ ] | 268 | [Longest String Chain](https://leetcode.com/problems/longest-string-chain/) | 1048 | Medium | Stretch |
| [ ] | 269 | [Partition Equal Subset Sum](https://leetcode.com/problems/partition-equal-subset-sum/) | 416 | Medium | Core |
| [ ] | 270 | [Target Sum](https://leetcode.com/problems/target-sum/) | 494 | Medium | Core |
| [ ] | 271 | [Ones and Zeroes](https://leetcode.com/problems/ones-and-zeroes/) | 474 | Medium | Stretch |
| [ ] | 272 | [Best Time to Buy and Sell Stock with Cooldown](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/) | 309 | Medium | Core |
| [ ] | 273 | [Best Time to Buy and Sell Stock with Transaction Fee](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-transaction-fee/) | 714 | Medium | Core |
| [ ] | 274 | [Russian Doll Envelopes](https://leetcode.com/problems/russian-doll-envelopes/) | 354 | Hard | Stretch |
| [ ] | 275 | [Best Time to Buy and Sell Stock III](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iii/) | 123 | Hard | Stretch |
| [ ] | 276 | [Burst Balloons](https://leetcode.com/problems/burst-balloons/) | 312 | Hard | Core |
| [ ] | 277 | [Maximum Profit in Job Scheduling](https://leetcode.com/problems/maximum-profit-in-job-scheduling/) | 1235 | Hard | Stretch |
| [ ] | 278 | [Shortest Path Visiting All Nodes](https://leetcode.com/problems/shortest-path-visiting-all-nodes/) | 847 | Hard | Stretch |
| [ ] | 279 | [Palindrome Partitioning II](https://leetcode.com/problems/palindrome-partitioning-ii/) | 132 | Hard | Stretch |

---

## Bit Manipulation

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 280 | [Single Number](https://leetcode.com/problems/single-number/) | 136 | Easy | Core |
| [ ] | 281 | [Number of 1 Bits](https://leetcode.com/problems/number-of-1-bits/) | 191 | Easy | Core |
| [ ] | 282 | [Counting Bits](https://leetcode.com/problems/counting-bits/) | 338 | Easy | Core |
| [ ] | 283 | [Missing Number](https://leetcode.com/problems/missing-number/) | 268 | Easy | Core |
| [ ] | 284 | [Sum of Two Integers](https://leetcode.com/problems/sum-of-two-integers/) | 371 | Medium | Stretch |
| [ ] | 285 | [Single Number II](https://leetcode.com/problems/single-number-ii/) | 137 | Medium | Stretch |

---

## Math

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 286 | [Happy Number](https://leetcode.com/problems/happy-number/) | 202 | Easy | Core |
| [ ] | 287 | [Pow(x, n)](https://leetcode.com/problems/powx-n/) | 50 | Medium | Core |
| [ ] | 288 | [Multiply Strings](https://leetcode.com/problems/multiply-strings/) | 43 | Medium | Core |
| [ ] | 289 | [Count Primes](https://leetcode.com/problems/count-primes/) | 204 | Medium | Stretch |
| [ ] | 290 | [Max Points on a Line](https://leetcode.com/problems/max-points-on-a-line/) | 149 | Hard | Stretch |

---

## Design

| ✓ | # | Problem | LC | Difficulty | Priority |
|---|---|---|---|---|---|
| [ ] | 291 | [Implement Queue using Stacks](https://leetcode.com/problems/implement-queue-using-stacks/) | 232 | Easy | Core |
| [ ] | 292 | [LRU Cache](https://leetcode.com/problems/lru-cache/) | 146 | Medium | Core |
| [ ] | 293 | [Design Browser History](https://leetcode.com/problems/design-browser-history/) | 1472 | Medium | Core |
| [ ] | 294 | [Design Hit Counter](https://leetcode.com/problems/design-hit-counter/) 🔒 | 362 | Medium | Core |
| [ ] | 295 | [Snapshot Array](https://leetcode.com/problems/snapshot-array/) | 1146 | Medium | Core |
| [ ] | 296 | [Stock Price Fluctuation](https://leetcode.com/problems/stock-price-fluctuation/) | 2034 | Medium | Core |
| [ ] | 297 | [Random Pick with Weight](https://leetcode.com/problems/random-pick-with-weight/) | 528 | Medium | Core |
| [ ] | 298 | [LFU Cache](https://leetcode.com/problems/lfu-cache/) | 460 | Hard | Stretch |
| [ ] | 299 | [Maximum Frequency Stack](https://leetcode.com/problems/maximum-frequency-stack/) | 895 | Hard | Stretch |
| [ ] | 300 | [Design Search Autocomplete System](https://leetcode.com/problems/design-search-autocomplete-system/) 🔒 | 642 | Hard | Stretch |