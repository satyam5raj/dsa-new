/*
 * ============================================================================
 *  MEDIUM 02 : SOUP SERVINGS                                  LeetCode #808
 *  https://leetcode.com/problems/soup-servings/
 *  Stage 9 · Pattern 107 · Probability DP
 *  Run:  java M02_SoupServings.java
 * ============================================================================
 *
 *  PROBLEM
 *    Two soups A and B start with n ml each (n <= 10^9). Each turn, with prob 1/4 each, serve
 *    (100,0), (75,25), (50,50), (25,75) ml of (A,B) — or what's left. Stop when either is empty.
 *    Return P(A empties first) + ½ · P(both empty at the same time).
 *      n 50 -> 0.625        n 100 -> 0.71875
 *
 *  HOW TO THINK ABOUT IT
 *    Backward DP: win(a, b) = ¼ Σ win(a − da, b − db), with
 *        a <= 0 && b <= 0 -> 0.5;   a <= 0 -> 1;   b <= 0 -> 0.
 *    All amounts are multiples of 25 -> work in units of 25: m = ceil(n / 25).
 *    A is served more on average, so the answer -> 1 quickly; for n > ~4800 it's within 1e-5 of 1
 *    (LC tolerance), so return 1 there instead of building a huge table.
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(4^(n/25))
 *  APPROACH 2 · MEMO IN UNITS OF 25 + CAP (best)         Time O(m^2) with m <= 192
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The state is how much of each soup is left; each serving moves to one of four states with
 *     probability ¼. Scaling by 25 keeps the table small, and since A drains faster the answer converges
 *     to 1 — beyond about 4800 ml I can return 1."
 *
 *  EDGE CASES   n = 0 -> 0.5; amounts not divisible by 25 (round up).
 * ============================================================================
 */

import java.util.*;

public class M02_SoupServings {

    static final int[][] SERVE = {{4, 0}, {3, 1}, {2, 2}, {1, 3}};

    static double plain(int a, int b) {
        if (a <= 0 && b <= 0) return 0.5;
        if (a <= 0) return 1;
        if (b <= 0) return 0;
        double p = 0; for (int[] s : SERVE) p += plain(a - s[0], b - s[1]) / 4; return p;
    }

    static double soupServings(int n) {
        if (n > 4800) return 1.0;
        int m = (n + 24) / 25;
        return memo(m, m, new Double[m + 1][m + 1]);
    }
    private static double memo(int a, int b, Double[][] M) {
        if (a <= 0 && b <= 0) return 0.5;
        if (a <= 0) return 1;
        if (b <= 0) return 0;
        if (M[a][b] != null) return M[a][b];
        double p = 0; for (int[] s : SERVE) p += memo(a - s[0], b - s[1], M) / 4;
        return M[a][b] = p;
    }

    public static void main(String[] args) {
        check("example 1", 0.625, soupServings(50));
        check("example 2", 0.71875, soupServings(100));
        for (int n = 0; n <= 300; n += 7) { int m = (n + 24) / 25; same("n=" + n, true, Math.abs(plain(m, m) - soupServings(n)) < 1e-12); }
        check("cap is safe at 4800", true, Math.abs(memo(192, 192, new Double[193][193]) - 1.0) < 1e-5);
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
