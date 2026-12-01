/*
 * ============================================================================
 *  MIXED 07 : LONGEST SUBSTRING OF ONE REPEATING CHARACTER    LeetCode #2213
 *  https://leetcode.com/problems/longest-substring-of-one-repeating-character/
 *  Stage 10 · Mixed Test   ->  PATTERN: segment tree with a custom merge
 *  Run:  java X07_LongestRepeatingAfterUpdates.java
 * ============================================================================
 *
 *  PROBLEM
 *    String s (n <= 10^5); query i sets s[queryIndices[i]] = queryCharacters[i]. After each update, report the
 *    length of the longest substring of one repeated character.
 *      "babacc", "bcb", [1,3,3] -> [3,3,4]        "abyzz", "aa", [2,1] -> [2,3]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Point updates + a global "longest run" that isn't a simple sum/min -> segment tree whose node stores
 *        pre = longest run starting at its left end, suf = longest run ending at its right end, best
 *    Merge(L, R): best = max(L.best, R.best, (L.suf + R.pre if s[mid] == s[mid+1])); pre/suf extend across
 *    the boundary when the child is entirely one run.
 *
 *  APPROACH 1 · RESCAN THE STRING AFTER EACH UPDATE      Time O(n) per query
 *  APPROACH 2 · SEGMENT TREE (pre, suf, best) (pattern)  Time O(log n) per query
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "A run either lies in one half or crosses the middle. Each node keeps its best run and the runs touching
 *     its two ends, so combining two halves is O(1) and an update repairs log n nodes."
 *
 *  EDGE CASES   update to the same character; whole string one character.
 * ============================================================================
 */

import java.util.*;

public class X07_LongestRepeatingAfterUpdates {

    static int[] brute(String s, String qc, int[] qi) {
        char[] c = s.toCharArray(); int[] out = new int[qi.length];
        for (int k = 0; k < qi.length; k++) { c[qi[k]] = qc.charAt(k); int best = 1, run = 1; for (int i = 1; i < c.length; i++) { run = c[i] == c[i - 1] ? run + 1 : 1; best = Math.max(best, run); } out[k] = best; }
        return out;
    }

    static char[] c; static int[] pre, suf, best;
    static void pull(int node, int l, int r) {
        int m = (l + r) / 2, L = 2 * node, R = 2 * node + 1, lenL = m - l + 1, lenR = r - m;
        boolean join = c[m] == c[m + 1];
        pre[node] = pre[L] == lenL && join ? lenL + pre[R] : pre[L];
        suf[node] = suf[R] == lenR && join ? lenR + suf[L] : suf[R];
        best[node] = Math.max(Math.max(best[L], best[R]), join ? suf[L] + pre[R] : 0);
    }
    static void build(int node, int l, int r) { if (l == r) { pre[node] = suf[node] = best[node] = 1; return; } int m = (l + r) / 2; build(2 * node, l, m); build(2 * node + 1, m + 1, r); pull(node, l, r); }
    static void update(int node, int l, int r, int i) { if (l == r) return; int m = (l + r) / 2; if (i <= m) update(2 * node, l, m, i); else update(2 * node + 1, m + 1, r, i); pull(node, l, r); }

    static int[] longestRepeating(String s, String queryCharacters, int[] queryIndices) {
        int n = s.length(); c = s.toCharArray(); pre = new int[4 * n]; suf = new int[4 * n]; best = new int[4 * n];
        build(1, 0, n - 1);
        int[] out = new int[queryIndices.length];
        for (int k = 0; k < queryIndices.length; k++) { c[queryIndices[k]] = queryCharacters.charAt(k); update(1, 0, n - 1, queryIndices[k]); out[k] = best[1]; }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", "[3, 3, 4]", Arrays.toString(longestRepeating("babacc", "bcb", new int[]{1, 3, 3})));
        check("example 2", "[2, 3]", Arrays.toString(longestRepeating("abyzz", "aa", new int[]{2, 1})));
        Random r = new Random(681);
        for (int t = 0; t < 300; t++) {
            String s = randString(r, 1 + r.nextInt(15), "ab"); int q = 1 + r.nextInt(8); int[] qi = new int[q]; for (int i = 0; i < q; i++) qi[i] = r.nextInt(s.length());
            String qc = randString(r, q, "ab");
            same("random", Arrays.toString(brute(s, qc, qi)), Arrays.toString(longestRepeating(s, qc, qi)));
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
