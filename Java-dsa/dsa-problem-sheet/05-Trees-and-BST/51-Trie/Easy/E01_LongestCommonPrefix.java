/*
 * ============================================================================
 *  EASY 01 : LONGEST COMMON PREFIX                            LeetCode #14
 *  https://leetcode.com/problems/longest-common-prefix/
 *  Stage 5 · Pattern 51 · Trie
 *  Run:  java E01_LongestCommonPrefix.java
 * ============================================================================
 *
 *  PROBLEM
 *    Longest prefix shared by all strings.   ["flower","flow","flight"] -> "fl"
 *    ["dog","racecar","car"] -> ""
 *
 *  HOW TO THINK ABOUT IT
 *    Vertical scan: column by column, stop at the first mismatch or the end of any word.
 *    Sorting trick: after sorting, the common prefix of ALL strings = common prefix of the
 *    first and last (the most different pair).
 *    Trie view: insert all words; walk from the root while the node has exactly ONE child
 *    and isn't the end of a word — that's the shared path.
 *          f - l - o - w*         root -> f -> l (single child each) -> branches at 'o'/'i'
 *                   \               -> prefix "fl"
 *                    i - g - h - t*
 *    The trie shines when the SAME word set is queried many times (e.g. LCP of the set
 *    plus a new query string).
 *
 *  APPROACH 1 · VERTICAL SCAN                            Time O(S)  Space O(1)   (S = total chars)
 *  APPROACH 2 · SORT, COMPARE FIRST AND LAST              Time O(S log n)  Space O(1)
 *  APPROACH 3 · TRIE, WALK WHILE ONE CHILD                Time O(S)  Space O(S)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "Check character i in every word; stop at the first difference."
 *    Sort: "Lexicographic extremes differ the most, so their common prefix is everyone's."
 *    Trie: "The common prefix is the path from the root where there's no branching and no word
 *           ends."
 *    For a one-shot query, the vertical scan is the best answer; mention the trie as the
 *    structure for repeated prefix queries.
 *
 *  EDGE CASES   an empty string in the list -> ""; a single word -> itself.
 * ============================================================================
 */

import java.util.*;

public class E01_LongestCommonPrefix {

    static String longestCommonPrefix(String[] strs) {
        for (int i = 0; i < strs[0].length(); i++) {
            char c = strs[0].charAt(i);
            for (String s : strs) if (i == s.length() || s.charAt(i) != c) return strs[0].substring(0, i);
        }
        return strs[0];
    }

    static String viaSort(String[] strs) {
        String[] a = strs.clone(); Arrays.sort(a);
        String f = a[0], l = a[a.length - 1];
        int i = 0; while (i < f.length() && i < l.length() && f.charAt(i) == l.charAt(i)) i++;
        return f.substring(0, i);
    }

    static class Node { Node[] next = new Node[26]; int children; boolean end; }
    static String viaTrie(String[] strs) {
        Node root = new Node();
        for (String s : strs) {
            Node n = root;
            for (char c : s.toCharArray()) {
                if (n.next[c - 'a'] == null) { n.next[c - 'a'] = new Node(); n.children++; }
                n = n.next[c - 'a'];
            }
            n.end = true;
        }
        StringBuilder sb = new StringBuilder();
        Node n = root;
        while (n.children == 1 && !n.end) {
            int c = 0; while (n.next[c] == null) c++;
            sb.append((char) ('a' + c));
            n = n.next[c];
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        check("example 1", "fl", longestCommonPrefix(new String[]{"flower", "flow", "flight"}));
        check("example 2", "", longestCommonPrefix(new String[]{"dog", "racecar", "car"}));
        check("empty word", "", viaTrie(new String[]{"ab", ""}));
        Random r = new Random(120);
        for (int t = 0; t < 400; t++) {
            String base = randString(r, r.nextInt(5), "ab");
            String[] a = new String[1 + r.nextInt(5)];
            for (int i = 0; i < a.length; i++) a[i] = base.substring(0, r.nextInt(base.length() + 1)) + randString(r, r.nextInt(3), "ab");
            String want = longestCommonPrefix(a);
            same("sort", want, viaSort(a));
            same("trie", want, viaTrie(a));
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
