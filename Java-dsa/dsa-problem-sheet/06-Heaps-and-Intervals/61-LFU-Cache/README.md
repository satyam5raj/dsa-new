# Pattern 61 · LFU Cache

## 1. Understand the concept — what problem does this pattern solve?
Order items by **frequency first, recency second**, with O(1) updates. The structure is **frequency buckets**: `freq → ordered group of items`, plus a pointer to the min (or max) frequency:
```
freq 1: [k5, k2]        ← oldest first inside a bucket
freq 2: [k1]
freq 4: [k3, k7]        minFreq = 1 → evict k5;  maxFreq = 4 → pop k7 (most recent)
```
Counts change by **±1**, so an item only ever moves to a **neighbouring** bucket, and min/max pointers move by one without searching.

The same "versioned bucket" idea appears in **Snapshot Array** (per index, a list of (snapshot id, value) versions, searched by binary search).

## 2. Understand brute force
Store (count, time) per item and scan everything for the victim/top (O(n)); or copy the whole array on every snapshot (O(n) per snapshot).

## 3. Understand optimisation — why the new approach is better
- Buckets + min/max pointer → O(1) per operation.
- Max Frequency Stack: one **stack per frequency** + maxFreq; an element appears in every stack from 1 up to its count, so popping is O(1).
- Snapshot Array: store **only changes**, binary search the version, O(log s) get and O(1) set/snap.

## Template
```java
Map<Integer, Integer> freq = new HashMap<>();
Map<Integer, LinkedHashSet<Integer>> bucket = new HashMap<>();
int minFreq;
void touch(int key) {                                   // freq f → f + 1
    int f = freq.merge(key, 1, Integer::sum) - 1;
    bucket.get(f).remove(key);
    if (bucket.get(f).isEmpty() && f == minFreq) minFreq++;
    bucket.computeIfAbsent(f + 1, x -> new LinkedHashSet<>()).add(key);
}
```

## Interview talk
> "I group items by frequency, and inside each group I keep insertion order so ties break by recency. Counts only move by one, so an item hops to the adjacent group, and I can maintain the min (or max) frequency without searching. Every operation is O(1)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 146 LRU Cache](Easy/E01_LRUCache.java) *(revisited)* | LFU with every frequency = 1: one bucket = one LRU list |
| Medium | [M01 · LC 895 Maximum Frequency Stack](Medium/M01_FreqStack.java) | scan for max freq + latest → heap (freq, time) → stack per frequency |
| Medium | [M02 · LC 1146 Snapshot Array](Medium/M02_SnapshotArray.java) | copy array per snap → per-index versions + binary search |
| Hard | [H01 · LC 460 LFU Cache](Hard/H01_LFUCache.java) *(revisited)* | hand-built DLL buckets instead of LinkedHashSet |
| Hard | [H02 · LC 432 All O`one](Hard/H02_AllOne.java) *(revisited)* | min/max frequency buckets via TreeMap vs DLL |
