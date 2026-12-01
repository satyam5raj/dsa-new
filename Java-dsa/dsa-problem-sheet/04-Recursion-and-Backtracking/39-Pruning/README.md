# Pattern 39 · Pruning

## 1. Understand the concept — what problem does this pattern solve?
Backtracking explores a tree of choices. **Pruning** cuts a branch the moment you can prove it can't lead to a (better) answer. Same algorithm, same answer, often 100–10 000× fewer nodes.

The standard prunes:
| Prune | Idea | Example |
|---|---|---|
| **Sort + break** | sorted candidates: once one is too big, all later ones are too | Combination Sum II |
| **Feasibility bound** | even the best completion can't reach the target | Combination Sum III (min/max reachable sum) |
| **Branch-and-bound** | current cost already ≥ best answer found | Fair Cookies, Min Time for Jobs |
| **Symmetry** | two choices lead to identical subtrees (equal buckets, empty workers, mirrored boards) → try one | Matchsticks, N-Queens II |
| **Duplicate skip** | equal values at the same depth produce equal results | Combination Sum II |
| **Ordering** | try big / constrained items first so bounds bite early | Matchsticks (sort desc), Jobs |
| **Memo** | the same remaining state is reached by different paths | Stickers |

```
           root                     without pruning: every leaf
        /   |   \                   with pruning:    ✂ marks dead subtrees
      a     b ✂   c
     / \         / \ ✂
```

## 2. Understand brute force
Plain backtracking or full enumeration: assign every item every possible way (k^n), check validity/cost at the leaf. Correct, but the number of leaves explodes.

## 3. Understand optimisation — why the new approach is better
Each prune removes a whole subtree, so its value is "size of subtree × how often it fires". Sorting descending makes bounds fail sooner; symmetry pruning divides by up to k!; branch-and-bound gets stronger as the best answer improves. Worst case stays exponential, but practical inputs (n ≤ 12–16) go from seconds to microseconds.

## Template
```java
void dfs(int i, State s) {
    if (s.cost() >= best) return;                 // branch-and-bound
    if (!s.canStillReachTarget()) return;         // feasibility
    if (i == n) { best = s.cost(); return; }
    Set<Integer> triedLoads = new HashSet<>();     // symmetry: equal buckets behave the same
    for (int b = 0; b < k; b++) {
        if (!triedLoads.add(load[b])) continue;
        load[b] += item[i]; dfs(i + 1, s); load[b] -= item[i];
    }
}
```

## Interview talk
> "The plain search is k^n. I'll sort items descending so large items fail early, skip buckets with the same current load because they give identical subtrees, and stop any branch whose max load already reaches the best answer so far."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 216 Combination Sum III](Easy/E01_CombinationSumIII.java) *(revisited)* | no pruning → break + min/max sum bounds |
| Easy | [E02 · LC 52 N-Queens II](Easy/E02_NQueensII.java) | permutations → backtracking → bitmasks + mirror symmetry |
| Medium | [M01 · LC 40 Combination Sum II](Medium/M01_CombinationSumII.java) *(revisited)* | subsets + set dedupe → sort + break + skip duplicates |
| Medium | [M02 · LC 473 Matchsticks to Square](Medium/M02_MatchsticksToSquare.java) *(revisited)* | plain 4-side assignment → sort desc + equal-side skip + bounds |
| Medium | [M03 · LC 2305 Fair Distribution of Cookies](Medium/M03_FairDistributionOfCookies.java) | k^n assignment → branch-and-bound + symmetry → subset DP |
| Hard | [H01 · LC 1723 Min Time to Finish All Jobs](Hard/H01_MinTimeToFinishAllJobs.java) | k^n → branch-and-bound + symmetry → binary search + feasibility |
| Hard | [H02 · LC 282 Expression Add Operators](Hard/H02_ExpressionAddOperators.java) | build + parse every expression → DFS with running value & last operand |
| Hard | [H03 · LC 691 Stickers to Spell Word](Hard/H03_StickersToSpellWord.java) | try all stickers → memo + first-missing-letter rule → bitmask DP |
