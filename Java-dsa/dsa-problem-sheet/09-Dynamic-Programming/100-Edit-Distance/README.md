# Pattern 100 · Edit Distance (two-string DP)

## 1. Understand the concept — what problem does this pattern solve?
These problems **transform or match one string against another**: edit operations, interleaving, wildcard or regex matching, or counting how many times one string appears inside another as a subsequence. The state is always a pair of positions, `(i, j)`. Every rule turns into "which smaller (i', j') can I come from?":

| Problem | Transition at (i, j) |
|---|---|
| Edit Distance | match → (i−1, j−1); else 1 + min(delete (i−1, j), insert (i, j−1), replace (i−1, j−1)) |
| Interleaving | s3[i+j−1] came from s1 (i−1, j) or from s2 (i, j−1) |
| Wildcard `*` | match empty (i, j−1) or one more char (i−1, j) |
| Regex `x*` | zero copies (i, j−2) or one more (i−1, j) if x matches |
| Distinct Subsequences | use the match (i−1, j−1) + skip s[i−1] (i−1, j) |

## 2. Understand brute force
Recursion on the two positions, branching on each operation or option. That's exponential (3^(n+m) for edit distance, and the `*` branches explode).

## 3. Understand optimisation — why the new approach is better
There are only (n+1)(m+1) distinct (i, j) pairs, so memo or a table gives **O(n·m)**. Each row reads only the previous row, so the space drops to O(m) (Pattern 92). Some easy cases need no DP at all. Append Characters, for example, is a greedy two-pointer: match as much of t as possible as a subsequence of s, then append the rest.

How to set it up:
1. Write the **base row and column** first: an empty pattern, an empty string, and what `*` can match against empty.
2. Then fill row by row.

## Template
```java
boolean/int[][] dp = new …[n + 1][m + 1];
// base cases: dp[0][0], dp[i][0], dp[0][j]
for (int i = 1; i <= n; i++)
    for (int j = 1; j <= m; j++)
        dp[i][j] = combine(dp[i-1][j-1], dp[i-1][j], dp[i][j-1]);   // per the rules
```

## Interview talk
> "My state is how much of each string I've consumed. Each rule says where the last step came from: diagonal for a match, up or left for skipping a character on one side. That's an (n+1)×(m+1) table. The base cases are the empty prefixes, which I write down first."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 2486 Append Characters to String to Make Subsequence](Easy/E01_AppendCharacters.java) | LCS-style table → greedy two pointers |
| Medium | [M01 · LC 72 Edit Distance](Medium/M01_EditDistance.java) *(revisited)* | table + listing the operations |
| Medium | [M02 · LC 583 Delete Operation for Two Strings](Medium/M02_DeleteOperation.java) *(revisited)* | edit distance with deletes only |
| Medium | [M03 · LC 97 Interleaving String](Medium/M03_InterleavingString.java) | recursion → dp[i][j] → one row |
| Hard | [H01 · LC 44 Wildcard Matching](Hard/H01_WildcardMatching.java) | recursion → dp table → greedy backtracking |
| Hard | [H02 · LC 10 Regular Expression Matching](Hard/H02_RegexMatching.java) *(revisited)* | bottom-up table from the front |
| Hard | [H03 · LC 115 Distinct Subsequences](Hard/H03_DistinctSubsequences.java) *(revisited)* | counting table → one row backwards |
