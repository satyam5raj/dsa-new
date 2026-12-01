# Pattern 20 · Binary Search

## 1. Understand the concept — what problem does this pattern solve?
Searching a **sorted** (or partly sorted / monotone) space by throwing away **half of it at every step**. It works whenever you can look at the middle and decide which half can't contain the answer:
- exact value in a sorted array,
- **first / last** position where a condition becomes true (`TTTFFF` / `FFFTTT` boundary),
- rotated sorted arrays (one half is always sorted),
- peaks (move toward the bigger neighbour),
- 2D matrices that are sorted row-wise and "snake" through.

```
find 7 in [1 3 5 7 9 11 13]
          L        M        R     5 < 7 → L = M + 1
                     L  M   R     11 > 7 → R = M - 1
                     LM R         7 found
```

**The one template that avoids off-by-one bugs: find the first index where `good(i)` is true.**
```java
int lo = 0, hi = n;                   // answer is in [lo, hi]; hi = n means "none"
while (lo < hi) {
    int mid = lo + (hi - lo) / 2;     // never (lo + hi) / 2 with large ints
    if (good(mid)) hi = mid;          // mid might be the answer: keep it
    else lo = mid + 1;                // mid is definitely not
}
return lo;                            // first good index (or n)
```
- lower bound (first `>= x`): `good(i) = a[i] >= x`
- upper bound (first `> x`): `good(i) = a[i] > x`; last `<= x` is upperBound − 1.

## 2. Understand brute force
Linear scan: check every index, O(n). For a boundary, scan until the condition flips.

## 3. Understand optimisation — why the new approach is better
Each comparison halves the search space: **O(log n)**. For n = 10⁹ that's 30 steps instead of a billion. The skill is finding the **monotone yes/no question** that tells you which half to drop (sorted half in a rotated array, slope at a peak, "is the flipped flag here yet?").

## Interview talk
> "The array is sorted, so if the middle value is smaller than the target, everything to its left is too: I can discard that half. Each step halves the range, so it's O(log n). I'll use the 'first index where the condition is true' template, which handles duplicates and boundaries without special cases."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 704 Binary Search](Easy/E01_BinarySearch.java) | linear O(n) → binary search O(log n) (iterative / recursive) |
| Easy | [E02 · LC 35 Search Insert Position](Easy/E02_SearchInsertPosition.java) | linear → lower bound |
| Easy | [E03 · LC 278 First Bad Version](Easy/E03_FirstBadVersion.java) | linear API calls → first-true binary search |
| Easy | [E04 · LC 374 Guess Number Higher or Lower](Easy/E04_GuessNumber.java) | linear guesses → binary search (→ ternary isn't better) |
| Medium | [M01 · LC 34 First and Last Position](Medium/M01_FirstLastPosition.java) | linear → find then expand O(n) worst → two bounds O(log n) |
| Medium | [M02 · LC 33 Search in Rotated Sorted Array](Medium/M02_SearchRotatedArray.java) | linear → find pivot + search → one-pass "sorted half" |
| Medium | [M03 · LC 153 Find Minimum in Rotated Sorted Array](Medium/M03_FindMinRotated.java) | linear → compare with right end O(log n) |
| Medium | [M04 · LC 162 Find Peak Element](Medium/M04_FindPeakElement.java) | linear → climb the slope O(log n) |
| Medium | [M05 · LC 74 Search a 2D Matrix](Medium/M05_Search2DMatrix.java) | scan O(mn) → staircase O(m+n) → flattened binary search O(log mn) |
| Hard | [H01 · LC 154 Find Minimum in Rotated Sorted Array II](Hard/H01_FindMinRotatedII.java) | linear → binary search with `hi--` on ties (O(n) worst) |
| Hard | [H02 · LC 4 Median of Two Sorted Arrays](Hard/H02_MedianTwoSortedArrays.java) | merge → binary search on the partition (repeat of pattern 01) |
