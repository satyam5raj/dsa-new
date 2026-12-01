# Pattern 04 · Hash Map and Hash Set

## 1. Understand the concept — what problem does this pattern solve?
Any time an algorithm keeps asking **"have I seen this before?"** or **"what goes with this?"**, a hash table answers in **O(1) average** instead of O(n) scanning.

| Need | Use |
|---|---|
| membership / dedupe | `HashSet<T>` |
| value → index / count / group | `HashMap<K, V>` |
| a mapping that must be one-to-one | two maps (forward + backward) |
| group by a "signature" (anagrams, slopes) | `HashMap<Signature, List<T>>` |
| O(1) insert, delete **and** random pick | `HashMap<value, index>` + `ArrayList` |

How it works (enough for interviews): `hashCode()` picks a bucket in an array; `equals()` resolves collisions inside the bucket. Java 8+ turns long bucket chains into red-black trees, so the worst case is O(log n), not O(n). The table resizes (doubles) at 75% full, which is amortized O(1).

```
key "eat" ──hash──► bucket 5 ──► [ "aet" → ["eat","tea","ate"] ]
```

**Keys must be immutable with proper `equals`/`hashCode`.** `int[]` uses identity, so use `String`, `List<Integer>`, or a record as the key.

## 2. Understand brute force
Without hashing you search linearly (a nested loop, O(n²)) or sort first (O(n log n)) so equal things become neighbours.

## 3. Understand optimisation — why the new approach is better
Hashing turns each search into O(1): one pass instead of a nested loop. The cost is O(n) memory, and no ordering (use `TreeMap` if you need sorted keys, at O(log n)).

The hard part is usually **choosing the key**: the sorted word for anagrams, the reduced slope (dy/g, dx/g) for collinear points, `"r5:3"` strings for Sudoku constraints.

## Interview talk
> "The inner loop only checks whether something exists, so I replace it with a HashSet lookup. That's O(n) time instead of O(n²), at the cost of O(n) extra space. The key I store is ___ because ___."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1 Two Sum](Easy/E01_TwoSum.java) | O(n²) → two-pass map → one-pass map |
| Easy | [E02 · LC 349 Intersection of Two Arrays](Easy/E02_IntersectionOfTwoArrays.java) | O(n·m) → sort + two pointers → HashSet |
| Easy | [E03 · LC 205 Isomorphic Strings](Easy/E03_IsomorphicStrings.java) | O(n²) pairwise → two maps → last-seen index arrays |
| Medium | [M01 · LC 49 Group Anagrams](Medium/M01_GroupAnagrams.java) | pairwise O(n²·k) → sorted-key map → count-key map O(n·k) |
| Medium | [M02 · LC 36 Valid Sudoku](Medium/M02_ValidSudoku.java) | scan each unit 3 times → one pass with sets → bitmasks |
| Medium | [M03 · LC 380 Insert Delete GetRandom O(1)](Medium/M03_RandomizedSet.java) | ArrayList O(n) remove → map + list swap-remove |
| Hard | [H01 · LC 381 … Duplicates allowed](Hard/H01_RandomizedCollection.java) | ArrayList O(n) → map of index-sets + list |
| Hard | [H02 · LC 149 Max Points on a Line](Hard/H02_MaxPointsOnALine.java) | O(n³) triples → O(n²) reduced-slope map |
