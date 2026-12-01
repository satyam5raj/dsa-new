# Pattern 115 · Z Algorithm

## 1. Understand the concept — what problem does this pattern solve?
For every position i of a string, `z[i]` = the **length of the longest common prefix of s and s[i..]**:
```
s = a a b x a a b
z = 7 1 0 0 3 1 0      (z[0] is set to n by convention)
```
With z you can directly answer:
- **matching**: compute z of `pattern + '$' + text`. Every position with z ≥ |pattern| is an occurrence.
- **borders and periods**: suffix s[i..] equals a prefix ⇔ `z[i] == n − i`. That makes i a period, and n − i a border.
- **prefix-score sums**: Σ z[i] counts how much each suffix shares with the whole string (LC 2223).

## 2. Understand brute force
Compare s with s[i..] character by character for every i: O(n²).

## 3. Understand optimisation — why the new approach is better
Keep the rightmost window [l, r) that is known to match a prefix. For i inside it, `z[i] ≥ min(r − i, z[i − l])` for free (mirror information), and explicit comparisons only push r further right. Since r never moves left, the total is **O(n)**. It solves the same problems as KMP's prefix function, but it's often more direct for "suffix vs prefix" questions.

## Template
```java
int[] z = new int[n]; z[0] = n;
for (int i = 1, l = 0, r = 0; i < n; i++) {
    if (i < r) z[i] = Math.min(r - i, z[i - l]);
    while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
    if (i + z[i] > r) { l = i; r = i + z[i]; }
}
```

## Interview talk
> "z[i] is how far the suffix at i agrees with the whole string. Inside the rightmost matched window I can copy the answer from the mirrored position, and I only compare characters beyond the window's right edge. That edge only moves forward, so it's linear. Matching is z of pattern$text."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 28 Find the Index of the First Occurrence](Easy/E01_StrStr.java) *(revisited)* | z of needle$haystack |
| Medium | [M01 · LC 1392 Longest Happy Prefix](Medium/M01_LongestHappyPrefix.java) *(revisited)* | largest suffix with z[i] = n − i |
| Medium | [M02 · CSES 1733 Finding Periods](Medium/M02_FindingPeriods.java) | check each p O(n²) → z[p] == n − p |
| Hard | [H01 · LC 2223 Sum of Scores of Built Strings](Hard/H01_SumOfScores.java) | LCP of each suffix O(n²) → Σ z |
| Hard | [H02 · LC 3031 Minimum Time to Revert Word to Initial State II](Hard/H02_RevertWord.java) | startsWith per step O(n²) → z at multiples of k |
