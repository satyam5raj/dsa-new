# Pattern 10 · Sliding Window — Variable Size

## 1. Understand the concept — what problem does this pattern solve?
"Find the **longest / shortest** contiguous subarray or substring **such that** some condition holds" (at most k distinct, no repeats, sum ≥ target, at most k flips), or **count** such subarrays.

The window `[L, R]` grows by moving R and shrinks by moving L:

```
longest substring without repeats in "abcabcbb"

 a b c a b c b b
 L   R            "abc" valid, len 3
   L   R          'a' repeated → move L past the first 'a'
     L   R        ...
```

**It only works when validity is monotone:** if a window is valid, every smaller window inside it is valid too (or, for "shortest", every bigger window is). Then L never needs to move backwards, so each index enters once and leaves once.

Recognise it when: "longest/shortest/number of subarrays", "at most k", "contains all of", **non-negative** numbers for sum conditions.

> With negative numbers a sum condition is NOT monotone (adding an element can lower the sum). Use prefix sums + HashMap (pattern 07) or a monotonic deque (pattern 19).

## 2. Understand brute force
Try every (L, R) pair: O(n²) windows, often O(n³) if each is re-checked from scratch. Slightly better: fix L, extend R with incremental state, break when invalid: O(n²).

## 3. Understand optimisation — why the new approach is better
When the window becomes invalid, a bigger window starting at the same L is also invalid, so **L must move forward**, and it never has to come back. R moves n times and L moves at most n times: **O(n) total** (amortized), with O(1) or O(alphabet) state.

Counting trick: "exactly k" = atMost(k) − atMost(k−1), where atMost counts windows with `R − L + 1` per step.

## Templates
```java
// LONGEST valid window
for (int L = 0, R = 0; R < n; R++) {
    add(a[R]);
    while (!valid()) remove(a[L++]);     // shrink until valid again
    best = Math.max(best, R - L + 1);
}

// SHORTEST window that satisfies a condition
for (int L = 0, R = 0; R < n; R++) {
    add(a[R]);
    while (satisfied()) {                // shrink while still satisfied
        best = Math.min(best, R - L + 1);
        remove(a[L++]);
    }
}
```

## Interview talk
> "Brute force checks every substring, O(n²) or worse. Validity here is monotone: if a window breaks the rule, extending it can't fix it. So I expand R, and whenever the window becomes invalid I advance L until it's valid again. Each index is added and removed once, so it's O(n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 219 Contains Duplicate II](Easy/E01_ContainsDuplicateII.java) | O(n·k) → last-index map → window HashSet of size k |
| Easy | [E02 · LC 1446 Consecutive Characters](Easy/E02_ConsecutiveCharacters.java) | O(n²) → one pass run length |
| Medium | [M01 · LC 3 Longest Substring Without Repeating Characters](Medium/M01_LongestSubstringNoRepeat.java) | O(n³) → set window O(n) → last-index jump |
| Medium | [M02 · LC 209 Minimum Size Subarray Sum](Medium/M02_MinSizeSubarraySum.java) | O(n²) → prefix + binary search O(n log n) → window O(n) |
| Medium | [M03 · LC 424 Longest Repeating Character Replacement](Medium/M03_LongestRepeatingReplacement.java) | O(26·n²) → window with maxFreq O(n) |
| Medium | [M04 · LC 1004 Max Consecutive Ones III](Medium/M04_MaxConsecutiveOnesIII.java) | O(n²) → window with zero count → non-shrinking window |
| Medium | [M05 · LC 904 Fruit Into Baskets](Medium/M05_FruitIntoBaskets.java) | O(n²) → at-most-2-distinct window |
| Hard | [H01 · LC 76 Minimum Window Substring](Hard/H01_MinimumWindowSubstring.java) | O(n²·…) → window with `missing` counter O(n + m) |
| Hard | [H02 · LC 992 Subarrays with K Different Integers](Hard/H02_SubarraysKDifferent.java) | O(n²) → atMost(k) − atMost(k−1) O(n) → one-pass three pointers |
