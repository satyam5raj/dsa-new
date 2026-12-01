# Pattern 52 · Min Heap and Max Heap

## 1. Understand the concept — what problem does this pattern solve?
You **repeatedly** need the current smallest (or largest) item while items keep being added and removed. A **binary heap** is a complete binary tree stored in an array, where every parent is ≤ its children (min-heap):
```
              1                 array: [1, 3, 2, 7, 4, 5]
            /   \               children of i: 2i+1, 2i+2;  parent: (i-1)/2
           3     2
          / \   /               peek  O(1)   — the root
         7   4 5                offer O(log n) — add at the end, sift UP
                                poll  O(log n) — move last to root, sift DOWN
```
In Java: `PriorityQueue<Integer>` is a min-heap; `new PriorityQueue<>(Collections.reverseOrder())` (or `(a, b) -> b - a` with care for overflow) is a max-heap.

## 2. Understand brute force
Keep a plain list and scan for the min/max every time (O(n) per extraction), or re-sort after every change (O(n log n) per step). Over n operations that is O(n²) or worse.

## 3. Understand optimisation — why the new approach is better
A heap gives O(log n) insert/remove and O(1) peek. Simulations that "take the biggest, change it, put it back" become O(k log n) instead of O(k·n).
Two signature tricks:
- **Lazy decisions**: put candidates in a heap as you pass them and pull the best one only when you're *forced* to (refuelling stops, ladders vs bricks).
- **Pointer + heap** for "smallest available number" in an infinite or bounded set: only returned numbers live in the heap.

## Template
```java
PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());
for (int x : items) maxHeap.offer(x);
while (needMore()) {
    int top = maxHeap.poll();        // largest right now
    maxHeap.offer(change(top));      // put the changed value back
}
```

## Interview talk
> "I repeatedly need the current maximum while values change, so a heap gives me the max in O(log n) per step instead of rescanning the array. The total is O((n + k) log n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1046 Last Stone Weight](Easy/E01_LastStoneWeight.java) | sort every round O(n² log n) → max heap O(n log n) |
| Easy | [E02 · LC 703 Kth Largest in a Stream](Easy/E02_KthLargestStream.java) | sorted list insert O(n) → min heap of size k O(log k) |
| Easy | [E03 · LC 2558 Take Gifts From the Richest Pile](Easy/E03_TakeGifts.java) | scan for max each second O(k·n) → max heap O(n + k log n) |
| Medium | [M01 · LC 215 Kth Largest Element](Medium/M01_KthLargestElement.java) *(revisited)* | min heap of size k vs heapify + pop |
| Medium | [M02 · LC 1845 Seat Reservation Manager](Medium/M02_SeatReservationManager.java) | boolean array scan O(n) → min heap O(log n) → heap + pointer |
| Medium | [M03 · LC 2336 Smallest Number in Infinite Set](Medium/M03_SmallestInfiniteSet.java) | removed-set scan → pointer + heap of returned numbers |
| Hard | [H01 · LC 871 Min Refueling Stops](Hard/H01_MinRefuelingStops.java) | try all subsets → DP O(n²) → greedy max heap O(n log n) |
| Hard | [H02 · LC 1642 Furthest Building You Can Reach](Hard/H02_FurthestBuilding.java) | try all ladder placements → binary search + sort → min heap of ladder climbs |
