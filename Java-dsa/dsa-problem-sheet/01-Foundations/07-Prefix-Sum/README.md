# Pattern 07 · Prefix Sum

## 1. Understand the concept — what problem does this pattern solve?
1. **Many range-sum queries** on an array that doesn't change: "sum of nums[l..r]" asked thousands of times.
2. **Counting subarrays with a sum property**: "how many subarrays sum to k / are divisible by k / have equal 0s and 1s".

Define `pre[i] = nums[0] + … + nums[i-1]` (so `pre[0] = 0`). Then

```
sum(l..r) = pre[r+1] - pre[l]

nums:   3   1   4   1   5
pre:  0   3   4   8   9  14
            └── sum(1..3) = pre[4] - pre[1] = 9 - 3 = 6  (1+4+1)
```

For counting: a subarray (l..r] sums to k exactly when `pre[r] - pre[l] = k`, i.e. `pre[l] = pre[r] - k`. Walk left to right and keep a **HashMap of how many times each prefix sum has appeared**: each new prefix asks "how many earlier prefixes equal current − k?".

2D version: `P[r][c]` = sum of the rectangle from (0,0) to (r-1,c-1); any rectangle = inclusion–exclusion of four corners.

## 2. Understand brute force
Sum every query range from scratch (O(n) per query), or try every subarray with two loops (O(n²) subarrays, sometimes O(n³) if you re-sum each one).

## 3. Understand optimisation — why the new approach is better
- Build `pre[]` once in O(n); every range sum becomes O(1). q queries: O(n·q) → O(n + q).
- Subarray counting: O(n²) → O(n) with "prefix + HashMap of earlier prefixes". Works with negatives (sliding window doesn't).
- Variants change the key: `pre % k` (divisibility), `+1/−1` encoding (equal counts), first index instead of count (longest).
- 2D: compress rows into 1D sums, then run the 1D trick (LC 1074): O(r²·c).

## Template
```java
Map<Integer, Integer> seen = new HashMap<>();
seen.put(0, 1);                     // the empty prefix
int sum = 0, count = 0;
for (int x : nums) {
    sum += x;
    count += seen.getOrDefault(sum - k, 0);   // earlier prefixes that complete a sum-k subarray
    seen.merge(sum, 1, Integer::sum);
}
```

## Interview talk
> "Any subarray sum is a difference of two prefix sums. So 'subarray sums to k' means 'some earlier prefix equals current − k'. I keep counts of prefix sums in a HashMap while scanning: O(n) time and space, and it handles negative numbers, unlike a sliding window."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 303 Range Sum Query - Immutable](Easy/E01_RangeSumQueryImmutable.java) | O(n) per query → O(1) per query with prefix array |
| Easy | [E02 · LC 724 Find Pivot Index](Easy/E02_FindPivotIndex.java) | O(n²) → prefix array → running left sum, O(1) space |
| Easy | [E03 · LC 1732 Find the Highest Altitude](Easy/E03_FindHighestAltitude.java) | build altitude array → running max |
| Medium | [M01 · LC 560 Subarray Sum Equals K](Medium/M01_SubarraySumEqualsK.java) | O(n³) → O(n²) → prefix + HashMap O(n) |
| Medium | [M02 · LC 525 Contiguous Array](Medium/M02_ContiguousArray.java) | O(n²) → ±1 prefix + first-index map O(n) |
| Medium | [M03 · LC 304 Range Sum Query 2D](Medium/M03_RangeSumQuery2D.java) | O(rc) per query → row prefixes O(r) → 2D prefix O(1) |
| Hard | [H01 · LC 974 Subarray Sums Divisible by K](Hard/H01_SubarraySumsDivisibleByK.java) | O(n²) → prefix mod counts O(n) |
| Hard | [H02 · LC 1074 Submatrices That Sum to Target](Hard/H02_SubmatricesSumToTarget.java) | O(r²c²) with 2D prefix → row pairs + 1D HashMap O(r²c) |
