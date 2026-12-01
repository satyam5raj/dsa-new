/*
 * ============================================================================
 *  MIXED 02 : SOLVING QUESTIONS WITH BRAINPOWER               LeetCode #2140
 *  https://leetcode.com/problems/solving-questions-with-brainpower/
 *  Stage 9 · Mixed Test   ->  PATTERN: 1D DP over suffixes (take / skip with a jump)
 *  Run:  java X02_Brainpower.java
 * ============================================================================
 *
 *  PROBLEM
 *    questions[i] = [points, brainpower]. Go in order; solving i earns points but you must skip the next
 *    brainpower questions; or skip i. Max points. n <= 10^5.
 *      [[3,2],[4,3],[4,4],[2,5]] -> 5      [[1,1],[2,2],[3,3],[4,4],[5,5]] -> 7
 *
 *  SIGNAL YOU SHOULD SPOT
 *    House Robber with a VARIABLE gap. Going forward, "which questions are blocked" depends on earlier
 *    choices — messy. Going BACKWARD it's clean: best[i] = max(best[i+1], points[i] + best[i + 1 + bp[i]]).
 *
 *  APPROACH 1 · RECURSION (take / skip)                  Time O(2^n)
 *  APPROACH 2 · SUFFIX DP (pattern)                      Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "From question i, either skip to i+1 or solve it and land at i + 1 + brainpower. The best from i
 *     depends only on i, so I fill it from the end. Use long — sums reach 10^10."
 *
 *  EDGE CASES   jumps past the end -> 0.
 * ============================================================================
 */

import java.util.*;

public class X02_Brainpower {

    static long plain(int[][] q, int i) { if (i >= q.length) return 0; return Math.max(plain(q, i + 1), q[i][0] + plain(q, i + 1 + q[i][1])); }

    static long mostPoints(int[][] questions) {
        int n = questions.length; long[] best = new long[n + 1];
        for (int i = n - 1; i >= 0; i--) {
            int nxt = i + 1 + questions[i][1];
            best[i] = Math.max(best[i + 1], questions[i][0] + (nxt <= n ? best[nxt] : 0));
        }
        return best[0];
    }

    public static void main(String[] args) {
        check("example 1", 5L, mostPoints(new int[][]{{3, 2}, {4, 3}, {4, 4}, {2, 5}}));
        check("example 2", 7L, mostPoints(new int[][]{{1, 1}, {2, 2}, {3, 3}, {4, 4}, {5, 5}}));
        Random r = new Random(549);
        for (int t = 0; t < 400; t++) { int n = 1 + r.nextInt(15); int[][] q = new int[n][]; for (int i = 0; i < n; i++) q[i] = new int[]{1 + r.nextInt(20), 1 + r.nextInt(4)}; same("random", plain(q, 0), mostPoints(q)); }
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
