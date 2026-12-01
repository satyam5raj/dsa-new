# Pattern 87 · Huffman Coding (greedy merging)

## 1. Understand the concept — what problem does this pattern solve?
You repeatedly **combine two items into one**, and each combination costs the size of the result. Total cost = Σ (weight × number of times it gets merged) = Σ weight × depth in the merge tree. To minimise it, **the smallest weights should sit deepest**, so always merge the two smallest first.
```
sticks [2,4,3]:  2+3=5 (cost 5) → [4,5]  →  4+5=9 (cost 9)  → total 14
merging 4+3 first: 7 + 9 = 16  ✗
```
This is Huffman's algorithm. It builds optimal prefix-free codes, and the same greedy gives the "connect ropes/sticks" answers.

## 2. Understand brute force
Try every pair to merge at each step: (n choose 2)·(n−1 choose 2)·… merge orders, which is exponential.

## 3. Understand optimisation — why the new approach is better
**Exchange argument**: in an optimal tree the two smallest weights can be made siblings at the deepest level. Swapping a heavier leaf up never increases cost. So merging them first is safe, and the problem shrinks by one. A min-heap gives each "two smallest" in O(log n), for O(n log n) total.

**Where it breaks**: if only **adjacent** piles may merge, or each merge must combine exactly **K** piles in a line (LC 1000), the free-choice assumption fails. Use interval DP instead.

Related greedy-with-heap: "halve the biggest each time" (LC 2208). The largest element gives the largest reduction, so a max-heap picks it.

## Template
```java
PriorityQueue<Long> pq = new PriorityQueue<>(weights);
long cost = 0;
while (pq.size() > 1) { long a = pq.poll(), b = pq.poll(); cost += a + b; pq.offer(a + b); }
```

## Interview talk
> "Every weight is paid once per merge it takes part in, so heavy weights should be merged as late as possible. The exchange argument says the two lightest can always be siblings at the bottom of an optimal tree, so I merge them first with a min-heap and repeat."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · GFG Huffman Encoding](Easy/E01_HuffmanEncoding.java) | all merge orders → min-heap tree + preorder codes |
| Medium | [M01 · LC 1167 Min Cost to Connect Sticks](Medium/M01_ConnectSticks.java) | all merge orders → min-heap → two sorted queues |
| Medium | [M02 · LC 2208 Min Ops to Halve Array Sum](Medium/M02_HalveArraySum.java) | try every sequence → max-heap greedy |
| Hard | [H01 · LC 1000 Min Cost to Merge Stones](Hard/H01_MergeStones.java) | all merge orders → greedy ✗ → interval DP |
