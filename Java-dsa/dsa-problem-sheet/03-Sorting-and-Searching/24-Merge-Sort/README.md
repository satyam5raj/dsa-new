# Pattern 24 · Merge Sort

## 1. Understand the concept — what problem does this pattern solve?
1. **Merging sorted sequences** (two arrays, two lists, k lists).
2. **Sorting** with a guaranteed O(n log n) and stability (linked lists, external sorting).
3. **Counting pairs (i < j) with a condition** like `a[i] > a[j]` (inversions), `a[i] > 2·a[j]`, or "prefix sums in a range". During the merge step the two halves are sorted, so every pair across the halves can be counted with two pointers in O(n).

```
           [5 2 6 1]                     count pairs i<j with a[i] > a[j]
          /         \
      [5 2]         [6 1]
      sorted [2 5]  sorted [1 6]         left half and right half are now sorted
          \         /
     merge: 1 comes from the right while 2 and 5 are still waiting on the left
            → 1 is smaller than BOTH remaining left elements: +2 inversions at once
```

Merge sort = divide (split in half), conquer (sort each half recursively), **combine** (merge). The combine step is where problem-specific work happens.

## 2. Understand brute force
Sort with an O(n²) algorithm, or count pairs by checking every (i, j): **O(n²)**.

## 3. Understand optimisation — why the new approach is better
There are log n levels of recursion, and each level does O(n) total work in its merges, so **O(n log n)**. For pair counting, the sorted halves let one pointer sweep count many pairs at once instead of one by one.

## Template (count cross pairs while merging)
```java
long sortCount(int[] a, int[] tmp, int lo, int hi) {
    if (lo >= hi) return 0;
    int mid = (lo + hi) >>> 1;
    long cnt = sortCount(a, tmp, lo, mid) + sortCount(a, tmp, mid + 1, hi);
    for (int i = lo, j = mid + 1; i <= mid; i++) {       // both halves sorted: count cross pairs
        while (j <= hi && condition(a[i], a[j])) j++;
        cnt += j - (mid + 1);
    }
    merge(a, tmp, lo, mid, hi);                          // standard two-pointer merge
    return cnt;
}
```

## Interview talk
> "Checking every pair is O(n²). If I do merge sort, then while merging two sorted halves I can count, for each element on the left, how many on the right satisfy the condition, with a pointer that only moves forward. So the counting adds O(n) per level and the total stays O(n log n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 88 Merge Sorted Array](Easy/E01_MergeSortedArray.java) | copy + sort → merge into a buffer → merge from the back in place |
| Easy | [E02 · LC 21 Merge Two Sorted Lists](Easy/E02_MergeTwoSortedLists.java) | (repeat) collect + sort → splice merge |
| Medium | [M01 · LC 912 Sort an Array](Medium/M01_SortAnArray.java) | (repeat) insertion O(n²) → top-down merge sort → bottom-up merge sort |
| Medium | [M02 · LC 148 Sort List](Medium/M02_SortList.java) | (repeat) array sort → top-down → bottom-up merge sort O(1) |
| Medium | [M03 · LC 775 Global and Local Inversions](Medium/M03_GlobalLocalInversions.java) | O(n²) count → merge-sort count O(n log n) → O(n) |a[i] − i| ≤ 1 check |
| Hard | [H01 · LC 315 Count of Smaller Numbers After Self](Hard/H01_CountSmallerAfterSelf.java) | O(n²) → merge sort on indexes O(n log n) |
| Hard | [H02 · LC 493 Reverse Pairs](Hard/H02_ReversePairs.java) | O(n²) → merge sort + two-pointer count |
| Hard | [H03 · LC 327 Count of Range Sum](Hard/H03_CountOfRangeSum.java) | O(n²) prefix pairs → merge sort on prefix sums |
