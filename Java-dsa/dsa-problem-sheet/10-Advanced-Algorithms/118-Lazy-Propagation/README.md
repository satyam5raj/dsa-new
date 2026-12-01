# Pattern 118 · Lazy Propagation

## 1. Understand the concept — what problem does this pattern solve?
These are **range updates mixed with range queries**: add x to [l, r], set [l, r] to x, flip bits in [l, r], or add an arithmetic progression. Updating every element costs O(n) per operation. Instead, when an update fully covers a node, change that node's summary and **leave a tag** saying "my children still owe this update". The tag is **pushed down** only when you later descend into the node:
```
node summary  : sum / max / count of ones over [l, r]
node tag      : pending add / pending assign / pending flip / pending (first, step)
apply(node, tag): update the summary in O(1) and merge into the existing tag
push(node):       apply(node.tag) to both children, then clear the tag
```
The tricky part is **composing tags**:
- assign overrides add;
- two flips cancel;
- arithmetic progressions add their first terms and their steps.

## 2. Understand brute force
Loop over the range for every update and every query: O(n) per operation. Or use a difference array, which only works when all the updates come before all the queries (offline).

## 3. Understand optimisation — why the new approach is better
Each operation touches O(log n) nodes, plus O(log n) pushes, so everything is O(log n). When coordinates are up to 10⁹ and arrive online (calendars, range modules), create nodes **dynamically** on demand. The tree then has O(q log C) nodes.

## Template
```java
void update(node, l, r, ql, qr, tag) {
    if (qr < l || r < ql) return;
    if (ql <= l && r <= qr) { apply(node, l, r, tag); return; }
    push(node, l, r);
    int m = (l + r) / 2; update(left, l, m, ...); update(right, m + 1, r, ...);
    pull(node);
}
```

## Interview talk
> "A range update that covers a whole segment just updates that segment's summary and leaves a lazy tag. I only push the tag to the children when a later operation needs to look inside. That keeps range updates and range queries both at O(log n). The care point is how two pending tags combine."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 370 Range Addition](Easy/E01_RangeAddition.java) | update every cell → difference array (offline) → lazy tree (online) |
| Medium | [M01 · CSES 1735 Range Updates and Sums](Medium/M01_RangeUpdatesAndSums.java) | loop per op → lazy add + assign tags |
| Medium | [M02 · LC 732 My Calendar III](Medium/M02_MyCalendarIII.java) *(revisited)* | sweep all bookings → dynamic lazy tree (range add, max) |
| Hard | [H01 · LC 2569 Handling Sum Queries After Update](Hard/H01_HandlingSumQueries.java) | flip every bit → lazy flip tree counting ones |
| Hard | [H02 · LC 715 Range Module](Hard/H02_RangeModule.java) *(revisited)* | interval list → dynamic lazy assign tree |
| Hard | [H03 · CSES 1736 Polynomial Queries](Hard/H03_PolynomialQueries.java) | loop per op → arithmetic-progression tags |
