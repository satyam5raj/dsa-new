# Pattern 38 · Backtracking with Constraints

## 1. Understand the concept — what problem does this pattern solve?
Search problems where you **build a solution step by step**, and each step must respect constraints: queens that don't attack, Sudoku digits that don't repeat, words traced through adjacent cells, string pieces that are palindromes / valid IP parts, paths that visit every cell exactly once.

The loop is always: **choose → check → explore → un-choose**.
```
place(row):
  for each column c:
     if safe(row, c):            ← constraint check BEFORE going deeper
         mark(row, c)            ← choose
         place(row + 1)          ← explore
         unmark(row, c)          ← un-choose (backtrack)
```
```
N-Queens n=4, row by row
row 0: Q . . .        row 1: col 0,1 attacked → Q at col 2
row 2: every col attacked → dead end → back to row 1, try col 3 …
```
State to keep O(1) checks: boolean arrays / bitmasks for used columns, diagonals (`r − c`, `r + c`), digits per row/column/box, visited cells (or mark the grid in place).

## 2. Understand brute force
Generate complete candidates (every permutation of queen columns, every way to cut a string, every assignment of digits) and test each one at the end. The constraint is only checked when it's too late, so the search explores huge numbers of hopeless branches.

## 3. Understand optimisation — why the new approach is better
- **Check constraints as early as possible** → whole subtrees disappear.
- **O(1) constraint checks** with precomputed state (column/diagonal sets, row/col/box bitmasks, palindrome table).
- **Good ordering**: fill the most constrained cell first (Sudoku MRV), search from the rarer end of a word.
- **Share work across queries**: one Trie for many words (Word Search II), memoised sub-results.

## Template
```java
boolean solve(State s) {
    if (s.complete()) { record(s); return true; }
    for (Choice c : s.candidates()) {
        if (!s.valid(c)) continue;     // prune early
        s.apply(c);
        if (solve(s)) return true;      // or keep going to collect all solutions
        s.undo(c);
    }
    return false;
}
```

## Interview talk
> "I'll place one queen per row. Before placing, I check the column and both diagonals in O(1) with boolean arrays indexed by c, r−c and r+c. If a row has no safe column I backtrack immediately, which prunes most of the n! orderings."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 257 Binary Tree Paths](Easy/E01_BinaryTreePaths.java) | string concatenation per call → StringBuilder backtracking → iterative stack |
| Easy | [E02 · LC 401 Binary Watch](Easy/E02_BinaryWatch.java) | backtracking over 10 LEDs → enumerate 720 times + bit count |
| Medium | [M01 · LC 79 Word Search](Medium/M01_WordSearch.java) | DFS with visited set → in-place marking + frequency pruning |
| Medium | [M02 · LC 131 Palindrome Partitioning](Medium/M02_PalindromePartitioning.java) | every cut mask + check → backtracking + palindrome DP table |
| Medium | [M03 · LC 93 Restore IP Addresses](Medium/M03_RestoreIPAddresses.java) | all 3-cut positions → backtracking with length pruning |
| Medium | [M04 · LC 1219 Path with Maximum Gold](Medium/M04_PathWithMaxGold.java) | DFS from every cell with a visited set → in-place marking backtracking |
| Hard | [H01 · LC 51 N-Queens](Hard/H01_NQueens.java) | all column permutations + check → backtracking with O(1) checks → bitmasks |
| Hard | [H02 · LC 37 Sudoku Solver](Hard/H02_SudokuSolver.java) | try digits with full scans → bitmask candidates + most-constrained cell first |
| Hard | [H03 · LC 212 Word Search II](Hard/H03_WordSearchII.java) | Word Search per word → Trie + one DFS + pruning found words |
| Hard | [H04 · LC 980 Unique Paths III](Hard/H04_UniquePathsIII.java) | DFS checking coverage at the end → count-based pruning → bitmask memo |
| Hard | [H05 · LC 301 Remove Invalid Parentheses](Hard/H05_RemoveInvalidParentheses.java) | BFS over deletions → DFS with exact removal counts + duplicate skipping |
