/*
 * ============================================================================
 *  MEDIUM 02 : MAXIMUM LENGTH OF PAIR CHAIN  (revisited)      LeetCode #646
 *  https://leetcode.com/problems/maximum-length-of-pair-chain/
 *  Stage 8 · Pattern 83 · Activity Selection
 *  Run:  java M02_PairChain.java
 *  Full write-up (LIS DP vs greedy): 06-Heaps-and-Intervals/58-Overlapping-Intervals/Medium/M03_PairChain.java
 * ============================================================================
 *
 *  WHY IT'S ACTIVITY SELECTION
 *    A chain needs b < c (strict), so pairs are CLOSED intervals and the chain is a set of pairwise
 *    disjoint ones -> earliest end first with a strict comparison. It is also the LIS of pairs, which is
 *    what the O(n^2) DP computes; greedy is the O(n log n) shortcut that only works because every pair
 *    is worth 1.
 *
 *  APPROACH 1 · LIS-STYLE DP                             Time O(n^2)
 *  APPROACH 2 · EARLIEST END, STRICT COMPARISON          Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Sort by second element; extend the chain whenever the next pair's first element is strictly
 *     larger than the current chain's last element."
 * ============================================================================
 */

import java.util.*;

public class M02_PairChain {

    static int viaDP(int[][] pairs) {
        int[][] p = pairs.clone(); Arrays.sort(p, (a, b) -> a[0] - b[0]);
        int[] dp = new int[p.length]; int best = 0;
        for (int i = 0; i < p.length; i++) { dp[i] = 1; for (int j = 0; j < i; j++) if (p[j][1] < p[i][0]) dp[i] = Math.max(dp[i], dp[j] + 1); best = Math.max(best, dp[i]); }
        return best;
    }

    static int findLongestChain(int[][] pairs) {
        int[][] p = pairs.clone(); Arrays.sort(p, (a, b) -> Integer.compare(a[1], b[1]));
        int len = 0; long end = Long.MIN_VALUE;
        for (int[] x : p) if (x[0] > end) { len++; end = x[1]; }
        return len;
    }

    public static void main(String[] args) {
        check("example 1", 2, findLongestChain(new int[][]{{1, 2}, {2, 3}, {3, 4}}));
        check("example 2", 3, findLongestChain(new int[][]{{1, 2}, {7, 8}, {4, 5}}));
        Random r = new Random(372);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(15); int[][] p = new int[n][];
            for (int i = 0; i < n; i++) { int a = r.nextInt(30) - 10; p[i] = new int[]{a, a + 1 + r.nextInt(5)}; }
            same("random", viaDP(p), findLongestChain(p));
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
