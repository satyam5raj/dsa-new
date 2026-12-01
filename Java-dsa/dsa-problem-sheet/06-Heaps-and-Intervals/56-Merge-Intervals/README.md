# Pattern 56 · Merge Intervals

## 1. Understand the concept — what problem does this pattern solve?
A set of intervals that may overlap, to be **combined, intersected, counted or covered**. Once intervals are **sorted by start**, any interval that overlaps the current merged block must come right after it, so a single sweep does the job:
```
sorted:  [1,3] [2,6] [8,10] [15,18]
          └──┬───┘
           [1,6]  (2 ≤ 3 → overlap, extend end to max(3,6))
                   [8,10] (8 > 6 → new block)   [15,18]
```
Overlap test for `[a,b]` and `[c,d]` with a ≤ c: they overlap when `c ≤ b` (closed intervals; use `<` if touching endpoints don't count).
Two sorted lists of intervals (intersections) use **two pointers**: advance the one that ends first.

## 2. Understand brute force
Compare every pair and repeatedly merge until nothing changes (O(n²) or worse), or paint every integer point of a big array (O(range)).

## 3. Understand optimisation — why the new approach is better
Sorting (O(n log n)) puts every overlap next to its partner, so one pass decides each interval in O(1). For dynamic insertions (data streams), a **TreeMap keyed by start** finds the neighbours in O(log n).

## Template
```java
Arrays.sort(iv, (a, b) -> Integer.compare(a[0], b[0]));
List<int[]> out = new ArrayList<>();
for (int[] cur : iv) {
    if (out.isEmpty() || out.get(out.size() - 1)[1] < cur[0]) out.add(cur.clone());   // gap → new block
    else out.get(out.size() - 1)[1] = Math.max(out.get(out.size() - 1)[1], cur[1]);     // overlap → extend
}
```

## Interview talk
> "After sorting by start, overlapping intervals are adjacent. I keep the last merged interval: if the next one starts after its end, I start a new one; otherwise I extend the end with max. O(n log n) for the sort, O(n) for the sweep."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 228 Summary Ranges](Easy/E01_SummaryRanges.java) | set of numbers + walk → one pass grouping consecutive runs |
| Easy | [E02 · LC 495 Teemo Attacking](Easy/E02_TeemoAttacking.java) | mark every poisoned second → sum min(duration, gap) |
| Medium | [M01 · LC 56 Merge Intervals](Medium/M01_MergeIntervals.java) | repeated pairwise merging O(n²+) → sort + sweep |
| Medium | [M02 · LC 1288 Remove Covered Intervals](Medium/M02_RemoveCoveredIntervals.java) | check every pair O(n²) → sort (start asc, end desc) + max end |
| Medium | [M03 · LC 986 Interval List Intersections](Medium/M03_IntervalListIntersections.java) | all pairs O(n·m) → two pointers O(n+m) |
| Medium | [M04 · LC 763 Partition Labels](Medium/M04_PartitionLabels.java) | intervals per letter + merge → last-occurrence greedy |
| Hard | [H01 · LC 352 Data Stream as Disjoint Intervals](Hard/H01_SummaryRangesStream.java) | sorted set of values, rebuild on query → TreeMap of intervals merged on add |
| Hard | [H02 · LC 759 Employee Free Time](Hard/H02_EmployeeFreeTime.java) | merge everything then gaps → heap k-way merge of schedules |
