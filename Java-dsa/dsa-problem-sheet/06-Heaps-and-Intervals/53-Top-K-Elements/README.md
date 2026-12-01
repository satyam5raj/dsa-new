# Pattern 53 · Top K Elements

## 1. Understand the concept — what problem does this pattern solve?
"The k largest / smallest / most frequent / closest …" without fully sorting everything. Keep a **heap of size k holding the current best k**, ordered so the **worst of the best** sits at the root and can be evicted in O(log k):

```
k largest  → MIN-heap of size k   (root = smallest of the top k = k-th largest)
k smallest → MAX-heap of size k   (root = largest of the bottom k)

stream 5 1 8 3 9 2, k = 3 (largest):
  5 → {5}   1 → {1,5}   8 → {1,5,8}   3 → evict 1 → {3,5,8}   9 → evict 3 → {5,8,9}   2 → ignored
```

A second, harder family: **"choose k items maximising (sum of A) × (min of B)"** (hire workers, subsequence score, team performance). Sort by the "min" attribute, sweep, and keep the best k values of the other attribute in a heap.

## 2. Understand brute force
Sort all n items and take k → O(n log n). For the hard family, try every k-subset → C(n, k).

## 3. Understand optimisation — why the new approach is better
- Size-k heap: O(n log k) time, O(k) memory, works on streams.
- Bucket sort / quickselect can reach O(n) when the key range is small or order inside the top k doesn't matter (see Stage 3).
- Sweep + heap for the "sum × min" family: fixing the element that sets the min, the best partners are simply the k−1 largest of the others seen so far. Sorting makes "seen so far" mean "allowed".

## Template
```java
PriorityQueue<Integer> pq = new PriorityQueue<>();          // min-heap → k largest
for (int x : nums) {
    pq.offer(x);
    if (pq.size() > k) pq.poll();                            // drop the smallest
}
// pq holds the k largest; pq.peek() is the k-th largest
```

## Interview talk
> "I only need the top k, so I don't sort everything. I keep a min-heap of size k: each new element enters, and if the heap grows past k I drop the smallest. That's O(n log k) and handles streams. If I need O(n) and order inside the top k doesn't matter, quickselect or bucket sort."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1337 K Weakest Rows](Easy/E01_KWeakestRows.java) | count + sort → binary search counts + size-k max heap |
| Easy | [E02 · LC 2099 Subsequence of Length K With Largest Sum](Easy/E02_LargestSumSubsequenceK.java) *(revisited)* | size-k min heap of (value, index) |
| Medium | [M01 · LC 347 Top K Frequent Elements](Medium/M01_TopKFrequent.java) *(revisited)* | count + size-k heap by frequency |
| Medium | [M02 · LC 692 Top K Frequent Words](Medium/M02_TopKFrequentWords.java) *(revisited)* | heap with a two-key comparator (count, then word) |
| Medium | [M03 · LC 973 K Closest Points](Medium/M03_KClosestPoints.java) *(revisited)* | size-k max heap by distance |
| Medium | [M04 · LC 658 Find K Closest Elements](Medium/M04_FindKClosestElements.java) | sort by distance → heap → shrink window → binary search the window start |
| Hard | [H01 · LC 857 Min Cost to Hire K Workers](Hard/H01_MinCostHireKWorkers.java) | all k-subsets → sort by wage/quality ratio + max heap of qualities |
| Hard | [H02 · LC 2542 Maximum Subsequence Score](Hard/H02_MaxSubsequenceScore.java) | all k-subsets → sort by nums2 desc + min heap of nums1 |
| Hard | [H03 · LC 1383 Maximum Performance of a Team](Hard/H03_MaxPerformanceTeam.java) | all subsets ≤ k → sort by efficiency desc + min heap of speeds |
