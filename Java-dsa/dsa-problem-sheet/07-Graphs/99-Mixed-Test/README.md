# Stage 7 · Mixed Test — identify the pattern yourself

These 10 problems use patterns 64–81 (and earlier stages). The pattern isn't named. For each one:
1. Read the problem on LeetCode.
2. **Write down the pattern and the signal** that gave it away.
3. Write the brute force, then the optimized version.
4. Then open the solution file. Its header names the pattern and explains each approach.

| # | Problem | Your guess |
|---|---|---|
| 1 | [LC 1466 · Reorder Routes to Make All Paths Lead to the City Zero](https://leetcode.com/problems/reorder-routes-to-make-all-paths-lead-to-the-city-zero/) | |
| 2 | [LC 1926 · Nearest Exit from Entrance in Maze](https://leetcode.com/problems/nearest-exit-from-entrance-in-maze/) | |
| 3 | [LC 2492 · Minimum Score of a Path Between Two Cities](https://leetcode.com/problems/minimum-score-of-a-path-between-two-cities/) | |
| 4 | [LC 1061 · Lexicographically Smallest Equivalent String](https://leetcode.com/problems/lexicographically-smallest-equivalent-string/) | |
| 5 | [LC 1129 · Shortest Path with Alternating Colors](https://leetcode.com/problems/shortest-path-with-alternating-colors/) | |
| 6 | [LC 2421 · Number of Good Paths](https://leetcode.com/problems/number-of-good-paths/) | |
| 7 | [LC 1786 · Number of Restricted Paths From First to Last Node](https://leetcode.com/problems/number-of-restricted-paths-from-first-to-last-node/) | |
| 8 | [LC 2608 · Shortest Cycle in a Graph](https://leetcode.com/problems/shortest-cycle-in-a-graph/) | |
| 9 | [LC 2092 · Find All People With Secret](https://leetcode.com/problems/find-all-people-with-secret/) | |
| 10 | [LC 1615 · Maximal Network Rank](https://leetcode.com/problems/maximal-network-rank/) | |

<details><summary>Answer key (open after you've tried)</summary>

| # | Pattern | Signal |
|---|---|---|
| 1 | DFS from 0 with edge-direction marks | tree of n−1 roads; count roads pointing away from the root |
| 2 | BFS | unweighted maze, nearest exit = shortest path |
| 3 | Connected components / Union-Find | paths may repeat roads, so any road in 1's component is usable |
| 4 | Union-Find (smallest letter as root) | equivalence is transitive; want the smallest representative |
| 5 | BFS with (node, last colour) state | the move rule depends on the previous edge's colour |
| 6 | Union-Find over nodes sorted by value | path's max must be at its ends: add nodes in increasing value |
| 7 | Dijkstra + DP on the distance DAG | "restricted" = distance to n strictly decreasing along the path |
| 8 | BFS from every node | shortest cycle through the start node via the first non-tree edge |
| 9 | Union-Find / BFS grouped by time | secrets spread within a time slot; reset people who didn't learn it |
| 10 | Graph representation (degrees + adjacency set) | rank = deg(a) + deg(b) − [a,b connected] |

</details>

Solutions: `X01_…java` to `X10_…java` in this folder.
