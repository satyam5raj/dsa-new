/*
 * ============================================================================
 *  EASY 01 : ASSIGN COOKIES                                   LeetCode #455
 *  https://leetcode.com/problems/assign-cookies/
 *  Stage 8 · Pattern 82 · Greedy Fundamentals
 *  Run:  java E01_AssignCookies.java
 * ============================================================================
 *
 *  PROBLEM
 *    Child i is content with a cookie of size >= g[i]; each child gets at most one cookie. Maximise the
 *    number of content children.
 *      g [1,2,3], s [1,1] -> 1        g [1,2], s [1,2,3] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Sort both. Give the smallest remaining cookie to the least greedy child it can satisfy; if it
 *    satisfies nobody (too small for the least greedy remaining child), discard it.
 *    Exchange argument: any optimal assignment can be rearranged so the least greedy satisfied child
 *    gets the smallest sufficient cookie — it frees bigger cookies for greedier kids.
 *
 *  APPROACH 1 · TRY ALL MATCHINGS (tiny)                 Time exponential
 *  APPROACH 2 · SORT + TWO POINTERS (best)               Time O(n log n + m log m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Sort children and cookies. Walk the cookies smallest first; if the current cookie satisfies the
 *     least greedy unsatisfied child, give it and move to the next child; otherwise the cookie is useless.
 *     Using the smallest sufficient cookie never blocks a future child."
 *
 *  EDGE CASES   no cookies; all cookies too small.
 * ============================================================================
 */

import java.util.*;

public class E01_AssignCookies {

    static int brute(int[] g, int[] s) { return match(g, s, 0, new boolean[s.length]); }
    private static int match(int[] g, int[] s, int i, boolean[] used) {
        if (i == g.length) return 0;
        int best = match(g, s, i + 1, used);                          // child i gets nothing
        for (int j = 0; j < s.length; j++) if (!used[j] && s[j] >= g[i]) { used[j] = true; best = Math.max(best, 1 + match(g, s, i + 1, used)); used[j] = false; }
        return best;
    }

    static int findContentChildren(int[] g, int[] s) {
        int[] a = g.clone(), b = s.clone();
        Arrays.sort(a); Arrays.sort(b);
        int child = 0;
        for (int c = 0; c < b.length && child < a.length; c++) if (b[c] >= a[child]) child++;
        return child;
    }

    public static void main(String[] args) {
        check("example 1", 1, findContentChildren(new int[]{1, 2, 3}, new int[]{1, 1}));
        check("example 2", 2, findContentChildren(new int[]{1, 2}, new int[]{1, 2, 3}));
        Random r = new Random(361);
        for (int t = 0; t < 300; t++) {
            int[] g = randArray(r, 1 + r.nextInt(6), 1, 8), s = randArray(r, r.nextInt(6), 1, 8);
            same("random", brute(g, s), findContentChildren(g, s));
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
