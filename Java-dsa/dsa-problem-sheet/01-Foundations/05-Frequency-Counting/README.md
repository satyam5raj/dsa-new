# Pattern 05 · Frequency Counting

## 1. Understand the concept — what problem does this pattern solve?
Problems where **order doesn't matter, only how many times each thing appears**: anagrams, ransom notes, "first unique", "most frequent", "can we build X from these letters", "make all counts equal".

The move: **count first, then answer from the counts.**

```
"balloon"  →  b:1  a:1  l:2  o:2  n:1
                       ↓
           answer computed from this table, not the string
```

Tools:
- `int[26]` for lowercase letters (`cnt[c - 'a']++`): fastest, no boxing.
- `int[128]` / `int[256]` for ASCII.
- `HashMap<T, Integer>` with `map.merge(x, 1, Integer::sum)` for anything else.
- **Frequency of frequencies** (`count → how many values have that count`) for "are all counts equal?" questions.
- **Boyer-Moore voting** when you need the majority with O(1) space.

## 2. Understand brute force
For each element, **count it by scanning the whole input again**: O(n²). Or try every subarray/substring and recount from scratch: O(n²·k) or worse.

## 3. Understand optimisation — why the new approach is better
- One pass builds the table: O(n). Every later question about counts is O(1) or O(alphabet).
- Keep counts **incrementally** (add the new element, remove the old one) instead of recounting: this leads straight to sliding windows (patterns 9–10).
- When the alphabet is tiny (26), iterate over **pairs of letters** (26² = 676) and turn the problem into a simpler one per pair (LC 2272 → Kadane).

## Interview talk
> "Order doesn't matter, only counts. I'll count characters in an int[26] in one pass, then answer from the counts. That's O(n) time and O(1) space because the alphabet is fixed."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 383 Ransom Note](Easy/E01_RansomNote.java) | remove letters from a list O(n·m) → HashMap → int[26] |
| Easy | [E02 · LC 387 First Unique Character](Easy/E02_FirstUniqueCharacter.java) | O(n²) → count then scan → first-index array |
| Easy | [E03 · LC 1189 Maximum Number of Balloons](Easy/E03_MaxNumberOfBalloons.java) | build words repeatedly → count / required ratio |
| Medium | [M01 · LC 229 Majority Element II](Medium/M01_MajorityElementII.java) | O(n²) → HashMap O(n) space → Boyer-Moore O(1) space |
| Medium | [M02 · LC 1647 Min Deletions for Unique Frequencies](Medium/M02_MinDeletionsUniqueFrequencies.java) | exhaustive → greedy with a used-set → sort descending |
| Medium | [M03 · LC 2131 Longest Palindrome from Two-Letter Words](Medium/M03_LongestPalindromeTwoLetterWords.java) | pair by searching a list O(n²) → count map → 26×26 array |
| Hard | [H01 · LC 1224 Maximum Equal Frequency](Hard/H01_MaximumEqualFrequency.java) | recheck every prefix O(n²) → count + frequency-of-count O(n) |
| Hard | [H02 · LC 2272 Substring With Largest Variance](Hard/H02_SubstringWithLargestVariance.java) | all substrings O(26·n²) → Kadane per letter pair O(26²·n) |
