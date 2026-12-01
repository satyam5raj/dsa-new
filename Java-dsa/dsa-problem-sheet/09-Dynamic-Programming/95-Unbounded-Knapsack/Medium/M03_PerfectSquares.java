/*
 * ============================================================================
 *  MEDIUM 03 : PERFECT SQUARES                                LeetCode #279
 *  https://leetcode.com/problems/perfect-squares/
 *  Stage 9 · Pattern 95 · Unbounded Knapsack
 *  Run:  java M03_PerfectSquares.java
 * ============================================================================
 *
 *  PROBLEM
 *    Least number of perfect squares that sum to n (n <= 10^4).
 *      12 -> 3 (4+4+4)        13 -> 2 (4+9)
 *
 *  HOW TO THINK ABOUT IT
 *    Coin Change where the coins are 1, 4, 9, 16, ... (reusable) -> unbounded min-knapsack:
 *        dp[x] = 1 + min over squares s <= x of dp[x − s]          O(n · sqrt n)
 *    BFS: each level subtracts one square — the first level reaching 0 is the answer.
 *    Math: Lagrange — every n is a sum of 4 squares; it needs exactly 4 iff n = 4^a (8b + 7);
 *    1 if n is a square; 2 if n − i² is a square for some i; otherwise 3.  O(sqrt n).
 *
 *  APPROACH 1 · RECURSION OVER THE LARGEST SQUARE USED   Time exponential
 *  APPROACH 2 · UNBOUNDED KNAPSACK DP                    Time O(n · sqrt n)  Space O(n)
 *  APPROACH 3 · BFS BY NUMBER OF SQUARES                 same bound, early exit
 *  APPROACH 4 · FOUR-SQUARE THEOREM                      Time O(sqrt n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DP:   "It's Coin Change with square-number coins."
 *    Math: "Lagrange says the answer is at most 4, and Legendre says exactly 4 for 4^a(8b+7). Check 1 and 2
 *           directly; otherwise it's 3." (Mention it, but lead with the DP.)
 *
 *  EDGE CASES   n is itself a square -> 1.
 * ============================================================================
 */

import java.util.*;

public class M03_PerfectSquares {

    static int plain(int n, int maxRoot) { if (n == 0) return 0; int best = Integer.MAX_VALUE; for (int i = Math.min(maxRoot, (int) Math.sqrt(n)); i >= 1; i--) best = Math.min(best, 1 + plain(n - i * i, i)); return best; }

    static int numSquares(int n) {
        int[] dp = new int[n + 1]; Arrays.fill(dp, Integer.MAX_VALUE); dp[0] = 0;
        for (int s = 1; s * s <= n; s++)
            for (int x = s * s; x <= n; x++)
                dp[x] = Math.min(dp[x], dp[x - s * s] + 1);
        return dp[n];
    }

    static int bfs(int n) {
        boolean[] seen = new boolean[n + 1]; Deque<Integer> q = new ArrayDeque<>(List.of(n)); seen[n] = true;
        for (int level = 0; ; level++) for (int k = q.size(); k > 0; k--) {
            int x = q.poll(); if (x == 0) return level;
            for (int s = 1; s * s <= x; s++) if (!seen[x - s * s]) { seen[x - s * s] = true; q.add(x - s * s); }
        }
    }

    static int math(int n) {
        if (isSquare(n)) return 1;
        int m = n; while (m % 4 == 0) m /= 4;
        if (m % 8 == 7) return 4;
        for (int i = 1; i * i <= n; i++) if (isSquare(n - i * i)) return 2;
        return 3;
    }
    private static boolean isSquare(int x) { int r = (int) Math.sqrt(x); return r * r == x; }

    public static void main(String[] args) {
        check("example 1", 3, numSquares(12));
        check("example 2", 2, numSquares(13));
        for (int n = 1; n <= 60; n++) { int want = plain(n, n); same("dp", want, numSquares(n)); same("bfs", want, bfs(n)); same("math", want, math(n)); }
        for (int n = 61; n <= 10000; n += 37) same("dp vs math", numSquares(n), math(n));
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
