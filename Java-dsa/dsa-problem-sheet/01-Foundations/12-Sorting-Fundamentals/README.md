# Pattern 12 · Sorting Fundamentals

## 1. Understand the concept — what problem does this pattern solve?
Sorting is the most common **preprocessing step**: once data is ordered, equal items are adjacent, greedy choices become obvious, two pointers and binary search become possible.

Know these cold:

| Algorithm | Time | Space | Stable | Note |
|---|---|---|---|---|
| Bubble / Selection / Insertion | O(n²) | O(1) | ins. yes | insertion is fast on nearly-sorted data |
| Merge sort | O(n log n) | O(n) | yes | used for objects (`Arrays.sort(Object[])` = TimSort) |
| Quick sort | O(n log n) avg, O(n²) worst | O(log n) | no | `Arrays.sort(int[])` = dual-pivot quicksort |
| Heap sort | O(n log n) | O(1) | no | guaranteed worst case |
| Counting sort | O(n + range) | O(range) | yes | small integer range |

Java specifics:
- `Arrays.sort(int[])` takes no comparator. For a custom order, use `Integer[]` or sort **indices**.
- Comparator: `(a, b) -> Integer.compare(a, b)`. **Never `a - b`** for large values (overflow).
- Chain: `Comparator.comparingInt(x -> freq[x]).thenComparing(Comparator.reverseOrder())`.
- A comparator must be **consistent** (transitive), or `sort` may throw "Comparison method violates its general contract".

```
custom order:  "a+b vs b+a"   ["3","30"]:  "330" > "303"  → 3 goes first
counting:      values 0..5 →  count[]: [1,0,2,1,0,1] → write each value count times
```

## 2. Understand brute force
O(n²) sorts (bubble/insertion/selection), or, for custom orders, recomputing the sort key inside the comparator (e.g. recounting frequencies every comparison).

## 3. Understand optimisation — why the new approach is better
- Divide and conquer (merge sort) or partitioning (quick sort) gets O(n log n): each level does O(n) work and there are log n levels.
- **Precompute the key once** (frequency map, order index) so each comparison is O(1).
- **Small value range → counting sort**: O(n + range) beats O(n log n), no comparisons at all.
- Sorting indices or pairs keeps original positions when you need them.

## Interview talk
> "I'll sort first because it puts equal/related items next to each other. With a custom comparator that compares precomputed keys it's O(n log n). Since the values are bounded by 1000, counting sort would make it O(n + 1000)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1122 Relative Sort Array](Easy/E01_RelativeSortArray.java) | comparator with indexOf → order map comparator → counting sort |
| Easy | [E02 · LC 2418 Sort the People](Easy/E02_SortThePeople.java) | selection sort O(n²) → sort indices O(n log n) → TreeMap / counting |
| Easy | [E03 · LC 1365 How Many Numbers Are Smaller](Easy/E03_HowManySmaller.java) | O(n²) → sort + first index → counting prefix O(n + 101) |
| Medium | [M01 · LC 912 Sort an Array](Medium/M01_SortAnArray.java) | insertion O(n²) → merge sort → heap sort / counting sort |
| Medium | [M02 · LC 179 Largest Number](Medium/M02_LargestNumber.java) | all permutations → "a+b vs b+a" comparator |
| Medium | [M03 · LC 791 Custom Sort String](Medium/M03_CustomSortString.java) | comparator with indexOf → rank array comparator → counting O(n) |
| Medium | [M04 · LC 147 Insertion Sort List](Medium/M04_InsertionSortList.java) | copy to array + sort → insertion sort on the list → merge sort list |
| Hard | [H01 · LC 969 Pancake Sorting](Hard/H01_PancakeSorting.java) | BFS over permutations (min flips) → place max with 2 flips |
| Hard | [H02 · LC 1636 Sort Array by Increasing Frequency](Hard/H02_SortByIncreasingFrequency.java) | recount in comparator → frequency map comparator → bucket by count |
