# Pattern 03 · String Manipulation

## 1. Understand the concept — what problem does this pattern solve?
Problems where the input is text and the work is **reading, comparing, rebuilding or parsing** it: reversing, palindromes, common prefixes, splitting words, converting to numbers, formatting lines.

Java essentials:
- `String` is **immutable**. `s = s + c` in a loop copies the whole string each time → O(n²).
- `StringBuilder` is a growable char buffer: `append` is amortized O(1), `reverse()` is O(n).
- `char[] a = s.toCharArray()` lets you swap characters in place.
- `Character.isLetterOrDigit`, `Character.toLowerCase`, `c - '0'` for digit values.
- `s.charAt(i)` is O(1); `s.substring(a, b)` copies (O(b-a)).

Recognise it when: the problem talks about characters, words, prefixes, palindromes, parsing ("convert", "valid number"), or formatting.

```
two ends inward:     r a c e c a r        L→       ←R    compare, move both
build, don't concat: StringBuilder sb ── append ── append ── toString()
parse left to right: "  -042abc"  →  skip spaces → sign → digits → stop
```

## 2. Understand brute force
The brute force usually **creates new strings at every step**: concatenation in a loop, `substring` copies, building a cleaned/reversed copy and comparing, or using `split`/regex for everything. It's easy to write but wastes O(n) memory per step, and sometimes O(n²) time.

## 3. Understand optimisation — why the new approach is better
- **Two pointers on the original string** instead of building a cleaned/reversed copy → O(1) space.
- **StringBuilder / char[]** instead of `+=` → O(n) instead of O(n²).
- **Single left-to-right scan with explicit states** for parsing → handles every edge case explicitly and avoids regex overhead.
- **Compare column by column** (vertical scanning) and stop at the first mismatch.

## Interview talk
> "Strings are immutable in Java, so I avoid concatenating in a loop. I'll use two pointers on the original string, which is O(n) time and O(1) extra space, instead of building a reversed copy."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 344 Reverse String](Easy/E01_ReverseString.java) | new array → two pointers in place |
| Easy | [E02 · LC 125 Valid Palindrome](Easy/E02_ValidPalindrome.java) | cleaned + reversed copy O(n) space → two pointers O(1) |
| Easy | [E03 · LC 14 Longest Common Prefix](Easy/E03_LongestCommonPrefix.java) | test every prefix length → horizontal shrink → vertical scan / sort first+last |
| Medium | [M01 · LC 151 Reverse Words in a String](Medium/M01_ReverseWords.java) | split + reverse list → manual scan from the end → in-place char[] reversal |
| Medium | [M02 · LC 6 Zigzag Conversion](Medium/M02_ZigzagConversion.java) | 2D grid simulation → row buckets → direct index math |
| Medium | [M03 · LC 8 String to Integer (atoi)](Medium/M03_StringToInteger.java) | parse with long/BigInteger → int-only overflow check |
| Hard | [H01 · LC 68 Text Justification](Hard/H01_TextJustification.java) | string concatenation → greedy line packing with StringBuilder |
| Hard | [H02 · LC 65 Valid Number](Hard/H02_ValidNumber.java) | regex → one-pass flags → DFA state table |
