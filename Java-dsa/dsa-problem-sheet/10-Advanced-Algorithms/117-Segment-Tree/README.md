# Pattern 117 · Segment Tree

## 1. Understand the concept — what problem does this pattern solve?
These are **range queries with updates** for any **associative** operation (sum, min, max, gcd, "first index with value ≥ k", or a custom merge of two child summaries). A segment tree stores, for each node, the answer for its interval `[l, r]`. Children split the interval in half:
```
            [0,7]
        [0,3]     [4,7]
      [0,1][2,3][4,5][6,7]
query(l, r): combine the O(log n) nodes that exactly cover [l, r]
update(i):   recompute the O(log n) ancestors of leaf i
```
Beyond what a Fenwick tree can do:
- **min/max** (no inverse operation needed);
- **descending to find the first position** satisfying a condition (Booking Tickets);
- **custom node structures**, such as covered length in a rectangle-area sweep.

## 2. Understand brute force
Loop over the range for every query: O(n) per query, O(n·q) total.

## 3. Understand optimisation — why the new approach is better
Each query or update touches O(log n) nodes, so the total is O((n + q) log n). Nodes can hold any **mergeable summary**, which makes this the most flexible range structure. Coordinate-compress huge coordinates first (Falling Squares, Rectangle Area).

## Template
```java
int[] t = new int[4 * n];
void build(int node, int l, int r) { if (l == r) { t[node] = a[l]; return; } int m = (l + r) / 2; build(2*node, l, m); build(2*node+1, m+1, r); t[node] = op(t[2*node], t[2*node+1]); }
void update(int node, int l, int r, int i, int v) { if (l == r) { t[node] = v; return; } int m = (l + r) / 2; if (i <= m) update(2*node, l, m, i, v); else update(2*node+1, m+1, r, i, v); t[node] = op(t[2*node], t[2*node+1]); }
int query(int node, int l, int r, int ql, int qr) { if (qr < l || r < ql) return IDENTITY; if (ql <= l && r <= qr) return t[node]; int m = (l + r) / 2; return op(query(2*node, l, m, ql, qr), query(2*node+1, m+1, r, ql, qr)); }
```

## Interview talk
> "Each node stores the answer for a segment, and parents combine their two children. A range query decomposes into O(log n) full segments, and a point update fixes O(log n) ancestors. It works for any associative operation, including min or max, which a Fenwick tree can't do with range queries."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · CSES 1647 Static Range Minimum Queries](Easy/E01_StaticRangeMin.java) | loop per query → segment tree (sparse table: Pattern 119) |
| Easy | [E02 · CSES 1649 Dynamic Range Minimum Queries](Easy/E02_DynamicRangeMin.java) | loop per query → segment tree with point updates |
| Medium | [M01 · LC 307 Range Sum Query - Mutable](Medium/M01_RangeSumMutable.java) *(revisited)* | iterative bottom-up segment tree |
| Medium | [M02 · LC 2286 Booking Concert Tickets in Groups](Medium/M02_BookMyShow.java) | scan rows → max + sum tree, descend to the first fit |
| Hard | [H01 · LC 2407 Longest Increasing Subsequence II](Hard/H01_LISII.java) | O(n²) DP → max segment tree over values |
| Hard | [H02 · LC 699 Falling Squares](Hard/H02_FallingSquares.java) | compare with every earlier square → compressed tree with range assign |
| Hard | [H03 · LC 850 Rectangle Area II](Hard/H03_RectangleAreaII.java) | compressed grid O(n³) → sweep + covered-length segment tree |
