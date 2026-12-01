# Stage 2 — Core data structures

| # | Pattern | Easy | Medium | Hard | One-line idea |
|---|---|---|---|---|---|
| 13 | [Linked List](13-Linked-List/) | 3 | 4 | 2 | dummy head + careful rewiring; draw it first |
| 14 | [Fast and Slow Pointers](14-Fast-and-Slow-Pointers/) | 3 | 3 | 2 | 2:1 speed finds middles and cycles in O(1) space |
| 15 | [In-place Linked List Reversal](15-In-place-Linked-List-Reversal/) | 2 | 4 | 1 | save next, flip, advance; dummy for sub-ranges |
| 16 | [Stack](16-Stack/) | 3 | 5 | 2 | the most recent unresolved item is resolved first |
| 17 | [Monotonic Stack](17-Monotonic-Stack/) | 2 | 5 | 4 | pop = that element just found its next greater/smaller |
| 18 | [Queue and Deque](18-Queue-and-Deque/) | 3 | 4 | 2 | FIFO order; ring buffers; two stacks = one queue |
| 19 | [Monotonic Queue](19-Monotonic-Queue/) | 1 | 3 | 3 | sliding-window max/min in O(1) amortized |
| 20 | [Binary Search](20-Binary-Search/) | 4 | 5 | 2 | find the first index where a monotone condition is true |
| 21 | [Binary Search on Answer](21-Binary-Search-on-Answer/) | 2 | 5 | 3 | binary search the answer; check feasibility greedily |
| 22 | [Cyclic Sort](22-Cyclic-Sort/) | 3 | 2 | 2 | values 1..n: swap each into index v−1 |
| 23 | [In-place Array Marking](23-In-place-Array-Marking/) | 2 | 3 | 1 | hide flags in signs/bits/first row for O(1) space |
| 99 | [Mixed Test](99-Mixed-Test/) | 10 unlabeled problems | | | identify the pattern yourself |

Run the whole stage: `../run-all.sh 02-Core-Data-Structures`
