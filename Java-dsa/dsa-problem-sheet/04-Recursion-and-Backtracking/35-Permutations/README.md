# Pattern 35 · Permutations

## 1. Understand the concept — what problem does this pattern solve?
Problems over **every ordering** of the elements (n! of them): list all permutations, count orderings with a property (beautiful arrangement, squareful arrays), or jump straight to a specific one (next permutation, k-th permutation).

The decision at each position: **which unused element goes here?**
```
                    _ _ _
          1 /       2 |      \ 3
        1 _ _      2 _ _     3 _ _
       2/  \3     1/  \3     1/  \2
     1 2 3 1 3 2 2 1 3 2 3 1 3 1 2 3 2 1        n! leaves
```
Track used elements with a `boolean[] used` (or swap elements into place). **Duplicates**: sort, then skip `nums[i]` if it equals `nums[i-1]` and `nums[i-1]` is not currently used (the copies must be placed in a fixed relative order).

## 2. Understand brute force
Generate all n! permutations (or worse, all nⁿ sequences) and filter / sort / dedupe them afterwards.

## 3. Understand optimisation — why the new approach is better
- **Prune early**: check the constraint as each position is filled (beautiful arrangement, squareful adjacency), not after the full permutation is built.
- **Skip duplicates while building** instead of deduping with a Set.
- **Math instead of enumeration**: next permutation in O(n) (find the pivot, swap, reverse the suffix); k-th permutation with the factorial number system in O(n²).
- **Bitmask DP** when only a count is needed: state = (set of used elements, last element).

## Template
```java
void dfs(List<Integer> path, boolean[] used) {
    if (path.size() == n) { res.add(new ArrayList<>(path)); return; }
    for (int i = 0; i < n; i++) {
        if (used[i]) continue;
        if (i > 0 && nums[i] == nums[i - 1] && !used[i - 1]) continue;   // duplicates (sorted input)
        used[i] = true; path.add(nums[i]);
        dfs(path, used);
        path.remove(path.size() - 1); used[i] = false;
    }
}
```

## Interview talk
> "There are n! orderings, so listing them is O(n·n!). I fill positions one at a time, choosing any unused element and backtracking. With duplicates I sort and only use a repeated value if its previous copy is already placed. If I only need the next or the k-th permutation, I don't enumerate at all."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 46 Permutations](Easy/E01_Permutations.java) | filter all nⁿ sequences → used[] backtracking → swap backtracking |
| Easy | [E02 · LC 1079 Letter Tile Possibilities](Easy/E02_LetterTilePossibilities.java) | generate all sequences into a Set → backtracking on letter counts |
| Medium | [M01 · LC 47 Permutations II](Medium/M01_PermutationsII.java) | all permutations + Set → sort + skip rule → counts map |
| Medium | [M02 · LC 31 Next Permutation](Medium/M02_NextPermutation.java) | list all permutations, find the next → pivot + swap + reverse O(n) |
| Medium | [M03 · LC 526 Beautiful Arrangement](Medium/M03_BeautifulArrangement.java) | all n! + check → backtracking with pruning → bitmask DP |
| Hard | [H01 · LC 60 Permutation Sequence](Hard/H01_PermutationSequence.java) | next permutation k times → factorial number system O(n²) |
| Hard | [H02 · LC 996 Number of Squareful Arrays](Hard/H02_SquarefulArrays.java) | all permutations + Set → pruned backtracking with duplicates → bitmask DP |
