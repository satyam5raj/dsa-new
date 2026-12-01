# Stage 6 · Mixed Test — identify the pattern yourself

These 9 problems use patterns 52–63 (and earlier stages). The pattern isn't named. For each one:
1. Read the problem on LeetCode.
2. **Write down the pattern and the signal** that gave it away.
3. Write the brute force, then the optimized version.
4. Then open the solution file. Its header names the pattern and explains each approach.

| # | Problem | Your guess |
|---|---|---|
| 1 | [LC 2462 · Total Cost to Hire K Workers](https://leetcode.com/problems/total-cost-to-hire-k-workers/) | |
| 2 | [LC 2593 · Find Score of an Array After Marking All Elements](https://leetcode.com/problems/find-score-of-an-array-after-marking-all-elements/) | |
| 3 | [LC 2054 · Two Best Non-Overlapping Events](https://leetcode.com/problems/two-best-non-overlapping-events/) | |
| 4 | [LC 1942 · The Number of the Smallest Unoccupied Chair](https://leetcode.com/problems/the-number-of-the-smallest-unoccupied-chair/) | |
| 5 | [LC 1488 · Avoid Flood in The City](https://leetcode.com/problems/avoid-flood-in-the-city/) | |
| 6 | [LC 1606 · Find Servers That Handled Most Number of Requests](https://leetcode.com/problems/find-servers-that-handled-most-number-of-requests/) | |
| 7 | [LC 1797 · Design Authentication Manager](https://leetcode.com/problems/design-authentication-manager/) | |
| 8 | [LC 2349 · Design a Number Container System](https://leetcode.com/problems/design-a-number-container-system/) | |
| 9 | [LC 1792 · Maximum Average Pass Ratio](https://leetcode.com/problems/maximum-average-pass-ratio/) | |

<details><summary>Answer key (open after you've tried)</summary>

| # | Pattern | Signal |
|---|---|---|
| 1 | Two heaps (one per end of the array) | candidates come from the first and last `candidates` workers; repeatedly the cheapest |
| 2 | Min heap of (value, index) | repeatedly take the smallest unmarked element |
| 3 | Sort by start + suffix max (or heap of ended events) | pick two non-overlapping intervals maximising the sum |
| 4 | Meeting-rooms heaps (free chairs + busy chairs) | smallest free resource, released at a time |
| 5 | TreeSet of dry days, greedy | a later rain forces you to choose an earlier dry day |
| 6 | TreeSet of free servers + heap of busy ones | "next free server at or after i, wrapping around" |
| 7 | Time-based map with expiry | tokens expire after a time-to-live |
| 8 | Map of heaps with lazy deletion (or TreeSets) | smallest index per number, with overwrites |
| 9 | Max heap by marginal gain | each extra student goes where it improves the average most |

</details>

Solutions: `X01_…java` to `X09_…java` in this folder.
