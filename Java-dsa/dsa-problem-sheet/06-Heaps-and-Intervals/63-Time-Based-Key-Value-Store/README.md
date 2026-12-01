# Pattern 63 · Time-Based Key-Value Store

## 1. Understand the concept — what problem does this pattern solve?
Systems that store **events over time** and answer questions about a **time window** or a **past moment**: the value at time t, hits in the last 300 seconds, rate limiting, the latest price and its max/min, the top-rated food per cuisine, an average that ignores outliers over the last m items.

Two recurring building blocks:
```
key → sorted list of (timestamp, value)       → binary search "latest ≤ t"
sliding window of recent events (queue/ring) → drop expired ones from the front
```
Plus, for "best item per group with updates": **map of sorted sets / heaps with lazy deletion**.

## 2. Understand brute force
Scan all stored events for every query (O(n)), keep every timestamp forever, or re-sort after every update.

## 3. Understand optimisation — why the new approach is better
- Timestamps arrive in increasing order → **appending keeps lists sorted** → binary search per query, O(log n).
- Windowed counts → a **queue** (drop expired) or a **ring buffer** of fixed size (O(1) memory per window slot).
- Updatable "best of group" → `TreeSet` per group (remove + add on update), or heap + lazy validation.
- Running statistics over a window → **three multisets** (bottom k, middle, top k) with running sums.

## Template
```java
Map<String, List<Pair>> store = new HashMap<>();          // times increase → list stays sorted
String get(String key, int t) {
    List<Pair> l = store.getOrDefault(key, List.of());
    int lo = 0, hi = l.size() - 1, ans = -1;
    while (lo <= hi) { int m = (lo + hi) >>> 1; if (l.get(m).time <= t) { ans = m; lo = m + 1; } else hi = m - 1; }
    return ans < 0 ? "" : l.get(ans).value;
}
```

## Interview talk
> "Timestamps only grow, so appending to each key's list keeps it sorted, and a query for time t is a binary search for the last timestamp ≤ t. For 'last N seconds' I keep a queue and evict expired events from the front, which is amortised O(1)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 359 Logger Rate Limiter](Easy/E01_LoggerRateLimiter.java) | keep all messages and scan → map message → next allowed time |
| Easy | [E02 · LC 2526 Consecutive Integers From a Stream](Easy/E02_DataStream.java) | queue of last k → counter of the current run |
| Medium | [M01 · LC 981 Time Based Key-Value Store](Medium/M01_TimeMap.java) | scan all versions → binary search per key → TreeMap floorEntry |
| Medium | [M02 · LC 1146 Snapshot Array](Medium/M02_SnapshotArray.java) *(revisited)* | versions per index + binary search |
| Medium | [M03 · LC 2034 Stock Price Fluctuation](Medium/M03_StockPrice.java) | scan all prices → TreeMap of price counts → heaps + lazy validation |
| Medium | [M04 · LC 2353 Design a Food Rating System](Medium/M04_FoodRatings.java) | scan cuisine on query → TreeSet per cuisine |
| Medium | [M05 · LC 362 Design Hit Counter](Medium/M05_HitCounter.java) | list of all hits → queue → 300-slot ring buffer |
| Hard | [H01 · LC 1825 Finding MK Average](Hard/H01_MKAverage.java) | sort the window per query → three multisets with sums |
| Hard | [H02 · LC 1348 Tweet Counts Per Frequency](Hard/H02_TweetCounts.java) | scan all times → TreeMap per tweet + range counting |
