# Pattern 98 · Longest Increasing Subsequence (LIS)

## 1. Understand the concept — what problem does this pattern solve?
Choose a **subsequence** (keep the order, skip freely) whose elements form a chain: strictly increasing values, divisibility, "one letter added", or nesting envelopes.

`dp[i]` = the length of the best chain **ending at i**:
```
dp[i] = 1 + max(dp[j]) over j < i with chain(j → i)
```
The answer is `max(dp)`. Extra answers sit on top of this:
- **count** the LIS (673): carry `cnt[i]` alongside `dp[i]`;
- **rebuild** the chain (368): store `parent[i]`;
- **mountain** (1671): LIS from the left plus LIS from the right.

## 2. Understand brute force
Try all 2ⁿ subsequences and check each one. That's exponential.

## 3. Understand optimisation — why the new approach is better
- **O(n²) DP**: for each i, scan every j < i. This works for any chain rule.
- **O(n log n) patience sorting** (for numeric order): `tails[k]` = the smallest possible tail of an increasing subsequence of length k+1. `tails` is sorted, so each x goes to `lowerBound(tails, x)`. Use the upper bound for *non-decreasing* subsequences. The length of `tails` is the answer, and the insertion position + 1 is the LIS ending at x (1964).
- **Sorting first** turns a 2-D problem into an LIS: envelopes sort by width ascending with height descending on ties; divisible subsets and word chains sort by size/length.

## Template
```java
int[] tails = new int[n]; int len = 0;
for (int x : nums) {
    int pos = lowerBound(tails, 0, len, x);   // first tail >= x  (strict increase)
    tails[pos] = x;
    if (pos == len) len++;
}
return len;
```

## Interview talk
> "dp[i] is the longest chain that ends with element i: one plus the best dp[j] before it that can link to i. That's O(n²). For plain numbers I keep the smallest tail for each length. That array stays sorted, so each element costs one binary search: O(n log n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 674 Longest Continuous Increasing Subsequence](Easy/E01_LongestContinuousIncreasing.java) | all subarrays → one pass |
| Medium | [M01 · LC 300 Longest Increasing Subsequence](Medium/M01_LongestIncreasingSubsequence.java) | subsets → O(n²) dp → patience O(n log n) |
| Medium | [M02 · LC 673 Number of LIS](Medium/M02_NumberOfLIS.java) | subsets → dp[i] + cnt[i] |
| Medium | [M03 · LC 368 Largest Divisible Subset](Medium/M03_LargestDivisibleSubset.java) | subsets → sort + LIS-style dp + parent links |
| Medium | [M04 · LC 1048 Longest String Chain](Medium/M04_LongestStringChain.java) | DFS → sort by length + map of predecessors |
| Hard | [H01 · LC 354 Russian Doll Envelopes](Hard/H01_RussianDollEnvelopes.java) *(revisited)* | sort (w asc, h desc) + patience |
| Hard | [H02 · LC 1671 Min Removals to Make Mountain Array](Hard/H02_MountainRemovals.java) | try every peak with O(n²) → LIS left + LIS right O(n log n) |
| Hard | [H03 · LC 1964 Longest Valid Obstacle Course at Each Position](Hard/H03_ObstacleCourse.java) | O(n²) dp → patience with upper bound |
