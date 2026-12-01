# Pattern 37 · Combination Sum

## 1. Understand the concept — what problem does this pattern solve?
**Pick numbers that add up to a target**, in three flavours:
| Variant | Reuse allowed? | Order matters? | Example |
|---|---|---|---|
| combinations, unlimited reuse | yes | no | LC 39 |
| combinations, each element once (with duplicates in input) | no | no | LC 40 |
| sequences (order matters) — usually only a **count** | yes | yes | LC 377 |
| **partition** everything into equal-sum groups | each once | groups unordered | LC 473, 698 |

Backtracking with a **remaining target**:
```
candidates [2,3,6,7], target 7          (sorted)
start 2: 2 → rem 5: 2 → rem 3: 2 → rem 1: (2 > 1 break)
                               3 → rem 0 ✓ [2,2,3]
                    3 → rem 2: (3 > 2 break)
start 7: 7 → rem 0 ✓ [7]
```
- Reuse allowed → recurse with the **same** index `i`; no reuse → `i + 1`.
- Sort + **break** when a candidate exceeds the remaining target (all later ones do too).
- Duplicates in the input → skip `cand[i] == cand[i-1]` at the same level (like Subsets II).

## 2. Understand brute force
Try every multiset / every subset / every assignment of elements to groups (k^n), then check the sum. Or enumerate in every order and dedupe.

## 3. Understand optimisation — why the new approach is better
- **Sorting + break** cuts whole suffixes of the candidate loop.
- **Order-insensitive generation** (start index) removes permutations of the same combination without a Set.
- **Counting only → DP**: number of combinations = unbounded knapsack (coin change II); number of sequences = dp over target with an inner loop over candidates (LC 377).
- **Partition problems**: sort descending (big items fail fast), skip identical bucket states (empty bucket / equal sums), or memoise on the bitmask of used items.

## Template
```java
void dfs(int start, int remain, List<Integer> path) {
    if (remain == 0) { res.add(new ArrayList<>(path)); return; }
    for (int i = start; i < c.length && c[i] <= remain; i++) {   // sorted: break when too big
        if (i > start && c[i] == c[i - 1]) continue;              // only if each element once + duplicates
        path.add(c[i]);
        dfs(i /* reuse */ or i + 1 /* once */, remain - c[i], path);
        path.remove(path.size() - 1);
    }
}
```

## Interview talk
> "I backtrack with the remaining target. Sorting lets me break the loop as soon as a candidate is too large. Reuse means I recurse at the same index; using the start index keeps combinations unordered so I never produce [2,3] and [3,2]."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 39 Combination Sum](Easy/E01_CombinationSum.java) | every order + Set dedupe → start index + sort + break |
| Medium | [M01 · LC 40 Combination Sum II](Medium/M01_CombinationSumII.java) | all subsets + Set → sort + skip duplicates + break |
| Medium | [M02 · LC 216 Combination Sum III](Medium/M02_CombinationSumIII.java) | (repeat) 512 subsets → pruned backtracking |
| Medium | [M03 · LC 377 Combination Sum IV](Medium/M03_CombinationSumIV.java) | recursion (exponential) → memo → bottom-up DP |
| Hard | [H01 · LC 473 Matchsticks to Square](Hard/H01_MatchsticksToSquare.java) | 4ⁿ assignments → sorted backtracking with pruning → bitmask DP |
| Hard | [H02 · LC 698 Partition to K Equal Sum Subsets](Hard/H02_PartitionKEqualSubsets.java) | kⁿ assignments → bucket backtracking with pruning → bitmask DP |
