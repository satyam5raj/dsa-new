# Pattern 59 · Meeting Rooms

## 1. Understand the concept — what problem does this pattern solve?
Intervals are **resources in use over time** (meetings, groups, passengers, events). The questions:
- can one room host everything? → sort by start, check neighbours;
- how many rooms are needed at once? → **maximum overlap**;
- which room/day gets each item? → a **min-heap** of when rooms free up, plus a heap of free room ids.

```
meetings sorted by start:  [0,30] [5,10] [15,20]
heap of end times:  {30} → [5,10] starts before 30 → new room {10,30}
                    [15,20]: earliest end 10 ≤ 15 → reuse that room {20,30}
rooms = max heap size = 2
```
Equivalent **sweep line**: sort all starts and all ends separately and walk two pointers. Every start before the next end needs one more room.

## 2. Understand brute force
Check every pair of meetings for overlap, or count overlapping meetings at every time point / every start (O(n²) or O(range)). For assignment problems, scan every room on every meeting.

## 3. Understand optimisation — why the new approach is better
- Sort + min-heap of end times: O(n log n). The heap top is the room that frees up first.
- Two sorted arrays (starts, ends): O(n log n) with O(1) extra logic.
- Difference array when times are small integers: O(n + range).
- Two heaps (free rooms by id, busy rooms by end time) simulate room assignment with delays.

## Template
```java
Arrays.sort(m, (a, b) -> Integer.compare(a[0], b[0]));
PriorityQueue<Integer> ends = new PriorityQueue<>();
for (int[] x : m) {
    if (!ends.isEmpty() && ends.peek() <= x[0]) ends.poll();   // reuse the room that freed first
    ends.offer(x[1]);
}
int rooms = ends.size();
```

## Interview talk
> "Sorted by start time, each meeting either reuses the room that frees up earliest (the top of a min-heap of end times) or needs a new room. The heap size at the end is the number of rooms. The same count comes from sweeping sorted start and end times."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 252 Meeting Rooms](Easy/E01_MeetingRooms.java) | all pairs → sort + neighbours |
| Easy | [E02 · LC 2446 Two Events Conflict](Easy/E02_EventsConflict.java) *(revisited)* | two-meeting version of LC 252 |
| Medium | [M01 · LC 253 Meeting Rooms II](Medium/M01_MeetingRoomsII.java) | count at each start O(n²) → min heap of ends → two sorted arrays |
| Medium | [M02 · LC 2406 Divide Intervals Into Min Groups](Medium/M02_MinGroups.java) | same as LC 253 with closed intervals → heap / sweep |
| Medium | [M03 · LC 1094 Car Pooling](Medium/M03_CarPooling.java) *(revisited)* | min heap of drop-offs |
| Hard | [H01 · LC 2402 Meeting Rooms III](Hard/H01_MeetingRoomsIII.java) | simulate scanning all rooms → free-room heap + busy heap |
| Hard | [H02 · LC 1353 Max Number of Events Attended](Hard/H02_MaxEventsAttended.java) | try every day/event matching → day sweep + min heap of end days |
