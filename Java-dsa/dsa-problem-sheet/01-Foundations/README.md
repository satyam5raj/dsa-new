# Stage 1 — Foundations

| # | Pattern | Easy | Medium | Hard | One-line idea |
|---|---|---|---|---|---|
| 01 | [Time and Space Complexity](01-Time-and-Space-Complexity/) | 3 | 3 | 2 | read constraints → pick the target Big-O; trade space for time |
| 02 | [Array Traversal](02-Array-Traversal/) | 3 | 3 | 2 | one pass carrying state; index math for rotations/spirals |
| 03 | [String Manipulation](03-String-Manipulation/) | 3 | 3 | 2 | StringBuilder / char[]; two pointers; careful parsing |
| 04 | [Hash Map and Hash Set](04-Hash-Map-and-Hash-Set/) | 3 | 3 | 2 | "seen before?" / "what goes with this?" in O(1) |
| 05 | [Frequency Counting](05-Frequency-Counting/) | 3 | 3 | 2 | count first, answer from counts |
| 06 | [Two Pointers](06-Two-Pointers/) | 3 | 3 | 2 | sorted input: each move discards one candidate |
| 07 | [Prefix Sum](07-Prefix-Sum/) | 3 | 3 | 2 | range sum = difference of prefixes; prefix + HashMap counts subarrays |
| 08 | [Difference Array](08-Difference-Array/) | 2 | 3 | 2 | range update = +v at l, −v at r+1 |
| 09 | [Sliding Window — Fixed](09-Sliding-Window-Fixed/) | 3 | 3 | 2 | add the entering element, remove the leaving one |
| 10 | [Sliding Window — Variable](10-Sliding-Window-Variable/) | 2 | 5 | 2 | grow R, shrink L while invalid (needs monotone validity) |
| 11 | [Kadane's Algorithm](11-Kadanes-Algorithm/) | 3 | 3 | 2 | best ending here = extend or restart |
| 12 | [Sorting Fundamentals](12-Sorting-Fundamentals/) | 3 | 4 | 2 | sort to make structure visible; precompute keys; counting sort |
| 99 | [Mixed Test](99-Mixed-Test/) | 10 unlabeled problems | | | identify the pattern yourself |

Run the whole stage: `../run-all.sh 01-Foundations`
