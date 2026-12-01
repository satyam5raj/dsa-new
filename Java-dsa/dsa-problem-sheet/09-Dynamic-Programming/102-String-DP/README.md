# Pattern 102 · String DP (one string, intervals and partitions)

## 1. Understand the concept — what problem does this pattern solve?
These are DP problems over **substrings of a single string**. There are two shapes:
- **Interval DP**: the state is `[i, j]` and the answer for an interval is built from shorter intervals inside it. Examples: palindromic substrings and subsequences, min insertions, scramble.
  ```
  isPal[i][j] = s[i] == s[j] && isPal[i+1][j-1]
  ```
- **Partition DP**: `dp[i]` = the best way to split the prefix `s[0..i)`, trying every last piece `s[j..i)`. This is usually combined with a precomputed `isPal` table.
  ```
  cuts[i] = min over j with isPal[j][i-1] of cuts[j] + 1
  ```

## 2. Understand brute force
Check every substring for being a palindrome directly: O(n) each, O(n³) total. Or enumerate every partition: 2^(n−1).

## 3. Understand optimisation — why the new approach is better
- `isPal[i][j]` reuses `isPal[i+1][j-1]`, so every check after the table is built is O(1). Build it in O(n²) by **increasing length**, or with **i going downward**.
- **Expand around centres**: 2n−1 centres, each expanding outward. It's O(n²) time with O(1) space, and often the simplest thing to code.
- **Manacher**: O(n) by reusing mirror information inside the rightmost palindrome found so far. Worth naming in an interview, but you rarely need to code it.
- Partitions: the `isPal` table plus a 1-D cut DP is O(n²) instead of exponential.
- Scramble String: memo on (i, j, len), with a character-count check to prune.

## Template
```java
boolean[][] pal = new boolean[n][n];
for (int i = n - 1; i >= 0; i--)
    for (int j = i; j < n; j++)
        pal[i][j] = s.charAt(i) == s.charAt(j) && (j - i < 2 || pal[i + 1][j - 1]);
```

## Interview talk
> "A substring is a palindrome if its ends match and its inside is a palindrome, so one O(n²) table answers every 'is s[i..j] a palindrome' question in O(1). On top of that, partition questions become a 1-D DP over prefixes. For a single longest palindrome I'd expand around each centre instead, which is O(1) space."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 647 Palindromic Substrings](Easy/E01_PalindromicSubstrings.java) | check all O(n³) → isPal table → expand centres → Manacher |
| Medium | [M01 · LC 5 Longest Palindromic Substring](Medium/M01_LongestPalindromicSubstring.java) | check all → dp table → expand centres → Manacher |
| Medium | [M02 · LC 516 Longest Palindromic Subsequence](Medium/M02_LongestPalindromicSubsequence.java) *(revisited)* | interval memo |
| Medium | [M03 · LC 131 Palindrome Partitioning](Medium/M03_PalindromePartitioning.java) *(revisited)* | backtracking + O(1) isPal checks |
| Hard | [H01 · LC 132 Palindrome Partitioning II](Hard/H01_PalindromePartitioningII.java) | all partitions → isPal + cut dp → centre expansion feeding cuts |
| Hard | [H02 · LC 87 Scramble String](Hard/H02_ScrambleString.java) | plain recursion → memo (i, j, len) + count pruning |
| Hard | [H03 · LC 1312 Min Insertions to Make Palindrome](Hard/H03_MinInsertionsPalindrome.java) *(revisited)* | interval DP |
