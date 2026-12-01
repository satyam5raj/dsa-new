# Pattern 116 · Fenwick Tree (Binary Indexed Tree)

## 1. Understand the concept — what problem does this pattern solve?
You need **prefix sums while the array keeps changing** (point updates mixed with prefix or range queries). A plain prefix array costs O(n) per update. A Fenwick tree does both operations in **O(log n)** with a single array:
```
tree[i] stores the sum of the block (i − lowbit(i), i],   lowbit(i) = i & −i
update(i, +v): for (; i <= n; i += i & -i) tree[i] += v
prefix(i):     for (; i > 0;  i -= i & -i) s += tree[i]
```
**Counting trick**: index the tree by **value** (after coordinate compression) and add 1 for each element seen. Then `prefix(x)` = how many earlier elements are ≤ x. That answers:
- count of smaller elements after self;
- reverse pairs;
- inversions;
- count of range sums;
- good triplets.

## 2. Understand brute force
Recompute sums by looping (O(n) per query), or compare every pair or triple: O(n²) or O(n³).

## 3. Understand optimisation — why the new approach is better
Each index belongs to O(log n) blocks, so updates and queries touch log n cells. Combined with a scan over the array, pair-counting problems become O(n log n). Merge sort (Pattern 24) solves several of these too. The Fenwick version is shorter and also supports updates arriving **online**.

## Template
```java
long[] bit = new long[n + 1];
void add(int i, long v) { for (; i <= n; i += i & -i) bit[i] += v; }       // 1-indexed
long sum(int i)         { long s = 0; for (; i > 0; i -= i & -i) s += bit[i]; return s; }
long range(int l, int r) { return sum(r) - sum(l - 1); }
```

## Interview talk
> "I need prefix sums under updates, so I'll use a Fenwick tree: both operations walk log n indices by adding or removing the lowest set bit. For counting problems I index the tree by compressed value. While scanning, sum(x) tells me how many earlier elements are ≤ x."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 303 Range Sum Query - Immutable](Easy/E01_RangeSumImmutable.java) *(revisited)* | loop per query → prefix sums (Fenwick shown for contrast) |
| Easy | [E02 · CSES 1648 Dynamic Range Sum Queries](Easy/E02_DynamicRangeSum.java) | loop per query → Fenwick |
| Medium | [M01 · LC 307 Range Sum Query - Mutable](Medium/M01_RangeSumMutable.java) | O(n) query or O(n) update → Fenwick |
| Medium | [M02 · LC 315 Count of Smaller Numbers After Self](Medium/M02_CountSmallerAfterSelf.java) *(revisited)* | O(n²) → Fenwick over ranks from the right |
| Medium | [M03 · LC 1649 Create Sorted Array through Instructions](Medium/M03_CreateSortedArray.java) | insertion into a list O(n²) → Fenwick over values |
| Hard | [H01 · LC 493 Reverse Pairs](Hard/H01_ReversePairs.java) *(revisited)* | O(n²) → Fenwick over compressed values |
| Hard | [H02 · LC 2179 Count Good Triplets in an Array](Hard/H02_GoodTriplets.java) | O(n³) → positions + left-smaller × right-greater |
| Hard | [H03 · LC 327 Count of Range Sum](Hard/H03_CountOfRangeSum.java) *(revisited)* | O(n²) prefix pairs → Fenwick over compressed prefixes |
