# Pattern 58 · Overlapping Intervals

## 1. Understand the concept — what problem does this pattern solve?
Questions about **how intervals overlap**, not about merging them:
- Do two intervals overlap? `a.start <= b.end && b.start <= a.end` (closed)
- **Maximum number of non-overlapping intervals** to keep / minimum to remove / arrows to shoot / longest chain → greedy by **earliest end**
- **Maximum overlap depth** at any point (k-booking, population) → **sweep line** over +1/−1 events
- Calendars that accept a booking only if it doesn't create a (double/triple) overlap

```
sort by END:   [1,2] [2,3] [1,3] [3,4]
keep [1,2] (end 2) → [2,3] starts at 2 ≥ 2 → keep (end 3) → [1,3] starts 1 < 3 → drop → [3,4] keep
```
Why **end**: the interval that finishes first leaves the most room for everything after it (exchange argument).

## 2. Understand brute force
Try all subsets of intervals (2ⁿ) for the "keep max" family; check every point of the timeline for overlap depth; compare each new booking against all previous bookings and all pairwise overlaps.

## 3. Understand optimisation — why the new approach is better
- **Greedy by end** after one sort → O(n log n).
- **Sweep line**: a `TreeMap<time, delta>` (or a difference array over a bounded range) gives the running overlap count; maximum depth in O(n log n).
- **Offline queries** sorted alongside intervals plus a heap answer "smallest interval containing q" in O((n + q) log n).

## Template
```java
Arrays.sort(iv, (a, b) -> Integer.compare(a[1], b[1]));     // by end
int count = 0; long lastEnd = Long.MIN_VALUE;
for (int[] x : iv) if (x[0] >= lastEnd) { count++; lastEnd = x[1]; }   // keep it
// count = max non-overlapping (half-open); removals = n - count
```

## Interview talk
> "To keep as many non-overlapping intervals as possible, I always keep the one that ends first. It leaves the most room for the rest, and any optimal solution can swap its first interval for this one. After sorting by end, a single pass counts what I keep."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 2446 Two Events Conflict](Easy/E01_EventsConflict.java) | minute-by-minute check → one overlap formula |
| Easy | [E02 · LC 1854 Maximum Population Year](Easy/E02_MaximumPopulationYear.java) *(revisited)* | sweep line over birth/death events |
| Medium | [M01 · LC 435 Non-overlapping Intervals](Medium/M01_NonOverlappingIntervals.java) | all subsets → DP O(n²) → greedy by end |
| Medium | [M02 · LC 452 Min Arrows to Burst Balloons](Medium/M02_MinArrows.java) | try arrow positions → greedy by end |
| Medium | [M03 · LC 646 Maximum Length of Pair Chain](Medium/M03_PairChain.java) | LIS-style DP O(n²) → greedy by end |
| Medium | [M04 · LC 729 My Calendar I](Medium/M04_MyCalendarI.java) | list scan O(n) → TreeMap floor/ceiling O(log n) |
| Medium | [M05 · LC 731 My Calendar II](Medium/M05_MyCalendarII.java) | bookings + overlaps lists → sweep-line TreeMap |
| Hard | [H01 · LC 732 My Calendar III](Hard/H01_MyCalendarIII.java) | recount every point → sweep-line TreeMap |
| Hard | [H02 · LC 1851 Min Interval to Include Each Query](Hard/H02_MinIntervalPerQuery.java) | scan all intervals per query → offline sort + min heap |
