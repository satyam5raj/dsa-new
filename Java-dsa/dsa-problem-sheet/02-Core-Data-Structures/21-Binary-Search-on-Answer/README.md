# Pattern 21 · Binary Search on Answer

## 1. Understand the concept — what problem does this pattern solve?
Optimisation problems of the form **"find the minimum X such that feasible(X)"** or **"the maximum X such that feasible(X)"**, where:
- checking one candidate X is easy (usually a greedy O(n) pass), and
- feasibility is **monotone**: if X works, every larger X works too (or every smaller one).

Typical wording: *minimise the maximum…*, *maximise the minimum…*, *smallest speed / capacity / days / divisor so that…*, *k-th smallest value*.

```
speed:      1   2   3   4   5   6   7   8 ...
can finish? N   N   N   Y   Y   Y   Y   Y        → answer = first Y = 4

We binary search over the ANSWER range, not over the input array.
```

Three steps, every time:
1. **Range** of possible answers: `[lo, hi]` (e.g. 1 … max(piles)).
2. **feasible(X)**: a greedy simulation that answers yes/no in O(n).
3. **Binary search** for the first X where feasible is true (or the last for "maximise").

## 2. Understand brute force
Try every candidate X from the smallest upward and stop at the first feasible one: O(range × n). Ranges are often 10⁹, so this times out.

## 3. Understand optimisation — why the new approach is better
Monotone feasibility means the candidates look like `NNNNYYYY`, so binary search finds the boundary with **log(range)** feasibility checks: **O(n log range)**. For "k-th smallest" problems, feasible(X) = "at least k values are ≤ X", counted cleverly (e.g. per row of a multiplication table, or with two pointers).

## Template
```java
long lo = MIN_POSSIBLE, hi = MAX_POSSIBLE;
while (lo < hi) {
    long mid = lo + (hi - lo) / 2;
    if (feasible(mid)) hi = mid;        // mid works: maybe something smaller works too
    else lo = mid + 1;                  // mid fails: need bigger
}
return lo;                              // smallest feasible value
```
For "maximise X": use `mid = lo + (hi - lo + 1) / 2`, `if (feasible(mid)) lo = mid; else hi = mid - 1;`.

## Interview talk
> "Checking a single candidate speed is easy: simulate the hours greedily in O(n). And if speed s works, any faster speed works too. So I binary search the speed between 1 and the largest pile: log(10⁹) ≈ 30 checks, O(n log max) total."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 441 Arranging Coins](Easy/E01_ArrangingCoins.java) | add rows one by one O(√n) → binary search on rows → math formula |
| Easy | [E02 · LC 1283 Smallest Divisor Given a Threshold](Easy/E02_SmallestDivisor.java) | try every divisor → binary search on divisor |
| Medium | [M01 · LC 875 Koko Eating Bananas](Medium/M01_KokoEatingBananas.java) | try every speed → binary search on speed |
| Medium | [M02 · LC 1011 Capacity To Ship Packages Within D Days](Medium/M02_ShipWithinDays.java) | try every capacity → binary search in [max, sum] |
| Medium | [M03 · LC 1482 Minimum Days to Make m Bouquets](Medium/M03_MinDaysBouquets.java) | try every distinct day → binary search on day |
| Medium | [M04 · LC 1552 Magnetic Force Between Two Balls](Medium/M04_MagneticForce.java) | all placements → maximise the minimum gap by binary search |
| Medium | [M05 · LC 2187 Minimum Time to Complete Trips](Medium/M05_MinTimeCompleteTrips.java) | simulate time step by step → binary search on time |
| Hard | [H01 · LC 410 Split Array Largest Sum](Hard/H01_SplitArrayLargestSum.java) | DP O(k·n²) → binary search + greedy O(n log sum) |
| Hard | [H02 · LC 668 Kth Smallest Number in Multiplication Table](Hard/H02_KthSmallestMultiplicationTable.java) | build & sort O(mn log mn) → binary search + per-row count O(m log mn) |
| Hard | [H03 · LC 719 Find K-th Smallest Pair Distance](Hard/H03_KthSmallestPairDistance.java) | all pairs + sort O(n² log n) → sort + binary search + two pointers |
