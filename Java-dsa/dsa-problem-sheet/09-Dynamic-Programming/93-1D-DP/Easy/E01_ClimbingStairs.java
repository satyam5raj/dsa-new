/*
 * ============================================================================
 *  EASY 01 : CLIMBING STAIRS  (revisited as 1D DP)            LeetCode #70
 *  https://leetcode.com/problems/climbing-stairs/
 *  Stage 9 · Pattern 93 · 1D DP
 *  Run:  java E01_ClimbingStairs.java
 *  Full write-up (recursion, memo, two variables): 09-Dynamic-Programming/90-Recursion-to-Memoization/Easy/E02_ClimbingStairs.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    dp[i] = number of ways to reach step i; the LAST move was one of the allowed step sizes:
 *        dp[i] = Σ over steps s <= i of dp[i − s],   dp[0] = 1
 *    With steps {1, 2} this is the original problem; the same loop handles any step set (a common
 *    follow-up: "what if you can climb 1, 3 or 5?").
 *      n 2 -> 2      n 3 -> 3
 *
 *  APPROACH 1 · RECURSION OVER THE LAST MOVE             Time exponential
 *  APPROACH 2 · dp[i] OVER A STEP SET                    Time O(n · |steps|)  Space O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "dp[i] counts ways to stand on step i; split by the last move. For steps {1,2} it's Fibonacci."
 * ============================================================================
 */

import java.util.*;

public class E01_ClimbingStairs {

    static long plain(int n, int[] steps) { if (n == 0) return 1; long w = 0; for (int s : steps) if (s <= n) w += plain(n - s, steps); return w; }

    static long ways(int n, int[] steps) {
        long[] dp = new long[n + 1]; dp[0] = 1;
        for (int i = 1; i <= n; i++) for (int s : steps) if (s <= i) dp[i] += dp[i - s];
        return dp[n];
    }
    static int climbStairs(int n) { return (int) ways(n, new int[]{1, 2}); }

    public static void main(String[] args) {
        check("example 1", 2, climbStairs(2));
        check("example 2", 3, climbStairs(3));
        check("steps {1,3,5}, n 5", 5L, ways(5, new int[]{1, 3, 5}));   // 11111, 113, 131, 311, 5
        Random r = new Random(436);
        for (int t = 0; t < 200; t++) { int[] st = r.ints(1 + r.nextInt(3), 1, 5).distinct().toArray(); int n = r.nextInt(20); same("random", plain(n, st), ways(n, st)); }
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
