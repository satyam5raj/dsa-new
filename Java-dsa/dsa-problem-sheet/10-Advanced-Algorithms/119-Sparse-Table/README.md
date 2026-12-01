# Pattern 119 · Sparse Table (and binary lifting)

## 1. Understand the concept — what problem does this pattern solve?
These are **range queries on a static array** for an **idempotent** operation: min, max, gcd, AND, OR. For these, overlapping two ranges doesn't double count. Precompute the answer for every range of length 2ᵏ:
```
st[k][i] = op over a[i .. i + 2^k − 1]
st[k][i] = op(st[k−1][i], st[k−1][i + 2^(k−1)])
query(l, r): k = floor(log2(r − l + 1));  op(st[k][l], st[k][r − 2^k + 1])   ← two overlapping blocks, O(1)
```
**Binary lifting** is the same doubling idea applied to "jump 2ᵏ steps": `up[k][v]` = the 2ᵏ-th ancestor of v. The k-th ancestor then comes from the bits of k.

Another use: a monotone function of r (`AND(l..r)` only decreases, `gcd(l..r)` only decreases), queried in O(1), allows **binary search on r** for every l.

## 2. Understand brute force
Loop over the range for each query: O(n) per query. Or walk up the parents one at a time: O(k).

## 3. Understand optimisation — why the new approach is better
Building takes O(n log n) once, and then every query is **O(1)**. That beats a segment tree's O(log n), but it requires the array to be static and the operation to be idempotent. Binary lifting answers ancestor queries in O(log n).

## Template
```java
int K = 32 - Integer.numberOfLeadingZeros(n);
int[][] st = new int[K][n]; st[0] = a.clone();
for (int k = 1; k < K; k++) for (int i = 0; i + (1 << k) <= n; i++) st[k][i] = op(st[k-1][i], st[k-1][i + (1 << (k-1))]);
int query(int l, int r) { int k = 31 - Integer.numberOfLeadingZeros(r - l + 1); return op(st[k][l], st[k][r - (1 << k) + 1]); }
```

## Interview talk
> "The array doesn't change and min is idempotent, so I precompute answers for all power-of-two lengths. Any range is the union of two overlapping power-of-two blocks, so each query is O(1) after O(n log n) preprocessing. Binary lifting is the same doubling trick for jumping up a tree."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · CSES 1647 Static Range Minimum Queries](Easy/E01_StaticRangeMin.java) *(revisited)* | segment tree O(log n) → sparse table O(1) |
| Medium | [M01 · LC 239 Sliding Window Maximum](Medium/M01_SlidingWindowMax.java) *(revisited)* | scan each window → sparse table max → monotonic deque O(n) |
| Medium | [M02 · LC 1483 Kth Ancestor of a Tree Node](Medium/M02_KthAncestor.java) *(revisited)* | walk parents → binary lifting |
| Hard | [H01 · LC 1521 Find a Value of a Mysterious Function Closest to Target](Hard/H01_ClosestAndToTarget.java) | all (l, r) → sparse AND + binary search → distinct ANDs per end |
| Hard | [H02 · LC 2447 Number of Subarrays With GCD Equal to K](Hard/H02_SubarraysGcdK.java) *(revisited)* | O(n²) → sparse gcd + two binary searches per start |
