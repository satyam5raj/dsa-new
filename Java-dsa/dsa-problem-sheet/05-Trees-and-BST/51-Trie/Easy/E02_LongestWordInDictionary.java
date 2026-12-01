/*
 * ============================================================================
 *  EASY 02 : LONGEST WORD IN DICTIONARY                       LeetCode #720
 *  https://leetcode.com/problems/longest-word-in-dictionary/
 *  Stage 5 · Pattern 51 · Trie
 *  Run:  java E02_LongestWordInDictionary.java
 * ============================================================================
 *
 *  PROBLEM
 *    Longest word that can be built ONE CHARACTER AT A TIME by other words in the list
 *    (every prefix is also a word). Ties -> lexicographically smallest.
 *      ["w","wo","wor","worl","world"] -> "world"
 *      ["a","banana","app","appl","ap","apply","apple"] -> "apple"
 *
 *  HOW TO THINK ABOUT IT
 *    Trie: insert all words. A word is buildable iff EVERY node on its path is marked as
 *    the end of a word. DFS from the root only through end-marked children; the deepest
 *    node reached is the answer. Visiting children a..z, the first deepest node found is
 *    the lexicographically smallest.
 *        root -> a* -> p* -> p* -> l* -> e*  ✓ "apple"     (b is not a word -> banana unreachable)
 *                                   \-> y*  "apply" same length, larger
 *
 *  APPROACH 1 · FOR EACH WORD, CHECK ALL PREFIXES IN A SET     Time O(Σ L^2)  Space O(Σ L)
 *  APPROACH 2 · SORT + SET OF BUILDABLE WORDS                  Time O(Σ L log n)
 *  APPROACH 3 · TRIE + DFS THROUGH END NODES (best)            Time O(Σ L)    Space O(Σ L)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:  "Put all words in a set; a word is valid if each prefix is in the set."
 *    Sort: "Sorted order puts prefixes first; a word is buildable if its word-minus-last-char is
 *           already marked buildable."
 *    Trie: "Insert words; DFS only into children that end a word; the deepest such node (first in
 *           alphabetical order) is the answer."
 *
 *  EDGE CASES   no single-letter word -> ""; ties.
 * ============================================================================
 */

import java.util.*;

public class E02_LongestWordInDictionary {

    static String viaSet(String[] words) {
        Set<String> set = new HashSet<>(Arrays.asList(words));
        String best = "";
        for (String w : words) {
            boolean ok = true;
            for (int k = 1; k < w.length() && ok; k++) ok = set.contains(w.substring(0, k));
            if (ok && (w.length() > best.length() || (w.length() == best.length() && w.compareTo(best) < 0))) best = w;
        }
        return best;
    }

    static String viaSort(String[] words) {
        String[] a = words.clone(); Arrays.sort(a);
        Set<String> built = new HashSet<>(List.of(""));
        String best = "";
        for (String w : a)
            if (built.contains(w.substring(0, w.length() - 1))) {
                built.add(w);
                if (w.length() > best.length()) best = w;            // sorted: first of a length is smallest
            }
        return best;
    }

    static class Node { Node[] next = new Node[26]; String word; }
    static String longestWord(String[] words) {
        Node root = new Node();
        for (String w : words) {
            Node n = root;
            for (char c : w.toCharArray()) { if (n.next[c - 'a'] == null) n.next[c - 'a'] = new Node(); n = n.next[c - 'a']; }
            n.word = w;
        }
        String[] best = {""};
        dfs(root, best);
        return best[0];
    }
    private static void dfs(Node n, String[] best) {
        for (Node c : n.next)
            if (c != null && c.word != null) {                      // only through complete words
                if (c.word.length() > best[0].length()) best[0] = c.word;
                dfs(c, best);
            }
    }

    public static void main(String[] args) {
        check("example 1", "world", longestWord(new String[]{"w", "wo", "wor", "worl", "world"}));
        check("example 2", "apple", longestWord(new String[]{"a", "banana", "app", "appl", "ap", "apply", "apple"}));
        Random r = new Random(121);
        for (int t = 0; t < 400; t++) {
            Set<String> s = new LinkedHashSet<>();
            int n = 1 + r.nextInt(15);
            while (s.size() < n) s.add(randString(r, 1 + r.nextInt(4), "abc"));
            String[] w = s.toArray(new String[0]);
            String want = viaSet(w);
            same("sort", want, viaSort(w));
            same("trie", want, longestWord(w));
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
