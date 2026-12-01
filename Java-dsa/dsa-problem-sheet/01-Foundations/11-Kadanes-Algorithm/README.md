# Pattern 11 · Kadane's Algorithm

## 1. Understand the concept — what problem does this pattern solve?
**Best contiguous subarray** (max sum, max product, best profit, best score) in one pass.

At each index, the best subarray **ending here** either:
- **extends** the best subarray ending at the previous index, or
- **restarts** at this element (when the previous best would only drag it down).

```
nums:          -2   1  -3   4  -1   2   1  -5   4
best ending:   -2   1  -2   4   3   5   6   1   5
                    ↑restart ↑restart          max = 6  ([4,-1,2,1])
```

`cur = max(x, cur + x)`, `best = max(best, cur)`. That's it. It's the simplest dynamic programming: dp[i] depends only on dp[i-1].

Variants:
- **Max product**: track both max and min ending here (a negative × the min becomes the max).
- **Circular**: answer is max(normal Kadane, total − minimum subarray), unless everything is negative.
- **Absolute value**: max of (max subarray, −min subarray).
- **Stock profit**: Kadane on day-to-day differences, or "min price so far".
- **2D**: fix a pair of columns, compress each row between them into one number, run Kadane on that 1D array.

## 2. Understand brute force
Every subarray: O(n²) with a running sum (O(n³) if each is re-summed).

## 3. Understand optimisation — why the new approach is better
For a fixed end r, the best start is the one that maximises sum(l..r). Kadane notices that the answer for r+1 only needs the answer for r: if the best sum ending at r is negative, no subarray ending at r+1 should include it. So O(n) time, O(1) space.

## Template
```java
int cur = nums[0], best = nums[0];
for (int i = 1; i < nums.length; i++) {
    cur = Math.max(nums[i], cur + nums[i]);   // extend or restart
    best = Math.max(best, cur);
}
```

## Interview talk
> "The brute force checks all O(n²) subarrays. For each position I only need the best sum of a subarray ending there: either extend the previous one or start fresh, whichever is larger. One pass, O(n) time, O(1) space."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 53 Maximum Subarray](Easy/E01_MaximumSubarray.java) | O(n²) → divide & conquer O(n log n) → Kadane O(n) |
| Easy | [E02 · LC 121 Best Time to Buy and Sell Stock](Easy/E02_BestTimeToBuySellStock.java) | O(n²) → min-so-far O(n) (= Kadane on differences) |
| Easy | [E03 · LC 1800 Maximum Ascending Subarray Sum](Easy/E03_MaxAscendingSubarraySum.java) | O(n²) → restart when not ascending |
| Medium | [M01 · LC 152 Maximum Product Subarray](Medium/M01_MaximumProductSubarray.java) | O(n²) → track max and min ending here |
| Medium | [M02 · LC 918 Maximum Sum Circular Subarray](Medium/M02_MaxSumCircularSubarray.java) | O(n²) → total − min subarray |
| Medium | [M03 · LC 1749 Maximum Absolute Sum of Any Subarray](Medium/M03_MaxAbsoluteSum.java) | O(n²) → max & min Kadane → max prefix − min prefix |
| Hard | [H01 · LC 1191 K-Concatenation Maximum Sum](Hard/H01_KConcatenationMaxSum.java) | build k copies → Kadane on 2 copies + (k−2)·total |
| Hard | [H02 · LC 363 Max Sum of Rectangle No Larger Than K](Hard/H02_MaxSumRectangleNoLargerThanK.java) | O(r²c²) → column pairs + prefix TreeSet O(c²·r log r) |
