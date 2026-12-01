# Pattern 60 · LRU Cache

## 1. Understand the concept — what problem does this pattern solve?
Design questions asking for **O(1) operations** that also track **order**: least-recently-used eviction, browser back/forward, keys bucketed by count. The trick is to combine two structures:
- a **HashMap** key → node, to find any item in O(1);
- a **doubly linked list** in recency order, to move or remove any node in O(1) (it knows its neighbours).

```
HashMap: {1 → n1, 2 → n2, 3 → n3}
DLL:  head ⇄ n3 ⇄ n1 ⇄ n2 ⇄ tail        most recent … least recent
get(1): unlink n1, insert after head → head ⇄ n1 ⇄ n3 ⇄ n2 ⇄ tail
put(4) at capacity: remove tail.prev (n2), map.remove(2)
```
Sentinel `head`/`tail` nodes remove all the null checks.

The "Easy" designs in this folder (HashMap, HashSet) are the underlying piece: **array of buckets + chaining**.

## 2. Understand brute force
Keep entries in a list with timestamps and scan for the oldest on eviction (O(n)), or move items inside an array list (O(n) shifts).

## 3. Understand optimisation — why the new approach is better
Every operation becomes O(1): the map gives the node, and the linked list moves it without scanning. Java's `LinkedHashMap(accessOrder = true)` with `removeEldestEntry` does the same internally; interviewers usually want the hand-built version.

## Template
```java
class Node { int key, val; Node prev, next; }
Node head = new Node(), tail = new Node();   // head.next = tail, tail.prev = head
void remove(Node n) { n.prev.next = n.next; n.next.prev = n.prev; }
void addFront(Node n) { n.next = head.next; n.prev = head; head.next.prev = n; head.next = n; }
```

## Interview talk
> "I need O(1) lookup and O(1) reordering. A hashmap from key to node gives the lookup, and a doubly linked list keeps recency. On every access I move the node to the front; on overflow I evict the node before the tail sentinel and delete its key from the map."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 706 Design HashMap](Easy/E01_DesignHashMap.java) | big direct array → buckets with chaining |
| Easy | [E02 · LC 705 Design HashSet](Easy/E02_DesignHashSet.java) | list scan → bucket chaining → bitset |
| Medium | [M01 · LC 146 LRU Cache](Medium/M01_LRUCache.java) | list + timestamps O(n) → HashMap + DLL O(1) (LinkedHashMap) |
| Medium | [M02 · LC 1472 Design Browser History](Medium/M02_BrowserHistory.java) | two stacks → array + pointer + end bound |
| Hard | [H01 · LC 460 LFU Cache](Hard/H01_LFUCache.java) | scan for min freq O(n) → freq → LinkedHashSet buckets + minFreq O(1) |
| Hard | [H02 · LC 432 All O`one Data Structure](Hard/H02_AllOne.java) | TreeMap of counts O(log n) → DLL of count buckets O(1) |
