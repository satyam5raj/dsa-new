# Pattern 113 · KMP (prefix function)

## 1. Understand the concept — what problem does this pattern solve?
**Find a pattern inside a text** without re-checking characters, and answer questions about a string's **borders** (prefixes that are also suffixes). The key array is the prefix function:
```
lps[i] = length of the longest proper prefix of p[0..i] that is also a suffix of p[0..i]
p = a b a b a c a
lps 0 0 1 2 3 0 1
```
On a mismatch after matching j characters, you don't restart. You fall back to `j = lps[j−1]`, which is the longest border that is still matched.

What lps answers directly:
- the longest happy prefix (= `lps[n−1]`);
- **all borders** (follow the chain `lps[n−1], lps[lps[n−1]−1], …`);
- the smallest period (`n − lps[n−1]`);
- **pattern search**: run lps over `pattern + '#' + text`, or with the two-pointer matcher.

## 2. Understand brute force
Try every alignment and compare character by character: O(n·m). On inputs like `aaaa…ab` vs `aaab` it re-reads the same characters again and again.

## 3. Understand optimisation — why the new approach is better
The text pointer **never moves backward**, and the pattern pointer only falls back along borders. The total work is O(n + m), with O(m) extra space. The same machinery runs on any sequence. It works on a **path in a tree** (1367), and on `s + '#' + reverse(s)` to find the longest palindromic prefix (214).

## Template
```java
int[] lps = new int[m];
for (int i = 1, len = 0; i < m; ) {
    if (p.charAt(i) == p.charAt(len)) lps[i++] = ++len;
    else if (len > 0) len = lps[len - 1];
    else lps[i++] = 0;
}
for (int i = 0, j = 0; i < n; ) {                 // search
    if (t.charAt(i) == p.charAt(j)) { i++; j++; if (j == m) { /* match at i − m */ j = lps[j - 1]; } }
    else if (j > 0) j = lps[j - 1]; else i++;
}
```

## Interview talk
> "When a mismatch happens after j matched characters, the text I've read already tells me the longest prefix of the pattern that's still matched: the longest border of the matched part. lps precomputes that, so the text pointer never goes back. O(n + m)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 28 Find the Index of the First Occurrence in a String](Easy/E01_StrStr.java) | try every alignment → KMP |
| Easy | [E02 · CSES 1753 String Matching](Easy/E02_StringMatching.java) | count at every alignment → KMP count |
| Medium | [M01 · LC 459 Repeated Substring Pattern](Medium/M01_RepeatedSubstringPattern.java) | try divisors → (s+s) trick → lps period |
| Medium | [M02 · LC 686 Repeated String Match](Medium/M02_RepeatedStringMatch.java) | grow and indexOf → KMP on q or q+1 copies |
| Medium | [M03 · LC 1367 Linked List in Binary Tree](Medium/M03_LinkedListInBinaryTree.java) | DFS from every node → KMP state along tree paths |
| Hard | [H01 · LC 214 Shortest Palindrome](Hard/H01_ShortestPalindrome.java) | check each prefix → lps of s#rev(s) |
| Hard | [H02 · LC 1392 Longest Happy Prefix](Hard/H02_LongestHappyPrefix.java) | compare every prefix/suffix → lps[n−1] |
| Hard | [H03 · CSES 1732 Finding Borders](Hard/H03_FindingBorders.java) | compare every length → follow the lps chain |
