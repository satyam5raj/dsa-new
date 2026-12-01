/*
 * ============================================================================
 *  MEDIUM 04 : REPLACE WORDS                                  LeetCode #648
 *  https://leetcode.com/problems/replace-words/
 *  Stage 5 · Pattern 51 · Trie
 *  Run:  java M04_ReplaceWords.java
 * ============================================================================
 *
 *  PROBLEM
 *    Replace every word in the sentence by its SHORTEST root from the dictionary (a root
 *    is a prefix); keep words that have no root.
 *      dict ["cat","bat","rat"], "the cattle was rattled by the battery"
 *      -> "the cat was rat by the bat"
 *
 *  HOW TO THINK ABOUT IT
 *    For each word, the answer is the first prefix (shortest) that is a dictionary root.
 *      HashSet: try prefixes of length 1, 2, ... -> O(L^2) per word (substring cost).
 *      Trie: walk the word's letters; the FIRST end-marked node is the shortest root; stop
 *            there, or stop when the path breaks -> O(L) per word.
 *
 *        "cattle": c -> a -> t (end: "cat") -> replace with "cat"
 *
 *  APPROACH 1 · EVERY ROOT FOR EVERY WORD (startsWith)    Time O(W · R · L)
 *  APPROACH 2 · HASH SET OF ROOTS, PREFIXES BY LENGTH     Time O(W · L^2)
 *  APPROACH 3 · TRIE, STOP AT THE FIRST END (best)        Time O(total chars)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each word, check each root with startsWith and keep the shortest match."
 *    Set:   "Try word prefixes from shortest to longest against a set."
 *    Trie:  "Put roots in a trie; walk each word until I hit a word-end (replace) or a missing child
 *            (keep the word)."
 *
 *  EDGE CASES   roots that are prefixes of other roots ("a" and "aa"); words shorter than roots.
 * ============================================================================
 */

import java.util.*;

public class M04_ReplaceWords {

    static String brute(List<String> dict, String sentence) {
        StringBuilder sb = new StringBuilder();
        for (String w : sentence.split(" ")) {
            String best = w;
            for (String root : dict) if (w.startsWith(root) && root.length() < best.length()) best = root;
            if (sb.length() > 0) sb.append(' ');
            sb.append(best);
        }
        return sb.toString();
    }

    static String viaSet(List<String> dict, String sentence) {
        Set<String> roots = new HashSet<>(dict);
        StringBuilder sb = new StringBuilder();
        for (String w : sentence.split(" ")) {
            String out = w;
            for (int k = 1; k <= w.length(); k++) if (roots.contains(w.substring(0, k))) { out = w.substring(0, k); break; }
            if (sb.length() > 0) sb.append(' ');
            sb.append(out);
        }
        return sb.toString();
    }

    static class Node { Node[] next = new Node[26]; boolean end; }
    static String replaceWords(List<String> dictionary, String sentence) {
        Node root = new Node();
        for (String d : dictionary) {
            Node n = root;
            for (char c : d.toCharArray()) { if (n.next[c - 'a'] == null) n.next[c - 'a'] = new Node(); n = n.next[c - 'a']; }
            n.end = true;
        }
        StringBuilder sb = new StringBuilder();
        for (String w : sentence.split(" ")) {
            if (sb.length() > 0) sb.append(' ');
            Node n = root;
            int k = 0;
            while (k < w.length() && n.next[w.charAt(k) - 'a'] != null && !n.end) n = n.next[w.charAt(k++) - 'a'];
            sb.append(n.end ? w.substring(0, k) : w);                  // shortest root found, or none
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        check("example 1", "the cat was rat by the bat", replaceWords(List.of("cat", "bat", "rat"), "the cattle was rattled by the battery"));
        check("example 2", "a a b c", replaceWords(List.of("a", "b", "c"), "aadsfasf absbs bbab cadsfafs"));
        Random r = new Random(125);
        for (int t = 0; t < 300; t++) {
            List<String> dict = new ArrayList<>();
            for (int i = 0; i < 1 + r.nextInt(5); i++) dict.add(randString(r, 1 + r.nextInt(3), "ab"));
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < 1 + r.nextInt(6); i++) { if (i > 0) s.append(' '); s.append(randString(r, 1 + r.nextInt(5), "ab")); }
            String want = brute(dict, s.toString());
            same("set", want, viaSet(dict, s.toString()));
            same("trie", want, replaceWords(dict, s.toString()));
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
