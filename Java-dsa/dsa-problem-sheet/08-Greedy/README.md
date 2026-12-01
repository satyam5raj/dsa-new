# Stage 8 — Greedy

| # | Pattern | Easy | Medium | Hard | One-line idea |
|---|---|---|---|---|---|
| 82 | [Greedy Fundamentals](82-Greedy-Fundamentals/) | 3 | 3 | 2 | the locally best choice, proven by an exchange argument; know when it fails |
| 83 | [Activity Selection](83-Activity-Selection/) | 2 | 3 | 1 | sort by end time, keep whatever finishes first |
| 84 | [Interval Scheduling](84-Interval-Scheduling/) | 1 | 3 | 3 | farthest reach to cover a range; weights → sort by end + DP/binary search |
| 85 | [Jump Game](85-Jump-Game/) | 1 | 3 | 2 | reachable indices form a prefix → farthest reach; BFS windows for min jumps |
| 86 | [Gas Station](86-Gas-Station/) | 2 | 2 | 1 | running balance; reset after a negative point; total decides feasibility |
| 87 | [Huffman Coding](87-Huffman-Coding/) | 1 | 2 | 1 | merge the two smallest first (min-heap); adjacent-only merges need DP |
| 88 | [Greedy with Sorting](88-Greedy-with-Sorting/) | 2 | 4 | 2 | the right sort key turns it into one pass |
| 89 | [Greedy with Heap](89-Greedy-with-Heap/) | 2 | 4 | 3 | the best choice changes as you go; retroactively undo the worst choice |
| 99 | [Mixed Test](99-Mixed-Test/) | 9 unlabeled problems | | | identify the pattern yourself |

**How to trust a greedy:** for every problem, ask "what if I swap my choice for the one in an optimal solution?" If the swap never hurts (an exchange argument), the greedy is safe. If you can't argue it, look for a counterexample with a brute force. Two files show this directly. In Jump Game III (85) and Merge Stones (87), main() runs the obvious greedy and shows it giving wrong answers.

Problems from CSES and GeeksforGeeks are written as plain functions (no stdin parsing) with the problem restated in my own words. Their tests use the official samples plus random cross-checks.

Several problems repeat across patterns (Non-overlapping Intervals, Course Schedule III, Last Stone Weight, IPO, Furthest Building, Car Pooling…). The repeat files show that pattern's view and link to the full write-up.

Run the whole stage: `../run-all.sh 08-Greedy`
