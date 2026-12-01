/*
 * ============================================================================
 *  MEDIUM 03 : TWO SETS II                                    CSES 1093
 *  https://cses.fi/problemset/task/1093
 *  Stage 9 · Pattern 96 · Subset Sum
 *  Run:  java M03_TwoSetsII.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Count the ways to split {1, 2, ..., n} (n <= 500) into two sets of equal sum, mod 1e9+7.
 *    The two sets are unordered ({A, B} is the same split as {B, A}).
 *      n 7 -> 4      ({1,2,4,7}|{3,5,6}, {1,2,5,6}|{3,4,7}, {1,3,4,6}|{2,5,7}, {1,6,7}|{2,3,4,5})
 *
 *  HOW TO THINK ABOUT IT
 *    S = n(n+1)/2 must be even; count subsets with sum S/2 — but each split is counted twice (A and its
 *    complement). Instead of dividing by 2 (needs a modular inverse), PIN number n to the second set:
 *    count subsets of {1..n−1} that sum to S/2. Each split is then counted exactly once.
 *
 *  APPROACH 1 · ALL SUBSETS, DIVIDE BY 2                 Time O(2^n)
 *  APPROACH 2 · COUNT SUBSETS OF 1..n−1 WITH SUM S/2     Time O(n · S) = O(n^3)  Space O(S)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "It's counting subsets with sum S/2. Every split is counted twice by that, so I fix n to be in the
 *     other set and only count subsets of the first n−1 numbers — no division mod p needed."
 *
 *  EDGE CASES   S odd -> 0; n = 1, 2 -> 0.
 * ============================================================================
 */

import java.util.*;

public class M03_TwoSetsII {

    static final int MOD = 1_000_000_007;

    static long brute(int n) {
        int S = n * (n + 1) / 2; if (S % 2 == 1) return 0; long cnt = 0;
        for (int m = 0; m < 1 << n; m++) { int s = 0; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) s += i + 1; if (2 * s == S) cnt++; }
        return cnt / 2;
    }

    static int twoSets(int n) {
        long S = (long) n * (n + 1) / 2;
        if (S % 2 == 1) return 0;
        int half = (int) (S / 2); int[] ways = new int[half + 1]; ways[0] = 1;
        for (int x = 1; x <= n - 1; x++)
            for (int s = half; s >= x; s--) ways[s] = (ways[s] + ways[s - x]) % MOD;
        return ways[half];
    }

    public static void main(String[] args) {
        check("CSES sample", 4, twoSets(7));
        for (int n = 1; n <= 20; n++) same("n=" + n, (int) brute(n), twoSets(n));
        check("n 500 (fast)", true, twoSets(500) >= 0);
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
