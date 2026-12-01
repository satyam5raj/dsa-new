# Stage 4 · Mixed Test — identify the pattern yourself

These 8 problems use patterns 32–39 (and earlier stages). The pattern isn't named. For each one:
1. Read the problem on LeetCode.
2. **Write down the pattern and the signal** that gave it away.
3. Write the brute force, then the optimized version.
4. Then open the solution file. Its header names the pattern and explains each approach.

| # | Problem | Your guess |
|---|---|---|
| 1 | [LC 2850 · Minimum Moves to Spread Stones Over Grid](https://leetcode.com/problems/minimum-moves-to-spread-stones-over-grid/) | |
| 2 | [LC 2397 · Maximum Rows Covered by Columns](https://leetcode.com/problems/maximum-rows-covered-by-columns/) | |
| 3 | [LC 1255 · Maximum Score Words Formed by Letters](https://leetcode.com/problems/maximum-score-words-formed-by-letters/) | |
| 4 | [LC 1593 · Split a String Into the Max Number of Unique Substrings](https://leetcode.com/problems/split-a-string-into-the-max-number-of-unique-substrings/) | |
| 5 | [LC 1980 · Find Unique Binary String](https://leetcode.com/problems/find-unique-binary-string/) | |
| 6 | [LC 89 · Gray Code](https://leetcode.com/problems/gray-code/) | |
| 7 | [LC 2698 · Find the Punishment Number of an Integer](https://leetcode.com/problems/find-the-punishment-number-of-an-integer/) | |
| 8 | [LC 2178 · Maximum Split of Positive Even Integers](https://leetcode.com/problems/maximum-split-of-positive-even-integers/) | |

<details><summary>Answer key (open after you've tried)</summary>

| # | Pattern | Signal |
|---|---|---|
| 1 | Permutations of an assignment (or bitmask DP) | 3×3 grid, ≤ 8 surplus stones: try every matching of surplus stones to empty cells |
| 2 | Combinations as bitmasks | choose exactly `numSelect` of ≤ 12 columns; rows become bitmasks |
| 3 | Subsets + pruning | ≤ 14 words, pick a subset; a word that doesn't fit the letter budget ends the branch |
| 4 | Backtracking with constraints | cut the string; constraint "every piece distinct"; bound `count + remaining ≤ best` |
| 5 | Backtracking, or Cantor's diagonal | n strings, 2ⁿ candidates → flip the i-th bit of the i-th string |
| 6 | Recursion (reflect and prefix) | sequence for n built from the sequence for n−1, mirrored |
| 7 | Backtracking partitions | split the digits of i² into pieces that sum to i |
| 8 | **Greedy (trap)** | "maximum number of distinct parts" → take the smallest evens 2, 4, 6, … |

</details>

Solutions: `X01_…java` to `X08_…java` in this folder.
