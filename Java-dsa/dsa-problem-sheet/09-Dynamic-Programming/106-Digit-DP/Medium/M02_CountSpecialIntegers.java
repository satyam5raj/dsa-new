/*
 * ============================================================================
 *  MEDIUM 02 : COUNT SPECIAL INTEGERS                         LeetCode #2376
 *  https://leetcode.com/problems/count-special-integers/
 *  Stage 9 · Pattern 106 · Digit DP
 *  Run:  java M02_CountSpecialIntegers.java
 * ============================================================================
 *
 *  PROBLEM
 *    A positive integer is special if all its digits are distinct. Count special integers in [1, n],
 *    n <= 2·10^9.
 *      20 -> 19 (all but 11)      5 -> 5      135 -> 110
 *
 *  HOW TO THINK ABOUT IT
 *    The textbook digit DP: f(pos, tight, started, mask) where mask = digits used so far.
 *      - a digit already in mask is forbidden (once started);
 *      - leading zeros don't enter the mask (started == false).
 *    Memoise only non-tight, started states: memo[pos][mask] (10 · 1024 entries).
 *    (A combinatorial alternative: count shorter lengths with falling factorials + tight walk like 902.)
 *
 *  APPROACH 1 · CHECK EVERY NUMBER 1..n                  Time O(n · digits)
 *  APPROACH 2 · DIGIT DP WITH A USED-DIGITS MASK (best)  Time O(10 · 2^10 · 10)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Build the number from the top digit. I remember whether I'm still equal to n's prefix, whether I've
 *     placed a non-zero digit yet, and which digits I've used. Each step picks an unused digit within the
 *     allowed range."
 *
 *  EDGE CASES   n < 10 -> n; n = 10 -> 10 (1 and 0 are distinct); leading zeros must not mark 0 as used.
 * ============================================================================
 */

import java.util.*;

public class M02_CountSpecialIntegers {

    static int brute(int n) { int c = 0; for (int x = 1; x <= n; x++) { int m = 0, y = x; boolean ok = true; while (y > 0) { int d = y % 10; if ((m >> d & 1) == 1) { ok = false; break; } m |= 1 << d; y /= 10; } if (ok) c++; } return c; }

    static Integer[][] memo;
    static int countSpecialNumbers(int n) {
        String N = String.valueOf(n);
        memo = new Integer[N.length()][1 << 10];
        return f(N, 0, true, false, 0);
    }
    private static int f(String N, int pos, boolean tight, boolean started, int mask) {
        if (pos == N.length()) return started ? 1 : 0;
        if (!tight && started && memo[pos][mask] != null) return memo[pos][mask];
        int hi = tight ? N.charAt(pos) - '0' : 9, res = 0;
        for (int d = 0; d <= hi; d++) {
            boolean ns = started || d != 0;
            if (ns && (mask >> d & 1) == 1) continue;                          // digit already used
            res += f(N, pos + 1, tight && d == hi, ns, ns ? mask | 1 << d : 0);
        }
        if (!tight && started) memo[pos][mask] = res;
        return res;
    }

    public static void main(String[] args) {
        check("example 1", 19, countSpecialNumbers(20));
        check("example 2", 5, countSpecialNumbers(5));
        check("example 3", 110, countSpecialNumbers(135));
        Random r = new Random(532);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(20000); same("random", brute(n), countSpecialNumbers(n)); }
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
