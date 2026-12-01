# Pattern 28 · Bucket Sort

## 1. Understand the concept — what problem does this pattern solve?
Group items into **buckets by a key** so that you only have to look at a few buckets instead of comparing everything:
- **by frequency** — counts are between 1 and n, so `bucket[count]` lists values seen `count` times (top-k frequent, sort by frequency),
- **by value range** — fixed-width buckets over [min, max] (maximum gap, "is there a value within t of me?"),
- **by a small finite domain** — minutes in a day (1440), letters, ages.

```
frequency buckets for [1,1,1,2,2,3]:

  count:   1     2     3
          [3]   [2]   [1]          read from the highest count → top-k in O(n)

value buckets of width w = t + 1 for "two values within t":

  [0..w) [w..2w) [2w..3w) ...      same bucket → difference ≤ t (guaranteed)
                                   neighbouring buckets → must check
```

## 2. Understand brute force
Sort by the key (O(n log n)), or compare every pair (O(n²)).

## 3. Understand optimisation — why the new approach is better
Placing an item in its bucket is O(1), and the buckets are already in key order, so reading them is O(n + number of buckets). The **pigeonhole principle** often proves you only need neighbouring buckets (maximum gap, contains-duplicate-III). When buckets themselves need ordering (ties broken alphabetically), sort only inside small buckets.

## Template (frequency buckets)
```java
Map<Integer, Integer> cnt = counts(nums);
List<Integer>[] bucket = new List[nums.length + 1];
for (var e : cnt.entrySet()) bucket[e.getValue()].add(e.getKey());   // after initialising lists
for (int f = nums.length; f > 0; f--) /* read bucket[f] */;
```

## Interview talk
> "A count can be at most n, so instead of sorting by count I drop each value into bucket[count] and read the buckets from n down. That's O(n) instead of O(n log n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1636 Sort Array by Increasing Frequency](Easy/E01_SortByIncreasingFrequency.java) | (repeat) recount in comparator → frequency buckets |
| Medium | [M01 · LC 347 Top K Frequent Elements](Medium/M01_TopKFrequent.java) | (repeat) sort by count → frequency buckets O(n) |
| Medium | [M02 · LC 451 Sort Characters By Frequency](Medium/M02_SortCharactersByFrequency.java) | (repeat) sort chars → frequency buckets |
| Medium | [M03 · LC 692 Top K Frequent Words](Medium/M03_TopKFrequentWords.java) | sort all words → min-heap of k → frequency buckets + sort inside buckets |
| Medium | [M04 · LC 539 Minimum Time Difference](Medium/M04_MinimumTimeDifference.java) | all pairs O(n²) → sort minutes → 1440 buckets + pigeonhole |
| Hard | [H01 · LC 164 Maximum Gap](Hard/H01_MaximumGap.java) | (repeat) sort → pigeonhole buckets O(n) |
| Hard | [H02 · LC 220 Contains Duplicate III](Hard/H02_ContainsDuplicateIII.java) | O(n·k) → TreeSet window O(n log k) → bucket window O(n) |
