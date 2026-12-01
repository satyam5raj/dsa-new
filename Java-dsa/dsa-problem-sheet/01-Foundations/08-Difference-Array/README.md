# Pattern 08 · Difference Array

## 1. Understand the concept — what problem does this pattern solve?
**Many range updates, then one (or a few) reads.** "Add v to every element in [l, r]" repeated k times, then report the final array, a maximum, or whether a limit was exceeded.

Instead of touching every element in the range, record only **where the change starts and where it stops**:

```
add +2 to [1..3] and +5 to [2..4] on an array of 6

diff:   index  0   1   2   3   4   5   6
               .  +2  +5   .  -2  -5        (+v at l, -v at r+1)
prefix sum:    0   2   7   7   5   0        ← final values
```

The difference array is the "inverse" of the prefix sum (pattern 07): prefix-summing the differences rebuilds the values.

Same idea in disguise: **line sweep** (events at times, +1 when something starts, −1 when it ends), car pooling, meeting rooms, flower bloom counts.

## 2. Understand brute force
Apply each update by looping over its range: O(k · n). Or, for each position, check every update that covers it: O(n · k).

## 3. Understand optimisation — why the new approach is better
Each update costs **O(1)** (two writes), and one prefix-sum pass at the end costs O(n): total O(n + k).

When the coordinate range is huge (10⁹) but updates are few, store the +v/−v **events in a TreeMap** (or sort them) and sweep only the event points.

When "find the first k updates that make something true" — combine with **binary search on k**, or better, a single sweep that pulls in updates only as needed (LC 3356).

## Template
```java
int[] diff = new int[n + 1];
for (int[] u : updates) {            // u = {l, r, v}
    diff[u[0]] += u[2];
    diff[u[1] + 1] -= u[2];
}
for (int i = 0, run = 0; i < n; i++) {
    run += diff[i];                  // run = final value at i
}
```

## Interview talk
> "Applying each range update directly is O(n) per update. With a difference array I add v at l and subtract v after r, so each update is O(1). One prefix-sum pass at the end gives every final value: O(n + k) total."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 2848 Points That Intersect With Cars](Easy/E01_PointsIntersectWithCars.java) | mark each point in a set → difference array |
| Easy | [E02 · LC 1854 Maximum Population Year](Easy/E02_MaximumPopulationYear.java) | count every year per person → difference array over years |
| Medium | [M01 · LC 1109 Corporate Flight Bookings](Medium/M01_CorporateFlightBookings.java) | O(n·k) → difference array O(n + k) |
| Medium | [M02 · LC 1094 Car Pooling](Medium/M02_CarPooling.java) | per-trip loop → difference array → sorted events (huge coordinates) |
| Medium | [M03 · LC 2381 Shifting Letters II](Medium/M03_ShiftingLettersII.java) | apply each shift O(n·k) → difference array of shifts |
| Hard | [H01 · LC 798 Smallest Rotation with Highest Score](Hard/H01_SmallestRotationHighestScore.java) | O(n²) try every rotation → difference array over k |
| Hard | [H02 · LC 3356 Zero Array Transformation II](Hard/H02_ZeroArrayTransformationII.java) | try every k O(q(n+q)) → binary search O((n+q) log q) → one sweep O(n+q) |
