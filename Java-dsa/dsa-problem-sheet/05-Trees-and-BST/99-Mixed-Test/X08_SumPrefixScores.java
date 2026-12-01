/*
 * ============================================================================
 *  MIXED 08 : SUM OF PREFIX SCORES OF STRINGS                 LeetCode #2416
 *  https://leetcode.com/problems/sum-of-prefix-scores-of-strings/
 *  Stage 5 · Mixed Test   ->  PATTERN: Trie with pass-through counts
 *  Run:  java X08_SumPrefixScores.java
 * ============================================================================
 *
 *  PROBLEM
 *    score(p) = number of words having p as a prefix. For each word, return the sum of
 *    scores of all its non-empty prefixes. n ≤ 1000 words, length ≤ 1000.
 *      ["abc","ab","bc","b"] -> [5,4,3,2]
 *        "abc": a(2) + ab(2) + abc(1) = 5
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "how many words share this prefix", for every prefix of every word -> a trie where
 *    each node counts the words passing through it.
 *
 *  HOW TO THINK ABOUT IT
 *    Insert every word, incrementing count at each node along its path. Then each
 *    word's answer is the sum of counts along its own path.
 *        root -a(2)-> -b(2)-> -c(1)        root -b(2)-> -c(1)
 *        "abc" = 2 + 2 + 1 = 5             "bc" = 2 + 1 = 3
 *
 *  APPROACH 1 · FOR EACH PREFIX, COUNT MATCHING WORDS     Time O(n^2 · L^2)
 *  APPROACH 2 · HASHMAP OF ALL PREFIX STRINGS             Time O(n · L^2) (substring cost)
 *  APPROACH 3 · TRIE WITH COUNTS (pattern, best)          Time O(n · L)    Space O(n · L)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each prefix of each word, scan all words with startsWith."
 *    Map:   "Count every prefix string in a hashmap, then sum per word — substrings cost O(L) each."
 *    Trie:  "Insert words, bumping a counter on every node passed. A word's answer is the sum of the
 *            counters on its path. No substrings are created."
 *
 *  EDGE CASES   duplicate words (both count); single-letter words.
 * ============================================================================
 */

import java.util.*;

public class X08_SumPrefixScores {

    static int[] brute(String[] words) {
        int[] res = new int[words.length];
        for (int i = 0; i < words.length; i++)
            for (int k = 1; k <= words[i].length(); k++) {
                String p = words[i].substring(0, k);
                for (String w : words) if (w.startsWith(p)) res[i]++;
            }
        return res;
    }

    static int[] viaMap(String[] words) {
        Map<String, Integer> cnt = new HashMap<>();
        for (String w : words) for (int k = 1; k <= w.length(); k++) cnt.merge(w.substring(0, k), 1, Integer::sum);
        int[] res = new int[words.length];
        for (int i = 0; i < words.length; i++) for (int k = 1; k <= words[i].length(); k++) res[i] += cnt.get(words[i].substring(0, k));
        return res;
    }

    static class Node { Node[] next = new Node[26]; int count; }
    static int[] sumPrefixScores(String[] words) {
        Node root = new Node();
        for (String w : words) {
            Node n = root;
            for (char c : w.toCharArray()) { if (n.next[c - 'a'] == null) n.next[c - 'a'] = new Node(); n = n.next[c - 'a']; n.count++; }
        }
        int[] res = new int[words.length];
        for (int i = 0; i < words.length; i++) {
            Node n = root;
            for (char c : words[i].toCharArray()) { n = n.next[c - 'a']; res[i] += n.count; }
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{5, 4, 3, 2}, sumPrefixScores(new String[]{"abc", "ab", "bc", "b"}));
        check("example 2", new int[]{4}, sumPrefixScores(new String[]{"abcd"}));
        Random r = new Random(137);
        for (int t = 0; t < 300; t++) {
            String[] w = new String[1 + r.nextInt(10)];
            for (int i = 0; i < w.length; i++) w[i] = randString(r, 1 + r.nextInt(5), "ab");
            int[] want = brute(w);
            same("map", want, viaMap(w));
            same("trie", want, sumPrefixScores(w));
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
