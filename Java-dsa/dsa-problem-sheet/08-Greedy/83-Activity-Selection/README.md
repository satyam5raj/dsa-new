# Pattern 83 · Activity Selection

## 1. Understand the concept — what problem does this pattern solve?
The classic greedy problem: choose the **maximum number of non-overlapping intervals** (movies, meetings, balloons, chain links). The rule is to **sort by end time and take an interval whenever it starts after the last chosen one ends.**

```
by end:  [1,3] [2,4] [3,5] [5,7]
take [1,3] → [2,4] starts 2 < 3 skip → [3,5] (if touching is allowed) take → [5,7] take
```
**Why end time:** the interval that finishes first leaves the most room. Exchange argument: replace the first interval of any optimal schedule with the earliest-finishing one; nothing conflicts and the count stays the same.

Variants: minimum removals = n − kept; minimum arrows = number of kept closed intervals; one meeting per day (events) uses a day sweep with a heap of end days.

## 2. Understand brute force
Try all subsets (2ⁿ), or DP over intervals sorted by start/end (O(n²), or O(n log n) with binary search). DP is needed only when the intervals carry **weights**.

## 3. Understand optimisation — why the new approach is better
Sort plus one pass: O(n log n). No DP is needed because every interval has the same value.

## Template
```java
Arrays.sort(iv, (a, b) -> Integer.compare(a[1], b[1]));
int count = 0; long lastEnd = Long.MIN_VALUE;
for (int[] x : iv) if (x[0] >= lastEnd) { count++; lastEnd = x[1]; }   // use '>' for closed intervals
```

## Interview talk
> "Every interval is worth the same, so I sort by end time and always take the one that finishes earliest among those still compatible. It leaves the most room, and any optimal schedule can be rearranged to start the same way."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · CSES 1629 Movie Festival](Easy/E01_MovieFestival.java) | subsets → sort by end, greedy |
| Easy | [E02 · GFG N meetings in one room](Easy/E02_NMeetings.java) | subsets → sort by end (strict inequality) |
| Medium | [M01 · LC 435 Non-overlapping Intervals](Medium/M01_NonOverlappingIntervals.java) *(revisited)* | n − max kept |
| Medium | [M02 · LC 646 Maximum Length of Pair Chain](Medium/M02_PairChain.java) *(revisited)* | strict chain = closed intervals |
| Medium | [M03 · LC 452 Minimum Arrows](Medium/M03_MinArrows.java) *(revisited)* | arrows = greedy kept count |
| Hard | [H01 · LC 1353 Max Events Attended](Hard/H01_MaxEventsAttended.java) *(revisited)* | why plain activity selection fails; day sweep + heap |
