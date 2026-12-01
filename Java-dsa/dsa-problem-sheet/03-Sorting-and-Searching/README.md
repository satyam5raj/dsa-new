# Stage 3 — Sorting and searching

| # | Pattern | Easy | Medium | Hard | One-line idea |
|---|---|---|---|---|---|
| 24 | [Merge Sort](24-Merge-Sort/) | 2 | 3 | 3 | sort halves, merge; count cross pairs while merging |
| 25 | [Quick Sort](25-Quick-Sort/) | 3 | 3 | 1 | partition around a pivot; random pivot + 3-way for safety |
| 26 | [Quick Select](26-Quick-Select/) | 2 | 4 | 2 | partition, recurse into one side only: k-th element in O(n) |
| 27 | [Counting Sort](27-Counting-Sort/) | 3 | 3 | 2 | small value range → count, don't compare; cap values at n |
| 28 | [Bucket Sort](28-Bucket-Sort/) | 1 | 4 | 2 | bucket by frequency or by value range; pigeonhole arguments |
| 29 | [Dutch National Flag](29-Dutch-National-Flag/) | 2 | 2 | 2 | three regions, three pointers, one pass |
| 30 | [Divide and Conquer](30-Divide-and-Conquer/) | 2 | 4 | 2 | split, solve halves, combine; memoize overlapping parts |
| 31 | [K-way Merge](31-K-way-Merge/) | 2 | 3 | 2 | heap of k heads; pop smallest, push its successor |
| 99 | [Mixed Test](99-Mixed-Test/) | 8 unlabeled problems | | | identify the pattern yourself |

Several problems repeat across these patterns (Sort Colors, Wiggle Sort II, Merge k Lists, Top K Frequent…). The repeat files are short and focus on that pattern's view; they link to the full write-up.

Run the whole stage: `../run-all.sh 03-Sorting-and-Searching`
