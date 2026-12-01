# Stage 2 · Mixed Test — identify the pattern yourself

These 10 problems use patterns 13–23 (and Stage 1). The pattern isn't named. For each one:
1. Read the problem on LeetCode.
2. **Write down the pattern and the signal** that gave it away.
3. Write the brute force, then the optimized version.
4. Then open the solution file. Its header names the pattern and explains both approaches.

| # | Problem | Your guess |
|---|---|---|
| 1 | [LC 1019 · Next Greater Node In Linked List](https://leetcode.com/problems/next-greater-node-in-linked-list/) | |
| 2 | [LC 2487 · Remove Nodes From Linked List](https://leetcode.com/problems/remove-nodes-from-linked-list/) | |
| 3 | [LC 1539 · Kth Missing Positive Number](https://leetcode.com/problems/kth-missing-positive-number/) | |
| 4 | [LC 1870 · Minimum Speed to Arrive on Time](https://leetcode.com/problems/minimum-speed-to-arrive-on-time/) | |
| 5 | [LC 1944 · Number of Visible People in a Queue](https://leetcode.com/problems/number-of-visible-people-in-a-queue/) | |
| 6 | [LC 2390 · Removing Stars From a String](https://leetcode.com/problems/removing-stars-from-a-string/) | |
| 7 | [LC 540 · Single Element in a Sorted Array](https://leetcode.com/problems/single-element-in-a-sorted-array/) | |
| 8 | [LC 1793 · Maximum Score of a Good Subarray](https://leetcode.com/problems/maximum-score-of-a-good-subarray/) | |
| 9 | [LC 2181 · Merge Nodes in Between Zeros](https://leetcode.com/problems/merge-nodes-in-between-zeros/) | |
| 10 | [LC 2444 · Count Subarrays With Fixed Bounds](https://leetcode.com/problems/count-subarrays-with-fixed-bounds/) | |

<details><summary>Answer key (open after you've tried)</summary>

| # | Pattern | Signal |
|---|---|---|
| 1 | Monotonic stack (on a linked list) | "next greater" for every node |
| 2 | Monotonic stack / reverse + running max | remove every node that has a bigger node to its right |
| 3 | Binary search on index | missing count before index i is `arr[i] − i − 1`, which is monotone |
| 4 | Binary search on answer | "minimum speed such that…", feasibility is monotone in speed |
| 5 | Monotonic stack (from the right) | "can see" = everyone until the first taller person |
| 6 | Stack | a star deletes the closest character to its left |
| 7 | Binary search on pair parity | sorted + pairs: before the single element, pairs start at even indexes |
| 8 | Two pointers expanding greedily (or monotonic stack) | min × length, window must contain index k |
| 9 | Linked list traversal | sum segments between zero nodes, build a new list |
| 10 | Sliding window with last-seen indexes | count subarrays whose min is exactly minK and max is exactly maxK |

</details>

Solutions: `X01_…java` to `X10_…java` in this folder.
