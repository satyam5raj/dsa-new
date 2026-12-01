# Stage 1 · Mixed Test — identify the pattern yourself

The 10 problems below use patterns 01–12, and the pattern isn't named. For each one:
1. Read the problem on LeetCode.
2. **Write down which pattern you think it is, and why** (the signal you noticed).
3. Write the brute force, then the optimized version.
4. Only then open the solution file. Its header shows the pattern, the signal you should have spotted, and both approaches.

| # | Problem | Your guess |
|---|---|---|
| 1 | [LC 2090 · K Radius Subarray Averages](https://leetcode.com/problems/k-radius-subarray-averages/) | |
| 2 | [LC 1838 · Frequency of the Most Frequent Element](https://leetcode.com/problems/frequency-of-the-most-frequent-element/) | |
| 3 | [LC 1658 · Minimum Operations to Reduce X to Zero](https://leetcode.com/problems/minimum-operations-to-reduce-x-to-zero/) | |
| 4 | [LC 523 · Continuous Subarray Sum](https://leetcode.com/problems/continuous-subarray-sum/) | |
| 5 | [LC 1248 · Count Number of Nice Subarrays](https://leetcode.com/problems/count-number-of-nice-subarrays/) | |
| 6 | [LC 2016 · Maximum Difference Between Increasing Elements](https://leetcode.com/problems/maximum-difference-between-increasing-elements/) | |
| 7 | [LC 1679 · Max Number of K-Sum Pairs](https://leetcode.com/problems/max-number-of-k-sum-pairs/) | |
| 8 | [LC 1589 · Maximum Sum Obtained of Any Permutation](https://leetcode.com/problems/maximum-sum-obtained-of-any-permutation/) | |
| 9 | [LC 845 · Longest Mountain in Array](https://leetcode.com/problems/longest-mountain-in-array/) | |
| 10 | [LC 2302 · Count Subarrays With Score Less Than K](https://leetcode.com/problems/count-subarrays-with-score-less-than-k/) | |

<details><summary>Answer key (open after you've tried)</summary>

| # | Pattern | Signal |
|---|---|---|
| 1 | Sliding window (fixed) / prefix sum | every window of size 2k+1 |
| 2 | Sorting + variable sliding window | "at most k increments" → cost of raising a sorted window to its max |
| 3 | Variable sliding window on the complement | remove from both ends = keep the longest middle with sum total − x |
| 4 | Prefix sum mod k + first-index map | "sum is a multiple of k", length ≥ 2 |
| 5 | Prefix count + HashMap (or atMost(k) − atMost(k−1)) | "exactly k odd numbers" |
| 6 | Running min (Kadane-style) | best later − earlier = stock profit |
| 7 | Hash map counting / sort + two pointers | pairs summing to k, each used once |
| 8 | Difference array + sorting | many range queries → how often each index is used, then greedy |
| 9 | Array traversal / two pointers | up-run then down-run |
| 10 | Variable sliding window | sum × length < k is monotone (positive numbers) |

</details>

Solutions: `X01_…java` to `X10_…java` in this folder.
