# Pattern 01 · Time and Space Complexity

## 1. Understand the concept — what problem does this pattern solve?
Complexity is how you **compare solutions before running them**. It answers three interview questions:
- *Will this pass?* Read the constraints and pick the target complexity.
- *Why is approach B better than A?* Because it removes a factor of n (or turns n into log n).
- *What did it cost?* Usually memory: most speed-ups trade **space for time**.

### Constraint → target complexity

| n up to | Target | Typical technique |
|---|---|---|
| ≤ 12 | O(n!) | permutations |
| ≤ 25 | O(2ⁿ) | subsets, bitmask |
| ≤ 500 | O(n³) | triple loop, interval DP, Floyd-Warshall |
| ≤ 5,000 | O(n²) | double loop, 2D DP |
| ≤ 10⁶ | O(n log n) or O(n) | sorting, heap, hashing, two pointers, binary search |
| ≥ 10⁹ | O(log n) or O(1) | binary search, math |

Rule of thumb: Java does about **10⁸ simple operations per second**.

### Visualize growth (n = 1,000)
```
O(1)        |                               1
O(log n)    |▏                              10
O(n)        |██                             1,000
O(n log n)  |████                           10,000
O(n²)       |█████████████████████          1,000,000
O(2ⁿ)       |██████████████████████████…    ≈ 10³⁰¹  (never finishes)
```

### How to calculate it
1. **Nested loops multiply**: loop of n inside a loop of n → n².
2. **Sequential steps add**; keep the biggest term: O(n) + O(n log n) = O(n log n).
3. **Halving every step** → O(log n).
4. **Recursion** = number of calls × work per call. Draw the call tree.
5. **Space** = extra structures you allocate + **recursion depth** (the call stack).
6. **Amortized**: a loop that looks nested can still be O(n) if the inner loop runs n times *in total* (see LC 128, LC 41).
7. `HashMap` get/put is O(1) average; `TreeMap` is O(log n); sorting is O(n log n).

## 2. Understand brute force
The brute force is "try everything the problem allows": every pair, every candidate value, every recursive branch. Always say it first, with its complexity. It proves you understand the problem and gives you something to improve.

## 3. Understand optimisation — why the new approach is better
Nearly every optimisation is one of four moves:

| Move | Example in this folder | Effect |
|---|---|---|
| Remember what you've seen (space for time) | Two Sum, Contains Duplicate | O(n²) → O(n) |
| Don't recompute (caching) | Fibonacci | O(2ⁿ) → O(n) |
| Halve the search (monotone structure) | Pow, Sqrt, Median of Two Sorted Arrays | O(n) → O(log n) |
| Reuse the input as storage | First Missing Positive | O(n) space → O(1) space |

## How to talk about complexity in an interview
> "The brute force checks every pair, so it's O(n²) time and O(1) space. With n up to 10⁵ that's 10¹⁰ operations, too slow. The inner loop is just a search, so if I store values in a HashMap the search becomes O(1). That gives O(n) time and O(n) extra space."

Always state **both** time and space, and **why**.

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1 Two Sum](Easy/E01_TwoSum.java) | O(n²) pairs → O(n log n) sort + two pointers → O(n) HashMap |
| Easy | [E02 · LC 217 Contains Duplicate](Easy/E02_ContainsDuplicate.java) | O(n²) → O(n log n) sort → O(n) HashSet |
| Easy | [E03 · LC 509 Fibonacci Number](Easy/E03_FibonacciNumber.java) | O(2ⁿ) → O(n) memo → O(1) space → O(log n) matrix power |
| Medium | [M01 · LC 50 Pow(x, n)](Medium/M01_PowXN.java) | O(n) → O(log n) recursive → O(log n) iterative |
| Medium | [M02 · LC 69 Sqrt(x)](Medium/M02_Sqrtx.java) | O(√x) → O(log x) binary search → Newton's method |
| Medium | [M03 · LC 128 Longest Consecutive Sequence](Medium/M03_LongestConsecutiveSequence.java) | O(n³) → O(n log n) sort → O(n) HashSet |
| Hard | [H01 · LC 4 Median of Two Sorted Arrays](Hard/H01_MedianOfTwoSortedArrays.java) | O(m+n) merge → O(1)-space merge → O(log min(m,n)) partition |
| Hard | [H02 · LC 41 First Missing Positive](Hard/H02_FirstMissingPositive.java) | O(n²) → O(n) HashSet → O(n) time, O(1) space cyclic sort |
