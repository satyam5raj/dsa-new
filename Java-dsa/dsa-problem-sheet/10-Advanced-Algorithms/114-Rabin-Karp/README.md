# Pattern 114 · Rabin-Karp (rolling hash)

## 1. Understand the concept — what problem does this pattern solve?
You need to **compare many substrings or subarrays quickly**: find a pattern, detect repeats, check two halves for equality, find common pieces. Map each window to a number (a polynomial hash) that can be **slid** in O(1):
```
H(s[i..i+L)) = s[i]·B^(L−1) + s[i+1]·B^(L−2) + … + s[i+L−1]      (mod M)
slide:  H' = (H − s[i]·B^(L−1)) · B + s[i+L]
prefix form:  H(l, r) = P[r] − P[l]·B^(r−l)   → any substring's hash in O(1)
```
Equal strings give equal hashes. Unequal strings **collide** only with probability about 1/M per comparison. Use two moduli (or verify on a match) to make that negligible.

Typical combination: **binary search on the length + a hash set** for "longest repeated / common substring". That works because if length L works, so does L − 1 (monotone).

## 2. Understand brute force
Compare substrings character by character: O(L) each, so O(n·L) to O(n³) overall. Or keep sets of actual substrings, which costs O(n·L) memory.

## 3. Understand optimisation — why the new approach is better
Each window's hash costs O(1) to slide, so scanning all windows of a length is O(n). Comparing two substrings is O(1) via prefix hashes. Binary search adds a log factor. Memory is a set of longs instead of strings.

## Template
```java
long[] P = new long[n + 1], pw = new long[n + 1]; pw[0] = 1;
for (int i = 0; i < n; i++) { P[i + 1] = (P[i] * B + s[i]) % M; pw[i + 1] = pw[i] * B % M; }
long hash(int l, int r) { return ((P[r] - P[l] * pw[r - l]) % M + M) % M; }     // s[l..r)
```

## Interview talk
> "I'll give every substring a polynomial hash that I can compute in O(1) from prefix hashes. Equal substrings have equal hashes. I use two moduli so a false match is astronomically unlikely, and I can verify on a hit if needed. For 'longest repeated' I binary-search the length and look for a duplicate hash at each length."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 28 Find the Index of the First Occurrence](Easy/E01_StrStr.java) *(revisited)* | compare every window → rolling hash + verify |
| Medium | [M01 · LC 187 Repeated DNA Sequences](Medium/M01_RepeatedDNA.java) | set of substrings → 2-bit rolling code |
| Medium | [M02 · LC 718 Maximum Length of Repeated Subarray](Medium/M02_MaxRepeatedSubarray.java) | O(n·m) DP → binary search + rolling hash |
| Hard | [H01 · LC 1044 Longest Duplicate Substring](Hard/H01_LongestDuplicateSubstring.java) | all pairs of substrings → binary search + hash set |
| Hard | [H02 · LC 1316 Distinct Echo Substrings](Hard/H02_DistinctEchoSubstrings.java) | compare halves char by char → O(1) hash comparisons |
| Hard | [H03 · LC 1923 Longest Common Subpath](Hard/H03_LongestCommonSubpath.java) | check every length/path → binary search + set intersection |
