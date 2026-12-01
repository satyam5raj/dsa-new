# Pattern 55 · K-way Merge (heap)

## 1. Understand the concept — what problem does this pattern solve?
You have **k sorted sources** (lists, matrix rows, "next multiple of prime p", "pair (i, j) with j growing") and need their elements **in global sorted order**, or just the first k of them. Each source is sorted, so the next global element is always one of the **k heads**. A min-heap of heads gives it in O(log k):
```
lists:  1 → 4 → 7        heap of heads {1, 2, 3}
        2 → 5 → 8        pop 1 → push its successor 4 → heap {2, 3, 4}
        3 → 6 → 9        pop 2 → push 5 …
```
Many problems hide the k sorted lists: in **k smallest pair sums**, each `i` gives the sorted list `a[i] + b[0], a[i] + b[1], …`; in **prime fractions**, each denominator gives a sorted list of fractions.

(Pattern 31 introduced k-way merge; here the heap version is the default, applied to implicit lists.)

## 2. Understand brute force
Generate every candidate (all pairs, all fractions, all row combinations), sort, take the k-th → O(N log N), where N can be huge (n², or n^rows).

## 3. Understand optimisation — why the new approach is better
- Only k heads live in the heap, so each step costs O(log k), and only as many elements as needed are produced.
- **Lazy generation**: push a successor only when its predecessor is popped.
- For "k-th smallest value", **binary search on the value** plus a counting pass (two pointers / staircase) is often an alternative with O(1) extra space.

## Template
```java
PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);   // {value, source, index}
for (int s = 0; s < k; s++) if (size(s) > 0) pq.offer(new int[]{get(s, 0), s, 0});
while (!pq.isEmpty() && need()) {
    int[] top = pq.poll();
    emit(top[0]);
    if (top[2] + 1 < size(top[1])) pq.offer(new int[]{get(top[1], top[2] + 1), top[1], top[2] + 1});
}
```

## Interview talk
> "Each source is sorted, so the next smallest overall is one of the current heads. I keep the heads in a min-heap; popping one pushes that source's next element. Getting k elements costs O(k log k) without materialising everything."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 21 Merge Two Sorted Lists](Easy/E01_MergeTwoSortedLists.java) *(revisited)* | k = 2: two pointers is the heap with two heads |
| Easy | [E02 · LC 23 Merge k Sorted Lists](Easy/E02_MergeKSortedLists.java) *(revisited)* | min heap of k heads |
| Medium | [M01 · LC 373 K Pairs with Smallest Sums](Medium/M01_KPairsSmallestSums.java) *(revisited)* | lazy heap of (i, j) with row-wise successors |
| Medium | [M02 · LC 378 Kth Smallest in Sorted Matrix](Medium/M02_KthSmallestSortedMatrix.java) *(revisited)* | heap of row heads vs value binary search |
| Medium | [M03 · LC 313 Super Ugly Number](Medium/M03_SuperUglyNumber.java) | test every integer → heap of candidates → k pointers (DP) |
| Hard | [H01 · LC 786 K-th Smallest Prime Fraction](Hard/H01_KthSmallestPrimeFraction.java) | all fractions sorted → heap per numerator → binary search on value |
| Hard | [H02 · LC 1439 Kth Smallest Sum, Sorted Rows](Hard/H02_KthSmallestSumMatrix.java) | all combinations → merge rows pairwise keeping k |
| Hard | [H03 · LC 632 Smallest Range Covering K Lists](Hard/H03_SmallestRangeKLists.java) *(revisited)* | heap of heads + running max |
