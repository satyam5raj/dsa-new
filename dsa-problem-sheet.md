# DSA Problem Sheet — pattern by pattern

Built from the 123 patterns in [dsa.md](dsa.md). Every pattern has three tiers:

| Tier | Goal | How to use it |
|---|---|---|
| 🟢 Easy | Build familiarity | Solve with the pattern name in front of you. Write the template from memory. |
| 🟡 Medium | Learn variations | Same pattern, twisted constraints. Note *what changed* vs the template. |
| 🔴 Hard / Mixed | Identify the pattern without being told | Harder problems, some from other patterns in disguise. |

At the end of every stage there's a **🧩 mixed test**: unlabeled problems from that stage (and earlier ones). Write down the pattern before you open the answer key — that's the skill interviews actually test.

**Notes**
- Tiers are relative to the pattern, not LeetCode's difficulty label (an "easy" Bitmask DP problem is still LC Medium).
- A few problems repeat across patterns on purpose — solve them again using the *new* pattern.
- `LC` = LeetCode, `CSES` = CSES Problem Set, `GFG` = GeeksforGeeks (search the title). Some LC problems are Premium; every one has a free alternative in the same tier.
- Tick `[ ]` → `[x]` as you go.

**Totals:** 244 easy · 409 medium · 271 hard · 95 mixed-test = **1019 entries**

## Stages

- [Stage 1 — Foundations](#stage-1-foundations)
- [Stage 2 — Core data structures](#stage-2-core-data-structures)
- [Stage 3 — Sorting and searching](#stage-3-sorting-and-searching)
- [Stage 4 — Recursion and backtracking](#stage-4-recursion-and-backtracking)
- [Stage 5 — Trees and BST](#stage-5-trees-and-bst)
- [Stage 6 — Heaps and intervals](#stage-6-heaps-and-intervals)
- [Stage 7 — Graphs](#stage-7-graphs)
- [Stage 8 — Greedy](#stage-8-greedy)
- [Stage 9 — Dynamic Programming](#stage-9-dynamic-programming)
- [Stage 10 — Advanced algorithms](#stage-10-advanced-algorithms)

---

## Stage 1 — Foundations


### 1. Time and Space Complexity

> **Signal:** Spot the brute force, state its cost, then name the bound the constraints demand (n ≤ 10^5 → O(n log n) or better).

🟢 **Easy** — build familiarity
- [ ] [LC 1 · Two Sum](https://leetcode.com/problems/two-sum/)
- [ ] [LC 217 · Contains Duplicate](https://leetcode.com/problems/contains-duplicate/)
- [ ] [LC 509 · Fibonacci Number](https://leetcode.com/problems/fibonacci-number/)

🟡 **Medium** — learn variations
- [ ] [LC 50 · Pow(x, n)](https://leetcode.com/problems/powx-n/)
- [ ] [LC 69 · Sqrt(x)](https://leetcode.com/problems/sqrtx/)
- [ ] [LC 128 · Longest Consecutive Sequence](https://leetcode.com/problems/longest-consecutive-sequence/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 4 · Median of Two Sorted Arrays](https://leetcode.com/problems/median-of-two-sorted-arrays/)
- [ ] [LC 41 · First Missing Positive](https://leetcode.com/problems/first-missing-positive/)


### 2. Array Traversal

> **Signal:** One pass with a few running variables, or index-walking in a fixed order (spiral, rotation).

🟢 **Easy** — build familiarity
- [ ] [LC 1480 · Running Sum of 1d Array](https://leetcode.com/problems/running-sum-of-1d-array/)
- [ ] [LC 485 · Max Consecutive Ones](https://leetcode.com/problems/max-consecutive-ones/)
- [ ] [LC 896 · Monotonic Array](https://leetcode.com/problems/monotonic-array/)

🟡 **Medium** — learn variations
- [ ] [LC 54 · Spiral Matrix](https://leetcode.com/problems/spiral-matrix/)
- [ ] [LC 48 · Rotate Image](https://leetcode.com/problems/rotate-image/)
- [ ] [LC 189 · Rotate Array](https://leetcode.com/problems/rotate-array/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 238 · Product of Array Except Self](https://leetcode.com/problems/product-of-array-except-self/)
- [ ] [LC 289 · Game of Life](https://leetcode.com/problems/game-of-life/)


### 3. String Manipulation

> **Signal:** Build with StringBuilder, compare char arrays, parse carefully around edge cases.

🟢 **Easy** — build familiarity
- [ ] [LC 344 · Reverse String](https://leetcode.com/problems/reverse-string/)
- [ ] [LC 125 · Valid Palindrome](https://leetcode.com/problems/valid-palindrome/)
- [ ] [LC 14 · Longest Common Prefix](https://leetcode.com/problems/longest-common-prefix/)

🟡 **Medium** — learn variations
- [ ] [LC 151 · Reverse Words in a String](https://leetcode.com/problems/reverse-words-in-a-string/)
- [ ] [LC 6 · Zigzag Conversion](https://leetcode.com/problems/zigzag-conversion/)
- [ ] [LC 8 · String to Integer (atoi)](https://leetcode.com/problems/string-to-integer-atoi/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 68 · Text Justification](https://leetcode.com/problems/text-justification/)
- [ ] [LC 65 · Valid Number](https://leetcode.com/problems/valid-number/)


### 4. Hash Map and Hash Set

> **Signal:** "Have I seen this before?" or "what pairs with this?" in O(1).

🟢 **Easy** — build familiarity
- [ ] [LC 1 · Two Sum](https://leetcode.com/problems/two-sum/)
- [ ] [LC 349 · Intersection of Two Arrays](https://leetcode.com/problems/intersection-of-two-arrays/)
- [ ] [LC 205 · Isomorphic Strings](https://leetcode.com/problems/isomorphic-strings/)

🟡 **Medium** — learn variations
- [ ] [LC 49 · Group Anagrams](https://leetcode.com/problems/group-anagrams/)
- [ ] [LC 36 · Valid Sudoku](https://leetcode.com/problems/valid-sudoku/)
- [ ] [LC 380 · Insert Delete GetRandom O(1)](https://leetcode.com/problems/insert-delete-getrandom-o1/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 381 · Insert Delete GetRandom O(1) - Duplicates allowed](https://leetcode.com/problems/insert-delete-getrandom-o1-duplicates-allowed/)
- [ ] [LC 149 · Max Points on a Line](https://leetcode.com/problems/max-points-on-a-line/)


### 5. Frequency Counting

> **Signal:** Count first (int[26] or map), then answer from the counts.

🟢 **Easy** — build familiarity
- [ ] [LC 383 · Ransom Note](https://leetcode.com/problems/ransom-note/)
- [ ] [LC 387 · First Unique Character in a String](https://leetcode.com/problems/first-unique-character-in-a-string/)
- [ ] [LC 1189 · Maximum Number of Balloons](https://leetcode.com/problems/maximum-number-of-balloons/)

🟡 **Medium** — learn variations
- [ ] [LC 229 · Majority Element II](https://leetcode.com/problems/majority-element-ii/)
- [ ] [LC 1647 · Minimum Deletions to Make Character Frequencies Unique](https://leetcode.com/problems/minimum-deletions-to-make-character-frequencies-unique/)
- [ ] [LC 2131 · Longest Palindrome by Concatenating Two Letter Words](https://leetcode.com/problems/longest-palindrome-by-concatenating-two-letter-words/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1224 · Maximum Equal Frequency](https://leetcode.com/problems/maximum-equal-frequency/)
- [ ] [LC 2272 · Substring With Largest Variance](https://leetcode.com/problems/substring-with-largest-variance/)


### 6. Two Pointers

> **Signal:** Sorted input or a palindrome check; move the pointer that can improve the answer.

🟢 **Easy** — build familiarity
- [ ] [LC 167 · Two Sum II - Input Array Is Sorted](https://leetcode.com/problems/two-sum-ii-input-array-is-sorted/)
- [ ] [LC 26 · Remove Duplicates from Sorted Array](https://leetcode.com/problems/remove-duplicates-from-sorted-array/)
- [ ] [LC 977 · Squares of a Sorted Array](https://leetcode.com/problems/squares-of-a-sorted-array/)

🟡 **Medium** — learn variations
- [ ] [LC 15 · 3Sum](https://leetcode.com/problems/3sum/)
- [ ] [LC 11 · Container With Most Water](https://leetcode.com/problems/container-with-most-water/)
- [ ] [LC 16 · 3Sum Closest](https://leetcode.com/problems/3sum-closest/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 42 · Trapping Rain Water](https://leetcode.com/problems/trapping-rain-water/)
- [ ] [LC 18 · 4Sum](https://leetcode.com/problems/4sum/)


### 7. Prefix Sum

> **Signal:** Many range-sum questions, or "subarray with sum K" → prefix + hashmap.

🟢 **Easy** — build familiarity
- [ ] [LC 303 · Range Sum Query - Immutable](https://leetcode.com/problems/range-sum-query-immutable/)
- [ ] [LC 724 · Find Pivot Index](https://leetcode.com/problems/find-pivot-index/)
- [ ] [LC 1732 · Find the Highest Altitude](https://leetcode.com/problems/find-the-highest-altitude/)

🟡 **Medium** — learn variations
- [ ] [LC 560 · Subarray Sum Equals K](https://leetcode.com/problems/subarray-sum-equals-k/)
- [ ] [LC 525 · Contiguous Array](https://leetcode.com/problems/contiguous-array/)
- [ ] [LC 304 · Range Sum Query 2D - Immutable](https://leetcode.com/problems/range-sum-query-2d-immutable/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 974 · Subarray Sums Divisible by K](https://leetcode.com/problems/subarray-sums-divisible-by-k/)
- [ ] [LC 1074 · Number of Submatrices That Sum to Target](https://leetcode.com/problems/number-of-submatrices-that-sum-to-target/)


### 8. Difference Array

> **Signal:** Many range *updates*, one final read → +v at l, −v at r+1, prefix-sum once.

🟢 **Easy** — build familiarity
- [ ] [LC 2848 · Points That Intersect With Cars](https://leetcode.com/problems/points-that-intersect-with-cars/)
- [ ] [LC 1854 · Maximum Population Year](https://leetcode.com/problems/maximum-population-year/)

🟡 **Medium** — learn variations
- [ ] [LC 1109 · Corporate Flight Bookings](https://leetcode.com/problems/corporate-flight-bookings/)
- [ ] [LC 1094 · Car Pooling](https://leetcode.com/problems/car-pooling/)
- [ ] [LC 2381 · Shifting Letters II](https://leetcode.com/problems/shifting-letters-ii/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 798 · Smallest Rotation with Highest Score](https://leetcode.com/problems/smallest-rotation-with-highest-score/)
- [ ] [LC 3356 · Zero Array Transformation II](https://leetcode.com/problems/zero-array-transformation-ii/)


### 9. Sliding Window — Fixed Size

> **Signal:** "Every subarray/substring of length k" → add right, drop left.

🟢 **Easy** — build familiarity
- [ ] [LC 643 · Maximum Average Subarray I](https://leetcode.com/problems/maximum-average-subarray-i/)
- [ ] [LC 1876 · Substrings of Size Three with Distinct Characters](https://leetcode.com/problems/substrings-of-size-three-with-distinct-characters/)
- [ ] [LC 1456 · Maximum Number of Vowels in a Substring of Given Length](https://leetcode.com/problems/maximum-number-of-vowels-in-a-substring-of-given-length/)

🟡 **Medium** — learn variations
- [ ] [LC 567 · Permutation in String](https://leetcode.com/problems/permutation-in-string/)
- [ ] [LC 438 · Find All Anagrams in a String](https://leetcode.com/problems/find-all-anagrams-in-a-string/)
- [ ] [LC 2461 · Maximum Sum of Distinct Subarrays With Length K](https://leetcode.com/problems/maximum-sum-of-distinct-subarrays-with-length-k/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1423 · Maximum Points You Can Obtain from Cards](https://leetcode.com/problems/maximum-points-you-can-obtain-from-cards/)
- [ ] [LC 30 · Substring with Concatenation of All Words](https://leetcode.com/problems/substring-with-concatenation-of-all-words/)


### 10. Sliding Window — Variable Size

> **Signal:** "Longest/shortest subarray such that…" with a monotone validity condition.

🟢 **Easy** — build familiarity
- [ ] [LC 219 · Contains Duplicate II](https://leetcode.com/problems/contains-duplicate-ii/)
- [ ] [LC 1446 · Consecutive Characters](https://leetcode.com/problems/consecutive-characters/)

🟡 **Medium** — learn variations
- [ ] [LC 3 · Longest Substring Without Repeating Characters](https://leetcode.com/problems/longest-substring-without-repeating-characters/)
- [ ] [LC 209 · Minimum Size Subarray Sum](https://leetcode.com/problems/minimum-size-subarray-sum/)
- [ ] [LC 424 · Longest Repeating Character Replacement](https://leetcode.com/problems/longest-repeating-character-replacement/)
- [ ] [LC 1004 · Max Consecutive Ones III](https://leetcode.com/problems/max-consecutive-ones-iii/)
- [ ] [LC 904 · Fruit Into Baskets](https://leetcode.com/problems/fruit-into-baskets/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 76 · Minimum Window Substring](https://leetcode.com/problems/minimum-window-substring/)
- [ ] [LC 992 · Subarrays with K Different Integers](https://leetcode.com/problems/subarrays-with-k-different-integers/)


### 11. Kadane's Algorithm

> **Signal:** Best contiguous subarray: extend the current run or restart here.

🟢 **Easy** — build familiarity
- [ ] [LC 53 · Maximum Subarray](https://leetcode.com/problems/maximum-subarray/)
- [ ] [LC 121 · Best Time to Buy and Sell Stock](https://leetcode.com/problems/best-time-to-buy-and-sell-stock/)
- [ ] [LC 1800 · Maximum Ascending Subarray Sum](https://leetcode.com/problems/maximum-ascending-subarray-sum/)

🟡 **Medium** — learn variations
- [ ] [LC 152 · Maximum Product Subarray](https://leetcode.com/problems/maximum-product-subarray/)
- [ ] [LC 918 · Maximum Sum Circular Subarray](https://leetcode.com/problems/maximum-sum-circular-subarray/)
- [ ] [LC 1749 · Maximum Absolute Sum of Any Subarray](https://leetcode.com/problems/maximum-absolute-sum-of-any-subarray/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1191 · K-Concatenation Maximum Sum](https://leetcode.com/problems/k-concatenation-maximum-sum/)
- [ ] [LC 363 · Max Sum of Rectangle No Larger Than K](https://leetcode.com/problems/max-sum-of-rectangle-no-larger-than-k/)


### 12. Sorting Fundamentals

> **Signal:** Sort first and the problem becomes greedy/two-pointer; know custom comparators.

🟢 **Easy** — build familiarity
- [ ] [LC 1122 · Relative Sort Array](https://leetcode.com/problems/relative-sort-array/)
- [ ] [LC 2418 · Sort the People](https://leetcode.com/problems/sort-the-people/)
- [ ] [LC 1365 · How Many Numbers Are Smaller Than the Current Number](https://leetcode.com/problems/how-many-numbers-are-smaller-than-the-current-number/)

🟡 **Medium** — learn variations
- [ ] [LC 912 · Sort an Array](https://leetcode.com/problems/sort-an-array/)
- [ ] [LC 179 · Largest Number](https://leetcode.com/problems/largest-number/)
- [ ] [LC 791 · Custom Sort String](https://leetcode.com/problems/custom-sort-string/)
- [ ] [LC 147 · Insertion Sort List](https://leetcode.com/problems/insertion-sort-list/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 969 · Pancake Sorting](https://leetcode.com/problems/pancake-sorting/)
- [ ] [LC 1636 · Sort Array by Increasing Frequency](https://leetcode.com/problems/sort-array-by-increasing-frequency/)


### 🧩 Stage 1 mixed test — identify the pattern yourself

No labels. Read each problem, write down the pattern *before* opening the key.

1. [ ] [LC 2090 · K Radius Subarray Averages](https://leetcode.com/problems/k-radius-subarray-averages/)
2. [ ] [LC 1838 · Frequency of the Most Frequent Element](https://leetcode.com/problems/frequency-of-the-most-frequent-element/)
3. [ ] [LC 1658 · Minimum Operations to Reduce X to Zero](https://leetcode.com/problems/minimum-operations-to-reduce-x-to-zero/)
4. [ ] [LC 523 · Continuous Subarray Sum](https://leetcode.com/problems/continuous-subarray-sum/)
5. [ ] [LC 1248 · Count Number of Nice Subarrays](https://leetcode.com/problems/count-number-of-nice-subarrays/)
6. [ ] [LC 2016 · Maximum Difference Between Increasing Elements](https://leetcode.com/problems/maximum-difference-between-increasing-elements/)
7. [ ] [LC 1679 · Max Number of K-Sum Pairs](https://leetcode.com/problems/max-number-of-k-sum-pairs/)
8. [ ] [LC 1589 · Maximum Sum Obtained of Any Permutation](https://leetcode.com/problems/maximum-sum-obtained-of-any-permutation/)
9. [ ] [LC 845 · Longest Mountain in Array](https://leetcode.com/problems/longest-mountain-in-array/)
10. [ ] [LC 2302 · Count Subarrays With Score Less Than K](https://leetcode.com/problems/count-subarrays-with-score-less-than-k/)

<details><summary>Answer key</summary>

1. **K Radius Subarray Averages** → Sliding window fixed / prefix sum
2. **Frequency of the Most Frequent Element** → Sorting + variable sliding window
3. **Minimum Operations to Reduce X to Zero** → Variable window on the complement (longest subarray with sum total−x)
4. **Continuous Subarray Sum** → Prefix sum mod k + hashmap
5. **Count Number of Nice Subarrays** → Prefix count + hashmap (or atMost(k) − atMost(k−1) window)
6. **Maximum Difference Between Increasing Elements** → Running min (Kadane-style)
7. **Max Number of K-Sum Pairs** → Hash map counting or sort + two pointers
8. **Maximum Sum Obtained of Any Permutation** → Difference array + sorting
9. **Longest Mountain in Array** → Array traversal / two pointers
10. **Count Subarrays With Score Less Than K** → Variable sliding window

</details>


---

## Stage 2 — Core data structures


### 13. Linked List

> **Signal:** Dummy head, careful pointer rewiring, draw it before coding.

🟢 **Easy** — build familiarity
- [ ] [LC 21 · Merge Two Sorted Lists](https://leetcode.com/problems/merge-two-sorted-lists/)
- [ ] [LC 83 · Remove Duplicates from Sorted List](https://leetcode.com/problems/remove-duplicates-from-sorted-list/)
- [ ] [LC 203 · Remove Linked List Elements](https://leetcode.com/problems/remove-linked-list-elements/)

🟡 **Medium** — learn variations
- [ ] [LC 2 · Add Two Numbers](https://leetcode.com/problems/add-two-numbers/)
- [ ] [LC 19 · Remove Nth Node From End of List](https://leetcode.com/problems/remove-nth-node-from-end-of-list/)
- [ ] [LC 707 · Design Linked List](https://leetcode.com/problems/design-linked-list/)
- [ ] [LC 138 · Copy List with Random Pointer](https://leetcode.com/problems/copy-list-with-random-pointer/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 430 · Flatten a Multilevel Doubly Linked List](https://leetcode.com/problems/flatten-a-multilevel-doubly-linked-list/)
- [ ] [LC 148 · Sort List](https://leetcode.com/problems/sort-list/)


### 14. Fast and Slow Pointers

> **Signal:** Cycle, middle, or "k-th from end" without knowing the length.

🟢 **Easy** — build familiarity
- [ ] [LC 141 · Linked List Cycle](https://leetcode.com/problems/linked-list-cycle/)
- [ ] [LC 876 · Middle of the Linked List](https://leetcode.com/problems/middle-of-the-linked-list/)
- [ ] [LC 202 · Happy Number](https://leetcode.com/problems/happy-number/)

🟡 **Medium** — learn variations
- [ ] [LC 142 · Linked List Cycle II](https://leetcode.com/problems/linked-list-cycle-ii/)
- [ ] [LC 2095 · Delete the Middle Node of a Linked List](https://leetcode.com/problems/delete-the-middle-node-of-a-linked-list/)
- [ ] [LC 287 · Find the Duplicate Number](https://leetcode.com/problems/find-the-duplicate-number/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 457 · Circular Array Loop](https://leetcode.com/problems/circular-array-loop/)
- [ ] [LC 234 · Palindrome Linked List](https://leetcode.com/problems/palindrome-linked-list/)


### 15. In-place Linked List Reversal

> **Signal:** Reverse a whole list or a segment with prev/curr/next.

🟢 **Easy** — build familiarity
- [ ] [LC 206 · Reverse Linked List](https://leetcode.com/problems/reverse-linked-list/)
- [ ] [LC 2130 · Maximum Twin Sum of a Linked List](https://leetcode.com/problems/maximum-twin-sum-of-a-linked-list/)

🟡 **Medium** — learn variations
- [ ] [LC 92 · Reverse Linked List II](https://leetcode.com/problems/reverse-linked-list-ii/)
- [ ] [LC 24 · Swap Nodes in Pairs](https://leetcode.com/problems/swap-nodes-in-pairs/)
- [ ] [LC 143 · Reorder List](https://leetcode.com/problems/reorder-list/)
- [ ] [LC 61 · Rotate List](https://leetcode.com/problems/rotate-list/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 25 · Reverse Nodes in k-Group](https://leetcode.com/problems/reverse-nodes-in-k-group/)


### 16. Stack

> **Signal:** Matching / nesting / undo → last-in-first-out.

🟢 **Easy** — build familiarity
- [ ] [LC 20 · Valid Parentheses](https://leetcode.com/problems/valid-parentheses/)
- [ ] [LC 682 · Baseball Game](https://leetcode.com/problems/baseball-game/)
- [ ] [LC 844 · Backspace String Compare](https://leetcode.com/problems/backspace-string-compare/)

🟡 **Medium** — learn variations
- [ ] [LC 150 · Evaluate Reverse Polish Notation](https://leetcode.com/problems/evaluate-reverse-polish-notation/)
- [ ] [LC 394 · Decode String](https://leetcode.com/problems/decode-string/)
- [ ] [LC 71 · Simplify Path](https://leetcode.com/problems/simplify-path/)
- [ ] [LC 735 · Asteroid Collision](https://leetcode.com/problems/asteroid-collision/)
- [ ] [LC 1249 · Minimum Remove to Make Valid Parentheses](https://leetcode.com/problems/minimum-remove-to-make-valid-parentheses/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 224 · Basic Calculator](https://leetcode.com/problems/basic-calculator/)
- [ ] [LC 32 · Longest Valid Parentheses](https://leetcode.com/problems/longest-valid-parentheses/)


### 17. Monotonic Stack

> **Signal:** "Next greater/smaller" or "how far can this element extend".

🟢 **Easy** — build familiarity
- [ ] [LC 496 · Next Greater Element I](https://leetcode.com/problems/next-greater-element-i/)
- [ ] [LC 1475 · Final Prices With a Special Discount in a Shop](https://leetcode.com/problems/final-prices-with-a-special-discount-in-a-shop/)

🟡 **Medium** — learn variations
- [ ] [LC 739 · Daily Temperatures](https://leetcode.com/problems/daily-temperatures/)
- [ ] [LC 503 · Next Greater Element II](https://leetcode.com/problems/next-greater-element-ii/)
- [ ] [LC 901 · Online Stock Span](https://leetcode.com/problems/online-stock-span/)
- [ ] [LC 402 · Remove K Digits](https://leetcode.com/problems/remove-k-digits/)
- [ ] [LC 853 · Car Fleet](https://leetcode.com/problems/car-fleet/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 84 · Largest Rectangle in Histogram](https://leetcode.com/problems/largest-rectangle-in-histogram/)
- [ ] [LC 907 · Sum of Subarray Minimums](https://leetcode.com/problems/sum-of-subarray-minimums/)
- [ ] [LC 85 · Maximal Rectangle](https://leetcode.com/problems/maximal-rectangle/)
- [ ] [LC 316 · Remove Duplicate Letters](https://leetcode.com/problems/remove-duplicate-letters/)


### 18. Queue and Deque

> **Signal:** FIFO processing, simulation, or both-end access.

🟢 **Easy** — build familiarity
- [ ] [LC 933 · Number of Recent Calls](https://leetcode.com/problems/number-of-recent-calls/)
- [ ] [LC 232 · Implement Queue using Stacks](https://leetcode.com/problems/implement-queue-using-stacks/)
- [ ] [LC 2073 · Time Needed to Buy Tickets](https://leetcode.com/problems/time-needed-to-buy-tickets/)

🟡 **Medium** — learn variations
- [ ] [LC 622 · Design Circular Queue](https://leetcode.com/problems/design-circular-queue/)
- [ ] [LC 641 · Design Circular Deque](https://leetcode.com/problems/design-circular-deque/)
- [ ] [LC 649 · Dota2 Senate](https://leetcode.com/problems/dota2-senate/)
- [ ] [LC 950 · Reveal Cards In Increasing Order](https://leetcode.com/problems/reveal-cards-in-increasing-order/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1670 · Design Front Middle Back Queue](https://leetcode.com/problems/design-front-middle-back-queue/)
- [ ] [LC 1823 · Find the Winner of the Circular Game](https://leetcode.com/problems/find-the-winner-of-the-circular-game/)


### 19. Monotonic Queue

> **Signal:** Max/min of a *moving* window in O(n).

🟢 **Easy** — build familiarity
- [ ] [LC 239 · Sliding Window Maximum](https://leetcode.com/problems/sliding-window-maximum/)

🟡 **Medium** — learn variations
- [ ] [LC 1438 · Longest Continuous Subarray With Absolute Diff Less Than or Equal to Limit](https://leetcode.com/problems/longest-continuous-subarray-with-absolute-diff-less-than-or-equal-to-limit/)
- [ ] [LC 1696 · Jump Game VI](https://leetcode.com/problems/jump-game-vi/)
- [ ] [LC 2398 · Maximum Number of Robots Within Budget](https://leetcode.com/problems/maximum-number-of-robots-within-budget/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 862 · Shortest Subarray with Sum at Least K](https://leetcode.com/problems/shortest-subarray-with-sum-at-least-k/)
- [ ] [LC 1499 · Max Value of Equation](https://leetcode.com/problems/max-value-of-equation/)
- [ ] [LC 1425 · Constrained Subsequence Sum](https://leetcode.com/problems/constrained-subsequence-sum/)


### 20. Binary Search

> **Signal:** Sorted (or rotated / monotone) search space; find first/last true.

🟢 **Easy** — build familiarity
- [ ] [LC 704 · Binary Search](https://leetcode.com/problems/binary-search/)
- [ ] [LC 35 · Search Insert Position](https://leetcode.com/problems/search-insert-position/)
- [ ] [LC 278 · First Bad Version](https://leetcode.com/problems/first-bad-version/)
- [ ] [LC 374 · Guess Number Higher or Lower](https://leetcode.com/problems/guess-number-higher-or-lower/)

🟡 **Medium** — learn variations
- [ ] [LC 34 · Find First and Last Position of Element in Sorted Array](https://leetcode.com/problems/find-first-and-last-position-of-element-in-sorted-array/)
- [ ] [LC 33 · Search in Rotated Sorted Array](https://leetcode.com/problems/search-in-rotated-sorted-array/)
- [ ] [LC 153 · Find Minimum in Rotated Sorted Array](https://leetcode.com/problems/find-minimum-in-rotated-sorted-array/)
- [ ] [LC 162 · Find Peak Element](https://leetcode.com/problems/find-peak-element/)
- [ ] [LC 74 · Search a 2D Matrix](https://leetcode.com/problems/search-a-2d-matrix/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 154 · Find Minimum in Rotated Sorted Array II](https://leetcode.com/problems/find-minimum-in-rotated-sorted-array-ii/)
- [ ] [LC 4 · Median of Two Sorted Arrays](https://leetcode.com/problems/median-of-two-sorted-arrays/)


### 21. Binary Search on Answer

> **Signal:** "Minimise the maximum" / "smallest X such that feasible(X)" with monotone feasibility.

🟢 **Easy** — build familiarity
- [ ] [LC 441 · Arranging Coins](https://leetcode.com/problems/arranging-coins/)
- [ ] [LC 1283 · Find the Smallest Divisor Given a Threshold](https://leetcode.com/problems/find-the-smallest-divisor-given-a-threshold/)

🟡 **Medium** — learn variations
- [ ] [LC 875 · Koko Eating Bananas](https://leetcode.com/problems/koko-eating-bananas/)
- [ ] [LC 1011 · Capacity To Ship Packages Within D Days](https://leetcode.com/problems/capacity-to-ship-packages-within-d-days/)
- [ ] [LC 1482 · Minimum Number of Days to Make m Bouquets](https://leetcode.com/problems/minimum-number-of-days-to-make-m-bouquets/)
- [ ] [LC 1552 · Magnetic Force Between Two Balls](https://leetcode.com/problems/magnetic-force-between-two-balls/)
- [ ] [LC 2187 · Minimum Time to Complete Trips](https://leetcode.com/problems/minimum-time-to-complete-trips/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 410 · Split Array Largest Sum](https://leetcode.com/problems/split-array-largest-sum/)
- [ ] [LC 668 · Kth Smallest Number in Multiplication Table](https://leetcode.com/problems/kth-smallest-number-in-multiplication-table/)
- [ ] [LC 719 · Find K-th Smallest Pair Distance](https://leetcode.com/problems/find-k-th-smallest-pair-distance/)


### 22. Cyclic Sort

> **Signal:** Values in range [1..n] or [0..n] → place each value at its index.

🟢 **Easy** — build familiarity
- [ ] [LC 268 · Missing Number](https://leetcode.com/problems/missing-number/)
- [ ] [LC 448 · Find All Numbers Disappeared in an Array](https://leetcode.com/problems/find-all-numbers-disappeared-in-an-array/)
- [ ] [LC 645 · Set Mismatch](https://leetcode.com/problems/set-mismatch/)

🟡 **Medium** — learn variations
- [ ] [LC 442 · Find All Duplicates in an Array](https://leetcode.com/problems/find-all-duplicates-in-an-array/)
- [ ] [LC 287 · Find the Duplicate Number](https://leetcode.com/problems/find-the-duplicate-number/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 41 · First Missing Positive](https://leetcode.com/problems/first-missing-positive/)
- [ ] [LC 765 · Couples Holding Hands](https://leetcode.com/problems/couples-holding-hands/)


### 23. In-place Array Marking

> **Signal:** O(1) extra space → reuse the array itself (negate, encode, sentinel row/col).

🟢 **Easy** — build familiarity
- [ ] [LC 1920 · Build Array from Permutation](https://leetcode.com/problems/build-array-from-permutation/)
- [ ] [LC 448 · Find All Numbers Disappeared in an Array](https://leetcode.com/problems/find-all-numbers-disappeared-in-an-array/)

🟡 **Medium** — learn variations
- [ ] [LC 442 · Find All Duplicates in an Array](https://leetcode.com/problems/find-all-duplicates-in-an-array/)
- [ ] [LC 73 · Set Matrix Zeroes](https://leetcode.com/problems/set-matrix-zeroes/)
- [ ] [LC 289 · Game of Life](https://leetcode.com/problems/game-of-life/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 41 · First Missing Positive](https://leetcode.com/problems/first-missing-positive/)


### 🧩 Stage 2 mixed test — identify the pattern yourself

No labels. Read each problem, write down the pattern *before* opening the key.

1. [ ] [LC 1019 · Next Greater Node In Linked List](https://leetcode.com/problems/next-greater-node-in-linked-list/)
2. [ ] [LC 2487 · Remove Nodes From Linked List](https://leetcode.com/problems/remove-nodes-from-linked-list/)
3. [ ] [LC 1539 · Kth Missing Positive Number](https://leetcode.com/problems/kth-missing-positive-number/)
4. [ ] [LC 1870 · Minimum Speed to Arrive on Time](https://leetcode.com/problems/minimum-speed-to-arrive-on-time/)
5. [ ] [LC 1944 · Number of Visible People in a Queue](https://leetcode.com/problems/number-of-visible-people-in-a-queue/)
6. [ ] [LC 2390 · Removing Stars From a String](https://leetcode.com/problems/removing-stars-from-a-string/)
7. [ ] [LC 540 · Single Element in a Sorted Array](https://leetcode.com/problems/single-element-in-a-sorted-array/)
8. [ ] [LC 1793 · Maximum Score of a Good Subarray](https://leetcode.com/problems/maximum-score-of-a-good-subarray/)
9. [ ] [LC 2181 · Merge Nodes in Between Zeros](https://leetcode.com/problems/merge-nodes-in-between-zeros/)
10. [ ] [LC 2444 · Count Subarrays With Fixed Bounds](https://leetcode.com/problems/count-subarrays-with-fixed-bounds/)

<details><summary>Answer key</summary>

1. **Next Greater Node In Linked List** → Monotonic stack (on a linked list)
2. **Remove Nodes From Linked List** → Monotonic stack / reverse + scan
3. **Kth Missing Positive Number** → Binary search on index
4. **Minimum Speed to Arrive on Time** → Binary search on answer
5. **Number of Visible People in a Queue** → Monotonic stack
6. **Removing Stars From a String** → Stack
7. **Single Element in a Sorted Array** → Binary search on pair parity
8. **Maximum Score of a Good Subarray** → Monotonic stack / greedy two pointers
9. **Merge Nodes in Between Zeros** → Linked list traversal
10. **Count Subarrays With Fixed Bounds** → Sliding window with last-seen indices

</details>


---

## Stage 3 — Sorting and searching


### 24. Merge Sort

> **Signal:** Merging two sorted halves; counting pairs across halves (inversions).

🟢 **Easy** — build familiarity
- [ ] [LC 88 · Merge Sorted Array](https://leetcode.com/problems/merge-sorted-array/)
- [ ] [LC 21 · Merge Two Sorted Lists](https://leetcode.com/problems/merge-two-sorted-lists/)

🟡 **Medium** — learn variations
- [ ] [LC 912 · Sort an Array](https://leetcode.com/problems/sort-an-array/)
- [ ] [LC 148 · Sort List](https://leetcode.com/problems/sort-list/)
- [ ] [LC 775 · Global and Local Inversions](https://leetcode.com/problems/global-and-local-inversions/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 315 · Count of Smaller Numbers After Self](https://leetcode.com/problems/count-of-smaller-numbers-after-self/)
- [ ] [LC 493 · Reverse Pairs](https://leetcode.com/problems/reverse-pairs/)
- [ ] [LC 327 · Count of Range Sum](https://leetcode.com/problems/count-of-range-sum/)


### 25. Quick Sort

> **Signal:** Partition around a pivot; everything left ≤ pivot ≤ everything right.

🟢 **Easy** — build familiarity
- [ ] [LC 283 · Move Zeroes](https://leetcode.com/problems/move-zeroes/)
- [ ] [LC 905 · Sort Array By Parity](https://leetcode.com/problems/sort-array-by-parity/)
- [ ] [LC 922 · Sort Array By Parity II](https://leetcode.com/problems/sort-array-by-parity-ii/)

🟡 **Medium** — learn variations
- [ ] [LC 912 · Sort an Array](https://leetcode.com/problems/sort-an-array/)
- [ ] [LC 2161 · Partition Array According to Given Pivot](https://leetcode.com/problems/partition-array-according-to-given-pivot/)
- [ ] [LC 75 · Sort Colors](https://leetcode.com/problems/sort-colors/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 324 · Wiggle Sort II](https://leetcode.com/problems/wiggle-sort-ii/)


### 26. Quick Select

> **Signal:** k-th smallest/largest in average O(n) without full sort.

🟢 **Easy** — build familiarity
- [ ] [LC 414 · Third Maximum Number](https://leetcode.com/problems/third-maximum-number/)
- [ ] [LC 2099 · Find Subsequence of Length K With the Largest Sum](https://leetcode.com/problems/find-subsequence-of-length-k-with-the-largest-sum/)

🟡 **Medium** — learn variations
- [ ] [LC 215 · Kth Largest Element in an Array](https://leetcode.com/problems/kth-largest-element-in-an-array/)
- [ ] [LC 973 · K Closest Points to Origin](https://leetcode.com/problems/k-closest-points-to-origin/)
- [ ] [LC 347 · Top K Frequent Elements](https://leetcode.com/problems/top-k-frequent-elements/)
- [ ] [LC 462 · Minimum Moves to Equal Array Elements II](https://leetcode.com/problems/minimum-moves-to-equal-array-elements-ii/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1985 · Find the Kth Largest Integer in the Array](https://leetcode.com/problems/find-the-kth-largest-integer-in-the-array/)
- [ ] [LC 324 · Wiggle Sort II](https://leetcode.com/problems/wiggle-sort-ii/)


### 27. Counting Sort

> **Signal:** Small value range → count array instead of comparisons.

🟢 **Easy** — build familiarity
- [ ] [LC 1051 · Height Checker](https://leetcode.com/problems/height-checker/)
- [ ] [LC 1122 · Relative Sort Array](https://leetcode.com/problems/relative-sort-array/)
- [ ] [LC 1365 · How Many Numbers Are Smaller Than the Current Number](https://leetcode.com/problems/how-many-numbers-are-smaller-than-the-current-number/)

🟡 **Medium** — learn variations
- [ ] [LC 274 · H-Index](https://leetcode.com/problems/h-index/)
- [ ] [LC 1833 · Maximum Ice Cream Bars](https://leetcode.com/problems/maximum-ice-cream-bars/)
- [ ] [LC 451 · Sort Characters By Frequency](https://leetcode.com/problems/sort-characters-by-frequency/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1846 · Maximum Element After Decreasing and Rearranging](https://leetcode.com/problems/maximum-element-after-decreasing-and-rearranging/)
- [ ] [LC 164 · Maximum Gap](https://leetcode.com/problems/maximum-gap/)


### 28. Bucket Sort

> **Signal:** Group by frequency or value range into buckets.

🟢 **Easy** — build familiarity
- [ ] [LC 1636 · Sort Array by Increasing Frequency](https://leetcode.com/problems/sort-array-by-increasing-frequency/)

🟡 **Medium** — learn variations
- [ ] [LC 347 · Top K Frequent Elements](https://leetcode.com/problems/top-k-frequent-elements/)
- [ ] [LC 451 · Sort Characters By Frequency](https://leetcode.com/problems/sort-characters-by-frequency/)
- [ ] [LC 692 · Top K Frequent Words](https://leetcode.com/problems/top-k-frequent-words/)
- [ ] [LC 539 · Minimum Time Difference](https://leetcode.com/problems/minimum-time-difference/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 164 · Maximum Gap](https://leetcode.com/problems/maximum-gap/)
- [ ] [LC 220 · Contains Duplicate III](https://leetcode.com/problems/contains-duplicate-iii/)


### 29. Dutch National Flag

> **Signal:** Three-way partition with low/mid/high in one pass.

🟢 **Easy** — build familiarity
- [ ] [LC 283 · Move Zeroes](https://leetcode.com/problems/move-zeroes/)
- [ ] [LC 905 · Sort Array By Parity](https://leetcode.com/problems/sort-array-by-parity/)

🟡 **Medium** — learn variations
- [ ] [LC 75 · Sort Colors](https://leetcode.com/problems/sort-colors/)
- [ ] [LC 2161 · Partition Array According to Given Pivot](https://leetcode.com/problems/partition-array-according-to-given-pivot/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 324 · Wiggle Sort II](https://leetcode.com/problems/wiggle-sort-ii/)
- [ ] GFG · Sort a linked list of 0s, 1s and 2s


### 30. Divide and Conquer

> **Signal:** Split, solve halves, combine — combine step is the real work.

🟢 **Easy** — build familiarity
- [ ] [LC 169 · Majority Element](https://leetcode.com/problems/majority-element/)
- [ ] [LC 108 · Convert Sorted Array to Binary Search Tree](https://leetcode.com/problems/convert-sorted-array-to-binary-search-tree/)

🟡 **Medium** — learn variations
- [ ] [LC 50 · Pow(x, n)](https://leetcode.com/problems/powx-n/)
- [ ] [LC 241 · Different Ways to Add Parentheses](https://leetcode.com/problems/different-ways-to-add-parentheses/)
- [ ] [LC 395 · Longest Substring with At Least K Repeating Characters](https://leetcode.com/problems/longest-substring-with-at-least-k-repeating-characters/)
- [ ] [LC 932 · Beautiful Array](https://leetcode.com/problems/beautiful-array/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 23 · Merge k Sorted Lists](https://leetcode.com/problems/merge-k-sorted-lists/)
- [ ] [LC 218 · The Skyline Problem](https://leetcode.com/problems/the-skyline-problem/)


### 31. K-way Merge

> **Signal:** k sorted sources → merge pairwise (divide & conquer) or with a heap.

🟢 **Easy** — build familiarity
- [ ] [LC 88 · Merge Sorted Array](https://leetcode.com/problems/merge-sorted-array/)
- [ ] [LC 21 · Merge Two Sorted Lists](https://leetcode.com/problems/merge-two-sorted-lists/)

🟡 **Medium** — learn variations
- [ ] [LC 264 · Ugly Number II](https://leetcode.com/problems/ugly-number-ii/)
- [ ] [LC 373 · Find K Pairs with Smallest Sums](https://leetcode.com/problems/find-k-pairs-with-smallest-sums/)
- [ ] [LC 378 · Kth Smallest Element in a Sorted Matrix](https://leetcode.com/problems/kth-smallest-element-in-a-sorted-matrix/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 23 · Merge k Sorted Lists](https://leetcode.com/problems/merge-k-sorted-lists/)
- [ ] [LC 632 · Smallest Range Covering Elements from K Lists](https://leetcode.com/problems/smallest-range-covering-elements-from-k-lists/)


### 🧩 Stage 3 mixed test — identify the pattern yourself

No labels. Read each problem, write down the pattern *before* opening the key.

1. [ ] [LC 1329 · Sort the Matrix Diagonally](https://leetcode.com/problems/sort-the-matrix-diagonally/)
2. [ ] [LC 1424 · Diagonal Traverse II](https://leetcode.com/problems/diagonal-traverse-ii/)
3. [ ] [LC 2343 · Query Kth Smallest Trimmed Number](https://leetcode.com/problems/query-kth-smallest-trimmed-number/)
4. [ ] [LC 1508 · Range Sum of Sorted Subarray Sums](https://leetcode.com/problems/range-sum-of-sorted-subarray-sums/)
5. [ ] [LC 2948 · Make Lexicographically Smallest Array by Swapping Elements](https://leetcode.com/problems/make-lexicographically-smallest-array-by-swapping-elements/)
6. [ ] [LC 1846 · Maximum Element After Decreasing and Rearranging](https://leetcode.com/problems/maximum-element-after-decreasing-and-rearranging/)
7. [ ] [LC 2512 · Reward Top K Students](https://leetcode.com/problems/reward-top-k-students/)
8. [ ] [LC 1387 · Sort Integers by The Power Value](https://leetcode.com/problems/sort-integers-by-the-power-value/)

<details><summary>Answer key</summary>

1. **Sort the Matrix Diagonally** → Counting sort / bucket per diagonal
2. **Diagonal Traverse II** → Bucket by i+j
3. **Query Kth Smallest Trimmed Number** → Radix / stable sort
4. **Range Sum of Sorted Subarray Sums** → K-way merge with heap (or binary search on answer)
5. **Make Lexicographically Smallest Array by Swapping Elements** → Sorting + grouping
6. **Maximum Element After Decreasing and Rearranging** → Counting sort / greedy
7. **Reward Top K Students** → Sorting with custom comparator / top-k
8. **Sort Integers by The Power Value** → Sorting with memoised key

</details>


---

## Stage 4 — Recursion and backtracking


### 32. Recursion Fundamentals

> **Signal:** Trust the function: define it, write the base case, reduce the input.

🟢 **Easy** — build familiarity
- [ ] [LC 509 · Fibonacci Number](https://leetcode.com/problems/fibonacci-number/)
- [ ] [LC 231 · Power of Two](https://leetcode.com/problems/power-of-two/)
- [ ] [LC 344 · Reverse String](https://leetcode.com/problems/reverse-string/)

🟡 **Medium** — learn variations
- [ ] [LC 50 · Pow(x, n)](https://leetcode.com/problems/powx-n/)
- [ ] [LC 779 · K-th Symbol in Grammar](https://leetcode.com/problems/k-th-symbol-in-grammar/)
- [ ] [LC 24 · Swap Nodes in Pairs](https://leetcode.com/problems/swap-nodes-in-pairs/)
- [ ] [LC 1922 · Count Good Numbers](https://leetcode.com/problems/count-good-numbers/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 726 · Number of Atoms](https://leetcode.com/problems/number-of-atoms/)
- [ ] [LC 394 · Decode String](https://leetcode.com/problems/decode-string/)


### 33. Subsets

> **Signal:** Each element: take it or skip it → 2^n states.

🟢 **Easy** — build familiarity
- [ ] [LC 78 · Subsets](https://leetcode.com/problems/subsets/)
- [ ] [LC 1863 · Sum of All Subset XOR Totals](https://leetcode.com/problems/sum-of-all-subset-xor-totals/)

🟡 **Medium** — learn variations
- [ ] [LC 90 · Subsets II](https://leetcode.com/problems/subsets-ii/)
- [ ] [LC 784 · Letter Case Permutation](https://leetcode.com/problems/letter-case-permutation/)
- [ ] [LC 2044 · Count Number of Maximum Bitwise-OR Subsets](https://leetcode.com/problems/count-number-of-maximum-bitwise-or-subsets/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2597 · The Number of Beautiful Subsets](https://leetcode.com/problems/the-number-of-beautiful-subsets/)
- [ ] [LC 1601 · Maximum Number of Achievable Transfer Requests](https://leetcode.com/problems/maximum-number-of-achievable-transfer-requests/)


### 34. Subsequences

> **Signal:** Order-preserving picks; often recursion first, DP later.

🟢 **Easy** — build familiarity
- [ ] [LC 392 · Is Subsequence](https://leetcode.com/problems/is-subsequence/)
- [ ] [LC 1403 · Minimum Subsequence in Non-Increasing Order](https://leetcode.com/problems/minimum-subsequence-in-non-increasing-order/)

🟡 **Medium** — learn variations
- [ ] [LC 491 · Non-decreasing Subsequences](https://leetcode.com/problems/non-decreasing-subsequences/)
- [ ] [LC 1239 · Maximum Length of a Concatenated String with Unique Characters](https://leetcode.com/problems/maximum-length-of-a-concatenated-string-with-unique-characters/)
- [ ] [LC 792 · Number of Matching Subsequences](https://leetcode.com/problems/number-of-matching-subsequences/)
- [ ] [LC 1498 · Number of Subsequences That Satisfy the Given Sum Condition](https://leetcode.com/problems/number-of-subsequences-that-satisfy-the-given-sum-condition/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 940 · Distinct Subsequences II](https://leetcode.com/problems/distinct-subsequences-ii/)
- [ ] [LC 115 · Distinct Subsequences](https://leetcode.com/problems/distinct-subsequences/)


### 35. Permutations

> **Signal:** Every ordering → used[] array or swap-in-place.

🟢 **Easy** — build familiarity
- [ ] [LC 46 · Permutations](https://leetcode.com/problems/permutations/)
- [ ] [LC 1079 · Letter Tile Possibilities](https://leetcode.com/problems/letter-tile-possibilities/)

🟡 **Medium** — learn variations
- [ ] [LC 47 · Permutations II](https://leetcode.com/problems/permutations-ii/)
- [ ] [LC 31 · Next Permutation](https://leetcode.com/problems/next-permutation/)
- [ ] [LC 526 · Beautiful Arrangement](https://leetcode.com/problems/beautiful-arrangement/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 60 · Permutation Sequence](https://leetcode.com/problems/permutation-sequence/)
- [ ] [LC 996 · Number of Squareful Arrays](https://leetcode.com/problems/number-of-squareful-arrays/)


### 36. Combinations

> **Signal:** Choose k with a start index so order doesn't repeat.

🟢 **Easy** — build familiarity
- [ ] [LC 77 · Combinations](https://leetcode.com/problems/combinations/)
- [ ] [LC 17 · Letter Combinations of a Phone Number](https://leetcode.com/problems/letter-combinations-of-a-phone-number/)

🟡 **Medium** — learn variations
- [ ] [LC 22 · Generate Parentheses](https://leetcode.com/problems/generate-parentheses/)
- [ ] [LC 216 · Combination Sum III](https://leetcode.com/problems/combination-sum-iii/)
- [ ] [LC 1286 · Iterator for Combination](https://leetcode.com/problems/iterator-for-combination/)
- [ ] [LC 1415 · The k-th Lexicographical String of All Happy Strings of Length n](https://leetcode.com/problems/the-k-th-lexicographical-string-of-all-happy-strings-of-length-n/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1641 · Count Sorted Vowel Strings](https://leetcode.com/problems/count-sorted-vowel-strings/)
- [ ] [LC 254 · Factor Combinations](https://leetcode.com/problems/factor-combinations/)


### 37. Combination Sum

> **Signal:** Pick with/without reuse to hit a target.

🟢 **Easy** — build familiarity
- [ ] [LC 39 · Combination Sum](https://leetcode.com/problems/combination-sum/)

🟡 **Medium** — learn variations
- [ ] [LC 40 · Combination Sum II](https://leetcode.com/problems/combination-sum-ii/)
- [ ] [LC 216 · Combination Sum III](https://leetcode.com/problems/combination-sum-iii/)
- [ ] [LC 377 · Combination Sum IV](https://leetcode.com/problems/combination-sum-iv/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 473 · Matchsticks to Square](https://leetcode.com/problems/matchsticks-to-square/)
- [ ] [LC 698 · Partition to K Equal Sum Subsets](https://leetcode.com/problems/partition-to-k-equal-sum-subsets/)


### 38. Backtracking with Constraints

> **Signal:** Place, check validity, recurse, undo.

🟢 **Easy** — build familiarity
- [ ] [LC 257 · Binary Tree Paths](https://leetcode.com/problems/binary-tree-paths/)
- [ ] [LC 401 · Binary Watch](https://leetcode.com/problems/binary-watch/)

🟡 **Medium** — learn variations
- [ ] [LC 79 · Word Search](https://leetcode.com/problems/word-search/)
- [ ] [LC 131 · Palindrome Partitioning](https://leetcode.com/problems/palindrome-partitioning/)
- [ ] [LC 93 · Restore IP Addresses](https://leetcode.com/problems/restore-ip-addresses/)
- [ ] [LC 1219 · Path with Maximum Gold](https://leetcode.com/problems/path-with-maximum-gold/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 51 · N-Queens](https://leetcode.com/problems/n-queens/)
- [ ] [LC 37 · Sudoku Solver](https://leetcode.com/problems/sudoku-solver/)
- [ ] [LC 212 · Word Search II](https://leetcode.com/problems/word-search-ii/)
- [ ] [LC 980 · Unique Paths III](https://leetcode.com/problems/unique-paths-iii/)
- [ ] [LC 301 · Remove Invalid Parentheses](https://leetcode.com/problems/remove-invalid-parentheses/)


### 39. Pruning

> **Signal:** Cut branches early: sort + break, bound checks, skip symmetric states.

🟢 **Easy** — build familiarity
- [ ] [LC 216 · Combination Sum III](https://leetcode.com/problems/combination-sum-iii/)
- [ ] [LC 52 · N-Queens II](https://leetcode.com/problems/n-queens-ii/)

🟡 **Medium** — learn variations
- [ ] [LC 40 · Combination Sum II](https://leetcode.com/problems/combination-sum-ii/)
- [ ] [LC 473 · Matchsticks to Square](https://leetcode.com/problems/matchsticks-to-square/)
- [ ] [LC 2305 · Fair Distribution of Cookies](https://leetcode.com/problems/fair-distribution-of-cookies/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1723 · Find Minimum Time to Finish All Jobs](https://leetcode.com/problems/find-minimum-time-to-finish-all-jobs/)
- [ ] [LC 282 · Expression Add Operators](https://leetcode.com/problems/expression-add-operators/)
- [ ] [LC 691 · Stickers to Spell Word](https://leetcode.com/problems/stickers-to-spell-word/)


### 🧩 Stage 4 mixed test — identify the pattern yourself

No labels. Read each problem, write down the pattern *before* opening the key.

1. [ ] [LC 2850 · Minimum Moves to Spread Stones Over Grid](https://leetcode.com/problems/minimum-moves-to-spread-stones-over-grid/)
2. [ ] [LC 2397 · Maximum Rows Covered by Columns](https://leetcode.com/problems/maximum-rows-covered-by-columns/)
3. [ ] [LC 1255 · Maximum Score Words Formed by Letters](https://leetcode.com/problems/maximum-score-words-formed-by-letters/)
4. [ ] [LC 1593 · Split a String Into the Max Number of Unique Substrings](https://leetcode.com/problems/split-a-string-into-the-max-number-of-unique-substrings/)
5. [ ] [LC 1980 · Find Unique Binary String](https://leetcode.com/problems/find-unique-binary-string/)
6. [ ] [LC 89 · Gray Code](https://leetcode.com/problems/gray-code/)
7. [ ] [LC 2698 · Find the Punishment Number of an Integer](https://leetcode.com/problems/find-the-punishment-number-of-an-integer/)
8. [ ] [LC 2178 · Maximum Split of Positive Even Integers](https://leetcode.com/problems/maximum-split-of-positive-even-integers/)

<details><summary>Answer key</summary>

1. **Minimum Moves to Spread Stones Over Grid** → Permutations (backtracking over assignments)
2. **Maximum Rows Covered by Columns** → Combinations / bitmask subsets
3. **Maximum Score Words Formed by Letters** → Subsets + pruning
4. **Split a String Into the Max Number of Unique Substrings** → Backtracking with constraints
5. **Find Unique Binary String** → Backtracking (or Cantor diagonal trick)
6. **Gray Code** → Recursion (reflect and prefix)
7. **Find the Punishment Number of an Integer** → Backtracking partitions
8. **Maximum Split of Positive Even Integers** → Greedy — looks like backtracking, isn't (trap)

</details>


---

## Stage 5 — Trees and BST


### 40. Binary Tree Fundamentals

> **Signal:** Recursion on left + right; the answer for a node from its children.

🟢 **Easy** — build familiarity
- [ ] [LC 104 · Maximum Depth of Binary Tree](https://leetcode.com/problems/maximum-depth-of-binary-tree/)
- [ ] [LC 100 · Same Tree](https://leetcode.com/problems/same-tree/)
- [ ] [LC 226 · Invert Binary Tree](https://leetcode.com/problems/invert-binary-tree/)
- [ ] [LC 101 · Symmetric Tree](https://leetcode.com/problems/symmetric-tree/)

🟡 **Medium** — learn variations
- [ ] [LC 572 · Subtree of Another Tree](https://leetcode.com/problems/subtree-of-another-tree/)
- [ ] [LC 222 · Count Complete Tree Nodes](https://leetcode.com/problems/count-complete-tree-nodes/)
- [ ] [LC 116 · Populating Next Right Pointers in Each Node](https://leetcode.com/problems/populating-next-right-pointers-in-each-node/)
- [ ] [LC 114 · Flatten Binary Tree to Linked List](https://leetcode.com/problems/flatten-binary-tree-to-linked-list/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 297 · Serialize and Deserialize Binary Tree](https://leetcode.com/problems/serialize-and-deserialize-binary-tree/)
- [ ] [LC 968 · Binary Tree Cameras](https://leetcode.com/problems/binary-tree-cameras/)


### 41. Preorder Traversal

> **Signal:** Process node before children — copy, serialize, top-down info.

🟢 **Easy** — build familiarity
- [ ] [LC 144 · Binary Tree Preorder Traversal](https://leetcode.com/problems/binary-tree-preorder-traversal/)
- [ ] [LC 589 · N-ary Tree Preorder Traversal](https://leetcode.com/problems/n-ary-tree-preorder-traversal/)
- [ ] [LC 257 · Binary Tree Paths](https://leetcode.com/problems/binary-tree-paths/)

🟡 **Medium** — learn variations
- [ ] [LC 1008 · Construct Binary Search Tree from Preorder Traversal](https://leetcode.com/problems/construct-binary-search-tree-from-preorder-traversal/)
- [ ] [LC 331 · Verify Preorder Serialization of a Binary Tree](https://leetcode.com/problems/verify-preorder-serialization-of-a-binary-tree/)
- [ ] [LC 114 · Flatten Binary Tree to Linked List](https://leetcode.com/problems/flatten-binary-tree-to-linked-list/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1028 · Recover a Tree From Preorder Traversal](https://leetcode.com/problems/recover-a-tree-from-preorder-traversal/)
- [ ] [LC 297 · Serialize and Deserialize Binary Tree](https://leetcode.com/problems/serialize-and-deserialize-binary-tree/)


### 42. Inorder Traversal

> **Signal:** BST in sorted order — "prev" node comparisons.

🟢 **Easy** — build familiarity
- [ ] [LC 94 · Binary Tree Inorder Traversal](https://leetcode.com/problems/binary-tree-inorder-traversal/)
- [ ] [LC 530 · Minimum Absolute Difference in BST](https://leetcode.com/problems/minimum-absolute-difference-in-bst/)
- [ ] [LC 501 · Find Mode in Binary Search Tree](https://leetcode.com/problems/find-mode-in-binary-search-tree/)

🟡 **Medium** — learn variations
- [ ] [LC 98 · Validate Binary Search Tree](https://leetcode.com/problems/validate-binary-search-tree/)
- [ ] [LC 230 · Kth Smallest Element in a BST](https://leetcode.com/problems/kth-smallest-element-in-a-bst/)
- [ ] [LC 173 · Binary Search Tree Iterator](https://leetcode.com/problems/binary-search-tree-iterator/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 99 · Recover Binary Search Tree](https://leetcode.com/problems/recover-binary-search-tree/)


### 43. Postorder Traversal

> **Signal:** Children first, then node — bottom-up aggregation.

🟢 **Easy** — build familiarity
- [ ] [LC 145 · Binary Tree Postorder Traversal](https://leetcode.com/problems/binary-tree-postorder-traversal/)
- [ ] [LC 590 · N-ary Tree Postorder Traversal](https://leetcode.com/problems/n-ary-tree-postorder-traversal/)
- [ ] [LC 110 · Balanced Binary Tree](https://leetcode.com/problems/balanced-binary-tree/)

🟡 **Medium** — learn variations
- [ ] [LC 1110 · Delete Nodes And Return Forest](https://leetcode.com/problems/delete-nodes-and-return-forest/)
- [ ] [LC 652 · Find Duplicate Subtrees](https://leetcode.com/problems/find-duplicate-subtrees/)
- [ ] [LC 979 · Distribute Coins in Binary Tree](https://leetcode.com/problems/distribute-coins-in-binary-tree/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 124 · Binary Tree Maximum Path Sum](https://leetcode.com/problems/binary-tree-maximum-path-sum/)
- [ ] [LC 968 · Binary Tree Cameras](https://leetcode.com/problems/binary-tree-cameras/)


### 44. Level Order Traversal

> **Signal:** BFS by level with queue size snapshot.

🟢 **Easy** — build familiarity
- [ ] [LC 102 · Binary Tree Level Order Traversal](https://leetcode.com/problems/binary-tree-level-order-traversal/)
- [ ] [LC 637 · Average of Levels in Binary Tree](https://leetcode.com/problems/average-of-levels-in-binary-tree/)
- [ ] [LC 993 · Cousins in Binary Tree](https://leetcode.com/problems/cousins-in-binary-tree/)

🟡 **Medium** — learn variations
- [ ] [LC 103 · Binary Tree Zigzag Level Order Traversal](https://leetcode.com/problems/binary-tree-zigzag-level-order-traversal/)
- [ ] [LC 199 · Binary Tree Right Side View](https://leetcode.com/problems/binary-tree-right-side-view/)
- [ ] [LC 662 · Maximum Width of Binary Tree](https://leetcode.com/problems/maximum-width-of-binary-tree/)
- [ ] [LC 863 · All Nodes Distance K in Binary Tree](https://leetcode.com/problems/all-nodes-distance-k-in-binary-tree/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 987 · Vertical Order Traversal of a Binary Tree](https://leetcode.com/problems/vertical-order-traversal-of-a-binary-tree/)
- [ ] [LC 2471 · Minimum Number of Operations to Sort a Binary Tree by Level](https://leetcode.com/problems/minimum-number-of-operations-to-sort-a-binary-tree-by-level/)


### 45. Tree Height and Depth

> **Signal:** Height is bottom-up, depth is top-down.

🟢 **Easy** — build familiarity
- [ ] [LC 104 · Maximum Depth of Binary Tree](https://leetcode.com/problems/maximum-depth-of-binary-tree/)
- [ ] [LC 111 · Minimum Depth of Binary Tree](https://leetcode.com/problems/minimum-depth-of-binary-tree/)
- [ ] [LC 559 · Maximum Depth of N-ary Tree](https://leetcode.com/problems/maximum-depth-of-n-ary-tree/)

🟡 **Medium** — learn variations
- [ ] [LC 1302 · Deepest Leaves Sum](https://leetcode.com/problems/deepest-leaves-sum/)
- [ ] [LC 865 · Smallest Subtree with all the Deepest Nodes](https://leetcode.com/problems/smallest-subtree-with-all-the-deepest-nodes/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2458 · Height of Binary Tree After Subtree Removal Queries](https://leetcode.com/problems/height-of-binary-tree-after-subtree-removal-queries/)


### 46. Diameter and Balanced Trees

> **Signal:** Return height, update a global answer with left+right.

🟢 **Easy** — build familiarity
- [ ] [LC 543 · Diameter of Binary Tree](https://leetcode.com/problems/diameter-of-binary-tree/)
- [ ] [LC 110 · Balanced Binary Tree](https://leetcode.com/problems/balanced-binary-tree/)

🟡 **Medium** — learn variations
- [ ] [LC 687 · Longest Univalue Path](https://leetcode.com/problems/longest-univalue-path/)
- [ ] [LC 1372 · Longest ZigZag Path in a Binary Tree](https://leetcode.com/problems/longest-zigzag-path-in-a-binary-tree/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 124 · Binary Tree Maximum Path Sum](https://leetcode.com/problems/binary-tree-maximum-path-sum/)
- [ ] [LC 2246 · Longest Path With Different Adjacent Characters](https://leetcode.com/problems/longest-path-with-different-adjacent-characters/)


### 47. Path Sum Problems

> **Signal:** Carry a running sum down; prefix-sum map for any-start paths.

🟢 **Easy** — build familiarity
- [ ] [LC 112 · Path Sum](https://leetcode.com/problems/path-sum/)
- [ ] [LC 1022 · Sum of Root To Leaf Binary Numbers](https://leetcode.com/problems/sum-of-root-to-leaf-binary-numbers/)

🟡 **Medium** — learn variations
- [ ] [LC 113 · Path Sum II](https://leetcode.com/problems/path-sum-ii/)
- [ ] [LC 437 · Path Sum III](https://leetcode.com/problems/path-sum-iii/)
- [ ] [LC 129 · Sum Root to Leaf Numbers](https://leetcode.com/problems/sum-root-to-leaf-numbers/)
- [ ] [LC 1448 · Count Good Nodes in Binary Tree](https://leetcode.com/problems/count-good-nodes-in-binary-tree/)
- [ ] [LC 1457 · Pseudo-Palindromic Paths in a Binary Tree](https://leetcode.com/problems/pseudo-palindromic-paths-in-a-binary-tree/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 124 · Binary Tree Maximum Path Sum](https://leetcode.com/problems/binary-tree-maximum-path-sum/)


### 48. Lowest Common Ancestor

> **Signal:** Where two nodes' paths split; BST uses value ranges.

🟢 **Easy** — build familiarity
- [ ] [LC 235 · Lowest Common Ancestor of a Binary Search Tree](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-search-tree/)

🟡 **Medium** — learn variations
- [ ] [LC 236 · Lowest Common Ancestor of a Binary Tree](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/)
- [ ] [LC 1123 · Lowest Common Ancestor of Deepest Leaves](https://leetcode.com/problems/lowest-common-ancestor-of-deepest-leaves/)
- [ ] [LC 2096 · Step-By-Step Directions From a Binary Tree Node to Another](https://leetcode.com/problems/step-by-step-directions-from-a-binary-tree-node-to-another/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1483 · Kth Ancestor of a Tree Node](https://leetcode.com/problems/kth-ancestor-of-a-tree-node/)
- [ ] [LC 2846 · Minimum Edge Weight Equilibrium Queries in a Tree](https://leetcode.com/problems/minimum-edge-weight-equilibrium-queries-in-a-tree/)


### 49. Tree Construction

> **Signal:** Build from traversals: root from pre/post, split by inorder index.

🟢 **Easy** — build familiarity
- [ ] [LC 108 · Convert Sorted Array to Binary Search Tree](https://leetcode.com/problems/convert-sorted-array-to-binary-search-tree/)
- [ ] [LC 606 · Construct String from Binary Tree](https://leetcode.com/problems/construct-string-from-binary-tree/)

🟡 **Medium** — learn variations
- [ ] [LC 105 · Construct Binary Tree from Preorder and Inorder Traversal](https://leetcode.com/problems/construct-binary-tree-from-preorder-and-inorder-traversal/)
- [ ] [LC 106 · Construct Binary Tree from Inorder and Postorder Traversal](https://leetcode.com/problems/construct-binary-tree-from-inorder-and-postorder-traversal/)
- [ ] [LC 889 · Construct Binary Tree from Preorder and Postorder Traversal](https://leetcode.com/problems/construct-binary-tree-from-preorder-and-postorder-traversal/)
- [ ] [LC 654 · Maximum Binary Tree](https://leetcode.com/problems/maximum-binary-tree/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 95 · Unique Binary Search Trees II](https://leetcode.com/problems/unique-binary-search-trees-ii/)
- [ ] [LC 1028 · Recover a Tree From Preorder Traversal](https://leetcode.com/problems/recover-a-tree-from-preorder-traversal/)


### 50. BST Operations

> **Signal:** Use the ordering to go one way only — O(h).

🟢 **Easy** — build familiarity
- [ ] [LC 700 · Search in a Binary Search Tree](https://leetcode.com/problems/search-in-a-binary-search-tree/)
- [ ] [LC 653 · Two Sum IV - Input is a BST](https://leetcode.com/problems/two-sum-iv-input-is-a-bst/)

🟡 **Medium** — learn variations
- [ ] [LC 701 · Insert into a Binary Search Tree](https://leetcode.com/problems/insert-into-a-binary-search-tree/)
- [ ] [LC 450 · Delete Node in a BST](https://leetcode.com/problems/delete-node-in-a-bst/)
- [ ] [LC 669 · Trim a Binary Search Tree](https://leetcode.com/problems/trim-a-binary-search-tree/)
- [ ] [LC 538 · Convert BST to Greater Tree](https://leetcode.com/problems/convert-bst-to-greater-tree/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1373 · Maximum Sum BST in Binary Tree](https://leetcode.com/problems/maximum-sum-bst-in-binary-tree/)


### 51. Trie

> **Signal:** Prefix queries over many strings, or bitwise trie for max XOR.

🟢 **Easy** — build familiarity
- [ ] [LC 14 · Longest Common Prefix](https://leetcode.com/problems/longest-common-prefix/)
- [ ] [LC 720 · Longest Word in Dictionary](https://leetcode.com/problems/longest-word-in-dictionary/)

🟡 **Medium** — learn variations
- [ ] [LC 208 · Implement Trie (Prefix Tree)](https://leetcode.com/problems/implement-trie-prefix-tree/)
- [ ] [LC 211 · Design Add and Search Words Data Structure](https://leetcode.com/problems/design-add-and-search-words-data-structure/)
- [ ] [LC 1268 · Search Suggestions System](https://leetcode.com/problems/search-suggestions-system/)
- [ ] [LC 648 · Replace Words](https://leetcode.com/problems/replace-words/)
- [ ] [LC 421 · Maximum XOR of Two Numbers in an Array](https://leetcode.com/problems/maximum-xor-of-two-numbers-in-an-array/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 212 · Word Search II](https://leetcode.com/problems/word-search-ii/)
- [ ] [LC 336 · Palindrome Pairs](https://leetcode.com/problems/palindrome-pairs/)
- [ ] [LC 1707 · Maximum XOR With an Element From Array](https://leetcode.com/problems/maximum-xor-with-an-element-from-array/)


### 🧩 Stage 5 mixed test — identify the pattern yourself

No labels. Read each problem, write down the pattern *before* opening the key.

1. [ ] [LC 1161 · Maximum Level Sum of a Binary Tree](https://leetcode.com/problems/maximum-level-sum-of-a-binary-tree/)
2. [ ] [LC 951 · Flip Equivalent Binary Trees](https://leetcode.com/problems/flip-equivalent-binary-trees/)
3. [ ] [LC 1339 · Maximum Product of Splitted Binary Tree](https://leetcode.com/problems/maximum-product-of-splitted-binary-tree/)
4. [ ] [LC 2385 · Amount of Time for Binary Tree to Be Infected](https://leetcode.com/problems/amount-of-time-for-binary-tree-to-be-infected/)
5. [ ] [LC 1305 · All Elements in Two Binary Search Trees](https://leetcode.com/problems/all-elements-in-two-binary-search-trees/)
6. [ ] [LC 1609 · Even Odd Tree](https://leetcode.com/problems/even-odd-tree/)
7. [ ] [LC 1530 · Number of Good Leaf Nodes Pairs](https://leetcode.com/problems/number-of-good-leaf-nodes-pairs/)
8. [ ] [LC 2416 · Sum of Prefix Scores of Strings](https://leetcode.com/problems/sum-of-prefix-scores-of-strings/)
9. [ ] [LC 1026 · Maximum Difference Between Node and Ancestor](https://leetcode.com/problems/maximum-difference-between-node-and-ancestor/)
10. [ ] [LC 1382 · Balance a Binary Search Tree](https://leetcode.com/problems/balance-a-binary-search-tree/)

<details><summary>Answer key</summary>

1. **Maximum Level Sum of a Binary Tree** → Level order traversal
2. **Flip Equivalent Binary Trees** → Binary tree recursion
3. **Maximum Product of Splitted Binary Tree** → Postorder (subtree sums)
4. **Amount of Time for Binary Tree to Be Infected** → Tree → graph + BFS
5. **All Elements in Two Binary Search Trees** → Inorder + merge
6. **Even Odd Tree** → Level order traversal
7. **Number of Good Leaf Nodes Pairs** → Postorder returning distance arrays
8. **Sum of Prefix Scores of Strings** → Trie with counts
9. **Maximum Difference Between Node and Ancestor** → Path DFS carrying min/max
10. **Balance a Binary Search Tree** → Inorder + tree construction

</details>


---

## Stage 6 — Heaps and intervals


### 52. Min Heap and Max Heap

> **Signal:** Repeatedly need the current smallest/largest.

🟢 **Easy** — build familiarity
- [ ] [LC 1046 · Last Stone Weight](https://leetcode.com/problems/last-stone-weight/)
- [ ] [LC 703 · Kth Largest Element in a Stream](https://leetcode.com/problems/kth-largest-element-in-a-stream/)
- [ ] [LC 2558 · Take Gifts From the Richest Pile](https://leetcode.com/problems/take-gifts-from-the-richest-pile/)

🟡 **Medium** — learn variations
- [ ] [LC 215 · Kth Largest Element in an Array](https://leetcode.com/problems/kth-largest-element-in-an-array/)
- [ ] [LC 1845 · Seat Reservation Manager](https://leetcode.com/problems/seat-reservation-manager/)
- [ ] [LC 2336 · Smallest Number in Infinite Set](https://leetcode.com/problems/smallest-number-in-infinite-set/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 871 · Minimum Number of Refueling Stops](https://leetcode.com/problems/minimum-number-of-refueling-stops/)
- [ ] [LC 1642 · Furthest Building You Can Reach](https://leetcode.com/problems/furthest-building-you-can-reach/)


### 53. Top K Elements

> **Signal:** Heap of size k (min-heap for top-k largest).

🟢 **Easy** — build familiarity
- [ ] [LC 1337 · The K Weakest Rows in a Matrix](https://leetcode.com/problems/the-k-weakest-rows-in-a-matrix/)
- [ ] [LC 2099 · Find Subsequence of Length K With the Largest Sum](https://leetcode.com/problems/find-subsequence-of-length-k-with-the-largest-sum/)

🟡 **Medium** — learn variations
- [ ] [LC 347 · Top K Frequent Elements](https://leetcode.com/problems/top-k-frequent-elements/)
- [ ] [LC 692 · Top K Frequent Words](https://leetcode.com/problems/top-k-frequent-words/)
- [ ] [LC 973 · K Closest Points to Origin](https://leetcode.com/problems/k-closest-points-to-origin/)
- [ ] [LC 658 · Find K Closest Elements](https://leetcode.com/problems/find-k-closest-elements/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 857 · Minimum Cost to Hire K Workers](https://leetcode.com/problems/minimum-cost-to-hire-k-workers/)
- [ ] [LC 2542 · Maximum Subsequence Score](https://leetcode.com/problems/maximum-subsequence-score/)
- [ ] [LC 1383 · Maximum Performance of a Team](https://leetcode.com/problems/maximum-performance-of-a-team/)


### 54. Two Heaps

> **Signal:** Split into lower half (max-heap) and upper half (min-heap) — medians, balancing.

🟢 **Easy** — build familiarity
- [ ] [LC 703 · Kth Largest Element in a Stream](https://leetcode.com/problems/kth-largest-element-in-a-stream/)

🟡 **Medium** — learn variations
- [ ] [LC 295 · Find Median from Data Stream](https://leetcode.com/problems/find-median-from-data-stream/)
- [ ] [LC 1882 · Process Tasks Using Servers](https://leetcode.com/problems/process-tasks-using-servers/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 480 · Sliding Window Median](https://leetcode.com/problems/sliding-window-median/)
- [ ] [LC 502 · IPO](https://leetcode.com/problems/ipo/)
- [ ] [LC 2102 · Sequentially Ordinal Rank Tracker](https://leetcode.com/problems/sequentially-ordinal-rank-tracker/)


### 55. K-way Merge (heap)

> **Signal:** Revisit #31 — this time always with a heap of k heads.

🟢 **Easy** — build familiarity
- [ ] [LC 21 · Merge Two Sorted Lists](https://leetcode.com/problems/merge-two-sorted-lists/)
- [ ] [LC 23 · Merge k Sorted Lists](https://leetcode.com/problems/merge-k-sorted-lists/)

🟡 **Medium** — learn variations
- [ ] [LC 373 · Find K Pairs with Smallest Sums](https://leetcode.com/problems/find-k-pairs-with-smallest-sums/)
- [ ] [LC 378 · Kth Smallest Element in a Sorted Matrix](https://leetcode.com/problems/kth-smallest-element-in-a-sorted-matrix/)
- [ ] [LC 313 · Super Ugly Number](https://leetcode.com/problems/super-ugly-number/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 786 · K-th Smallest Prime Fraction](https://leetcode.com/problems/k-th-smallest-prime-fraction/)
- [ ] [LC 1439 · Find the Kth Smallest Sum of a Matrix With Sorted Rows](https://leetcode.com/problems/find-the-kth-smallest-sum-of-a-matrix-with-sorted-rows/)
- [ ] [LC 632 · Smallest Range Covering Elements from K Lists](https://leetcode.com/problems/smallest-range-covering-elements-from-k-lists/)


### 56. Merge Intervals

> **Signal:** Sort by start, extend the last interval or start a new one.

🟢 **Easy** — build familiarity
- [ ] [LC 228 · Summary Ranges](https://leetcode.com/problems/summary-ranges/)
- [ ] [LC 495 · Teemo Attacking](https://leetcode.com/problems/teemo-attacking/)

🟡 **Medium** — learn variations
- [ ] [LC 56 · Merge Intervals](https://leetcode.com/problems/merge-intervals/)
- [ ] [LC 1288 · Remove Covered Intervals](https://leetcode.com/problems/remove-covered-intervals/)
- [ ] [LC 986 · Interval List Intersections](https://leetcode.com/problems/interval-list-intersections/)
- [ ] [LC 763 · Partition Labels](https://leetcode.com/problems/partition-labels/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 352 · Data Stream as Disjoint Intervals](https://leetcode.com/problems/data-stream-as-disjoint-intervals/)
- [ ] [LC 759 · Employee Free Time](https://leetcode.com/problems/employee-free-time/)


### 57. Insert Intervals

> **Signal:** Intervals already sorted: copy before, merge overlaps, copy after.

🟢 **Easy** — build familiarity
- [ ] [LC 228 · Summary Ranges](https://leetcode.com/problems/summary-ranges/)

🟡 **Medium** — learn variations
- [ ] [LC 57 · Insert Interval](https://leetcode.com/problems/insert-interval/)
- [ ] [LC 1272 · Remove Interval](https://leetcode.com/problems/remove-interval/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 715 · Range Module](https://leetcode.com/problems/range-module/)
- [ ] [LC 2276 · Count Integers in Intervals](https://leetcode.com/problems/count-integers-in-intervals/)


### 58. Overlapping Intervals

> **Signal:** Sort by end, count/remove overlaps greedily.

🟢 **Easy** — build familiarity
- [ ] [LC 2446 · Determine if Two Events Have Conflict](https://leetcode.com/problems/determine-if-two-events-have-conflict/)
- [ ] [LC 1854 · Maximum Population Year](https://leetcode.com/problems/maximum-population-year/)

🟡 **Medium** — learn variations
- [ ] [LC 435 · Non-overlapping Intervals](https://leetcode.com/problems/non-overlapping-intervals/)
- [ ] [LC 452 · Minimum Number of Arrows to Burst Balloons](https://leetcode.com/problems/minimum-number-of-arrows-to-burst-balloons/)
- [ ] [LC 646 · Maximum Length of Pair Chain](https://leetcode.com/problems/maximum-length-of-pair-chain/)
- [ ] [LC 729 · My Calendar I](https://leetcode.com/problems/my-calendar-i/)
- [ ] [LC 731 · My Calendar II](https://leetcode.com/problems/my-calendar-ii/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 732 · My Calendar III](https://leetcode.com/problems/my-calendar-iii/)
- [ ] [LC 1851 · Minimum Interval to Include Each Query](https://leetcode.com/problems/minimum-interval-to-include-each-query/)


### 59. Meeting Rooms

> **Signal:** Concurrent intervals → sort starts + min-heap of ends (or sweep).

🟢 **Easy** — build familiarity
- [ ] [LC 252 · Meeting Rooms](https://leetcode.com/problems/meeting-rooms/)
- [ ] [LC 2446 · Determine if Two Events Have Conflict](https://leetcode.com/problems/determine-if-two-events-have-conflict/)

🟡 **Medium** — learn variations
- [ ] [LC 253 · Meeting Rooms II](https://leetcode.com/problems/meeting-rooms-ii/)
- [ ] [LC 2406 · Divide Intervals Into Minimum Number of Groups](https://leetcode.com/problems/divide-intervals-into-minimum-number-of-groups/)
- [ ] [LC 1094 · Car Pooling](https://leetcode.com/problems/car-pooling/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2402 · Meeting Rooms III](https://leetcode.com/problems/meeting-rooms-iii/)
- [ ] [LC 1353 · Maximum Number of Events That Can Be Attended](https://leetcode.com/problems/maximum-number-of-events-that-can-be-attended/)


### 60. LRU Cache

> **Signal:** HashMap + doubly linked list, O(1) get/put.

🟢 **Easy** — build familiarity
- [ ] [LC 706 · Design HashMap](https://leetcode.com/problems/design-hashmap/)
- [ ] [LC 705 · Design HashSet](https://leetcode.com/problems/design-hashset/)

🟡 **Medium** — learn variations
- [ ] [LC 146 · LRU Cache](https://leetcode.com/problems/lru-cache/)
- [ ] [LC 1472 · Design Browser History](https://leetcode.com/problems/design-browser-history/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 460 · LFU Cache](https://leetcode.com/problems/lfu-cache/)
- [ ] [LC 432 · All O`one Data Structure](https://leetcode.com/problems/all-oone-data-structure/)


### 61. LFU Cache

> **Signal:** Frequency buckets of LRU lists + minFreq pointer.

🟢 **Easy** — build familiarity
- [ ] [LC 146 · LRU Cache](https://leetcode.com/problems/lru-cache/)

🟡 **Medium** — learn variations
- [ ] [LC 895 · Maximum Frequency Stack](https://leetcode.com/problems/maximum-frequency-stack/)
- [ ] [LC 1146 · Snapshot Array](https://leetcode.com/problems/snapshot-array/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 460 · LFU Cache](https://leetcode.com/problems/lfu-cache/)
- [ ] [LC 432 · All O`one Data Structure](https://leetcode.com/problems/all-oone-data-structure/)


### 62. Min Stack

> **Signal:** Augment each stack entry with extra info (current min, count…).

🟢 **Easy** — build familiarity
- [ ] [LC 155 · Min Stack](https://leetcode.com/problems/min-stack/)
- [ ] [LC 232 · Implement Queue using Stacks](https://leetcode.com/problems/implement-queue-using-stacks/)

🟡 **Medium** — learn variations
- [ ] [LC 1381 · Design a Stack With Increment Operation](https://leetcode.com/problems/design-a-stack-with-increment-operation/)
- [ ] [LC 901 · Online Stock Span](https://leetcode.com/problems/online-stock-span/)
- [ ] [LC 716 · Max Stack](https://leetcode.com/problems/max-stack/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 895 · Maximum Frequency Stack](https://leetcode.com/problems/maximum-frequency-stack/)


### 63. Time-Based Key-Value Store

> **Signal:** Map of key → sorted (time, value) list + binary search.

🟢 **Easy** — build familiarity
- [ ] [LC 359 · Logger Rate Limiter](https://leetcode.com/problems/logger-rate-limiter/)
- [ ] [LC 2526 · Find Consecutive Integers from a Data Stream](https://leetcode.com/problems/find-consecutive-integers-from-a-data-stream/)

🟡 **Medium** — learn variations
- [ ] [LC 981 · Time Based Key-Value Store](https://leetcode.com/problems/time-based-key-value-store/)
- [ ] [LC 1146 · Snapshot Array](https://leetcode.com/problems/snapshot-array/)
- [ ] [LC 2034 · Stock Price Fluctuation](https://leetcode.com/problems/stock-price-fluctuation/)
- [ ] [LC 2353 · Design a Food Rating System](https://leetcode.com/problems/design-a-food-rating-system/)
- [ ] [LC 362 · Design Hit Counter](https://leetcode.com/problems/design-hit-counter/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1825 · Finding MK Average](https://leetcode.com/problems/finding-mk-average/)
- [ ] [LC 1348 · Tweet Counts Per Frequency](https://leetcode.com/problems/tweet-counts-per-frequency/)


### 🧩 Stage 6 mixed test — identify the pattern yourself

No labels. Read each problem, write down the pattern *before* opening the key.

1. [ ] [LC 2462 · Total Cost to Hire K Workers](https://leetcode.com/problems/total-cost-to-hire-k-workers/)
2. [ ] [LC 2593 · Find Score of an Array After Marking All Elements](https://leetcode.com/problems/find-score-of-an-array-after-marking-all-elements/)
3. [ ] [LC 2054 · Two Best Non-Overlapping Events](https://leetcode.com/problems/two-best-non-overlapping-events/)
4. [ ] [LC 1942 · The Number of the Smallest Unoccupied Chair](https://leetcode.com/problems/the-number-of-the-smallest-unoccupied-chair/)
5. [ ] [LC 1488 · Avoid Flood in The City](https://leetcode.com/problems/avoid-flood-in-the-city/)
6. [ ] [LC 1606 · Find Servers That Handled Most Number of Requests](https://leetcode.com/problems/find-servers-that-handled-most-number-of-requests/)
7. [ ] [LC 1797 · Design Authentication Manager](https://leetcode.com/problems/design-authentication-manager/)
8. [ ] [LC 2349 · Design a Number Container System](https://leetcode.com/problems/design-a-number-container-system/)
9. [ ] [LC 1792 · Maximum Average Pass Ratio](https://leetcode.com/problems/maximum-average-pass-ratio/)

<details><summary>Answer key</summary>

1. **Total Cost to Hire K Workers** → Two heaps (both ends)
2. **Find Score of an Array After Marking All Elements** → Min heap
3. **Two Best Non-Overlapping Events** → Sort intervals + heap / prefix max
4. **The Number of the Smallest Unoccupied Chair** → Meeting-rooms style heaps
5. **Avoid Flood in The City** → TreeSet / heap of free days
6. **Find Servers That Handled Most Number of Requests** → Heaps + TreeSet
7. **Design Authentication Manager** → Time-based map design
8. **Design a Number Container System** → Map of heaps (lazy deletion)
9. **Maximum Average Pass Ratio** → Max heap by marginal gain

</details>


---

## Stage 7 — Graphs


### 64. Graph Representation

> **Signal:** Edge list → adjacency list; in/out degree tells a lot.

🟢 **Easy** — build familiarity
- [ ] [LC 1791 · Find Center of Star Graph](https://leetcode.com/problems/find-center-of-star-graph/)
- [ ] [LC 997 · Find the Town Judge](https://leetcode.com/problems/find-the-town-judge/)
- [ ] [LC 1971 · Find if Path Exists in Graph](https://leetcode.com/problems/find-if-path-exists-in-graph/)

🟡 **Medium** — learn variations
- [ ] [LC 133 · Clone Graph](https://leetcode.com/problems/clone-graph/)
- [ ] [LC 841 · Keys and Rooms](https://leetcode.com/problems/keys-and-rooms/)
- [ ] [LC 1557 · Minimum Number of Vertices to Reach All Nodes](https://leetcode.com/problems/minimum-number-of-vertices-to-reach-all-nodes/)
- [ ] [LC 399 · Evaluate Division](https://leetcode.com/problems/evaluate-division/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 310 · Minimum Height Trees](https://leetcode.com/problems/minimum-height-trees/)


### 65. DFS

> **Signal:** Explore fully before backtracking — reachability, flood fill, paths.

🟢 **Easy** — build familiarity
- [ ] [LC 733 · Flood Fill](https://leetcode.com/problems/flood-fill/)
- [ ] [LC 463 · Island Perimeter](https://leetcode.com/problems/island-perimeter/)

🟡 **Medium** — learn variations
- [ ] [LC 200 · Number of Islands](https://leetcode.com/problems/number-of-islands/)
- [ ] [LC 695 · Max Area of Island](https://leetcode.com/problems/max-area-of-island/)
- [ ] [LC 130 · Surrounded Regions](https://leetcode.com/problems/surrounded-regions/)
- [ ] [LC 417 · Pacific Atlantic Water Flow](https://leetcode.com/problems/pacific-atlantic-water-flow/)
- [ ] [LC 1306 · Jump Game III](https://leetcode.com/problems/jump-game-iii/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 329 · Longest Increasing Path in a Matrix](https://leetcode.com/problems/longest-increasing-path-in-a-matrix/)
- [ ] [LC 827 · Making A Large Island](https://leetcode.com/problems/making-a-large-island/)


### 66. BFS

> **Signal:** Shortest path in an *unweighted* graph or state space.

🟢 **Easy** — build familiarity
- [ ] [LC 1971 · Find if Path Exists in Graph](https://leetcode.com/problems/find-if-path-exists-in-graph/)
- [ ] [CSES 1193 · Labyrinth](https://cses.fi/problemset/task/1193)

🟡 **Medium** — learn variations
- [ ] [LC 1091 · Shortest Path in Binary Matrix](https://leetcode.com/problems/shortest-path-in-binary-matrix/)
- [ ] [LC 752 · Open the Lock](https://leetcode.com/problems/open-the-lock/)
- [ ] [LC 433 · Minimum Genetic Mutation](https://leetcode.com/problems/minimum-genetic-mutation/)
- [ ] [LC 909 · Snakes and Ladders](https://leetcode.com/problems/snakes-and-ladders/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 127 · Word Ladder](https://leetcode.com/problems/word-ladder/)
- [ ] [LC 815 · Bus Routes](https://leetcode.com/problems/bus-routes/)
- [ ] [LC 1293 · Shortest Path in a Grid with Obstacles Elimination](https://leetcode.com/problems/shortest-path-in-a-grid-with-obstacles-elimination/)
- [ ] [LC 773 · Sliding Puzzle](https://leetcode.com/problems/sliding-puzzle/)


### 67. Connected Components

> **Signal:** Count/size groups via DFS, BFS or Union-Find.

🟢 **Easy** — build familiarity
- [ ] [LC 547 · Number of Provinces](https://leetcode.com/problems/number-of-provinces/)
- [ ] [CSES 1192 · Counting Rooms](https://cses.fi/problemset/task/1192)

🟡 **Medium** — learn variations
- [ ] [LC 1319 · Number of Operations to Make Network Connected](https://leetcode.com/problems/number-of-operations-to-make-network-connected/)
- [ ] [LC 1254 · Number of Closed Islands](https://leetcode.com/problems/number-of-closed-islands/)
- [ ] [LC 1020 · Number of Enclaves](https://leetcode.com/problems/number-of-enclaves/)
- [ ] [LC 2316 · Count Unreachable Pairs of Nodes in an Undirected Graph](https://leetcode.com/problems/count-unreachable-pairs-of-nodes-in-an-undirected-graph/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 947 · Most Stones Removed with Same Row or Column](https://leetcode.com/problems/most-stones-removed-with-same-row-or-column/)
- [ ] [LC 2685 · Count the Number of Complete Components](https://leetcode.com/problems/count-the-number-of-complete-components/)


### 68. Cycle Detection

> **Signal:** Undirected: parent check / UF. Directed: 3-colour DFS or Kahn's leftover.

🟢 **Easy** — build familiarity
- [ ] [LC 141 · Linked List Cycle](https://leetcode.com/problems/linked-list-cycle/)
- [ ] [CSES 1669 · Round Trip](https://cses.fi/problemset/task/1669)

🟡 **Medium** — learn variations
- [ ] [LC 207 · Course Schedule](https://leetcode.com/problems/course-schedule/)
- [ ] [LC 684 · Redundant Connection](https://leetcode.com/problems/redundant-connection/)
- [ ] [LC 802 · Find Eventual Safe States](https://leetcode.com/problems/find-eventual-safe-states/)
- [ ] [LC 1559 · Detect Cycles in 2D Grid](https://leetcode.com/problems/detect-cycles-in-2d-grid/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2360 · Longest Cycle in a Graph](https://leetcode.com/problems/longest-cycle-in-a-graph/)
- [ ] [LC 685 · Redundant Connection II](https://leetcode.com/problems/redundant-connection-ii/)
- [ ] [LC 2127 · Maximum Employees to Be Invited to a Meeting](https://leetcode.com/problems/maximum-employees-to-be-invited-to-a-meeting/)


### 69. Multi-source BFS

> **Signal:** Many starting points at distance 0 — push them all first.

🟢 **Easy** — build familiarity
- [ ] [LC 994 · Rotting Oranges](https://leetcode.com/problems/rotting-oranges/)

🟡 **Medium** — learn variations
- [ ] [LC 542 · 01 Matrix](https://leetcode.com/problems/01-matrix/)
- [ ] [LC 1162 · As Far from Land as Possible](https://leetcode.com/problems/as-far-from-land-as-possible/)
- [ ] [LC 1765 · Map of Highest Peak](https://leetcode.com/problems/map-of-highest-peak/)
- [ ] [LC 286 · Walls and Gates](https://leetcode.com/problems/walls-and-gates/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 934 · Shortest Bridge](https://leetcode.com/problems/shortest-bridge/)
- [ ] [LC 2812 · Find the Safest Path in a Grid](https://leetcode.com/problems/find-the-safest-path-in-a-grid/)
- [ ] [CSES 1194 · Monsters](https://cses.fi/problemset/task/1194)


### 70. Bipartite Graph

> **Signal:** 2-colouring; fails on an odd cycle.

🟢 **Easy** — build familiarity
- [ ] [CSES 1668 · Building Teams](https://cses.fi/problemset/task/1668)

🟡 **Medium** — learn variations
- [ ] [LC 785 · Is Graph Bipartite?](https://leetcode.com/problems/is-graph-bipartite/)
- [ ] [LC 886 · Possible Bipartition](https://leetcode.com/problems/possible-bipartition/)
- [ ] [LC 1042 · Flower Planting With No Adjacent](https://leetcode.com/problems/flower-planting-with-no-adjacent/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2493 · Divide Nodes Into the Maximum Number of Groups](https://leetcode.com/problems/divide-nodes-into-the-maximum-number-of-groups/)


### 71. Topological Sort

> **Signal:** Dependencies / ordering in a DAG — Kahn's in-degree queue.

🟢 **Easy** — build familiarity
- [ ] [CSES 1679 · Course Schedule](https://cses.fi/problemset/task/1679)

🟡 **Medium** — learn variations
- [ ] [LC 207 · Course Schedule](https://leetcode.com/problems/course-schedule/)
- [ ] [LC 210 · Course Schedule II](https://leetcode.com/problems/course-schedule-ii/)
- [ ] [LC 1462 · Course Schedule IV](https://leetcode.com/problems/course-schedule-iv/)
- [ ] [LC 2115 · Find All Possible Recipes from Given Supplies](https://leetcode.com/problems/find-all-possible-recipes-from-given-supplies/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 269 · Alien Dictionary](https://leetcode.com/problems/alien-dictionary/)
- [ ] [LC 2050 · Parallel Courses III](https://leetcode.com/problems/parallel-courses-iii/)
- [ ] [LC 1203 · Sort Items by Groups Respecting Dependencies](https://leetcode.com/problems/sort-items-by-groups-respecting-dependencies/)


### 72. Union Find

> **Signal:** Dynamic connectivity with path compression + union by rank.

🟢 **Easy** — build familiarity
- [ ] [LC 1971 · Find if Path Exists in Graph](https://leetcode.com/problems/find-if-path-exists-in-graph/)
- [ ] [LC 547 · Number of Provinces](https://leetcode.com/problems/number-of-provinces/)

🟡 **Medium** — learn variations
- [ ] [LC 684 · Redundant Connection](https://leetcode.com/problems/redundant-connection/)
- [ ] [LC 990 · Satisfiability of Equality Equations](https://leetcode.com/problems/satisfiability-of-equality-equations/)
- [ ] [LC 721 · Accounts Merge](https://leetcode.com/problems/accounts-merge/)
- [ ] [LC 1202 · Smallest String With Swaps](https://leetcode.com/problems/smallest-string-with-swaps/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1579 · Remove Max Number of Edges to Keep Graph Fully Traversable](https://leetcode.com/problems/remove-max-number-of-edges-to-keep-graph-fully-traversable/)
- [ ] [LC 952 · Largest Component Size by Common Factor](https://leetcode.com/problems/largest-component-size-by-common-factor/)
- [ ] [LC 839 · Similar String Groups](https://leetcode.com/problems/similar-string-groups/)


### 73. Dijkstra

> **Signal:** Shortest path with non-negative weights — min-heap on distance.

🟢 **Easy** — build familiarity
- [ ] [CSES 1671 · Shortest Routes I](https://cses.fi/problemset/task/1671)

🟡 **Medium** — learn variations
- [ ] [LC 743 · Network Delay Time](https://leetcode.com/problems/network-delay-time/)
- [ ] [LC 1631 · Path With Minimum Effort](https://leetcode.com/problems/path-with-minimum-effort/)
- [ ] [LC 1514 · Path with Maximum Probability](https://leetcode.com/problems/path-with-maximum-probability/)
- [ ] [LC 1976 · Number of Ways to Arrive at Destination](https://leetcode.com/problems/number-of-ways-to-arrive-at-destination/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 778 · Swim in Rising Water](https://leetcode.com/problems/swim-in-rising-water/)
- [ ] [LC 882 · Reachable Nodes In Subdivided Graph](https://leetcode.com/problems/reachable-nodes-in-subdivided-graph/)
- [ ] [LC 2203 · Minimum Weighted Subgraph With the Required Paths](https://leetcode.com/problems/minimum-weighted-subgraph-with-the-required-paths/)


### 74. Bellman-Ford

> **Signal:** Negative weights, "at most K edges", negative cycle detection.

🟢 **Easy** — build familiarity
- [ ] [LC 743 · Network Delay Time](https://leetcode.com/problems/network-delay-time/)

🟡 **Medium** — learn variations
- [ ] [LC 787 · Cheapest Flights Within K Stops](https://leetcode.com/problems/cheapest-flights-within-k-stops/)
- [ ] [CSES 1673 · High Score](https://cses.fi/problemset/task/1673)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [CSES 1197 · Cycle Finding](https://cses.fi/problemset/task/1197)


### 75. Floyd-Warshall

> **Signal:** All-pairs shortest paths, small n (≤ ~400).

🟢 **Easy** — build familiarity
- [ ] [CSES 1672 · Shortest Routes II](https://cses.fi/problemset/task/1672)

🟡 **Medium** — learn variations
- [ ] [LC 1334 · Find the City With the Smallest Number of Neighbors at a Threshold Distance](https://leetcode.com/problems/find-the-city-with-the-smallest-number-of-neighbors-at-a-threshold-distance/)
- [ ] [LC 1462 · Course Schedule IV](https://leetcode.com/problems/course-schedule-iv/)
- [ ] [LC 399 · Evaluate Division](https://leetcode.com/problems/evaluate-division/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2976 · Minimum Cost to Convert String I](https://leetcode.com/problems/minimum-cost-to-convert-string-i/)


### 76. Minimum Spanning Tree

> **Signal:** Connect everything at minimum total cost.

🟢 **Easy** — build familiarity
- [ ] [CSES 1675 · Road Reparation](https://cses.fi/problemset/task/1675)

🟡 **Medium** — learn variations
- [ ] [LC 1584 · Min Cost to Connect All Points](https://leetcode.com/problems/min-cost-to-connect-all-points/)
- [ ] [LC 1135 · Connecting Cities With Minimum Cost](https://leetcode.com/problems/connecting-cities-with-minimum-cost/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1168 · Optimize Water Distribution in a Village](https://leetcode.com/problems/optimize-water-distribution-in-a-village/)
- [ ] [LC 1489 · Find Critical and Pseudo-Critical Edges in Minimum Spanning Tree](https://leetcode.com/problems/find-critical-and-pseudo-critical-edges-in-minimum-spanning-tree/)


### 77. Kruskal and Prim

> **Signal:** Kruskal = sort edges + UF (sparse). Prim = heap from a node (dense). Solve each problem both ways.

🟢 **Easy** — build familiarity
- [ ] [LC 1584 · Min Cost to Connect All Points](https://leetcode.com/problems/min-cost-to-connect-all-points/)

🟡 **Medium** — learn variations
- [ ] [LC 1135 · Connecting Cities With Minimum Cost](https://leetcode.com/problems/connecting-cities-with-minimum-cost/)
- [ ] [LC 1697 · Checking Existence of Edge Length Limited Paths](https://leetcode.com/problems/checking-existence-of-edge-length-limited-paths/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1489 · Find Critical and Pseudo-Critical Edges in Minimum Spanning Tree](https://leetcode.com/problems/find-critical-and-pseudo-critical-edges-in-minimum-spanning-tree/)


### 78. 0-1 BFS

> **Signal:** Edge weights only 0 or 1 → deque (0 to front, 1 to back).

🟢 **Easy** — build familiarity
- [ ] [LC 1824 · Minimum Sideway Jumps](https://leetcode.com/problems/minimum-sideway-jumps/)

🟡 **Medium** — learn variations
- [ ] [LC 2290 · Minimum Obstacle Removal to Reach Corner](https://leetcode.com/problems/minimum-obstacle-removal-to-reach-corner/)
- [ ] [LC 1368 · Minimum Cost to Make at Least One Valid Path in a Grid](https://leetcode.com/problems/minimum-cost-to-make-at-least-one-valid-path-in-a-grid/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2577 · Minimum Time to Visit a Cell In a Grid](https://leetcode.com/problems/minimum-time-to-visit-a-cell-in-a-grid/)


### 79. Strongly Connected Components

> **Signal:** Directed graph mutual reachability — Kosaraju / Tarjan.

🟢 **Easy** — build familiarity
- [ ] GFG · Strongly Connected Components (Kosaraju's Algo)

🟡 **Medium** — learn variations
- [ ] [CSES 1682 · Flight Routes Check](https://cses.fi/problemset/task/1682)
- [ ] [CSES 1683 · Planets and Kingdoms](https://cses.fi/problemset/task/1683)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [CSES 1686 · Coin Collector](https://cses.fi/problemset/task/1686)


### 80. Bridges and Articulation Points

> **Signal:** Edges/vertices whose removal disconnects — Tarjan low-link.

🟢 **Easy** — build familiarity
- [ ] GFG · Articulation Point - I

🟡 **Medium** — learn variations
- [ ] [LC 1192 · Critical Connections in a Network](https://leetcode.com/problems/critical-connections-in-a-network/)
- [ ] [CSES 2076 · Necessary Roads](https://cses.fi/problemset/task/2076)
- [ ] [CSES 2077 · Necessary Cities](https://cses.fi/problemset/task/2077)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1568 · Minimum Number of Days to Disconnect Island](https://leetcode.com/problems/minimum-number-of-days-to-disconnect-island/)


### 81. Eulerian Path and Circuit

> **Signal:** Use every *edge* once — degree check + Hierholzer.

🟢 **Easy** — build familiarity
- [ ] [CSES 1691 · Mail Delivery](https://cses.fi/problemset/task/1691)

🟡 **Medium** — learn variations
- [ ] [LC 332 · Reconstruct Itinerary](https://leetcode.com/problems/reconstruct-itinerary/)
- [ ] [CSES 1693 · Teleporters Path](https://cses.fi/problemset/task/1693)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2097 · Valid Arrangement of Pairs](https://leetcode.com/problems/valid-arrangement-of-pairs/)
- [ ] [LC 753 · Cracking the Safe](https://leetcode.com/problems/cracking-the-safe/)


### 🧩 Stage 7 mixed test — identify the pattern yourself

No labels. Read each problem, write down the pattern *before* opening the key.

1. [ ] [LC 1466 · Reorder Routes to Make All Paths Lead to the City Zero](https://leetcode.com/problems/reorder-routes-to-make-all-paths-lead-to-the-city-zero/)
2. [ ] [LC 1926 · Nearest Exit from Entrance in Maze](https://leetcode.com/problems/nearest-exit-from-entrance-in-maze/)
3. [ ] [LC 2492 · Minimum Score of a Path Between Two Cities](https://leetcode.com/problems/minimum-score-of-a-path-between-two-cities/)
4. [ ] [LC 1061 · Lexicographically Smallest Equivalent String](https://leetcode.com/problems/lexicographically-smallest-equivalent-string/)
5. [ ] [LC 1129 · Shortest Path with Alternating Colors](https://leetcode.com/problems/shortest-path-with-alternating-colors/)
6. [ ] [LC 2421 · Number of Good Paths](https://leetcode.com/problems/number-of-good-paths/)
7. [ ] [LC 1786 · Number of Restricted Paths From First to Last Node](https://leetcode.com/problems/number-of-restricted-paths-from-first-to-last-node/)
8. [ ] [LC 2608 · Shortest Cycle in a Graph](https://leetcode.com/problems/shortest-cycle-in-a-graph/)
9. [ ] [LC 2092 · Find All People With Secret](https://leetcode.com/problems/find-all-people-with-secret/)
10. [ ] [LC 1615 · Maximal Network Rank](https://leetcode.com/problems/maximal-network-rank/)

<details><summary>Answer key</summary>

1. **Reorder Routes to Make All Paths Lead to the City Zero** → DFS with edge direction marks
2. **Nearest Exit from Entrance in Maze** → BFS
3. **Minimum Score of a Path Between Two Cities** → Connected components / Union Find
4. **Lexicographically Smallest Equivalent String** → Union Find (min as root)
5. **Shortest Path with Alternating Colors** → BFS with (node, colour) state
6. **Number of Good Paths** → Union Find on sorted values
7. **Number of Restricted Paths From First to Last Node** → Dijkstra + DP on DAG
8. **Shortest Cycle in a Graph** → BFS from every node (cycle detection)
9. **Find All People With Secret** → Union Find / BFS grouped by time
10. **Maximal Network Rank** → Graph representation (degrees + adjacency)

</details>


---

## Stage 8 — Greedy


### 82. Greedy Fundamentals

> **Signal:** Make the locally best choice and prove (exchange argument) it never hurts.

🟢 **Easy** — build familiarity
- [ ] [LC 455 · Assign Cookies](https://leetcode.com/problems/assign-cookies/)
- [ ] [LC 860 · Lemonade Change](https://leetcode.com/problems/lemonade-change/)
- [ ] [LC 1005 · Maximize Sum Of Array After K Negations](https://leetcode.com/problems/maximize-sum-of-array-after-k-negations/)

🟡 **Medium** — learn variations
- [ ] [LC 122 · Best Time to Buy and Sell Stock II](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/)
- [ ] [LC 670 · Maximum Swap](https://leetcode.com/problems/maximum-swap/)
- [ ] [LC 678 · Valid Parenthesis String](https://leetcode.com/problems/valid-parenthesis-string/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 135 · Candy](https://leetcode.com/problems/candy/)
- [ ] [LC 330 · Patching Array](https://leetcode.com/problems/patching-array/)


### 83. Activity Selection

> **Signal:** Max non-overlapping intervals → sort by end time.

🟢 **Easy** — build familiarity
- [ ] [CSES 1629 · Movie Festival](https://cses.fi/problemset/task/1629)
- [ ] GFG · N meetings in one room

🟡 **Medium** — learn variations
- [ ] [LC 435 · Non-overlapping Intervals](https://leetcode.com/problems/non-overlapping-intervals/)
- [ ] [LC 646 · Maximum Length of Pair Chain](https://leetcode.com/problems/maximum-length-of-pair-chain/)
- [ ] [LC 452 · Minimum Number of Arrows to Burst Balloons](https://leetcode.com/problems/minimum-number-of-arrows-to-burst-balloons/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1353 · Maximum Number of Events That Can Be Attended](https://leetcode.com/problems/maximum-number-of-events-that-can-be-attended/)


### 84. Interval Scheduling

> **Signal:** Weighted / covering variants — greedy reach or sort + DP/heap.

🟢 **Easy** — build familiarity
- [ ] GFG · Job Sequencing Problem

🟡 **Medium** — learn variations
- [ ] [LC 1024 · Video Stitching](https://leetcode.com/problems/video-stitching/)
- [ ] [LC 1326 · Minimum Number of Taps to Open to Water a Garden](https://leetcode.com/problems/minimum-number-of-taps-to-open-to-water-a-garden/)
- [ ] [LC 2008 · Maximum Earnings From Taxi](https://leetcode.com/problems/maximum-earnings-from-taxi/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1235 · Maximum Profit in Job Scheduling](https://leetcode.com/problems/maximum-profit-in-job-scheduling/)
- [ ] [LC 630 · Course Schedule III](https://leetcode.com/problems/course-schedule-iii/)
- [ ] [LC 1751 · Maximum Number of Events That Can Be Attended II](https://leetcode.com/problems/maximum-number-of-events-that-can-be-attended-ii/)


### 85. Jump Game

> **Signal:** Track the farthest reachable index (or BFS by levels).

🟢 **Easy** — build familiarity
- [ ] [LC 55 · Jump Game](https://leetcode.com/problems/jump-game/)

🟡 **Medium** — learn variations
- [ ] [LC 45 · Jump Game II](https://leetcode.com/problems/jump-game-ii/)
- [ ] [LC 1306 · Jump Game III](https://leetcode.com/problems/jump-game-iii/)
- [ ] [LC 1871 · Jump Game VII](https://leetcode.com/problems/jump-game-vii/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1345 · Jump Game IV](https://leetcode.com/problems/jump-game-iv/)
- [ ] [LC 1340 · Jump Game V](https://leetcode.com/problems/jump-game-v/)


### 86. Gas Station

> **Signal:** Running balance; when it drops below zero, restart after this point.

🟢 **Easy** — build familiarity
- [ ] [LC 1413 · Minimum Value to Get Positive Step by Step Sum](https://leetcode.com/problems/minimum-value-to-get-positive-step-by-step-sum/)
- [ ] [LC 1732 · Find the Highest Altitude](https://leetcode.com/problems/find-the-highest-altitude/)

🟡 **Medium** — learn variations
- [ ] [LC 134 · Gas Station](https://leetcode.com/problems/gas-station/)
- [ ] [LC 918 · Maximum Sum Circular Subarray](https://leetcode.com/problems/maximum-sum-circular-subarray/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 871 · Minimum Number of Refueling Stops](https://leetcode.com/problems/minimum-number-of-refueling-stops/)


### 87. Huffman Coding

> **Signal:** Repeatedly merge the two smallest → min-heap.

🟢 **Easy** — build familiarity
- [ ] GFG · Huffman Encoding

🟡 **Medium** — learn variations
- [ ] [LC 1167 · Minimum Cost to Connect Sticks](https://leetcode.com/problems/minimum-cost-to-connect-sticks/)
- [ ] [LC 2208 · Minimum Operations to Halve Array Sum](https://leetcode.com/problems/minimum-operations-to-halve-array-sum/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1000 · Minimum Cost to Merge Stones](https://leetcode.com/problems/minimum-cost-to-merge-stones/)


### 88. Greedy with Sorting

> **Signal:** Sort by the right key, then one sweep.

🟢 **Easy** — build familiarity
- [ ] [LC 1710 · Maximum Units on a Truck](https://leetcode.com/problems/maximum-units-on-a-truck/)
- [ ] [LC 976 · Largest Perimeter Triangle](https://leetcode.com/problems/largest-perimeter-triangle/)

🟡 **Medium** — learn variations
- [ ] [LC 881 · Boats to Save People](https://leetcode.com/problems/boats-to-save-people/)
- [ ] [LC 406 · Queue Reconstruction by Height](https://leetcode.com/problems/queue-reconstruction-by-height/)
- [ ] [LC 948 · Bag of Tokens](https://leetcode.com/problems/bag-of-tokens/)
- [ ] [LC 1029 · Two City Scheduling](https://leetcode.com/problems/two-city-scheduling/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1665 · Minimum Initial Energy to Finish Tasks](https://leetcode.com/problems/minimum-initial-energy-to-finish-tasks/)
- [ ] [LC 354 · Russian Doll Envelopes](https://leetcode.com/problems/russian-doll-envelopes/)


### 89. Greedy with Heap

> **Signal:** Best choice changes as you go → keep candidates in a heap.

🟢 **Easy** — build familiarity
- [ ] [LC 1046 · Last Stone Weight](https://leetcode.com/problems/last-stone-weight/)
- [ ] [LC 2558 · Take Gifts From the Richest Pile](https://leetcode.com/problems/take-gifts-from-the-richest-pile/)

🟡 **Medium** — learn variations
- [ ] [LC 621 · Task Scheduler](https://leetcode.com/problems/task-scheduler/)
- [ ] [LC 767 · Reorganize String](https://leetcode.com/problems/reorganize-string/)
- [ ] [LC 1405 · Longest Happy String](https://leetcode.com/problems/longest-happy-string/)
- [ ] [LC 1834 · Single-Threaded CPU](https://leetcode.com/problems/single-threaded-cpu/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 502 · IPO](https://leetcode.com/problems/ipo/)
- [ ] [LC 630 · Course Schedule III](https://leetcode.com/problems/course-schedule-iii/)
- [ ] [LC 1642 · Furthest Building You Can Reach](https://leetcode.com/problems/furthest-building-you-can-reach/)


### 🧩 Stage 8 mixed test — identify the pattern yourself

No labels. Read each problem, write down the pattern *before* opening the key.

1. [ ] [LC 2870 · Minimum Number of Operations to Make Array Empty](https://leetcode.com/problems/minimum-number-of-operations-to-make-array-empty/)
2. [ ] [LC 1899 · Merge Triplets to Form Target Triplet](https://leetcode.com/problems/merge-triplets-to-form-target-triplet/)
3. [ ] [LC 846 · Hand of Straights](https://leetcode.com/problems/hand-of-straights/)
4. [ ] [LC 1578 · Minimum Time to Make Rope Colorful](https://leetcode.com/problems/minimum-time-to-make-rope-colorful/)
5. [ ] [LC 2141 · Maximum Running Time of N Computers](https://leetcode.com/problems/maximum-running-time-of-n-computers/)
6. [ ] [LC 1953 · Maximum Number of Weeks for Which You Can Work](https://leetcode.com/problems/maximum-number-of-weeks-for-which-you-can-work/)
7. [ ] [LC 3075 · Maximize Happiness of Selected Children](https://leetcode.com/problems/maximize-happiness-of-selected-children/)
8. [ ] [LC 2244 · Minimum Rounds to Complete All Tasks](https://leetcode.com/problems/minimum-rounds-to-complete-all-tasks/)
9. [ ] [LC 1094 · Car Pooling](https://leetcode.com/problems/car-pooling/)

<details><summary>Answer key</summary>

1. **Minimum Number of Operations to Make Array Empty** → Frequency counting + greedy
2. **Merge Triplets to Form Target Triplet** → Greedy filter
3. **Hand of Straights** → Greedy with sorted map
4. **Minimum Time to Make Rope Colorful** → Greedy over groups
5. **Maximum Running Time of N Computers** → Binary search on answer (looks greedy — trap)
6. **Maximum Number of Weeks for Which You Can Work** → Greedy math (max vs rest)
7. **Maximize Happiness of Selected Children** → Greedy with sorting
8. **Minimum Rounds to Complete All Tasks** → Frequency + greedy
9. **Car Pooling** → Difference array / line sweep (looks like greedy)

</details>


---

## Stage 9 — Dynamic Programming


### 90. Recursion to Memoization

> **Signal:** Overlapping subproblems → cache the recursion.

🟢 **Easy** — build familiarity
- [ ] [LC 509 · Fibonacci Number](https://leetcode.com/problems/fibonacci-number/)
- [ ] [LC 70 · Climbing Stairs](https://leetcode.com/problems/climbing-stairs/)
- [ ] [LC 1137 · N-th Tribonacci Number](https://leetcode.com/problems/n-th-tribonacci-number/)

🟡 **Medium** — learn variations
- [ ] [LC 62 · Unique Paths](https://leetcode.com/problems/unique-paths/)
- [ ] [LC 198 · House Robber](https://leetcode.com/problems/house-robber/)
- [ ] [LC 139 · Word Break](https://leetcode.com/problems/word-break/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 10 · Regular Expression Matching](https://leetcode.com/problems/regular-expression-matching/)
- [ ] [LC 312 · Burst Balloons](https://leetcode.com/problems/burst-balloons/)


### 91. Memoization to Tabulation

> **Signal:** Same recurrence, fill a table in dependency order.

🟢 **Easy** — build familiarity
- [ ] [LC 746 · Min Cost Climbing Stairs](https://leetcode.com/problems/min-cost-climbing-stairs/)
- [ ] [LC 118 · Pascal's Triangle](https://leetcode.com/problems/pascals-triangle/)

🟡 **Medium** — learn variations
- [ ] [LC 64 · Minimum Path Sum](https://leetcode.com/problems/minimum-path-sum/)
- [ ] [LC 322 · Coin Change](https://leetcode.com/problems/coin-change/)
- [ ] [LC 91 · Decode Ways](https://leetcode.com/problems/decode-ways/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1143 · Longest Common Subsequence](https://leetcode.com/problems/longest-common-subsequence/)
- [ ] [LC 32 · Longest Valid Parentheses](https://leetcode.com/problems/longest-valid-parentheses/)


### 92. Space Optimisation

> **Signal:** Only previous row/state needed → rolling variables or 1D array.

🟢 **Easy** — build familiarity
- [ ] [LC 509 · Fibonacci Number](https://leetcode.com/problems/fibonacci-number/)
- [ ] [LC 119 · Pascal's Triangle II](https://leetcode.com/problems/pascals-triangle-ii/)

🟡 **Medium** — learn variations
- [ ] [LC 62 · Unique Paths](https://leetcode.com/problems/unique-paths/)
- [ ] [LC 213 · House Robber II](https://leetcode.com/problems/house-robber-ii/)
- [ ] [LC 1143 · Longest Common Subsequence](https://leetcode.com/problems/longest-common-subsequence/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 72 · Edit Distance](https://leetcode.com/problems/edit-distance/)
- [ ] [LC 516 · Longest Palindromic Subsequence](https://leetcode.com/problems/longest-palindromic-subsequence/)


### 93. 1D DP

> **Signal:** dp[i] depends on a few earlier indices.

🟢 **Easy** — build familiarity
- [ ] [LC 70 · Climbing Stairs](https://leetcode.com/problems/climbing-stairs/)
- [ ] [LC 746 · Min Cost Climbing Stairs](https://leetcode.com/problems/min-cost-climbing-stairs/)
- [ ] [LC 338 · Counting Bits](https://leetcode.com/problems/counting-bits/)

🟡 **Medium** — learn variations
- [ ] [LC 198 · House Robber](https://leetcode.com/problems/house-robber/)
- [ ] [LC 213 · House Robber II](https://leetcode.com/problems/house-robber-ii/)
- [ ] [LC 740 · Delete and Earn](https://leetcode.com/problems/delete-and-earn/)
- [ ] [LC 91 · Decode Ways](https://leetcode.com/problems/decode-ways/)
- [ ] [LC 139 · Word Break](https://leetcode.com/problems/word-break/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 639 · Decode Ways II](https://leetcode.com/problems/decode-ways-ii/)
- [ ] [LC 1416 · Restore The Array](https://leetcode.com/problems/restore-the-array/)


### 94. 0/1 Knapsack

> **Signal:** Each item once, capacity dimension — iterate capacity backwards in 1D.

🟢 **Easy** — build familiarity
- [ ] GFG · 0 - 1 Knapsack Problem
- [ ] [CSES 1158 · Book Shop](https://cses.fi/problemset/task/1158)

🟡 **Medium** — learn variations
- [ ] [LC 416 · Partition Equal Subset Sum](https://leetcode.com/problems/partition-equal-subset-sum/)
- [ ] [LC 494 · Target Sum](https://leetcode.com/problems/target-sum/)
- [ ] [LC 1049 · Last Stone Weight II](https://leetcode.com/problems/last-stone-weight-ii/)
- [ ] [LC 474 · Ones and Zeroes](https://leetcode.com/problems/ones-and-zeroes/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 879 · Profitable Schemes](https://leetcode.com/problems/profitable-schemes/)
- [ ] [LC 956 · Tallest Billboard](https://leetcode.com/problems/tallest-billboard/)


### 95. Unbounded Knapsack

> **Signal:** Items reusable — iterate capacity forwards.

🟢 **Easy** — build familiarity
- [ ] GFG · Rod Cutting

🟡 **Medium** — learn variations
- [ ] [LC 322 · Coin Change](https://leetcode.com/problems/coin-change/)
- [ ] [LC 518 · Coin Change II](https://leetcode.com/problems/coin-change-ii/)
- [ ] [LC 279 · Perfect Squares](https://leetcode.com/problems/perfect-squares/)
- [ ] [LC 343 · Integer Break](https://leetcode.com/problems/integer-break/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1449 · Form Largest Integer With Digits That Add up to Target](https://leetcode.com/problems/form-largest-integer-with-digits-that-add-up-to-target/)
- [ ] [LC 983 · Minimum Cost For Tickets](https://leetcode.com/problems/minimum-cost-for-tickets/)


### 96. Subset Sum

> **Signal:** Boolean knapsack: can some subset reach S?

🟢 **Easy** — build familiarity
- [ ] GFG · Subset Sum Problem

🟡 **Medium** — learn variations
- [ ] [LC 416 · Partition Equal Subset Sum](https://leetcode.com/problems/partition-equal-subset-sum/)
- [ ] [LC 494 · Target Sum](https://leetcode.com/problems/target-sum/)
- [ ] [CSES 1093 · Two Sets II](https://cses.fi/problemset/task/1093)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2035 · Partition Array Into Two Arrays to Minimize Sum Difference](https://leetcode.com/problems/partition-array-into-two-arrays-to-minimize-sum-difference/)
- [ ] [LC 805 · Split Array With Same Average](https://leetcode.com/problems/split-array-with-same-average/)


### 97. Coin Change

> **Signal:** Min coins vs number of ways — and combinations vs permutations loop order.

🟢 **Easy** — build familiarity
- [ ] [CSES 1634 · Minimizing Coins](https://cses.fi/problemset/task/1634)
- [ ] [CSES 1635 · Coin Combinations I](https://cses.fi/problemset/task/1635)

🟡 **Medium** — learn variations
- [ ] [LC 322 · Coin Change](https://leetcode.com/problems/coin-change/)
- [ ] [LC 518 · Coin Change II](https://leetcode.com/problems/coin-change-ii/)
- [ ] [CSES 1636 · Coin Combinations II](https://cses.fi/problemset/task/1636)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2585 · Number of Ways to Earn Points](https://leetcode.com/problems/number-of-ways-to-earn-points/)
- [ ] [LC 377 · Combination Sum IV](https://leetcode.com/problems/combination-sum-iv/)


### 98. LIS

> **Signal:** O(n²) dp or O(n log n) patience sorting with binary search.

🟢 **Easy** — build familiarity
- [ ] [LC 674 · Longest Continuous Increasing Subsequence](https://leetcode.com/problems/longest-continuous-increasing-subsequence/)

🟡 **Medium** — learn variations
- [ ] [LC 300 · Longest Increasing Subsequence](https://leetcode.com/problems/longest-increasing-subsequence/)
- [ ] [LC 673 · Number of Longest Increasing Subsequence](https://leetcode.com/problems/number-of-longest-increasing-subsequence/)
- [ ] [LC 368 · Largest Divisible Subset](https://leetcode.com/problems/largest-divisible-subset/)
- [ ] [LC 1048 · Longest String Chain](https://leetcode.com/problems/longest-string-chain/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 354 · Russian Doll Envelopes](https://leetcode.com/problems/russian-doll-envelopes/)
- [ ] [LC 1671 · Minimum Number of Removals to Make Mountain Array](https://leetcode.com/problems/minimum-number-of-removals-to-make-mountain-array/)
- [ ] [LC 1964 · Find the Longest Valid Obstacle Course at Each Position](https://leetcode.com/problems/find-the-longest-valid-obstacle-course-at-each-position/)


### 99. LCS

> **Signal:** dp[i][j] over two strings' prefixes; match → diagonal, else max(left, up).

🟢 **Easy** — build familiarity
- [ ] [LC 392 · Is Subsequence](https://leetcode.com/problems/is-subsequence/)

🟡 **Medium** — learn variations
- [ ] [LC 1143 · Longest Common Subsequence](https://leetcode.com/problems/longest-common-subsequence/)
- [ ] [LC 583 · Delete Operation for Two Strings](https://leetcode.com/problems/delete-operation-for-two-strings/)
- [ ] [LC 712 · Minimum ASCII Delete Sum for Two Strings](https://leetcode.com/problems/minimum-ascii-delete-sum-for-two-strings/)
- [ ] [LC 1035 · Uncrossed Lines](https://leetcode.com/problems/uncrossed-lines/)
- [ ] [LC 516 · Longest Palindromic Subsequence](https://leetcode.com/problems/longest-palindromic-subsequence/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1092 · Shortest Common Supersequence](https://leetcode.com/problems/shortest-common-supersequence/)
- [ ] [LC 1312 · Minimum Insertion Steps to Make a String Palindrome](https://leetcode.com/problems/minimum-insertion-steps-to-make-a-string-palindrome/)


### 100. Edit Distance

> **Signal:** Two-string DP with insert/delete/replace (or wildcard) transitions.

🟢 **Easy** — build familiarity
- [ ] [LC 2486 · Append Characters to String to Make Subsequence](https://leetcode.com/problems/append-characters-to-string-to-make-subsequence/)

🟡 **Medium** — learn variations
- [ ] [LC 72 · Edit Distance](https://leetcode.com/problems/edit-distance/)
- [ ] [LC 583 · Delete Operation for Two Strings](https://leetcode.com/problems/delete-operation-for-two-strings/)
- [ ] [LC 97 · Interleaving String](https://leetcode.com/problems/interleaving-string/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 44 · Wildcard Matching](https://leetcode.com/problems/wildcard-matching/)
- [ ] [LC 10 · Regular Expression Matching](https://leetcode.com/problems/regular-expression-matching/)
- [ ] [LC 115 · Distinct Subsequences](https://leetcode.com/problems/distinct-subsequences/)


### 101. Grid DP

> **Signal:** dp[r][c] from top/left (or more directions).

🟢 **Easy** — build familiarity
- [ ] [LC 62 · Unique Paths](https://leetcode.com/problems/unique-paths/)
- [ ] [LC 118 · Pascal's Triangle](https://leetcode.com/problems/pascals-triangle/)

🟡 **Medium** — learn variations
- [ ] [LC 63 · Unique Paths II](https://leetcode.com/problems/unique-paths-ii/)
- [ ] [LC 64 · Minimum Path Sum](https://leetcode.com/problems/minimum-path-sum/)
- [ ] [LC 120 · Triangle](https://leetcode.com/problems/triangle/)
- [ ] [LC 221 · Maximal Square](https://leetcode.com/problems/maximal-square/)
- [ ] [LC 931 · Minimum Falling Path Sum](https://leetcode.com/problems/minimum-falling-path-sum/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 174 · Dungeon Game](https://leetcode.com/problems/dungeon-game/)
- [ ] [LC 741 · Cherry Pickup](https://leetcode.com/problems/cherry-pickup/)
- [ ] [LC 1463 · Cherry Pickup II](https://leetcode.com/problems/cherry-pickup-ii/)


### 102. String DP

> **Signal:** Palindromes, partitions, interval dp[i][j] on one string.

🟢 **Easy** — build familiarity
- [ ] [LC 647 · Palindromic Substrings](https://leetcode.com/problems/palindromic-substrings/)

🟡 **Medium** — learn variations
- [ ] [LC 5 · Longest Palindromic Substring](https://leetcode.com/problems/longest-palindromic-substring/)
- [ ] [LC 516 · Longest Palindromic Subsequence](https://leetcode.com/problems/longest-palindromic-subsequence/)
- [ ] [LC 131 · Palindrome Partitioning](https://leetcode.com/problems/palindrome-partitioning/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 132 · Palindrome Partitioning II](https://leetcode.com/problems/palindrome-partitioning-ii/)
- [ ] [LC 87 · Scramble String](https://leetcode.com/problems/scramble-string/)
- [ ] [LC 1312 · Minimum Insertion Steps to Make a String Palindrome](https://leetcode.com/problems/minimum-insertion-steps-to-make-a-string-palindrome/)


### 103. Tree DP

> **Signal:** Each node returns a small tuple of states to its parent.

🟢 **Easy** — build familiarity
- [ ] [LC 543 · Diameter of Binary Tree](https://leetcode.com/problems/diameter-of-binary-tree/)
- [ ] [CSES 1131 · Tree Diameter](https://cses.fi/problemset/task/1131)

🟡 **Medium** — learn variations
- [ ] [LC 337 · House Robber III](https://leetcode.com/problems/house-robber-iii/)
- [ ] [LC 979 · Distribute Coins in Binary Tree](https://leetcode.com/problems/distribute-coins-in-binary-tree/)
- [ ] [CSES 1130 · Tree Matching](https://cses.fi/problemset/task/1130)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 968 · Binary Tree Cameras](https://leetcode.com/problems/binary-tree-cameras/)
- [ ] [LC 2246 · Longest Path With Different Adjacent Characters](https://leetcode.com/problems/longest-path-with-different-adjacent-characters/)


### 104. State Machine DP

> **Signal:** A few states (holding / not, cooldown…) with transitions per step.

🟢 **Easy** — build familiarity
- [ ] [LC 121 · Best Time to Buy and Sell Stock](https://leetcode.com/problems/best-time-to-buy-and-sell-stock/)

🟡 **Medium** — learn variations
- [ ] [LC 122 · Best Time to Buy and Sell Stock II](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/)
- [ ] [LC 309 · Best Time to Buy and Sell Stock with Cooldown](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/)
- [ ] [LC 714 · Best Time to Buy and Sell Stock with Transaction Fee](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-transaction-fee/)
- [ ] [LC 1911 · Maximum Alternating Subsequence Sum](https://leetcode.com/problems/maximum-alternating-subsequence-sum/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 123 · Best Time to Buy and Sell Stock III](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iii/)
- [ ] [LC 188 · Best Time to Buy and Sell Stock IV](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iv/)
- [ ] [LC 552 · Student Attendance Record II](https://leetcode.com/problems/student-attendance-record-ii/)
- [ ] [LC 801 · Minimum Swaps To Make Sequences Increasing](https://leetcode.com/problems/minimum-swaps-to-make-sequences-increasing/)


### 105. Bitmask DP

> **Signal:** n ≤ ~20, state = set of used items as an int.

🟢 **Easy** — build familiarity
- [ ] [LC 1863 · Sum of All Subset XOR Totals](https://leetcode.com/problems/sum-of-all-subset-xor-totals/)

🟡 **Medium** — learn variations
- [ ] [LC 526 · Beautiful Arrangement](https://leetcode.com/problems/beautiful-arrangement/)
- [ ] [LC 464 · Can I Win](https://leetcode.com/problems/can-i-win/)
- [ ] [LC 1986 · Minimum Number of Work Sessions to Finish the Tasks](https://leetcode.com/problems/minimum-number-of-work-sessions-to-finish-the-tasks/)
- [ ] [LC 2305 · Fair Distribution of Cookies](https://leetcode.com/problems/fair-distribution-of-cookies/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 847 · Shortest Path Visiting All Nodes](https://leetcode.com/problems/shortest-path-visiting-all-nodes/)
- [ ] [LC 943 · Find the Shortest Superstring](https://leetcode.com/problems/find-the-shortest-superstring/)
- [ ] [LC 1125 · Smallest Sufficient Team](https://leetcode.com/problems/smallest-sufficient-team/)
- [ ] [CSES 1690 · Hamiltonian Flights](https://cses.fi/problemset/task/1690)
- [ ] [CSES 1653 · Elevator Rides](https://cses.fi/problemset/task/1653)


### 106. Digit DP

> **Signal:** Count numbers ≤ N with a digit property — (pos, tight, state).

🟢 **Easy** — build familiarity
- [ ] [LC 357 · Count Numbers with Unique Digits](https://leetcode.com/problems/count-numbers-with-unique-digits/)

🟡 **Medium** — learn variations
- [ ] [LC 902 · Numbers At Most N Given Digit Set](https://leetcode.com/problems/numbers-at-most-n-given-digit-set/)
- [ ] [LC 2376 · Count Special Integers](https://leetcode.com/problems/count-special-integers/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 233 · Number of Digit One](https://leetcode.com/problems/number-of-digit-one/)
- [ ] [LC 1012 · Numbers With Repeated Digits](https://leetcode.com/problems/numbers-with-repeated-digits/)
- [ ] [LC 600 · Non-negative Integers without Consecutive Ones](https://leetcode.com/problems/non-negative-integers-without-consecutive-ones/)
- [ ] [LC 2719 · Count of Integers](https://leetcode.com/problems/count-of-integers/)
- [ ] [CSES 2220 · Counting Numbers](https://cses.fi/problemset/task/2220)


### 107. Probability DP

> **Signal:** dp holds probabilities/expectations instead of counts.

🟢 **Easy** — build familiarity
- [ ] [LC 1227 · Airplane Seat Assignment Probability](https://leetcode.com/problems/airplane-seat-assignment-probability/)

🟡 **Medium** — learn variations
- [ ] [LC 688 · Knight Probability in Chessboard](https://leetcode.com/problems/knight-probability-in-chessboard/)
- [ ] [LC 808 · Soup Servings](https://leetcode.com/problems/soup-servings/)
- [ ] [CSES 1725 · Dice Probability](https://cses.fi/problemset/task/1725)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 837 · New 21 Game](https://leetcode.com/problems/new-21-game/)
- [ ] [LC 1467 · Probability of a Two Boxes Having The Same Number of Distinct Balls](https://leetcode.com/problems/probability-of-a-two-boxes-having-the-same-number-of-distinct-balls/)


### 108. Rerooting DP

> **Signal:** Answer for every root: one DFS down, one DFS pushing parent info.

🟢 **Easy** — build familiarity
- [ ] [CSES 1132 · Tree Distances I](https://cses.fi/problemset/task/1132)

🟡 **Medium** — learn variations
- [ ] [LC 310 · Minimum Height Trees](https://leetcode.com/problems/minimum-height-trees/)
- [ ] [LC 2858 · Minimum Edge Reversals So Every Node Is Reachable](https://leetcode.com/problems/minimum-edge-reversals-so-every-node-is-reachable/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 834 · Sum of Distances in Tree](https://leetcode.com/problems/sum-of-distances-in-tree/)
- [ ] [LC 2581 · Count Number of Possible Root Nodes](https://leetcode.com/problems/count-number-of-possible-root-nodes/)
- [ ] [CSES 1133 · Tree Distances II](https://cses.fi/problemset/task/1133)


### 🧩 Stage 9 mixed test — identify the pattern yourself

No labels. Read each problem, write down the pattern *before* opening the key.

1. [ ] [LC 1155 · Number of Dice Rolls With Target Sum](https://leetcode.com/problems/number-of-dice-rolls-with-target-sum/)
2. [ ] [LC 2140 · Solving Questions With Brainpower](https://leetcode.com/problems/solving-questions-with-brainpower/)
3. [ ] [LC 1626 · Best Team With No Conflicts](https://leetcode.com/problems/best-team-with-no-conflicts/)
4. [ ] [LC 1458 · Max Dot Product of Two Subsequences](https://leetcode.com/problems/max-dot-product-of-two-subsequences/)
5. [ ] [LC 1220 · Count Vowels Permutation](https://leetcode.com/problems/count-vowels-permutation/)
6. [ ] [LC 2266 · Count Number of Texts](https://leetcode.com/problems/count-number-of-texts/)
7. [ ] [LC 1406 · Stone Game III](https://leetcode.com/problems/stone-game-iii/)
8. [ ] [LC 1043 · Partition Array for Maximum Sum](https://leetcode.com/problems/partition-array-for-maximum-sum/)
9. [ ] [LC 1335 · Minimum Difficulty of a Job Schedule](https://leetcode.com/problems/minimum-difficulty-of-a-job-schedule/)
10. [ ] [LC 1531 · String Compression II](https://leetcode.com/problems/string-compression-ii/)
11. [ ] [LC 2742 · Painting the Walls](https://leetcode.com/problems/painting-the-walls/)

<details><summary>Answer key</summary>

1. **Number of Dice Rolls With Target Sum** → Knapsack-style DP
2. **Solving Questions With Brainpower** → 1D DP (take/skip)
3. **Best Team With No Conflicts** → Sort + LIS-style DP
4. **Max Dot Product of Two Subsequences** → LCS-style two-sequence DP
5. **Count Vowels Permutation** → State machine DP
6. **Count Number of Texts** → 1D DP (decode-ways variant)
7. **Stone Game III** → 1D game DP
8. **Partition Array for Maximum Sum** → 1D DP with last-block loop
9. **Minimum Difficulty of a Job Schedule** → Partition DP
10. **String Compression II** → String DP with deletions
11. **Painting the Walls** → 0/1 knapsack in disguise

</details>


---

## Stage 10 — Advanced algorithms


### 109. Bit Manipulation

> **Signal:** XOR cancels pairs; x & (x−1) drops lowest set bit; masks as sets.

🟢 **Easy** — build familiarity
- [ ] [LC 136 · Single Number](https://leetcode.com/problems/single-number/)
- [ ] [LC 191 · Number of 1 Bits](https://leetcode.com/problems/number-of-1-bits/)
- [ ] [LC 461 · Hamming Distance](https://leetcode.com/problems/hamming-distance/)
- [ ] [LC 190 · Reverse Bits](https://leetcode.com/problems/reverse-bits/)

🟡 **Medium** — learn variations
- [ ] [LC 137 · Single Number II](https://leetcode.com/problems/single-number-ii/)
- [ ] [LC 260 · Single Number III](https://leetcode.com/problems/single-number-iii/)
- [ ] [LC 371 · Sum of Two Integers](https://leetcode.com/problems/sum-of-two-integers/)
- [ ] [LC 201 · Bitwise AND of Numbers Range](https://leetcode.com/problems/bitwise-and-of-numbers-range/)
- [ ] [LC 1310 · XOR Queries of a Subarray](https://leetcode.com/problems/xor-queries-of-a-subarray/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2411 · Smallest Subarrays With Maximum Bitwise OR](https://leetcode.com/problems/smallest-subarrays-with-maximum-bitwise-or/)
- [ ] [LC 1707 · Maximum XOR With an Element From Array](https://leetcode.com/problems/maximum-xor-with-an-element-from-array/)


### 110. GCD, LCM and Number Theory

> **Signal:** Euclid, lcm = a / gcd · b, inclusion–exclusion.

🟢 **Easy** — build familiarity
- [ ] [LC 1979 · Find Greatest Common Divisor of Array](https://leetcode.com/problems/find-greatest-common-divisor-of-array/)
- [ ] [LC 2413 · Smallest Even Multiple](https://leetcode.com/problems/smallest-even-multiple/)
- [ ] [LC 1071 · Greatest Common Divisor of Strings](https://leetcode.com/problems/greatest-common-divisor-of-strings/)

🟡 **Medium** — learn variations
- [ ] [LC 914 · X of a Kind in a Deck of Cards](https://leetcode.com/problems/x-of-a-kind-in-a-deck-of-cards/)
- [ ] [LC 365 · Water and Jug Problem](https://leetcode.com/problems/water-and-jug-problem/)
- [ ] [LC 2447 · Number of Subarrays With GCD Equal to K](https://leetcode.com/problems/number-of-subarrays-with-gcd-equal-to-k/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 878 · Nth Magical Number](https://leetcode.com/problems/nth-magical-number/)
- [ ] [LC 1201 · Ugly Number III](https://leetcode.com/problems/ugly-number-iii/)
- [ ] [LC 1250 · Check If It Is a Good Array](https://leetcode.com/problems/check-if-it-is-a-good-array/)


### 111. Modular Arithmetic

> **Signal:** Big answers mod 1e9+7, fast power, modular inverse.

🟢 **Easy** — build familiarity
- [ ] [LC 1018 · Binary Prefix Divisible By 5](https://leetcode.com/problems/binary-prefix-divisible-by-5/)
- [ ] [CSES 1095 · Exponentiation](https://cses.fi/problemset/task/1095)

🟡 **Medium** — learn variations
- [ ] [LC 1922 · Count Good Numbers](https://leetcode.com/problems/count-good-numbers/)
- [ ] [LC 372 · Super Pow](https://leetcode.com/problems/super-pow/)
- [ ] [LC 1015 · Smallest Integer Divisible by K](https://leetcode.com/problems/smallest-integer-divisible-by-k/)
- [ ] [LC 1497 · Check If Array Pairs Are Divisible by k](https://leetcode.com/problems/check-if-array-pairs-are-divisible-by-k/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [CSES 1712 · Exponentiation II](https://cses.fi/problemset/task/1712)
- [ ] [LC 1569 · Number of Ways to Reorder Array to Get Same BST](https://leetcode.com/problems/number-of-ways-to-reorder-array-to-get-same-bst/)


### 112. Prime Sieve

> **Signal:** Precompute primes / smallest prime factor up to N.

🟢 **Easy** — build familiarity
- [ ] [LC 204 · Count Primes](https://leetcode.com/problems/count-primes/)
- [ ] [LC 762 · Prime Number of Set Bits in Binary Representation](https://leetcode.com/problems/prime-number-of-set-bits-in-binary-representation/)

🟡 **Medium** — learn variations
- [ ] [LC 2523 · Closest Prime Numbers in Range](https://leetcode.com/problems/closest-prime-numbers-in-range/)
- [ ] [LC 2601 · Prime Subtraction Operation](https://leetcode.com/problems/prime-subtraction-operation/)
- [ ] [CSES 1713 · Counting Divisors](https://cses.fi/problemset/task/1713)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 952 · Largest Component Size by Common Factor](https://leetcode.com/problems/largest-component-size-by-common-factor/)
- [ ] [CSES 1081 · Common Divisors](https://cses.fi/problemset/task/1081)


### 113. KMP

> **Signal:** Pattern matching with the LPS (failure) array; also borders/periods.

🟢 **Easy** — build familiarity
- [ ] [LC 28 · Find the Index of the First Occurrence in a String](https://leetcode.com/problems/find-the-index-of-the-first-occurrence-in-a-string/)
- [ ] [CSES 1753 · String Matching](https://cses.fi/problemset/task/1753)

🟡 **Medium** — learn variations
- [ ] [LC 459 · Repeated Substring Pattern](https://leetcode.com/problems/repeated-substring-pattern/)
- [ ] [LC 686 · Repeated String Match](https://leetcode.com/problems/repeated-string-match/)
- [ ] [LC 1367 · Linked List in Binary Tree](https://leetcode.com/problems/linked-list-in-binary-tree/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 214 · Shortest Palindrome](https://leetcode.com/problems/shortest-palindrome/)
- [ ] [LC 1392 · Longest Happy Prefix](https://leetcode.com/problems/longest-happy-prefix/)
- [ ] [CSES 1732 · Finding Borders](https://cses.fi/problemset/task/1732)


### 114. Rabin-Karp

> **Signal:** Rolling hash to compare substrings in O(1).

🟢 **Easy** — build familiarity
- [ ] [LC 28 · Find the Index of the First Occurrence in a String](https://leetcode.com/problems/find-the-index-of-the-first-occurrence-in-a-string/)

🟡 **Medium** — learn variations
- [ ] [LC 187 · Repeated DNA Sequences](https://leetcode.com/problems/repeated-dna-sequences/)
- [ ] [LC 718 · Maximum Length of Repeated Subarray](https://leetcode.com/problems/maximum-length-of-repeated-subarray/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1044 · Longest Duplicate Substring](https://leetcode.com/problems/longest-duplicate-substring/)
- [ ] [LC 1316 · Distinct Echo Substrings](https://leetcode.com/problems/distinct-echo-substrings/)
- [ ] [LC 1923 · Longest Common Subpath](https://leetcode.com/problems/longest-common-subpath/)


### 115. Z Algorithm

> **Signal:** z[i] = longest prefix match starting at i; concat pattern + '$' + text.

🟢 **Easy** — build familiarity
- [ ] [LC 28 · Find the Index of the First Occurrence in a String](https://leetcode.com/problems/find-the-index-of-the-first-occurrence-in-a-string/)

🟡 **Medium** — learn variations
- [ ] [LC 1392 · Longest Happy Prefix](https://leetcode.com/problems/longest-happy-prefix/)
- [ ] [CSES 1733 · Finding Periods](https://cses.fi/problemset/task/1733)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2223 · Sum of Scores of Built Strings](https://leetcode.com/problems/sum-of-scores-of-built-strings/)
- [ ] [LC 3031 · Minimum Time to Revert Word to Initial State II](https://leetcode.com/problems/minimum-time-to-revert-word-to-initial-state-ii/)


### 116. Fenwick Tree

> **Signal:** Point update + prefix query in O(log n); counting with coordinate compression.

🟢 **Easy** — build familiarity
- [ ] [LC 303 · Range Sum Query - Immutable](https://leetcode.com/problems/range-sum-query-immutable/)
- [ ] [CSES 1648 · Dynamic Range Sum Queries](https://cses.fi/problemset/task/1648)

🟡 **Medium** — learn variations
- [ ] [LC 307 · Range Sum Query - Mutable](https://leetcode.com/problems/range-sum-query-mutable/)
- [ ] [LC 315 · Count of Smaller Numbers After Self](https://leetcode.com/problems/count-of-smaller-numbers-after-self/)
- [ ] [LC 1649 · Create Sorted Array through Instructions](https://leetcode.com/problems/create-sorted-array-through-instructions/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 493 · Reverse Pairs](https://leetcode.com/problems/reverse-pairs/)
- [ ] [LC 2179 · Count Good Triplets in an Array](https://leetcode.com/problems/count-good-triplets-in-an-array/)
- [ ] [LC 327 · Count of Range Sum](https://leetcode.com/problems/count-of-range-sum/)


### 117. Segment Tree

> **Signal:** Range query (sum/min/max/custom merge) + point update.

🟢 **Easy** — build familiarity
- [ ] [CSES 1647 · Static Range Minimum Queries](https://cses.fi/problemset/task/1647)
- [ ] [CSES 1649 · Dynamic Range Minimum Queries](https://cses.fi/problemset/task/1649)

🟡 **Medium** — learn variations
- [ ] [LC 307 · Range Sum Query - Mutable](https://leetcode.com/problems/range-sum-query-mutable/)
- [ ] [LC 2286 · Booking Concert Tickets in Groups](https://leetcode.com/problems/booking-concert-tickets-in-groups/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2407 · Longest Increasing Subsequence II](https://leetcode.com/problems/longest-increasing-subsequence-ii/)
- [ ] [LC 699 · Falling Squares](https://leetcode.com/problems/falling-squares/)
- [ ] [LC 850 · Rectangle Area II](https://leetcode.com/problems/rectangle-area-ii/)


### 118. Lazy Propagation

> **Signal:** Range *update* + range query on a segment tree.

🟢 **Easy** — build familiarity
- [ ] [LC 370 · Range Addition](https://leetcode.com/problems/range-addition/)

🟡 **Medium** — learn variations
- [ ] [CSES 1735 · Range Updates and Sums](https://cses.fi/problemset/task/1735)
- [ ] [LC 732 · My Calendar III](https://leetcode.com/problems/my-calendar-iii/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2569 · Handling Sum Queries After Update](https://leetcode.com/problems/handling-sum-queries-after-update/)
- [ ] [LC 715 · Range Module](https://leetcode.com/problems/range-module/)
- [ ] [CSES 1736 · Polynomial Queries](https://cses.fi/problemset/task/1736)


### 119. Sparse Table

> **Signal:** Static array, idempotent range queries (min/max/gcd) in O(1).

🟢 **Easy** — build familiarity
- [ ] [CSES 1647 · Static Range Minimum Queries](https://cses.fi/problemset/task/1647)

🟡 **Medium** — learn variations
- [ ] [LC 239 · Sliding Window Maximum](https://leetcode.com/problems/sliding-window-maximum/)
- [ ] [LC 1483 · Kth Ancestor of a Tree Node](https://leetcode.com/problems/kth-ancestor-of-a-tree-node/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 1521 · Find a Value of a Mysterious Function Closest to Target](https://leetcode.com/problems/find-a-value-of-a-mysterious-function-closest-to-target/)
- [ ] [LC 2447 · Number of Subarrays With GCD Equal to K](https://leetcode.com/problems/number-of-subarrays-with-gcd-equal-to-k/)


### 120. Line Sweep

> **Signal:** Turn intervals into +1/−1 events, sort, sweep.

🟢 **Easy** — build familiarity
- [ ] [LC 1854 · Maximum Population Year](https://leetcode.com/problems/maximum-population-year/)
- [ ] [LC 2848 · Points That Intersect With Cars](https://leetcode.com/problems/points-that-intersect-with-cars/)

🟡 **Medium** — learn variations
- [ ] [LC 253 · Meeting Rooms II](https://leetcode.com/problems/meeting-rooms-ii/)
- [ ] [LC 1094 · Car Pooling](https://leetcode.com/problems/car-pooling/)
- [ ] [LC 2251 · Number of Flowers in Full Bloom](https://leetcode.com/problems/number-of-flowers-in-full-bloom/)
- [ ] [CSES 1619 · Restaurant Customers](https://cses.fi/problemset/task/1619)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 218 · The Skyline Problem](https://leetcode.com/problems/the-skyline-problem/)
- [ ] [LC 850 · Rectangle Area II](https://leetcode.com/problems/rectangle-area-ii/)
- [ ] [LC 391 · Perfect Rectangle](https://leetcode.com/problems/perfect-rectangle/)


### 121. Computational Geometry

> **Signal:** Cross product, orientation, area, convex hull.

🟢 **Easy** — build familiarity
- [ ] [LC 1232 · Check If It Is a Straight Line](https://leetcode.com/problems/check-if-it-is-a-straight-line/)
- [ ] [LC 1037 · Valid Boomerang](https://leetcode.com/problems/valid-boomerang/)
- [ ] [LC 812 · Largest Triangle Area](https://leetcode.com/problems/largest-triangle-area/)

🟡 **Medium** — learn variations
- [ ] [LC 593 · Valid Square](https://leetcode.com/problems/valid-square/)
- [ ] [LC 223 · Rectangle Area](https://leetcode.com/problems/rectangle-area/)
- [ ] [CSES 2191 · Polygon Area](https://cses.fi/problemset/task/2191)
- [ ] [CSES 2189 · Point Location Test](https://cses.fi/problemset/task/2189)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 149 · Max Points on a Line](https://leetcode.com/problems/max-points-on-a-line/)
- [ ] [LC 587 · Erect the Fence](https://leetcode.com/problems/erect-the-fence/)
- [ ] [LC 963 · Minimum Area Rectangle II](https://leetcode.com/problems/minimum-area-rectangle-ii/)
- [ ] [CSES 2190 · Line Segment Intersection](https://cses.fi/problemset/task/2190)


### 122. Meet in the Middle

> **Signal:** n ≈ 40 → split in halves, enumerate 2^(n/2) each, combine with sort/binary search.

🟢 **Easy** — build familiarity
- [ ] [LC 454 · 4Sum II](https://leetcode.com/problems/4sum-ii/)

🟡 **Medium** — learn variations
- [ ] [CSES 1628 · Meet in the Middle](https://cses.fi/problemset/task/1628)
- [ ] [LC 1755 · Closest Subsequence Sum](https://leetcode.com/problems/closest-subsequence-sum/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 2035 · Partition Array Into Two Arrays to Minimize Sum Difference](https://leetcode.com/problems/partition-array-into-two-arrays-to-minimize-sum-difference/)
- [ ] [LC 805 · Split Array With Same Average](https://leetcode.com/problems/split-array-with-same-average/)


### 123. Reservoir Sampling

> **Signal:** Uniform pick from a stream of unknown length; randomisation basics.

🟢 **Easy** — build familiarity
- [ ] [LC 382 · Linked List Random Node](https://leetcode.com/problems/linked-list-random-node/)
- [ ] [LC 384 · Shuffle an Array](https://leetcode.com/problems/shuffle-an-array/)

🟡 **Medium** — learn variations
- [ ] [LC 398 · Random Pick Index](https://leetcode.com/problems/random-pick-index/)
- [ ] [LC 528 · Random Pick with Weight](https://leetcode.com/problems/random-pick-with-weight/)
- [ ] [LC 470 · Implement Rand10() Using Rand7()](https://leetcode.com/problems/implement-rand10-using-rand7/)
- [ ] [LC 519 · Random Flip Matrix](https://leetcode.com/problems/random-flip-matrix/)

🔴 **Hard / Mixed** — recognise it without being told
- [ ] [LC 710 · Random Pick with Blacklist](https://leetcode.com/problems/random-pick-with-blacklist/)
- [ ] [LC 497 · Random Point in Non-overlapping Rectangles](https://leetcode.com/problems/random-point-in-non-overlapping-rectangles/)


### 🧩 Stage 10 mixed test — identify the pattern yourself

No labels. Read each problem, write down the pattern *before* opening the key.

1. [ ] [LC 1442 · Count Triplets That Can Form Two Arrays of Equal XOR](https://leetcode.com/problems/count-triplets-that-can-form-two-arrays-of-equal-xor/)
2. [ ] [LC 1590 · Make Sum Divisible by P](https://leetcode.com/problems/make-sum-divisible-by-p/)
3. [ ] [LC 2183 · Count Array Pairs Divisible by K](https://leetcode.com/problems/count-array-pairs-divisible-by-k/)
4. [ ] [LC 2564 · Substring XOR Queries](https://leetcode.com/problems/substring-xor-queries/)
5. [ ] [LC 2659 · Make Array Empty](https://leetcode.com/problems/make-array-empty/)
6. [ ] [LC 1157 · Online Majority Element In Subarray](https://leetcode.com/problems/online-majority-element-in-subarray/)
7. [ ] [LC 2213 · Longest Substring of One Repeating Character](https://leetcode.com/problems/longest-substring-of-one-repeating-character/)
8. [ ] [LC 1977 · Number of Ways to Separate Numbers](https://leetcode.com/problems/number-of-ways-to-separate-numbers/)
9. [ ] [LC 1782 · Count Pairs Of Nodes](https://leetcode.com/problems/count-pairs-of-nodes/)
10. [ ] [LC 2949 · Count Beautiful Substrings II](https://leetcode.com/problems/count-beautiful-substrings-ii/)

<details><summary>Answer key</summary>

1. **Count Triplets That Can Form Two Arrays of Equal XOR** → Prefix XOR + hashing
2. **Make Sum Divisible by P** → Modular prefix sums
3. **Count Array Pairs Divisible by K** → GCD counting
4. **Substring XOR Queries** → Bit manipulation + precomputed substrings
5. **Make Array Empty** → Fenwick tree over positions
6. **Online Majority Element In Subarray** → Segment tree / randomisation
7. **Longest Substring of One Repeating Character** → Segment tree with custom merge
8. **Number of Ways to Separate Numbers** → String DP + LCP array
9. **Count Pairs Of Nodes** → Counting + two pointers (looks like graphs)
10. **Count Beautiful Substrings II** → Number theory + prefix hashing

</details>

