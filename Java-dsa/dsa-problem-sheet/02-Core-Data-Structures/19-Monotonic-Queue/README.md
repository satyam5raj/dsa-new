# Pattern 19 · Monotonic Queue (Monotonic Deque)

## 1. Understand the concept — what problem does this pattern solve?
**The maximum (or minimum) of a sliding window**, updated in O(1) amortized per step. It shows up directly ("max of every window of size k") and inside DP when `dp[i]` depends on the best `dp[j]` among the last k positions (Jump Game VI, Constrained Subsequence Sum), or on the best earlier prefix sum (Shortest Subarray with Sum ≥ K).

Keep a deque of **indexes** whose values are **decreasing** (for max):
- **Back**: before adding i, pop every index whose value is ≤ a[i]. They can never be the max again, because a[i] is at least as big and leaves the window later.
- **Front**: pop the front if it has slid out of the window.
- The **front is always the window's max**.

```
k = 3,  nums = 1  3  -1  -3  5  3  6  7

i=0  [1]               i=1  3 kills 1 → [3]
i=2  [3, -1]  max 3    i=3  [3, -1, -3]  max 3
i=4  5 kills -3, -1, 3 → [5]  max 5        i=5 [5, 3] max 5
i=6  6 kills 3, 5 → [6]  max 6             i=7 7 kills 6 → [7]  max 7
```

## 2. Understand brute force
Recompute the max over the last k elements at every step: **O(n·k)**. A heap (or TreeMap) improves it to O(n log n) but needs lazy deletion of expired elements.

## 3. Understand optimisation — why the new approach is better
Each index enters the deque once and leaves once: **O(n) total**. The deque holds only the "candidates": elements that are not dominated by a newer, larger element.

## Template
```java
Deque<Integer> dq = new ArrayDeque<>();              // indexes, values decreasing
for (int i = 0; i < n; i++) {
    while (!dq.isEmpty() && a[dq.peekLast()] <= a[i]) dq.pollLast();   // dominated
    dq.offerLast(i);
    if (dq.peekFirst() <= i - k) dq.pollFirst();                        // out of the window
    if (i >= k - 1) max[i - k + 1] = a[dq.peekFirst()];
}
```

## Interview talk
> "A heap gives O(n log n). Better: a deque of indexes with decreasing values. A new element removes smaller ones from the back because they can never be the maximum while it's in the window; expired indexes leave from the front. The front is the maximum. Every index is pushed and popped once, so O(n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 239 Sliding Window Maximum](Easy/E01_SlidingWindowMaximum.java) | O(n·k) → max-heap O(n log n) → deque O(n) / block maxima |
| Medium | [M01 · LC 1438 Longest Subarray With Abs Diff ≤ Limit](Medium/M01_LongestSubarrayAbsDiffLimit.java) | O(n²) → TreeMap window O(n log n) → max + min deques O(n) |
| Medium | [M02 · LC 1696 Jump Game VI](Medium/M02_JumpGameVI.java) | DP O(n·k) → DP + heap → DP + deque O(n) |
| Medium | [M03 · LC 2398 Maximum Number of Robots Within Budget](Medium/M03_MaxRobotsWithinBudget.java) | O(n²) → sliding window + max deque O(n) |
| Hard | [H01 · LC 862 Shortest Subarray with Sum at Least K](Hard/H01_ShortestSubarraySumAtLeastK.java) | O(n²) → prefix sums + monotonic deque O(n) |
| Hard | [H02 · LC 1499 Max Value of Equation](Hard/H02_MaxValueOfEquation.java) | O(n²) → heap O(n log n) → deque O(n) |
| Hard | [H03 · LC 1425 Constrained Subsequence Sum](Hard/H03_ConstrainedSubsequenceSum.java) | DP O(n·k) → DP + deque O(n) |
