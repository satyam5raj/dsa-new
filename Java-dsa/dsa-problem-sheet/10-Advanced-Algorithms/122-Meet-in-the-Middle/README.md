# Pattern 122 · Meet in the Middle

## 1. Understand the concept — what problem does this pattern solve?
These are exhaustive searches over **2ⁿ subsets (or n⁴ tuples)** where n is **too big for brute force but small enough to halve**: n ≤ 40, or four arrays of size 200. Split the input into two halves, enumerate each half fully (2^(n/2) ≈ 10⁶), then **combine** the halves cleverly:
```
total = left_choice ⊕ right_choice  →  for each left value, find matching right values by
        hash lookup (exact target), binary search / two pointers on the sorted right list (closest target)
```
Sometimes there are extra constraints, for example "exactly n elements from 2n". Then the half-lists are grouped by **size** and matched size k with size n − k.

## 2. Understand brute force
Try all 2ⁿ subsets (2⁴⁰ ≈ 10¹²), or all n⁴ tuples.

## 3. Understand optimisation — why the new approach is better
2 · 2^(n/2) enumeration plus sorting gives O(2^(n/2) · n). For n = 40 that's about 10⁶·20 instead of 10¹². Four arrays: n² pairs on each side plus a hash map is O(n²) instead of O(n⁴). DP over sums can't help when values are huge or negative (10⁷ to 10⁹). That's exactly when MITM shines.

## Template
```java
long[] L = allSubsetSums(firstHalf), R = allSubsetSums(secondHalf);
Arrays.sort(R);
for (long a : L) count += countInRange(R, target - a, target - a);   // or two pointers for "closest"
```

## Interview talk
> "2⁴⁰ is too many, but 2²⁰ is about a million. I split the items in half and list every subset sum of each half. A full subset is one choice from each side, so for each left sum I look up the right sums that complete it: a hash map for an exact target, sorting plus binary search for 'closest'."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 454 4Sum II](Easy/E01_FourSumII.java) | all n⁴ tuples → hash of A+B sums |
| Medium | [M01 · CSES 1628 Meet in the Middle](Medium/M01_MeetInTheMiddle.java) | all 2ⁿ subsets → halves + sorted counting |
| Medium | [M02 · LC 1755 Closest Subsequence Sum](Medium/M02_ClosestSubsequenceSum.java) | all 2ⁿ subsets → halves + two pointers |
| Hard | [H01 · LC 2035 Partition Array Into Two Arrays to Minimize Sum Difference](Hard/H01_MinimizeSumDifference.java) *(revisited)* | C(2n, n) splits → halves grouped by size |
| Hard | [H02 · LC 805 Split Array With Same Average](Hard/H02_SplitArraySameAverage.java) *(revisited)* | all subsets → shift by the mean + zero-sum MITM |
