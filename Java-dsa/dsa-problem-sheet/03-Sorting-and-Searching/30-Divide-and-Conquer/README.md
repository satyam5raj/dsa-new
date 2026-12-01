# Pattern 30 · Divide and Conquer

## 1. Understand the concept — what problem does this pattern solve?
Problems where you can **split the input into independent parts, solve each part recursively, and combine** the answers: merging sorted lists, building balanced trees, evaluating every way to parenthesise an expression, skylines, majority elements, fast power.

```
                 solve(whole)
                /            \
        solve(left)        solve(right)       ← smaller copies of the same problem
                \            /
              combine(leftAns, rightAns)      ← the real work lives here
```

Three questions to answer every time:
1. **How do I split?** (in half by index, around an operator, around a "bad" character, odd/even…)
2. **What is the base case?** (size 0 or 1)
3. **How do I combine?** (merge, max, cross product of results, union of skylines…)

Complexity via the **Master theorem**: `T(n) = a·T(n/b) + f(n)`. Two halves + linear combine → `2T(n/2) + O(n)` = **O(n log n)**. Two halves + constant combine → O(n). If subproblems **overlap**, add memoization (that's the bridge to DP, pattern 90).

## 2. Understand brute force
Solve the whole thing directly: check every element against every other, process lists one after another, compute every coordinate separately. Often O(n²) or O(n·k).

## 3. Understand optimisation — why the new approach is better
Halving the problem at each level gives log n levels. If each level costs O(n) in total, the whole thing is O(n log n) instead of O(n²). Some D&C problems also reveal structure (e.g. "a character that appears < k times can't be inside any answer", "odd/even construction keeps arithmetic progressions out").

## Interview talk
> "If I split the lists into two halves and merge each half recursively, every list is merged log k times instead of k times: O(N log k). The recursion is: base case one list, combine with the two-list merge."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 169 Majority Element](Easy/E01_MajorityElement.java) | count each O(n²) → HashMap → D&C O(n log n) → Boyer-Moore O(n), O(1) |
| Easy | [E02 · LC 108 Convert Sorted Array to Binary Search Tree](Easy/E02_SortedArrayToBST.java) | insert one by one (unbalanced) → middle as root, recurse |
| Medium | [M01 · LC 50 Pow(x, n)](Medium/M01_PowXN.java) | (repeat) multiply n times → halve the exponent |
| Medium | [M02 · LC 241 Different Ways to Add Parentheses](Medium/M02_DifferentWaysAddParentheses.java) | split at every operator (exponential) → memoize substrings → bottom-up DP |
| Medium | [M03 · LC 395 Longest Substring with At Least K Repeating](Medium/M03_LongestSubstringKRepeating.java) | all substrings O(26·n²) → split on rare chars → window per #unique |
| Medium | [M04 · LC 932 Beautiful Array](Medium/M04_BeautifulArray.java) | search permutations → odd/even D&C construction |
| Hard | [H01 · LC 23 Merge k Sorted Lists](Hard/H01_MergeKSortedLists.java) | collect + sort → merge one by one O(kN) → D&C pairwise O(N log k) |
| Hard | [H02 · LC 218 The Skyline Problem](Hard/H02_SkylineProblem.java) | height per coordinate O(n²) → D&C merge skylines O(n log n) → sweep + heap |
