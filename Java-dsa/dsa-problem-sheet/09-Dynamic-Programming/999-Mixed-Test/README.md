# Stage 9 · Mixed Test — identify the pattern yourself

These 11 problems use patterns 90–108. The pattern isn't named. *(The folder is `999-…` because pattern 99 is LCS.)* For each one:
1. Read the problem on LeetCode.
2. **Write down the pattern and the signal** that gave it away. Then define the DP state in one sentence.
3. Write the brute-force recursion, then the memo or table.
4. Then open the solution file. Its header names the pattern and explains each approach.

| # | Problem | Your guess |
|---|---|---|
| 1 | [LC 1155 · Number of Dice Rolls With Target Sum](https://leetcode.com/problems/number-of-dice-rolls-with-target-sum/) | |
| 2 | [LC 2140 · Solving Questions With Brainpower](https://leetcode.com/problems/solving-questions-with-brainpower/) | |
| 3 | [LC 1626 · Best Team With No Conflicts](https://leetcode.com/problems/best-team-with-no-conflicts/) | |
| 4 | [LC 1458 · Max Dot Product of Two Subsequences](https://leetcode.com/problems/max-dot-product-of-two-subsequences/) | |
| 5 | [LC 1220 · Count Vowels Permutation](https://leetcode.com/problems/count-vowels-permutation/) | |
| 6 | [LC 2266 · Count Number of Texts](https://leetcode.com/problems/count-number-of-texts/) | |
| 7 | [LC 1406 · Stone Game III](https://leetcode.com/problems/stone-game-iii/) | |
| 8 | [LC 1043 · Partition Array for Maximum Sum](https://leetcode.com/problems/partition-array-for-maximum-sum/) | |
| 9 | [LC 1335 · Minimum Difficulty of a Job Schedule](https://leetcode.com/problems/minimum-difficulty-of-a-job-schedule/) | |
| 10 | [LC 1531 · String Compression II](https://leetcode.com/problems/string-compression-ii/) | |
| 11 | [LC 2742 · Painting the Walls](https://leetcode.com/problems/painting-the-walls/) | |

<details><summary>Answer key (open after you've tried)</summary>

| # | Pattern | Signal → state |
|---|---|---|
| 1 | Bounded knapsack / dice-sum distribution | n dice, each adds 1..k, count the ways → `ways[dice][sum]` |
| 2 | 1D DP over suffixes (take/skip with a jump) | solving i skips the next `brainpower[i]` questions → `best[i] = max(skip, points + best[i+1+bp])` |
| 3 | LIS variant (max-sum chain after sorting) | conflicts depend on (age, score) order → sort by age, then a chain of non-decreasing scores |
| 4 | LCS-style two-sequence DP | two arrays + subsequences → `dp[i][j]`, with care for the "non-empty" rule |
| 5 | State machine DP | the next vowel depends only on the last vowel → 5 states, n steps |
| 6 | 1D DP over runs (Decode Ways with 3- or 4-letter keys) | split each run of a digit into pieces of length ≤ 3 (≤ 4 for 7/9) |
| 7 | Game DP over suffixes (score difference) | players take 1–3 stones from the front → `diff[i] = max(take − diff[i+t])` |
| 8 | Partition DP over prefixes | split into pieces of length ≤ k → `dp[i] = max over the last piece` |
| 9 | Partition DP into exactly d pieces | d days, each a contiguous block, cost = max of the block → `dp[day][i]` |
| 10 | String DP with deletions (run-length) | delete ≤ k chars, minimise the encoded length → `dp(i, k)` keeping a run of one char |
| 11 | 0/1 knapsack in disguise | a paid painter on wall i "covers" time[i] + 1 walls → min cost to cover n walls |

</details>

Solutions: `X01_…java` to `X11_…java` in this folder.
