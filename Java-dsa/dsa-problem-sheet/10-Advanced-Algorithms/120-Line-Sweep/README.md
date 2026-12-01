# Pattern 120 · Line Sweep

## 1. Understand the concept — what problem does this pattern solve?
Intervals or rectangles laid out on a line, with questions like:
- how many overlap at the busiest moment?
- what's covered at a given time?
- what's the outline (skyline)?
- what's the union area?

Turn every object into **events** (start: +1, end: −1, sometimes with a height or a y-interval), **sort them**, and walk through them in order while maintaining a small **active set**: a counter, a heap or multiset of heights, or a tree of covered y-ranges.
```
meetings [0,30] [5,10] [15,20]
events:  0:+1  5:+1  10:−1  15:+1  20:−1  30:−1
active:   1     2     1      2      1      0     → max 2 rooms
```
**Tie-breaking matters.** At the same coordinate, process ends before starts when touching intervals don't overlap (meeting rooms, car pooling). Process starts first when endpoints are inclusive (population years, flowers).

## 2. Understand brute force
Check every point in time against every interval (O(range·n)), or every pair of intervals (O(n²)).

## 3. Understand optimisation — why the new approach is better
Sorting 2n events costs O(n log n), and the sweep is linear apart from the active-set operations: O(log n) with a heap or TreeMap. Queries can be answered **offline** (sort them in with the events) or **online with binary search** over the sorted starts and ends.

Choosing the active set:
- a counter for overlap counts;
- a multiset (TreeMap of height → count) for the skyline's current max height;
- a segment tree over compressed y for covered length (Rectangle Area, Pattern 117).

## Template
```java
List<int[]> ev = new ArrayList<>();
for (int[] in : intervals) { ev.add(new int[]{in[0], +1}); ev.add(new int[]{in[1], -1}); }
ev.sort((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);   // −1 first: ends before starts on ties
int cur = 0, best = 0; for (int[] e : ev) { cur += e[1]; best = Math.max(best, cur); }
```

## Interview talk
> "I'll replace each interval with a start event and an end event, sort them, and walk left to right keeping a running count (or a heap of active heights). Whatever I need, like the peak overlap or the outline changes, happens only at event points, so it's O(n log n). The one subtle thing is the order of ties."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1854 Maximum Population Year](Easy/E01_MaxPopulationYear.java) *(revisited)* | count per year → sorted events |
| Easy | [E02 · LC 2848 Points That Intersect With Cars](Easy/E02_PointsWithCars.java) *(revisited)* | mark every point → sweep the covered length |
| Medium | [M01 · LC 253 Meeting Rooms II](Medium/M01_MeetingRoomsII.java) *(revisited)* | check each instant → sorted events (ends first) |
| Medium | [M02 · LC 1094 Car Pooling](Medium/M02_CarPooling.java) *(revisited)* | simulate every km → sorted events (no coordinate bound needed) |
| Medium | [M03 · LC 2251 Number of Flowers in Full Bloom](Medium/M03_FlowersInBloom.java) | check every flower per person → binary search on starts/ends |
| Medium | [M04 · CSES 1619 Restaurant Customers](Medium/M04_RestaurantCustomers.java) | count per moment → sorted events |
| Hard | [H01 · LC 218 The Skyline Problem](Hard/H01_Skyline.java) *(revisited)* | height per x → sweep + height multiset |
| Hard | [H02 · LC 850 Rectangle Area II](Hard/H02_RectangleAreaII.java) *(revisited)* | compressed grid → x-sweep with merged y-intervals |
| Hard | [H03 · LC 391 Perfect Rectangle](Hard/H03_PerfectRectangle.java) | fill a grid → area + corner parity |
