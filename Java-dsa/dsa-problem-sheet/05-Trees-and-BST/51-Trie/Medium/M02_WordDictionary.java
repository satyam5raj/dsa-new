/*
 * ============================================================================
 *  MEDIUM 02 : DESIGN ADD AND SEARCH WORDS DATA STRUCTURE     LeetCode #211
 *  https://leetcode.com/problems/design-add-and-search-words-data-structure/
 *  Stage 5 · Pattern 51 · Trie
 *  Run:  java M02_WordDictionary.java
 * ============================================================================
 *
 *  PROBLEM
 *    addWord(word); search(pattern) where '.' matches any one letter (≤ 2 dots per query).
 *      add bad, dad, mad; search "pad" -> false, "bad" -> true, ".ad" -> true, "b.." -> true
 *
 *  HOW TO THINK ABOUT IT
 *    Trie DFS: a normal letter follows exactly one child; a '.' branches into ALL
 *    existing children. Branching happens only at dots, so with ≤ 2 dots the search is
 *    cheap.
 *
 *    Bucket by length (alternative): only compare against words of the same length.
 *
 *  APPROACH 1 · SCAN ALL WORDS, CHAR-BY-CHAR MATCH         search O(N · L)
 *  APPROACH 2 · WORDS BUCKETED BY LENGTH                   search O(N_len · L)
 *  APPROACH 3 · TRIE + DFS ON DOTS (best)                  search O(L) without dots, O(26^d · L) worst
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan:   "Compare the pattern to every stored word of the same length."
 *    Bucket: "Group words by length first to skip impossible ones."
 *    Trie:   "Walk the trie; on a letter take that child; on '.', try every child recursively;
 *             succeed if a path ends at a word-end node."
 *
 *  EDGE CASES   all dots; pattern longer than any word; prefix of a word (must end at an end node).
 * ============================================================================
 */

import java.util.*;

public class M02_WordDictionary {

    static class Scan {
        final List<String> words = new ArrayList<>();
        void addWord(String w) { words.add(w); }
        boolean search(String p) {
            for (String w : words) {
                if (w.length() != p.length()) continue;
                boolean ok = true;
                for (int i = 0; i < w.length() && ok; i++) ok = p.charAt(i) == '.' || p.charAt(i) == w.charAt(i);
                if (ok) return true;
            }
            return false;
        }
    }

    static class Bucketed {
        final Map<Integer, List<String>> byLen = new HashMap<>();
        void addWord(String w) { byLen.computeIfAbsent(w.length(), k -> new ArrayList<>()).add(w); }
        boolean search(String p) {
            for (String w : byLen.getOrDefault(p.length(), List.of())) {
                boolean ok = true;
                for (int i = 0; i < w.length() && ok; i++) ok = p.charAt(i) == '.' || p.charAt(i) == w.charAt(i);
                if (ok) return true;
            }
            return false;
        }
    }

    static class WordDictionary {
        static class Node { Node[] next = new Node[26]; boolean end; }
        private final Node root = new Node();
        void addWord(String word) {
            Node n = root;
            for (char c : word.toCharArray()) { if (n.next[c - 'a'] == null) n.next[c - 'a'] = new Node(); n = n.next[c - 'a']; }
            n.end = true;
        }
        boolean search(String word) { return dfs(root, word, 0); }
        private boolean dfs(Node n, String p, int i) {
            if (n == null) return false;
            if (i == p.length()) return n.end;
            char c = p.charAt(i);
            if (c != '.') return dfs(n.next[c - 'a'], p, i + 1);
            for (Node child : n.next) if (child != null && dfs(child, p, i + 1)) return true;   // branch on '.'
            return false;
        }
    }

    public static void main(String[] args) {
        WordDictionary d = new WordDictionary();
        d.addWord("bad"); d.addWord("dad"); d.addWord("mad");
        check("example", List.of(false, true, true, true), List.of(d.search("pad"), d.search("bad"), d.search(".ad"), d.search("b..")));
        Random r = new Random(123);
        for (int round = 0; round < 60; round++) {
            Scan a = new Scan(); Bucketed b = new Bucketed(); WordDictionary c = new WordDictionary();
            for (int op = 0; op < 50; op++) {
                if (r.nextBoolean()) { String w = randString(r, 1 + r.nextInt(4), "abc"); a.addWord(w); b.addWord(w); c.addWord(w); }
                else {
                    String p = randString(r, 1 + r.nextInt(4), "abc..");
                    boolean want = a.search(p);
                    same("bucket " + p, want, b.search(p));
                    same("trie " + p, want, c.search(p));
                }
            }
        }
        summary();
    }

    // ─────────────────────────── tiny test helper ───────────────────────────
    static int passed = 0, total = 0;

    static void check(String label, Object expected, Object actual) {
        String e = fmt(expected), a = fmt(actual);
        total++; if (e.equals(a)) passed++;
        System.out.printf("   %s  %-44s -> %s%s%n", e.equals(a) ? "PASS" : "FAIL", label, a,
                e.equals(a) ? "" : "   (expected " + e + ")");
    }

    /** Silent check used by random tests: prints only when something is wrong. */
    static void same(String label, Object expected, Object actual) {
        String e = fmt(expected), a = fmt(actual);
        total++; if (e.equals(a)) passed++;
        else System.out.printf("   FAIL  %s -> %s   (expected %s)%n", label, a, e);
    }

    static String fmt(Object o) {
        if (o instanceof int[] x) return Arrays.toString(x);
        if (o instanceof long[] x) return Arrays.toString(x);
        if (o instanceof double[] x) return Arrays.toString(x);
        if (o instanceof boolean[] x) return Arrays.toString(x);
        if (o instanceof char[] x) return new String(x);
        if (o instanceof Object[] x) return Arrays.deepToString(x);
        if (o instanceof Double d) return String.format("%.5f", d);
        if (o instanceof Collection<?> c) { StringJoiner j = new StringJoiner(", ", "[", "]"); for (Object x : c) j.add(fmt(x)); return j.toString(); }
        return String.valueOf(o);
    }

    static int[] randArray(Random r, int n, int lo, int hi) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = lo + r.nextInt(hi - lo + 1);
        return a;
    }

    static String randString(Random r, int n, String alphabet) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(alphabet.charAt(r.nextInt(alphabet.length())));
        return sb.toString();
    }

    static void summary() {
        System.out.println("   " + passed + "/" + total + " checks passed");
        if (passed != total) System.exit(1);
    }
}
