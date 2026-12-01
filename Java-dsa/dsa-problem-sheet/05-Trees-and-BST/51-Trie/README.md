# Pattern 51 · Trie

## 1. Understand the concept — what problem does this pattern solve?
A **trie (prefix tree)** stores strings character by character; all words that share a prefix share the path for that prefix.
```
insert "car", "cat", "dog":
        (root)
        /    \
       c      d
       |      |
       a      o
      / \     |
     r*  t*   g*        * = end of a word
```
It answers prefix questions in **O(length of the query)**, independent of how many words are stored: "is this a prefix?", "all words starting with…", "shortest stored root of this word", "walk many words at once" (Word Search II).
**Binary tries** store numbers bit by bit (most significant first) for XOR maximisation: at each level take the opposite bit if it exists.

## 2. Understand brute force
Compare the query against every word (`startsWith` on each) → O(N·L) per query. For XOR, try all pairs → O(n²).

## 3. Understand optimisation — why the new approach is better
- Shared prefixes are stored and walked **once**; a query costs O(L).
- Extra data on nodes (count of words passing through, best word, list of top suggestions) answers aggregate questions without scanning.
- Binary trie: a greedy bit-by-bit choice gives the max XOR with any stored number in O(32).
- Offline sorting (queries by limit) + incremental insertion handles constrained XOR queries.

## Template
```java
class Node { Node[] next = new Node[26]; boolean end; }
void insert(String w) {
    Node n = root;
    for (char c : w.toCharArray()) {
        if (n.next[c - 'a'] == null) n.next[c - 'a'] = new Node();
        n = n.next[c - 'a'];
    }
    n.end = true;
}
```

## Interview talk
> "Many strings, prefix questions: a trie. Each node has 26 children and an end flag. Insert and lookup are O(word length), and words with a common prefix share nodes. For XOR problems I use the same idea on bits, greedily taking the opposite bit when that child exists."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 14 Longest Common Prefix](Easy/E01_LongestCommonPrefix.java) | vertical scan → sort + compare first/last → trie single-child walk |
| Easy | [E02 · LC 720 Longest Word in Dictionary](Easy/E02_LongestWordInDictionary.java) | check every prefix in a set → sort + set → trie DFS through end nodes |
| Medium | [M01 · LC 208 Implement Trie](Medium/M01_ImplementTrie.java) | list of words + startsWith scans → array-children trie |
| Medium | [M02 · LC 211 Add and Search Words](Medium/M02_WordDictionary.java) | regex/scan every word → trie DFS branching only on '.' |
| Medium | [M03 · LC 1268 Search Suggestions System](Medium/M03_SearchSuggestions.java) | filter all products per prefix → sort + binary search → trie with top-3 per node |
| Medium | [M04 · LC 648 Replace Words](Medium/M04_ReplaceWords.java) | every root per word → hash set of prefixes → trie shortest root |
| Medium | [M05 · LC 421 Maximum XOR of Two Numbers](Medium/M05_MaxXorTwoNumbers.java) | all pairs O(n²) → binary trie greedy O(32n) → prefix-set bit by bit |
| Hard | [H01 · LC 212 Word Search II](Hard/H01_WordSearchII.java) *(revisited)* | trie-guided DFS with pruning |
| Hard | [H02 · LC 336 Palindrome Pairs](Hard/H02_PalindromePairs.java) | all pairs O(n²·L) → reversed-word hashmap + split points O(n·L²) |
| Hard | [H03 · LC 1707 Max XOR With an Element From Array](Hard/H03_MaxXorWithLimit.java) | per query scan → offline sort + incremental binary trie |
