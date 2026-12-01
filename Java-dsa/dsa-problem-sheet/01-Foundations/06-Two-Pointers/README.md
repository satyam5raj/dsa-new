# Pattern 06 · Two Pointers

## 1. Understand the concept — what problem does this pattern solve?
Problems on a **sorted array (or a sequence with a monotone property)** where you look for a pair, a triple, or you need to compact/merge data in place. Two indices move through the array, and **each move rules out a whole group of candidates**.

Three shapes:
```
1) Opposite ends (pair sum, palindrome, container):
   [ 1  2  4  7  11  15 ]          sum too small → L++   sum too big → R--
     L→               ←R

2) Same direction / read-write (remove duplicates, move zeros):
   [ 1  1  2  2  3 ]               R reads every element, W marks where the next keeper goes
     W  R→

3) Two arrays (merge, intersection, squares of sorted):
   A: [1 3 5]  B: [2 4]            advance the pointer with the smaller value
       i          j
```

Recognise it when: input is **sorted** (or you can sort it), you need **pairs/triplets with a target sum**, "in place with O(1) extra space", or comparing from both ends.

## 2. Understand brute force
Try **every pair** (or every triple): two or three nested loops → O(n²) / O(n³). For in-place problems, the brute force builds a new array.

## 3. Understand optimisation — why the new approach is better
In a sorted array, if `nums[L] + nums[R] < target`, then `nums[L]` paired with *anything left of R* is even smaller, so **L can never be part of the answer with those elements**: we discard it with one step. Each step discards one index for good, so a single sweep is O(n).
- k-Sum: fix the first k−2 numbers with loops, finish with a two-pointer sweep: O(n^(k−1)) instead of O(n^k).
- Skip duplicates after moving a pointer to avoid repeated answers.

## Template (opposite ends)
```java
Arrays.sort(a);
int L = 0, R = a.length - 1;
while (L < R) {
    int sum = a[L] + a[R];
    if (sum == target) { /* record */ L++; R--; }
    else if (sum < target) L++;     // need bigger
    else R--;                        // need smaller
}
```

## Interview talk
> "Brute force checks all pairs, O(n²). Because the array is sorted, if the sum is too small, moving the left pointer is the only way to increase it; the left element can't pair with anything else. Each step eliminates one element, so one pass is O(n) with O(1) space."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 167 Two Sum II (sorted)](Easy/E01_TwoSumII.java) | O(n²) → binary search O(n log n) → two pointers O(n) |
| Easy | [E02 · LC 26 Remove Duplicates from Sorted Array](Easy/E02_RemoveDuplicatesSorted.java) | TreeSet copy → read/write pointers in place |
| Easy | [E03 · LC 977 Squares of a Sorted Array](Easy/E03_SquaresOfSortedArray.java) | square + sort O(n log n) → two ends fill from the back O(n) |
| Medium | [M01 · LC 15 3Sum](Medium/M01_ThreeSum.java) | O(n³) → hash per i O(n²) → sort + two pointers O(n²), O(1) extra |
| Medium | [M02 · LC 11 Container With Most Water](Medium/M02_ContainerWithMostWater.java) | O(n²) → two pointers, move the shorter wall |
| Medium | [M03 · LC 16 3Sum Closest](Medium/M03_ThreeSumClosest.java) | O(n³) → sort + two pointers O(n²) |
| Hard | [H01 · LC 42 Trapping Rain Water](Hard/H01_TrappingRainWater.java) | O(n²) → prefix/suffix max O(n) space → two pointers O(1) |
| Hard | [H02 · LC 18 4Sum](Hard/H02_FourSum.java) | O(n⁴) → O(n³) with two pointers (+ pruning) → generic k-Sum |
