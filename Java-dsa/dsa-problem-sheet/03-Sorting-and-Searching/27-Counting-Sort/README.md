# Pattern 27 · Counting Sort

## 1. Understand the concept — what problem does this pattern solve?
Sorting (or answering order questions) when the **values are integers in a small range** `[0, K]`: heights ≤ 100, letters (26), costs ≤ 10⁵, frequencies ≤ n, citations capped at n.

Instead of comparing elements, **count how many times each value occurs**, then read the counts in order:

```
nums = [3 1 2 3 0 1]          range 0..3

count:   value  0  1  2  3
                1  2  1  2
output:  0, 1 1, 2, 3 3

prefix sums of count = "how many values are < v" → each value's final position (stable version)
```

Recognise it when: the constraint table shows a small max value, or the answer only depends on counts ("how many ≥ h", "cheapest first until money runs out").

## 2. Understand brute force
Comparison sort: O(n log n). Or, for rank questions, compare every pair: O(n²).

## 3. Understand optimisation — why the new approach is better
Counting sort is **O(n + K)**: one pass to count, one pass over the K buckets. When K ≤ n (or K is a small constant like 26 or 101), that's linear. Bonus tricks:
- **Cap values** that don't matter beyond a limit (H-Index: citations > n count as n).
- **Prefix sums of counts** give ranks and stable positions.
- Sorting doesn't even need to be materialised: greedily consume buckets in order.

## Template
```java
int[] cnt = new int[K + 1];
for (int x : nums) cnt[x]++;
int w = 0;
for (int v = 0; v <= K; v++)
    while (cnt[v]-- > 0) nums[w++] = v;
```

## Interview talk
> "Values are at most 10⁵, so instead of an O(n log n) sort I count occurrences in an array of that size and walk it in order. That's O(n + K) time and O(K) space, which is linear here."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1051 Height Checker](Easy/E01_HeightChecker.java) | sort a copy O(n log n) → counting sort O(n + 100) |
| Easy | [E02 · LC 1122 Relative Sort Array](Easy/E02_RelativeSortArray.java) | (repeat) comparator → counting by value |
| Easy | [E03 · LC 1365 How Many Numbers Are Smaller](Easy/E03_HowManySmaller.java) | (repeat) O(n²) → prefix counts |
| Medium | [M01 · LC 274 H-Index](Medium/M01_HIndex.java) | try every h O(n²) → sort O(n log n) → capped counting O(n) |
| Medium | [M02 · LC 1833 Maximum Ice Cream Bars](Medium/M02_MaxIceCreamBars.java) | sort + greedy → counting sort + greedy O(n + K) |
| Medium | [M03 · LC 451 Sort Characters By Frequency](Medium/M03_SortCharactersByFrequency.java) | sort chars by count → count + sort 128 buckets → bucket by frequency |
| Hard | [H01 · LC 1846 Max Element After Decreasing and Rearranging](Hard/H01_MaxElementAfterDecreasing.java) | sort + greedy → capped counting O(n) |
| Hard | [H02 · LC 164 Maximum Gap](Hard/H02_MaximumGap.java) | sort → radix sort O(n·d) → pigeonhole buckets O(n) |
