# Pattern 09 · Sliding Window — Fixed Size

## 1. Understand the concept — what problem does this pattern solve?
"For **every contiguous block of exactly k** elements/characters, compute something (sum, average, distinct count, letter counts) and report the best or all matches."

Consecutive windows overlap in k−1 elements. So instead of recomputing, **add the element that enters on the right and remove the one that leaves on the left**:

```
k = 3
[ 1  3  2  6  -1  4 ]
 └─────┘              sum = 6
    └─────┘           sum = 6 - 1 + 6 = 11      (− leaving, + entering)
       └─────┘        sum = 11 - 3 + -1 = 7
```

Recognise it when: the problem says "subarray/substring **of length k**", "every window of size k", "anagram/permutation of p inside s" (window length = |p|).

## 2. Understand brute force
For each of the n−k+1 starting positions, recompute the window from scratch: O(n·k). For anagram checks, sort or count each window: O(n·k) or O(n·k log k).

## 3. Understand optimisation — why the new approach is better
Each step costs O(1) (one add, one remove), so the whole scan is **O(n)**, independent of k.
For "window equals a target count table", also maintain a counter `matches` = how many of the 26 letters currently match. Then each slide updates two letters and the check is `matches == 26`, O(1) instead of O(26).

## Template
```java
int sum = 0, best = Integer.MIN_VALUE;
for (int r = 0; r < n; r++) {
    sum += a[r];                     // element enters
    if (r >= k) sum -= a[r - k];     // element leaves
    if (r >= k - 1) best = Math.max(best, sum);   // window [r-k+1, r] is full
}
```

## Interview talk
> "Each window of size k overlaps the previous one in k−1 elements. Rather than recomputing, I add the new element and remove the one that fell out. That makes each step O(1) and the whole scan O(n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 643 Maximum Average Subarray I](Easy/E01_MaxAverageSubarray.java) | O(n·k) → rolling sum O(n) |
| Easy | [E02 · LC 1876 Substrings of Size Three with Distinct Characters](Easy/E02_SubstringsSizeThreeDistinct.java) | set per window → compare the 3 chars directly |
| Easy | [E03 · LC 1456 Max Vowels in a Substring of Given Length](Easy/E03_MaxVowelsInSubstring.java) | O(n·k) → rolling vowel count |
| Medium | [M01 · LC 567 Permutation in String](Medium/M01_PermutationInString.java) | sort every window → rolling counts → `matches` counter O(1) per step |
| Medium | [M02 · LC 438 Find All Anagrams in a String](Medium/M02_FindAllAnagrams.java) | count every window O(n·k) → rolling counts O(26·n) → `matches` O(n) |
| Medium | [M03 · LC 2461 Max Sum of Distinct Subarrays With Length K](Medium/M03_MaxSumDistinctSubarraysK.java) | set per window O(n·k) → rolling sum + count map |
| Hard | [H01 · LC 1423 Max Points You Can Obtain from Cards](Hard/H01_MaxPointsFromCards.java) | recursion O(2^k) → try all splits O(k²) → window of n−k in the middle / split sliding O(k) |
| Hard | [H02 · LC 30 Substring with Concatenation of All Words](Hard/H02_SubstringConcatenationAllWords.java) | check every start O(n·m·w) → word-sized window per offset O(n·w) |
