# Stage 4 — Recursion and backtracking

| # | Pattern | Easy | Medium | Hard | One-line idea |
|---|---|---|---|---|---|
| 32 | [Recursion Fundamentals](32-Recursion-Fundamentals/) | 3 | 4 | 2 | trust the smaller call; base case + one step; halve when you can (fast power) |
| 33 | [Subsets](33-Subsets/) | 2 | 3 | 2 | each item in or out (include/exclude tree or bitmask); sort to skip duplicates |
| 34 | [Subsequences](34-Subsequences/) | 2 | 4 | 2 | order kept, gaps allowed; two pointers to test, DP to count |
| 35 | [Permutations](35-Permutations/) | 2 | 3 | 2 | used[] array or swapping; skip equal values at the same depth |
| 36 | [Combinations](36-Combinations/) | 2 | 4 | 2 | start index so order doesn't matter; stop when too few items remain |
| 37 | [Combination Sum](37-Combination-Sum/) | 1 | 3 | 2 | reuse → recurse on i, no reuse → i+1; sort + break; buckets for partition |
| 38 | [Backtracking with Constraints](38-Backtracking-with-Constraints/) | 2 | 4 | 5 | choose → check → explore → undo; O(1) checks with sets/bitmasks |
| 39 | [Pruning](39-Pruning/) | 2 | 3 | 3 | bounds, symmetry, ordering, memo: cut subtrees that can't win |
| 99 | [Mixed Test](99-Mixed-Test/) | 8 unlabeled problems | | | identify the pattern yourself |

Several problems repeat (Combination Sum II/III, Matchsticks to Square…). The repeat files are short and focus on that pattern's view; they link to the full write-up.

Run the whole stage: `../run-all.sh 04-Recursion-and-Backtracking`
