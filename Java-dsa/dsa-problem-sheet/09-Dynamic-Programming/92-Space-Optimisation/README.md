# Pattern 92 · Space Optimisation

## 1. Understand the concept — what problem does this pattern solve?
Once a DP is tabulated, look at **which cells each cell reads**. If row `i` only reads row `i-1`, or index `i` only reads `i-1` and `i-2`, you don't need the whole table:

| Dependency | Keep |
|---|---|
| `dp[i-1]`, `dp[i-2]` | two variables |
| previous row only | two rows, or **one row** if the update order is right |
| previous row + diagonal `dp[i-1][j-1]` | one row + one saved "diagonal" variable |
| interval `dp[i+1][*]` and `dp[i][*]` | one row, iterating i downward |

## 2. Understand brute force
The full table: O(n) or O(n·m) memory. That's correct but wasteful. With strings of 10⁴ characters, an n·m table is 10⁸ ints (400 MB).

## 3. Understand optimisation — why the new approach is better
Memory drops by a factor of n (O(n·m) → O(m), or O(n) → O(1)) and the time stays the same. The two traps:
- **Update order.** With one row, writing `dp[j]` destroys the "previous row" value at j. Pick the direction (left→right or right→left) so you never read a value you have already overwritten. When both the old and the new value are needed, save the old one in a temporary variable (the "diagonal").
- **You lose the table**, so reconstructing the actual path or string needs the full table (or Hirschberg's divide and conquer).

## Template
```java
int[] dp = new int[m + 1];                  // row i-1, being overwritten into row i
for (int i = 1; i <= n; i++) {
    int diag = dp[0];                       // old dp[i-1][j-1]
    for (int j = 1; j <= m; j++) {
        int up = dp[j];                     // old dp[i-1][j]
        dp[j] = f(up, dp[j - 1] /* new left */, diag);
        diag = up;
    }
}
```

## Interview talk
> "Each row only reads the row above it, so I keep one array. As I overwrite `dp[j]` I save the old value, because the next cell needs it as its diagonal. Time is unchanged and memory drops from O(n·m) to O(m)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 509 Fibonacci Number](Easy/E01_FibonacciNumber.java) *(revisited)* | O(n) table → two variables |
| Easy | [E02 · LC 119 Pascal's Triangle II](Easy/E02_PascalsTriangleII.java) | whole triangle → one row right-to-left → binomial formula |
| Medium | [M01 · LC 62 Unique Paths](Medium/M01_UniquePaths.java) *(revisited)* | m×n table → one row |
| Medium | [M02 · LC 213 House Robber II](Medium/M02_HouseRobberII.java) | subsets → two linear DP arrays → two runs with two variables |
| Medium | [M03 · LC 1143 Longest Common Subsequence](Medium/M03_LCS.java) *(revisited)* | n×m table → two rows → one row + diagonal |
| Hard | [H01 · LC 72 Edit Distance](Hard/H01_EditDistance.java) | recursion → n×m table → one row + diagonal |
| Hard | [H02 · LC 516 Longest Palindromic Subsequence](Hard/H02_LongestPalindromicSubsequence.java) | recursion → n×n interval table → one row |
