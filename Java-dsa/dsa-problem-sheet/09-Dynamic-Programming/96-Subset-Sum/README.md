# Pattern 96 · Subset Sum

## 1. Understand the concept — what problem does this pattern solve?
These problems ask **which totals some subset can reach**: whether one is reachable, how many subsets reach it, or which reachable total comes closest to a goal. It's the 0/1 knapsack with the value dropped. Only the weight (the sum) matters:
```
reach[0] = true
for x in nums: for s = S down to x: reach[s] |= reach[s - x]
```
Typical variations:

| Question | DP value |
|---|---|
| can any subset hit T? | boolean |
| how many subsets hit T? | count (mod p) |
| closest to S/2? | boolean, then scan from S/2 down |
| subset of exactly k elements with sum T? | add a **size** dimension |

## 2. Understand brute force
Try all 2ⁿ subsets.

## 3. Understand optimisation — why the new approach is better
- **DP over sums**: O(n·S). Use it when the sums are small (S ≤ ~10⁵·n).
- **Bitset**: one `reach |= reach << x` per element, which is O(n·S/64).
- **Meet in the middle**: when the values are huge (10⁷) but n ≤ 40, the sum table is impossible. Split the array into two halves of 2^(n/2) subset sums each, sort one half and binary-search for complements: O(2^(n/2)·n). LC 2035 needs this and also groups the sums by subset *size*.

## Template
```java
boolean[] reach = new boolean[S + 1];
reach[0] = true;
for (int x : nums)
    for (int s = S; s >= x; s--) reach[s] |= reach[s - x];   // downward: each element once
```

## Interview talk
> "Only the sum of the chosen subset matters, so the state is 'which sums are reachable'. I add elements one by one, updating sums from high to low. That's O(n·S). If the values are too large for a sum table but n is ≤ 40, I'd switch to meet in the middle."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · GFG Subset Sum Problem](Easy/E01_SubsetSum.java) | subsets → boolean table → 1-D |
| Medium | [M01 · LC 416 Partition Equal Subset Sum](Medium/M01_PartitionEqualSubsetSum.java) *(revisited)* | 2-D table + rebuilding the actual subset |
| Medium | [M02 · LC 494 Target Sum](Medium/M02_TargetSum.java) *(revisited)* | dp over signed sums (offset by S) |
| Medium | [M03 · CSES 1093 Two Sets II](Medium/M03_TwoSetsII.java) | subsets → count subsets to S/2 with n fixed on one side |
| Hard | [H01 · LC 2035 Partition Array Into Two Arrays to Minimize Sum Difference](Hard/H01_MinimizeSumDifference.java) | all C(2n, n) splits → meet in the middle by size |
| Hard | [H02 · LC 805 Split Array With Same Average](Hard/H02_SplitArraySameAverage.java) | subsets → reachable sums per size (bitmask per k) |
