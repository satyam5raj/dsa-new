# Pattern 33 · Subsets

## 1. Understand the concept — what problem does this pattern solve?
Problems that ask for **all subsets (the power set)** or for the best/count of subsets satisfying a condition, where n is small (≤ ~20). Each element makes a binary decision: **take it or skip it** → 2ⁿ subsets.

Three equivalent ways to enumerate:
```
1) recursion tree (include / exclude)            2) cascading (iterative)
                 []                                start: [[]]
          +1 /        \ skip                       add 1: [[], [1]]
          [1]          []                          add 2: [[], [1], [2], [1,2]]
      +2 /  \       +2 /  \                        add 3: double again → 8 subsets
     [1,2] [1]     [2]    []

3) bitmask: subset ↔ integer 0 … 2ⁿ−1, bit i set ⇔ element i taken
   mask 101₂ = {nums[0], nums[2]}
```

**Duplicates in the input** (LC 90): sort, then at each recursion level skip an element equal to the previous one *at the same level* — otherwise identical subsets are generated twice.

## 2. Understand brute force
Generate every subset (2ⁿ) and check each one fully, or generate all and remove duplicates with a Set afterwards. Correct, but wastes work on subsets that could have been ruled out early, and the dedup set costs memory.

## 3. Understand optimisation — why the new approach is better
Generating subsets is inherently O(n·2ⁿ), so optimisations are about:
- **Not generating duplicates** in the first place (sort + skip).
- **Pruning**: stop a branch as soon as it violates a constraint (beautiful subsets, transfer requests).
- **Math / DP instead of enumeration** when only a count or aggregate is needed (sum of subset XORs = OR of all × 2ⁿ⁻¹; beautiful subsets via grouping by value mod k).

## Template (include / exclude)
```java
void dfs(int i, List<Integer> cur) {
    if (i == nums.length) { result.add(new ArrayList<>(cur)); return; }
    cur.add(nums[i]); dfs(i + 1, cur); cur.remove(cur.size() - 1);   // take
    dfs(i + 1, cur);                                                  // skip
}
```

## Interview talk
> "Each element is either in or out, so there are 2ⁿ subsets and I can't do better than O(n·2ⁿ) to list them. I'll recurse with an index and a current list, adding then backtracking. With duplicates, I sort and skip equal elements at the same depth so identical subsets aren't produced twice."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 78 Subsets](Easy/E01_Subsets.java) | recursion include/exclude → cascading → bitmask |
| Easy | [E02 · LC 1863 Sum of All Subset XOR Totals](Easy/E02_SumOfSubsetXorTotals.java) | enumerate 2ⁿ subsets → OR of all × 2ⁿ⁻¹ |
| Medium | [M01 · LC 90 Subsets II](Medium/M01_SubsetsII.java) | generate all + Set dedup → sort + skip duplicates at each level |
| Medium | [M02 · LC 784 Letter Case Permutation](Medium/M02_LetterCasePermutation.java) | recursion on letters → bitmask over letters → BFS cascading |
| Medium | [M03 · LC 2044 Count Number of Maximum Bitwise-OR Subsets](Medium/M03_CountMaxOrSubsets.java) | bitmask O(n·2ⁿ) → backtracking O(2ⁿ) → DP over OR values |
| Hard | [H01 · LC 2597 The Number of Beautiful Subsets](Hard/H01_BeautifulSubsets.java) | check every subset → backtracking with counts → group by mod k + house-robber DP |
| Hard | [H02 · LC 1601 Maximum Number of Achievable Transfer Requests](Hard/H02_MaxTransferRequests.java) | all subsets with balance check → backtracking with pruning |
