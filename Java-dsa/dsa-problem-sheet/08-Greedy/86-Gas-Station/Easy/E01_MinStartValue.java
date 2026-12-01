/*
 * ============================================================================
 *  EASY 01 : MINIMUM VALUE TO GET POSITIVE STEP BY STEP SUM   LeetCode #1413
 *  https://leetcode.com/problems/minimum-value-to-get-positive-step-by-step-sum/
 *  Stage 8 · Pattern 86 · Gas Station
 *  Run:  java E01_MinStartValue.java
 * ============================================================================
 *
 *  PROBLEM
 *    Smallest positive startValue such that startValue + prefix sum is >= 1 at every step.
 *      [-3,2,-3,4,2] -> 5        [1,2] -> 1        [1,-2,-3] -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    The running balance is startValue + prefix[i]; the binding constraint is the LOWEST prefix.
 *    Need startValue + minPrefix >= 1  ->  startValue = max(1, 1 - minPrefix).
 *
 *  APPROACH 1 · TRY startValue = 1, 2, 3, ... AND SIMULATE   Time O(n · answer)
 *  APPROACH 2 · 1 − MIN PREFIX SUM (best)                    Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Only the lowest point of the running sum matters; start high enough that it stays at 1."
 *
 *  EDGE CASES   all positive -> 1.
 * ============================================================================
 */

import java.util.*;

public class E01_MinStartValue {

    static int brute(int[] a) {
        for (int s = 1; ; s++) { int bal = s; boolean ok = true; for (int x : a) { bal += x; if (bal < 1) { ok = false; break; } } if (ok) return s; }
    }

    static int minStartValue(int[] nums) {
        int prefix = 0, minPrefix = 0;
        for (int x : nums) { prefix += x; minPrefix = Math.min(minPrefix, prefix); }
        return 1 - minPrefix;
    }

    public static void main(String[] args) {
        check("example 1", 5, minStartValue(new int[]{-3, 2, -3, 4, 2}));
        check("example 2", 1, minStartValue(new int[]{1, 2}));
        check("example 3", 5, minStartValue(new int[]{1, -2, -3}));
        Random r = new Random(387);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(12), -10, 10); same("random", brute(a), minStartValue(a)); }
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
