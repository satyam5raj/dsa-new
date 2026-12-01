# Pattern 54 · Two Heaps

## 1. Understand the concept — what problem does this pattern solve?
Split a dynamic collection into **two halves** and keep each half in a heap facing the **boundary**:
```
   lower half (MAX-heap)        upper half (MIN-heap)
   [1  3  5  ⟨7⟩]               [⟨9⟩ 12 20]
              ↑ largest small      ↑ smallest large
median = top of the bigger half, or the average of both tops
```
Rebalancing keeps `|lower| − |upper| ∈ {0, 1}` (or any fixed split such as "top i elements" vs "the rest"). Both boundary values are O(1) to read, and inserts are O(log n).

The second use: **two pools that items move between** over time, for example free servers and busy servers, or affordable projects and locked projects. Each pool is a heap ordered by what you need from it next.

## 2. Understand brute force
Keep everything in one sorted list (insertion O(n)), or re-sort / scan each time the boundary or best item is needed (O(n log n) or O(n) per query).

## 3. Understand optimisation — why the new approach is better
- O(log n) insert, O(1) boundary query.
- For sliding windows, removing arbitrary elements is the hard part: use **lazy deletion** (remember elements to delete, discard them when they reach a top) or two `TreeMap`s / `TreeSet`s of indices.
- Pool-to-pool simulations jump straight to the next event time instead of ticking one second at a time.

## Template
```java
PriorityQueue<Integer> low = new PriorityQueue<>(Collections.reverseOrder());   // max-heap
PriorityQueue<Integer> high = new PriorityQueue<>();                             // min-heap
void add(int x) {
    low.offer(x);
    high.offer(low.poll());                   // largest of low moves up
    if (high.size() > low.size()) low.offer(high.poll());   // keep low ≥ high
}
double median() { return low.size() > high.size() ? low.peek() : (low.peek() + (double) high.peek()) / 2; }
```

## Interview talk
> "I'll keep the smaller half in a max-heap and the larger half in a min-heap, balanced so the max-heap has the same size or one more. Each insert goes through both heaps to keep the halves ordered, so the median is always at the tops: O(log n) insert, O(1) median."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 703 Kth Largest in a Stream](Easy/E01_KthLargestStream.java) *(revisited)* | "top k" vs "the rest" as a two-heap split |
| Medium | [M01 · LC 295 Find Median from Data Stream](Medium/M01_MedianFinder.java) | sort on each query → sorted insert O(n) → two heaps O(log n) |
| Medium | [M02 · LC 1882 Process Tasks Using Servers](Medium/M02_ProcessTasksServers.java) | tick every second + scan → free/busy heaps with time jumps |
| Hard | [H01 · LC 480 Sliding Window Median](Hard/H01_SlidingWindowMedian.java) | sort every window → two heaps + lazy deletion → two TreeSets of indices |
| Hard | [H02 · LC 502 IPO](Hard/H02_IPO.java) | scan all projects each round O(k·n) → sort by capital + max heap of profits |
| Hard | [H03 · LC 2102 Sequentially Ordinal Rank Tracker](Hard/H03_SORTracker.java) | sorted list insert O(n) → two heaps split at the query index |
