# Pattern 123 · Reservoir Sampling (and randomized selection)

## 1. Understand the concept — what problem does this pattern solve?
**Pick items uniformly at random** under awkward constraints:
- the stream's length is unknown, or the data can't be stored (a linked list, or a huge array with a few targets);
- the items have weights;
- the source of randomness is the wrong one (rand7 → rand10);
- the space is huge and only some cells are allowed (a matrix with flipped cells, a range with a blacklist).

Core techniques:

| Technique | Idea |
|---|---|
| **Reservoir sampling** (k = 1) | keep the i-th item with probability 1/i; every item ends up kept with probability 1/n |
| **Fisher–Yates shuffle** | for i from n−1 down: swap a[i] with a[rand(0..i)] → all n! orders equally likely |
| **Prefix sums + binary search** | weighted pick: draw r in [0, total), find the first prefix > r |
| **Rejection sampling** | build a bigger uniform range (7·7 = 49), reject the outcomes beyond 40, then take mod 10 |
| **Virtual swap map** | Fisher–Yates on an *implicit* array: store only the swapped positions in a HashMap |
| **Remapping** | map blacklisted slots below the bound to allowed slots above it |

## 2. Understand brute force
Copy everything into an array (O(n) memory), expand weights into repeated entries (O(Σ weights)), or retry random picks until one is allowed (unbounded when most cells are blocked).

## 3. Understand optimisation — why the new approach is better
- Reservoir sampling uses O(1) memory in one pass.
- Prefix sums are O(n) memory with an O(log n) pick.
- Rejection sampling's expected number of retries is a small constant.
- The virtual swap map uses O(#flips) memory instead of O(m·n).
- Remapping gives O(1) picks with O(|blacklist|) memory.

The **proof** is always the same pattern: show each outcome has probability exactly 1/N.

**Testing randomized code**: seed the generator so runs are reproducible. Check that every output is valid, and that frequencies stay within a few standard deviations of uniform (`|count − E| ≤ 5·√E`).

## Template
```java
int chosen = -1, seen = 0;
for (ListNode cur = head; cur != null; cur = cur.next)
    if (rand.nextInt(++seen) == 0) chosen = cur.val;      // keep the i-th with prob 1/i
```

## Interview talk
> "I can't store the whole list, so I use reservoir sampling: the i-th element replaces my pick with probability 1/i. It survives each later step j with probability (j−1)/j. That product telescopes to 1/n for every element, so the pick is uniform in one pass with O(1) memory."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 382 Linked List Random Node](Easy/E01_LinkedListRandomNode.java) | copy to array → reservoir (O(1) space) |
| Easy | [E02 · LC 384 Shuffle an Array](Easy/E02_ShuffleArray.java) | sort by random keys → Fisher–Yates |
| Medium | [M01 · LC 398 Random Pick Index](Medium/M01_RandomPickIndex.java) | map of index lists → reservoir over matches |
| Medium | [M02 · LC 528 Random Pick with Weight](Medium/M02_RandomPickWeight.java) | expanded array → prefix sums + binary search |
| Medium | [M03 · LC 470 Implement Rand10() Using Rand7()](Medium/M03_Rand10.java) | biased mod → rejection sampling on 49 outcomes |
| Medium | [M04 · LC 519 Random Flip Matrix](Medium/M04_RandomFlipMatrix.java) | retry random cells → virtual Fisher–Yates map |
| Hard | [H01 · LC 710 Random Pick with Blacklist](Hard/H01_RandomPickBlacklist.java) | retry until allowed → remap blacklisted slots |
| Hard | [H02 · LC 497 Random Point in Non-overlapping Rectangles](Hard/H02_RandomPointInRects.java) | list all points → weight by point count + binary search |
