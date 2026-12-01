# Pattern 88 · Greedy with Sorting

## 1. Understand the concept — what problem does this pattern solve?
Many greedy problems become obvious **once the items are in the right order**. The real work is choosing the **sort key**, and then proving it with an exchange argument: "if two adjacent items were in the other order, swapping them would not make the answer worse".

| Problem | Sort key | Why |
|---|---|---|
| Max units on truck | units per box, descending | each slot should hold the most valuable box |
| Largest perimeter triangle | length, descending | the best triangle uses consecutive large sides |
| Boats to save people | weight, then two pointers | the heaviest person pairs with the lightest if anyone |
| Queue reconstruction | height desc, k asc | taller people ignore shorter ones, so insert at index k |
| Two city scheduling | aCost − bCost | the people who save most by going to A go to A |
| Min initial energy | (minimum − actual), descending | do tasks that need the most "extra headroom" first |
| Russian dolls | width asc, height **desc** | then LIS on heights, and the desc tie-break blocks equal widths |

## 2. Understand brute force
Try every order or every subset: n! or 2^n. Or use a DP that doesn't exploit the structure.

## 3. Understand optimisation — why the new approach is better
Sorting costs O(n log n). After it, one pass (or two pointers, or binary search for LIS) finishes the job. The exchange argument guarantees that no other order can do better.

## Template
```java
Arrays.sort(items, (a, b) -> key(a) - key(b));   // the whole problem is choosing key()
for (item : items) { /* take it / place it / pair it greedily */ }
```

## Interview talk
> "I'll find an order in which a greedy pass works, and justify it with an exchange argument: take any optimal solution, and if two neighbours are out of my order, swapping them doesn't hurt. So my order is optimal, and it's O(n log n) for the sort plus a linear pass."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1710 Maximum Units on a Truck](Easy/E01_MaxUnitsOnTruck.java) | bounded knapsack DP → sort by units → counting sort |
| Easy | [E02 · LC 976 Largest Perimeter Triangle](Easy/E02_LargestPerimeterTriangle.java) | all triples O(n³) → sort, adjacent triples |
| Medium | [M01 · LC 881 Boats to Save People](Medium/M01_BoatsToSavePeople.java) | try all pairings → sort + two pointers |
| Medium | [M02 · LC 406 Queue Reconstruction by Height](Medium/M02_QueueReconstruction.java) | all permutations → sort + insert at k |
| Medium | [M03 · LC 948 Bag of Tokens](Medium/M03_BagOfTokens.java) | try every play order → sort + two pointers |
| Medium | [M04 · LC 1029 Two City Scheduling](Medium/M04_TwoCityScheduling.java) | DP over people → sort by a − b |
| Hard | [H01 · LC 1665 Min Initial Energy to Finish Tasks](Hard/H01_MinInitialEnergy.java) | all orders → sort by minimum − actual |
| Hard | [H02 · LC 354 Russian Doll Envelopes](Hard/H02_RussianDollEnvelopes.java) | chain DFS → O(n²) DP → sort + LIS O(n log n) |
