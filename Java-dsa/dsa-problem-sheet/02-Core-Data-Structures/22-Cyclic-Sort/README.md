# Pattern 22 · Cyclic Sort

## 1. Understand the concept — what problem does this pattern solve?
Arrays whose values are in a **known small range like `1..n` or `0..n`**, where you must find what's **missing**, **duplicated**, or **misplaced**, often with O(1) extra space.

Key idea: value `v` has a "home" index (`v - 1` for 1..n). Keep swapping each element into its home until the current position holds the right value (or a value that can't be placed). Afterwards, **any index whose value isn't its own number reveals the answer**.

```
nums = [3, 1, 5, 4, 2]      home of v is index v-1

i=0: 3 → swap with index 2   [5, 1, 3, 4, 2]
i=0: 5 → swap with index 4   [2, 1, 3, 4, 5]
i=0: 2 → swap with index 1   [1, 2, 3, 4, 5]
i=0: 1 is home → move on ... every value home
```

Each swap puts **one value in its final place for good**, so there are at most n swaps: O(n) total, even with the `while` inside the `for`.

Recognise it when: "numbers in range [1, n]", "find missing / duplicate / both", "O(1) extra space", "don't use extra memory".

## 2. Understand brute force
Sort (O(n log n)) and scan, or use a HashSet / boolean array (O(n) extra space), or for each candidate number scan the whole array (O(n²)).

## 3. Understand optimisation — why the new approach is better
The value range turns the array into its own hash table: **O(n) time, O(1) extra space**. Alternatives in the same family:
- **Math** (sum formula, sum of squares) or **XOR** when exactly one or two numbers are missing/duplicated.
- **Sign marking** (pattern 23) when you must not move elements around.

## Template
```java
int i = 0;
while (i < n) {
    int home = nums[i] - 1;
    if (nums[i] >= 1 && nums[i] <= n && nums[i] != nums[home]) swap(nums, i, home);
    else i++;                     // already home, out of range, or a duplicate
}
for (int j = 0; j < n; j++) if (nums[j] != j + 1) /* j+1 is missing, nums[j] is extra */;
```

## Interview talk
> "Values are 1..n, so each value has a natural index. I swap every value into its slot; a value that would land on a copy of itself is a duplicate. Each swap fixes one number permanently, so it's O(n) time with O(1) extra space. Then one scan reports the mismatches."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 268 Missing Number](Easy/E01_MissingNumber.java) | sort / set → sum formula → XOR → cyclic sort |
| Easy | [E02 · LC 448 Find All Numbers Disappeared](Easy/E02_FindDisappearedNumbers.java) | set O(n) space → cyclic sort O(1) |
| Easy | [E03 · LC 645 Set Mismatch](Easy/E03_SetMismatch.java) | counts O(n) → cyclic sort O(1) → math (sum + sum of squares) |
| Medium | [M01 · LC 442 Find All Duplicates](Medium/M01_FindAllDuplicates.java) | set → cyclic sort O(1) |
| Medium | [M02 · LC 287 Find the Duplicate Number](Medium/M02_FindDuplicate.java) | set → cyclic sort (mutates) → Floyd (read-only, pattern 14) |
| Hard | [H01 · LC 41 First Missing Positive](Hard/H01_FirstMissingPositive.java) | set → cyclic sort O(1) (full write-up in pattern 01) |
| Hard | [H02 · LC 765 Couples Holding Hands](Hard/H02_CouplesHoldingHands.java) | BFS over swaps → greedy swap with position index O(n) → count cycles |
