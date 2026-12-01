# Pattern 89 · Greedy with Heap

## 1. Understand the concept — what problem does this pattern solve?
In Pattern 88 one sort fixes the order for good. Here, **the best choice changes as you go**:
- picking an item changes it (stones smash, gift piles shrink);
- new candidates become available over time (tasks arrive, more capital unlocks projects);
- you want to **undo** an earlier choice cheaply (swap the longest course out, move a ladder to a bigger climb).

A heap keeps the current best candidate at the top in O(log n) per change.
```
Reorganize "aaabbc":  heap {a:3, b:2, c:1}
take a, b → "ab", push back a:2, b:1 → take a, b → "abab" → take a, c → "ababac"
```

## 2. Understand brute force
Rescan every candidate at every step to find the current best. That is O(n) per step and O(n·steps) overall, or you try every order (exponential).

## 3. Understand optimisation — why the new approach is better
- The heap makes "find the best now" O(log n), so the whole run is O((n + steps) log n).
- **Retroactive greedy**: keep the choices you've made in a heap. When a constraint breaks, drop the worst one (630, 1642). This turns "which subset?" into a single pass.
- Some problems also have a counting formula that skips the heap: Task Scheduler is `(maxFreq − 1)·(n + 1) + #maxFreq`, and Reorganize String fills even indices first.

## Template
```java
PriorityQueue<Item> pq = new PriorityQueue<>(bestFirst);
int i = 0;
while (/* work remains */) {
    while (i < n && available(items[i])) pq.offer(items[i++]);   // unlock new candidates
    Item best = pq.poll();                                       // act greedily on the current best
    /* use it; maybe push back a modified version */
}
```

## Interview talk
> "The best choice depends on what's happened so far, so I keep the candidates in a heap keyed by how good they are right now. Each step I take the top, update it and push it back if it's still useful. That's O(log n) per step instead of rescanning."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1046 Last Stone Weight](Easy/E01_LastStoneWeight.java) *(revisited)* | re-sort every round → max-heap |
| Easy | [E02 · LC 2558 Take Gifts From the Richest Pile](Easy/E02_TakeGifts.java) *(revisited)* | scan for max k times → max-heap |
| Medium | [M01 · LC 621 Task Scheduler](Medium/M01_TaskScheduler.java) | state search → heap + cooldown queue → counting formula |
| Medium | [M02 · LC 767 Reorganize String](Medium/M02_ReorganizeString.java) | permutations → heap pairs → even/odd fill O(n) |
| Medium | [M03 · LC 1405 Longest Happy String](Medium/M03_LongestHappyString.java) | DFS over strings → heap with "skip if 2 in a row" |
| Medium | [M04 · LC 1834 Single-Threaded CPU](Medium/M04_SingleThreadedCPU.java) | rescan all tasks O(n²) → sort + heap |
| Hard | [H01 · LC 502 IPO](Hard/H01_IPO.java) *(revisited)* | scan affordable each round → sort by capital + max-heap |
| Hard | [H02 · LC 630 Course Schedule III](Hard/H02_CourseScheduleIII.java) *(revisited)* | subsets → deadline sort + retroactive max-heap |
| Hard | [H03 · LC 1642 Furthest Building](Hard/H03_FurthestBuilding.java) *(revisited)* | check every prefix → min-heap of ladder climbs |
