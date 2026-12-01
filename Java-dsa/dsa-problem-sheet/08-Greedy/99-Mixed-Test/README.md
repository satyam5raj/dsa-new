# Stage 8 · Mixed Test — identify the pattern yourself

These 9 problems use patterns 82–89 (and earlier stages). The pattern isn't named. For each one:
1. Read the problem on LeetCode.
2. **Write down the pattern and the signal** that gave it away.
3. Write the brute force, then the optimized version.
4. Then open the solution file. Its header names the pattern and explains each approach.

| # | Problem | Your guess |
|---|---|---|
| 1 | [LC 2870 · Minimum Number of Operations to Make Array Empty](https://leetcode.com/problems/minimum-number-of-operations-to-make-array-empty/) | |
| 2 | [LC 1899 · Merge Triplets to Form Target Triplet](https://leetcode.com/problems/merge-triplets-to-form-target-triplet/) | |
| 3 | [LC 846 · Hand of Straights](https://leetcode.com/problems/hand-of-straights/) | |
| 4 | [LC 1578 · Minimum Time to Make Rope Colorful](https://leetcode.com/problems/minimum-time-to-make-rope-colorful/) | |
| 5 | [LC 2141 · Maximum Running Time of N Computers](https://leetcode.com/problems/maximum-running-time-of-n-computers/) | |
| 6 | [LC 1953 · Maximum Number of Weeks for Which You Can Work](https://leetcode.com/problems/maximum-number-of-weeks-for-which-you-can-work/) | |
| 7 | [LC 3075 · Maximize Happiness of Selected Children](https://leetcode.com/problems/maximize-happiness-of-selected-children/) | |
| 8 | [LC 2244 · Minimum Rounds to Complete All Tasks](https://leetcode.com/problems/minimum-rounds-to-complete-all-tasks/) | |
| 9 | [LC 1094 · Car Pooling](https://leetcode.com/problems/car-pooling/) | |

<details><summary>Answer key (open after you've tried)</summary>

| # | Pattern | Signal |
|---|---|---|
| 1 | Frequency counting + greedy (`ceil(f / 3)`) | groups are independent; use as many 3s as possible, and only a count of 1 is impossible |
| 2 | Greedy filter | a triplet with any value above the target can never be used; every other one is safe to merge |
| 3 | Greedy with a sorted map | the smallest card must start a group, so peel groups from the smallest |
| 4 | Greedy over groups | in each run of one colour, keep the most expensive balloon and remove the rest |
| 5 | Binary search on the answer (looks greedy, but it's a trap) | "can all n run for T minutes?" is monotone: Σ min(b, T) ≥ n·T |
| 6 | Greedy math (max vs the rest) | only the biggest project can get stuck; compare it to the sum of the others |
| 7 | Greedy with sorting | pick the happiest first; the i-th pick loses i, floored at 0 |
| 8 | Frequency + greedy | the same as #1, just in a different story |
| 9 | Difference array / line sweep (looks greedy) | +passengers at pickup, −passengers at drop-off, and the prefix sum must stay ≤ capacity |

</details>

Solutions: `X01_…java` to `X09_…java` in this folder.
