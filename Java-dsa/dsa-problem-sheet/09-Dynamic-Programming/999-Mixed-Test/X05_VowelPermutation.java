/*
 * ============================================================================
 *  MIXED 05 : COUNT VOWELS PERMUTATION                        LeetCode #1220
 *  https://leetcode.com/problems/count-vowels-permutation/
 *  Stage 9 · Mixed Test   ->  PATTERN: state machine DP
 *  Run:  java X05_VowelPermutation.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count strings of length n (<= 2·10^4) over vowels where: 'a' may only be followed by 'e'; 'e' by 'a'
 *    or 'i'; 'i' by anything except 'i'; 'o' by 'i' or 'u'; 'u' by 'a'. Mod 1e9+7.
 *      n 1 -> 5      n 2 -> 10      n 5 -> 68
 *
 *  SIGNAL YOU SHOULD SPOT
 *    The allowed next letter depends ONLY on the current last letter -> 5 states. Each step moves counts
 *    along the allowed arrows (easiest written as "who can come BEFORE x"):
 *        a <- e, i, u     e <- a, i     i <- e, o     o <- i     u <- i, o
 *    (A 5×5 matrix power would give O(log n), not needed here.)
 *
 *  APPROACH 1 · ENUMERATE ALL VALID STRINGS              Time O(5 · 2^n)-ish
 *  APPROACH 2 · 5-STATE MACHINE (pattern)                Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Only the last vowel matters for what can follow, so I keep five counters — strings ending in each
 *     vowel — and update them each step from the vowels allowed to precede it."
 *
 *  EDGE CASES   n = 1 -> 5.
 * ============================================================================
 */

import java.util.*;

public class X05_VowelPermutation {

    static final int MOD = 1_000_000_007;
    static final int[][] NEXT = {{1}, {0, 2}, {0, 1, 3, 4}, {2, 4}, {0}};   // a e i o u

    static long enumerate(int n, int last) { if (n == 0) return 1; long w = 0; for (int x : NEXT[last]) w += enumerate(n - 1, x); return w; }
    static long brute(int n) { long s = 0; for (int v = 0; v < 5; v++) s += enumerate(n - 1, v); return s; }

    static int countVowelPermutation(int n) {
        long a = 1, e = 1, i = 1, o = 1, u = 1;
        for (int step = 1; step < n; step++) {
            long na = (e + i + u) % MOD, ne = (a + i) % MOD, ni = (e + o) % MOD, no = i % MOD, nu = (i + o) % MOD;
            a = na; e = ne; i = ni; o = no; u = nu;
        }
        return (int) ((a + e + i + o + u) % MOD);
    }

    public static void main(String[] args) {
        check("example 1", 5, countVowelPermutation(1));
        check("example 2", 10, countVowelPermutation(2));
        check("example 3", 68, countVowelPermutation(5));
        for (int n = 1; n <= 14; n++) same("n=" + n, (int) (brute(n) % MOD), countVowelPermutation(n));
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
