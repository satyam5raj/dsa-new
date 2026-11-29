# 01 · Time and Space Complexity

## What problems does this pattern solve?
Every problem. Complexity is the *language* you use to compare approaches. In an interview it answers:
- "Will this pass?" — read the constraints, pick a target complexity.
- "Why is approach B better than A?" — because it removes a factor of `n`.
- "What did it cost?" — usually memory (time ↔ space trade-off).

## Constraint → target complexity (memorise this)

| n up to | Target | Typical technique |
|---|---|---|
| 10–12 | O(n!) | permutations |
| 20–25 | O(2ⁿ) | subsets / bitmask |
| 100–500 | O(n³) | triple loop, Floyd-Warshall, interval DP |
| 2,000–5,000 | O(n²) | double loop, 2D DP |
| 10⁵–10⁶ | O(n log n) / O(n) | sort, heap, binary search, hashing, two pointers |
| 10⁹+ | O(log n) / O(1) | binary search, math |

A computer does roughly **10⁸ simple operations per second**. Plug n into your formula and check.

## Visualize growth (n = 1,000)

```
O(1)        |                                   1
O(log n)    |█                                  10
O(n)        |███                                1,000
O(n log n)  |██████                             10,000
O(n²)       |██████████████████████             1,000,000
O(2ⁿ)       |████████████████████████████████…  ∞ (heat death of the universe)
```

## How to compute it
1. **Loops multiply**: a loop inside a loop over n → n·n.
2. **Sequential steps add**, keep the biggest: O(n) + O(n log n) = O(n log n).
3. **Halving each step** → O(log n) (binary search, `n = n / 2`).
4. **Recursion** = (number of calls) × (work per call). Fibonacci naive: 2ⁿ calls × O(1).
5. **Space** = extra memory you allocate + recursion depth (call stack!).
6. Hash map get/put is **O(1) average**, O(n) worst case.

## The core trade-off this pattern teaches
Almost every "optimization" is one of:
- **Trade space for time**: remember things (hash set, memo table) so you don't recompute.
- **Use structure**: sorted input → binary search; range [1..n] → index tricks.
- **Avoid repeated work**: halving (fast power), caching (memoization).

## Interview talk
> "The brute force is O(n²) because for every element I scan the rest. With n up to 10⁵ that's 10¹⁰ operations — too slow. If I store what I've seen in a hash map, each lookup is O(1), so the whole thing is O(n) time and O(n) extra space."

Always say **both** time and space, and say **why**.

## Problems

| Tier | Problem | Brute → Optimal |
|---|---|---|
| Easy | [LC 1 Two Sum](Easy/01-LC0001-two-sum.js) | O(n²) → O(n) with hash map |
| Easy | [LC 217 Contains Duplicate](Easy/02-LC0217-contains-duplicate.js) | O(n²) → O(n log n) sort → O(n) set |
| Easy | [LC 509 Fibonacci Number](Easy/03-LC0509-fibonacci-number.js) | O(2ⁿ) → O(n) → O(1) space |
| Medium | [LC 50 Pow(x, n)](Medium/01-LC0050-powx-n.js) | O(n) → O(log n) fast power |
| Medium | [LC 69 Sqrt(x)](Medium/02-LC0069-sqrtx.js) | O(√x) → O(log x) binary search |
| Medium | [LC 128 Longest Consecutive Sequence](Medium/03-LC0128-longest-consecutive-sequence.js) | O(n³) → O(n log n) → O(n) |
| Hard | [LC 4 Median of Two Sorted Arrays](Hard/01-LC0004-median-of-two-sorted-arrays.js) | O(m+n) → O(log min(m,n)) |
| Hard | [LC 41 First Missing Positive](Hard/02-LC0041-first-missing-positive.js) | O(n) space → O(1) space |
