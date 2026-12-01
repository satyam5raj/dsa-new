# Pattern 34 · Subsequences

## 1. Understand the concept — what problem does this pattern solve?
A **subsequence** keeps the original order but may skip elements: "ace" is a subsequence of "abcde". Problems ask to test, list, count, or optimise over subsequences.

It's the subsets decision tree (take / skip each element) **with order preserved**:
```
"abc"          take a?            subsequences: "", a, b, c, ab, ac, bc, abc   (2ⁿ)
             /        \
          "a"          ""
         /   \        /   \
       "ab"  "a"    "b"   ""   …
```

Typical tools:
- **Two pointers** to test "is s a subsequence of t" in O(|t|).
- **Backtracking** to list subsequences with a property (non-decreasing, unique characters).
- **Counting DP** when only the number matters (distinct subsequences): exponential listing becomes O(n) or O(n·m).
- **Sorting** when only the multiset matters, not the order (sum conditions): then a "subsequence" is just a subset.

## 2. Understand brute force
Generate all 2ⁿ subsequences and check each one. Correct for tiny n, hopeless beyond ~25.

## 3. Understand optimisation — why the new approach is better
- Testing one subsequence never needs generation: greedy two pointers (match as early as possible).
- Many queries against one string: precompute positions of each character, then binary search the next position.
- Counting: describe the subsequences ending at each position with a recurrence (DP) instead of materialising them.
- If order doesn't matter for the condition, sort and use two pointers / math (powers of two).

## Interview talk
> "Listing subsequences is 2ⁿ. To test one, I just walk the longer string with a pointer into the shorter one, matching greedily: O(n). To count them, I don't enumerate: dp[i][j] = ways for prefixes, where a matching character lets me either use it or skip it."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 392 Is Subsequence](Easy/E01_IsSubsequence.java) | recursion → two pointers → index lists + binary search (many queries) |
| Easy | [E02 · LC 1403 Minimum Subsequence in Non-Increasing Order](Easy/E02_MinSubsequenceNonIncreasing.java) | try all subsets → sort desc + greedy → counting sort |
| Medium | [M01 · LC 491 Non-decreasing Subsequences](Medium/M01_NonDecreasingSubsequences.java) | all subsets + filter + Set → backtracking with per-level used set |
| Medium | [M02 · LC 1239 Max Length of Concatenated String with Unique Chars](Medium/M02_MaxLengthUniqueConcat.java) | all subsets of strings → backtracking with bitmasks |
| Medium | [M03 · LC 792 Number of Matching Subsequences](Medium/M03_MatchingSubsequences.java) | check each word O(W·n) → index lists + binary search → waiting buckets O(n + Σ|w|) |
| Medium | [M04 · LC 1498 Number of Subsequences That Satisfy the Given Sum Condition](Medium/M04_SubsequencesSumCondition.java) | all subsets → sort + two pointers + powers of two |
| Hard | [H01 · LC 940 Distinct Subsequences II](Hard/H01_DistinctSubsequencesII.java) | generate into a Set → DP with "last occurrence" subtraction O(n) |
| Hard | [H02 · LC 115 Distinct Subsequences](Hard/H02_DistinctSubsequences.java) | recursion → memo → 2D DP → 1D DP |
