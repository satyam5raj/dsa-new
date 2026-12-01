# Stage 3 · Mixed Test — identify the pattern yourself

These 8 problems use patterns 24–31 (and earlier stages). The pattern isn't named. For each one:
1. Read the problem on LeetCode.
2. **Write down the pattern and the signal** that gave it away.
3. Write the brute force, then the optimized version.
4. Then open the solution file. Its header names the pattern and explains each approach.

| # | Problem | Your guess |
|---|---|---|
| 1 | [LC 1329 · Sort the Matrix Diagonally](https://leetcode.com/problems/sort-the-matrix-diagonally/) | |
| 2 | [LC 1424 · Diagonal Traverse II](https://leetcode.com/problems/diagonal-traverse-ii/) | |
| 3 | [LC 2343 · Query Kth Smallest Trimmed Number](https://leetcode.com/problems/query-kth-smallest-trimmed-number/) | |
| 4 | [LC 1508 · Range Sum of Sorted Subarray Sums](https://leetcode.com/problems/range-sum-of-sorted-subarray-sums/) | |
| 5 | [LC 2948 · Make Lexicographically Smallest Array by Swapping Elements](https://leetcode.com/problems/make-lexicographically-smallest-array-by-swapping-elements/) | |
| 6 | [LC 1846 · Maximum Element After Decreasing and Rearranging](https://leetcode.com/problems/maximum-element-after-decreasing-and-rearranging/) | |
| 7 | [LC 2512 · Reward Top K Students](https://leetcode.com/problems/reward-top-k-students/) | |
| 8 | [LC 1387 · Sort Integers by The Power Value](https://leetcode.com/problems/sort-integers-by-the-power-value/) | |

<details><summary>Answer key (open after you've tried)</summary>

| # | Pattern | Signal |
|---|---|---|
| 1 | Counting sort / bucket per diagonal | cells on a diagonal share `r − c`; values ≤ 100 |
| 2 | Bucket by `r + c` | diagonal index = `r + c`; reading order inside a diagonal is bottom-to-top |
| 3 | Radix sort (LSD) | "trim to the last t digits" = the first t passes of an LSD radix sort |
| 4 | K-way merge with a heap (or binary search on answer) | each start index gives a sorted list of subarray sums |
| 5 | Sorting + grouping (connected components by value gaps) | swaps allowed between close values → groups are runs in sorted order |
| 6 | Counting sort with capping | answer ≤ n, so values above n behave like n |
| 7 | Sorting with a custom comparator / top-k heap | score each student, then order by (points desc, id asc) |
| 8 | Sorting with a memoised key | compute each number's power once, sort by (power, value) |

</details>

Solutions: `X01_…java` to `X08_…java` in this folder.
