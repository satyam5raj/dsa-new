# Pattern 36 · Combinations

## 1. Understand the concept — what problem does this pattern solve?
**Choose k items out of n when order does NOT matter**: all k-subsets, letter combinations of a phone number, valid parenthesis strings, k digits that sum to n, factorisations. There are C(n, k) = n! / (k!(n−k)!) combinations.

The trick that prevents counting [1,2] and [2,1] separately: **only pick elements to the right of the last pick** (a `start` index):
```
choose 2 from {1,2,3,4}

start=1: pick 1 → start=2: pick 2 [1,2] | pick 3 [1,3] | pick 4 [1,4]
         pick 2 → start=3: pick 3 [2,3] | pick 4 [2,4]
         pick 3 → start=4: pick 4 [3,4]
         pick 4 → nothing left to pair with (prune!)
```

**Pruning by counting**: if fewer elements remain than you still need, stop: loop `i` only while `n − i + 1 >= k − path.size()`.

## 2. Understand brute force
Enumerate all 2ⁿ subsets and keep those of size k (or all strings of length 2n and keep the valid ones). Most of the work is spent on candidates that are thrown away.

## 3. Understand optimisation — why the new approach is better
- Backtracking with a `start` index generates **only** the C(n, k) wanted combinations.
- Counting pruning cuts dead branches (not enough elements left, sum already too big).
- **Count without generating** when only a number is needed: DP or a closed-form binomial (sorted vowel strings = C(n+4, 4)).
- **Jump directly to the k-th** combination by counting how many combinations each choice covers (happy strings).

## Template
```java
void dfs(int start, List<Integer> path) {
    if (path.size() == k) { res.add(new ArrayList<>(path)); return; }
    for (int i = start; i <= n - (k - path.size()) + 1; i++) {   // enough elements must remain
        path.add(i);
        dfs(i + 1, path);
        path.remove(path.size() - 1);
    }
}
```

## Interview talk
> "Order doesn't matter, so I only choose numbers larger than the previous one, using a start index. I also stop a branch when there aren't enough numbers left to reach size k. That generates exactly the C(n, k) combinations, O(k·C(n,k)) total."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 77 Combinations](Easy/E01_Combinations.java) | all subsets, keep size k → backtracking with start → + counting pruning |
| Easy | [E02 · LC 17 Letter Combinations of a Phone Number](Easy/E02_LetterCombinationsPhone.java) | recursion → iterative cascading (BFS) |
| Medium | [M01 · LC 22 Generate Parentheses](Medium/M01_GenerateParentheses.java) | all 2²ⁿ strings + validity check → backtracking with open/close counts → Catalan DP |
| Medium | [M02 · LC 216 Combination Sum III](Medium/M02_CombinationSumIII.java) | all 2⁹ subsets → backtracking with sum pruning |
| Medium | [M03 · LC 1286 Iterator for Combination](Medium/M03_CombinationIterator.java) | precompute everything → lazy "next combination" index array |
| Medium | [M04 · LC 1415 k-th Lexicographical Happy String](Medium/M04_KthHappyString.java) | generate all in order → count blocks, build directly O(n) |
| Hard | [H01 · LC 1641 Count Sorted Vowel Strings](Hard/H01_CountSortedVowelStrings.java) | backtracking count → DP → C(n+4, 4) |
| Hard | [H02 · LC 254 Factor Combinations](Hard/H02_FactorCombinations.java) | try every factor up to n → non-decreasing factors with i·i ≤ n pruning |
