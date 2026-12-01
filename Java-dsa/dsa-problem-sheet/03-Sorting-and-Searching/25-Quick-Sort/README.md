# Pattern 25 · Quick Sort (Partitioning)

## 1. Understand the concept — what problem does this pattern solve?
**Partitioning**: rearrange an array in place so that everything satisfying a condition comes before everything that doesn't (`< pivot | >= pivot`, `even | odd`, `non-zero | zero`). Quick sort is "partition, then recurse on both sides". Many interview problems are **just one partition pass**.

Two classic partition schemes:
```
Lomuto (one pointer W marks the end of the "small" region):
  [ <p | <p | ≥p | ≥p | ? ? ? ]       scan R; if a[R] < p swap(a[W], a[R]), W++
            W           R

Hoare (two pointers from both ends):
  [ <p <p | ? ? ? ? | ≥p ≥p ]         L moves right past small, R moves left past big, swap, repeat
           L       R

3-way (Dutch flag, pattern 29): [ <p | =p | ? | >p ]  — essential when many duplicates
```

Quick sort: average O(n log n), **worst O(n²)** when the pivot is always the min/max (sorted input with a first-element pivot, or all-equal values with 2-way partition). Fix: **random pivot** + **3-way partition**. In place, O(log n) stack on average, not stable.

## 2. Understand brute force
Build new arrays (one per group) and concatenate: O(n) extra space. Or fully sort when only a partition is needed: O(n log n) instead of O(n).

## 3. Understand optimisation — why the new approach is better
A partition pass is **O(n) time and O(1) space** in place. Choosing the pivot randomly makes the bad O(n²) case astronomically unlikely, and 3-way partitioning makes duplicates cost nothing extra.

## Interview talk
> "I only need to separate two groups, which is a single partition pass: a write pointer marks where the next 'left-group' element goes, and I swap each qualifying element into place. O(n) time, O(1) space. For a full quicksort I'd pick a random pivot and partition three ways to avoid the O(n²) cases."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 283 Move Zeroes](Easy/E01_MoveZeroes.java) | new array → write pointer + fill → swap partition (one pass) |
| Easy | [E02 · LC 905 Sort Array By Parity](Easy/E02_SortArrayByParity.java) | two lists → Lomuto partition → Hoare two ends |
| Easy | [E03 · LC 922 Sort Array By Parity II](Easy/E03_SortArrayByParityII.java) | split + interleave → even/odd pointers swapping misplaced pairs |
| Medium | [M01 · LC 912 Sort an Array (quick sort)](Medium/M01_QuickSort.java) | first-element pivot (O(n²) worst) → random pivot → random + 3-way |
| Medium | [M02 · LC 2161 Partition Array According to Given Pivot](Medium/M02_PartitionArrayByPivot.java) | three lists → count + fill from both ends (stable) |
| Medium | [M03 · LC 75 Sort Colors](Medium/M03_SortColors.java) | counting two passes → Dutch flag one pass (deep dive in pattern 29) |
| Hard | [H01 · LC 324 Wiggle Sort II](Hard/H01_WiggleSortII.java) | sort + interleave halves O(n log n) → quickselect median + 3-way virtual-index partition |
