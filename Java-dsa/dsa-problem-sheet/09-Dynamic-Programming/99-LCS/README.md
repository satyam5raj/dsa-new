# Pattern 99 · Longest Common Subsequence (LCS)

## 1. Understand the concept — what problem does this pattern solve?
Two sequences, and you're asked how much they **share in order**. The state is a pair of prefixes:
```
dp[i][j] = LCS(a[0..i), b[0..j))
  a[i-1] == b[j-1] → dp[i-1][j-1] + 1
  else             → max(dp[i-1][j], dp[i][j-1])
```
Many problems are LCS with a different wrapper:

| Problem | Formula |
|---|---|
| min deletions to make two strings equal | n + m − 2·LCS |
| min ASCII deletion cost | Σ ascii − 2·(max-ascii common subsequence) |
| uncrossed lines between two arrays | LCS |
| longest palindromic subsequence | LCS(s, reverse(s)) |
| min insertions to make a palindrome | n − LPS |
| shortest common supersequence | n + m − LCS, built by walking the table |

## 2. Understand brute force
Enumerate the subsequences of one string and check them against the other (O(2ⁿ·m)), or recurse on the last characters without memo (O(2^(n+m))).

## 3. Understand optimisation — why the new approach is better
There are (n+1)(m+1) states with O(1) work each, so it's **O(n·m)**. The space drops to one row (Pattern 92). The full table also lets you **reconstruct** the subsequence or supersequence: walk back from (n, m). On a diagonal match, emit the character. Otherwise move toward the larger neighbour.

## Template
```java
int[][] dp = new int[n + 1][m + 1];
for (int i = 1; i <= n; i++)
    for (int j = 1; j <= m; j++)
        dp[i][j] = a[i-1] == b[j-1] ? dp[i-1][j-1] + 1 : Math.max(dp[i-1][j], dp[i][j-1]);
```

## Interview talk
> "Compare the last characters of both prefixes. On a match they extend the common subsequence; otherwise one of them is unused, so I drop it. Many 'make two strings equal' or 'make a palindrome' questions are this table plus a formula."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 392 Is Subsequence](Easy/E01_IsSubsequence.java) *(revisited)* | LCS = \|s\| → two pointers → index lists for many queries |
| Medium | [M01 · LC 1143 Longest Common Subsequence](Medium/M01_LCS.java) *(revisited)* | table + rebuilding the actual subsequence |
| Medium | [M02 · LC 583 Delete Operation for Two Strings](Medium/M02_DeleteOperation.java) | recursion → n + m − 2·LCS |
| Medium | [M03 · LC 712 Minimum ASCII Delete Sum](Medium/M03_MinAsciiDeleteSum.java) | recursion → weighted LCS table |
| Medium | [M04 · LC 1035 Uncrossed Lines](Medium/M04_UncrossedLines.java) | recursion → it's LCS |
| Medium | [M05 · LC 516 Longest Palindromic Subsequence](Medium/M05_LongestPalindromicSubsequence.java) *(revisited)* | LCS(s, reverse s) |
| Hard | [H01 · LC 1092 Shortest Common Supersequence](Hard/H01_ShortestCommonSupersequence.java) | try merges → LCS table + walk back |
| Hard | [H02 · LC 1312 Min Insertion Steps to Make a String Palindrome](Hard/H02_MinInsertionsPalindrome.java) | interval recursion → n − LPS |
