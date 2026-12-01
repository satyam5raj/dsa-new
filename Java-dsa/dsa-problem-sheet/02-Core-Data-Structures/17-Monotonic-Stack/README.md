# Pattern 17 · Monotonic Stack

## 1. Understand the concept — what problem does this pattern solve?
For every element, find the **next (or previous) greater / smaller element**, or "how far can this element extend before something bigger/smaller blocks it". That covers: next warmer day, stock span, largest rectangle in a histogram, sum of subarray minimums, removing digits to make the smallest number.

Keep a stack whose values are **always sorted** (monotonic). When a new element breaks the order, pop. **Each popped element just found its answer: the element causing the pop.**

```
next greater element, scanning left → right, stack holds indexes with DECREASING values

nums:   2   1   2   4   3
i=0  push 2              stack [2]
i=1  push 1              stack [2, 1]
i=2  2 > 1 → pop 1, next greater of 1 is 2;   2 > 2? no → push   stack [2, 2]
i=3  4 > 2 → pop, 4 > 2 → pop → both answers are 4              stack [4]
i=4  push 3              stack [4, 3]        leftovers: no greater element (-1)
```

Which stack?
| Want | Stack order (bottom → top) | Pop when the new value is… |
|---|---|---|
| next **greater** | decreasing | greater than the top |
| next **smaller** | increasing | smaller than the top |

Store **indexes**, not values: you usually need distances (i − j) or widths.

## 2. Understand brute force
For each element, scan right (or left) until you find the answer: **O(n²)** for strictly decreasing/increasing input.

## 3. Understand optimisation — why the new approach is better
Each index is **pushed once and popped once**, so the total work is **O(n)** even though there's a `while` inside the `for`. Elements that can never be anyone's answer (a smaller value hidden behind a bigger one) are discarded immediately.

Contribution trick (LC 907, 84): for each element, the stack gives the nearest smaller on the left (L) and right (R). The element is the minimum of (i−L)·(R−i) subarrays, and the max rectangle using its height has width R−L−1.

## Template
```java
int[] ans = new int[n];
Arrays.fill(ans, -1);
Deque<Integer> st = new ArrayDeque<>();          // indexes, values decreasing
for (int i = 0; i < n; i++) {
    while (!st.isEmpty() && a[i] > a[st.peek()]) ans[st.pop()] = a[i];   // a[i] is their next greater
    st.push(i);
}
```

## Interview talk
> "Brute force scans right from every index, O(n²). I keep a stack of indexes whose values are decreasing. When a bigger value arrives, every smaller value on top has found its next greater element, so I pop and record it. Each index is pushed and popped once: O(n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 496 Next Greater Element I](Easy/E01_NextGreaterElementI.java) | O(n·m) scan → stack + map O(n+m) |
| Easy | [E02 · LC 1475 Final Prices With a Special Discount](Easy/E02_FinalPricesDiscount.java) | O(n²) → next smaller-or-equal stack |
| Medium | [M01 · LC 739 Daily Temperatures](Medium/M01_DailyTemperatures.java) | O(n²) → stack O(n) → backward jumps O(1) extra |
| Medium | [M02 · LC 503 Next Greater Element II](Medium/M02_NextGreaterElementII.java) | O(n²) circular scan → stack over 2n |
| Medium | [M03 · LC 901 Online Stock Span](Medium/M03_OnlineStockSpan.java) | scan back per call → (price, span) stack amortized O(1) |
| Medium | [M04 · LC 402 Remove K Digits](Medium/M04_RemoveKDigits.java) | remove one peak k times O(n·k) → increasing stack O(n) |
| Medium | [M05 · LC 853 Car Fleet](Medium/M05_CarFleet.java) | O(n²) → sort + running max / stack O(n log n) |
| Hard | [H01 · LC 84 Largest Rectangle in Histogram](Hard/H01_LargestRectangleHistogram.java) | O(n²) → prev/next smaller arrays → one-pass stack |
| Hard | [H02 · LC 907 Sum of Subarray Minimums](Hard/H02_SumOfSubarrayMinimums.java) | O(n²) → contribution with two stacks → one pass |
| Hard | [H03 · LC 85 Maximal Rectangle](Hard/H03_MaximalRectangle.java) | O(r²c²) → row histograms + LC 84 O(r·c) |
| Hard | [H04 · LC 316 Remove Duplicate Letters](Hard/H04_RemoveDuplicateLetters.java) | try all valid subsequences → greedy stack + last index O(n) |
