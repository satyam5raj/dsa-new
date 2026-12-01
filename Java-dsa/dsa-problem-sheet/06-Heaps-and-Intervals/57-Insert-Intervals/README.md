# Pattern 57 · Insert Intervals

## 1. Understand the concept — what problem does this pattern solve?
The intervals are **already sorted and disjoint**, and one change arrives: insert a new interval, remove a range, or add/remove ranges over time. No sort is needed; split the list into three parts:
```
existing:  [1,2] [3,5] [6,7] [8,10] [12,16]          insert [4,8]
           └ before ┘└──── overlapping ────┘└ after ┘
result:    [1,2] [3, 10] [12,16]          (overlapping ones merged with the new one)
```
1. copy intervals that end **before** the new one starts;
2. merge every interval that **overlaps** it (min start, max end);
3. copy the rest.

For a **stream of range operations** (Range Module, Count Integers), keep the disjoint intervals in a **TreeMap start → end** and perform the same three steps on just the affected neighbourhood.

## 2. Understand brute force
Append the new interval and re-run the full sort + merge (O(n log n)). For ranges over big coordinates, painting every point is impossible (up to 10⁹).

## 3. Understand optimisation — why the new approach is better
- Sorted input → one linear pass, O(n), no sort.
- TreeMap → find the first affected interval in O(log n); each interval is inserted and removed at most once, so the amortised cost per operation is O(log n).
- Maintain an aggregate (total covered length) incrementally for O(1) queries.

## Template
```java
List<int[]> out = new ArrayList<>();
int i = 0, n = iv.length;
while (i < n && iv[i][1] < nw[0]) out.add(iv[i++]);                 // before
while (i < n && iv[i][0] <= nw[1]) {                                 // overlapping
    nw[0] = Math.min(nw[0], iv[i][0]); nw[1] = Math.max(nw[1], iv[i][1]); i++;
}
out.add(nw);
while (i < n) out.add(iv[i++]);                                      // after
```

## Interview talk
> "The list is already sorted and disjoint, so I don't sort again. One pass: copy everything that ends before the new interval, absorb everything that overlaps it, then copy the rest. O(n). For many operations I'd keep intervals in a TreeMap so each update touches only its neighbours."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 228 Summary Ranges](Easy/E01_SummaryRanges.java) *(revisited)* | build ranges by inserting one point at a time |
| Medium | [M01 · LC 57 Insert Interval](Medium/M01_InsertInterval.java) | append + sort + merge → three-phase linear pass → binary search the phases |
| Medium | [M02 · LC 1272 Remove Interval](Medium/M02_RemoveInterval.java) | paint points → per-interval clipping |
| Hard | [H01 · LC 715 Range Module](Hard/H01_RangeModule.java) | boolean array of points → list of intervals O(n) per op → TreeMap |
| Hard | [H02 · LC 2276 Count Integers in Intervals](Hard/H02_CountIntervals.java) | set of points → TreeMap merge + running total |
