/*
 * ============================================================================
 *  MEDIUM 01 : BEAUTIFUL ARRANGEMENT  (revisited as bitmask DP)   LeetCode #526
 *  https://leetcode.com/problems/beautiful-arrangement/
 *  Stage 9 · Pattern 105 · Bitmask DP
 *  Run:  java M01_BeautifulArrangement.java
 *  Full write-up (backtracking with pruning): 04-Recursion-and-Backtracking/35-Permutations/Medium/M03_BeautifulArrangement.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Permutation perm of 1..n (n <= 15) is beautiful if for every position i (1-based) perm[i] % i == 0 or
 *    i % perm[i] == 0. Count them.
 *    Fill positions in order 1, 2, ...: after placing the numbers in `mask`, the NEXT position is fixed:
 *    popcount(mask) + 1. So the state is just the mask:
 *        ways[mask | bit(v)] += ways[mask]   for each unused v compatible with position popcount(mask)+1
 *      n 2 -> 2      n 1 -> 1
 *
 *  APPROACH 1 · BACKTRACKING                             Time O(#valid partial perms) — fine for n <= 15
 *  APPROACH 2 · dp[mask]                                 Time O(2^n · n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Which numbers are used determines which position comes next, so the order I placed them in doesn't
 *     matter. Counting by the used-set collapses the n! orders into 2^n states."
 * ============================================================================
 */

import java.util.*;

public class M01_BeautifulArrangement {

    static int backtrack(int n, int pos, boolean[] used) {
        if (pos > n) return 1;
        int c = 0;
        for (int v = 1; v <= n; v++) if (!used[v] && (v % pos == 0 || pos % v == 0)) { used[v] = true; c += backtrack(n, pos + 1, used); used[v] = false; }
        return c;
    }

    static int countArrangement(int n) {
        int[] ways = new int[1 << n]; ways[0] = 1;
        for (int mask = 0; mask < 1 << n; mask++) {
            if (ways[mask] == 0) continue;
            int pos = Integer.bitCount(mask) + 1;
            for (int v = 1; v <= n; v++)
                if ((mask >> (v - 1) & 1) == 0 && (v % pos == 0 || pos % v == 0)) ways[mask | 1 << (v - 1)] += ways[mask];
        }
        return ways[(1 << n) - 1];
    }

    public static void main(String[] args) {
        check("example 1", 2, countArrangement(2));
        check("example 2", 1, countArrangement(1));
        for (int n = 1; n <= 12; n++) same("n=" + n, backtrack(n, 1, new boolean[n + 1]), countArrangement(n));
        check("n = 15", 24679, countArrangement(15));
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
