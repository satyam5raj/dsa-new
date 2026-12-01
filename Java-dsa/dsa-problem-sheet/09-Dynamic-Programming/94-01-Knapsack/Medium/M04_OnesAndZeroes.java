/*
 * ============================================================================
 *  MEDIUM 04 : ONES AND ZEROES                                LeetCode #474
 *  https://leetcode.com/problems/ones-and-zeroes/
 *  Stage 9 · Pattern 94 · 0/1 Knapsack
 *  Run:  java M04_OnesAndZeroes.java
 * ============================================================================
 *
 *  PROBLEM
 *    Binary strings strs (<= 600). Largest subset with at most m zeros and at most n ones in total.
 *      ["10","0001","111001","1","0"], m 5, n 3 -> 4      ["10","0","1"], m 1, n 1 -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    0/1 knapsack with a TWO-dimensional capacity (zeros, ones); value = 1 per string.
 *        dp[a][b] = max(dp[a][b], dp[a − z][b − o] + 1)   both loops DOWNWARD
 *
 *  APPROACH 1 · ALL SUBSETS                              Time O(2^k · k)
 *  APPROACH 2 · 3-D TABLE dp[i][a][b]                    Time O(k·m·n)  Space O(k·m·n)
 *  APPROACH 3 · 2-D ROLLING TABLE (best)                 Time O(k·m·n)  Space O(m·n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each string costs some zeros and some ones and is worth 1. It's a knapsack with two capacities, so
 *     the table is 2-D; iterating both capacities downward keeps each string used once."
 *
 *  EDGE CASES   strings that alone exceed m or n -> never taken.
 * ============================================================================
 */

import java.util.*;

public class M04_OnesAndZeroes {

    static int brute(String[] s, int m, int n) {
        int best = 0;
        for (int mask = 0; mask < 1 << s.length; mask++) {
            int z = 0, o = 0; for (int i = 0; i < s.length; i++) if ((mask >> i & 1) == 1) for (char c : s[i].toCharArray()) if (c == '0') z++; else o++;
            if (z <= m && o <= n) best = Math.max(best, Integer.bitCount(mask));
        }
        return best;
    }

    static int threeD(String[] s, int m, int n) {
        int k = s.length; int[][][] dp = new int[k + 1][m + 1][n + 1];
        for (int i = 1; i <= k; i++) {
            int z = 0, o = 0; for (char c : s[i - 1].toCharArray()) if (c == '0') z++; else o++;
            for (int a = 0; a <= m; a++) for (int b = 0; b <= n; b++) { dp[i][a][b] = dp[i - 1][a][b]; if (a >= z && b >= o) dp[i][a][b] = Math.max(dp[i][a][b], dp[i - 1][a - z][b - o] + 1); }
        }
        return dp[k][m][n];
    }

    static int findMaxForm(String[] strs, int m, int n) {
        int[][] dp = new int[m + 1][n + 1];
        for (String s : strs) {
            int z = 0, o = 0;
            for (char c : s.toCharArray()) if (c == '0') z++; else o++;
            for (int a = m; a >= z; a--)
                for (int b = n; b >= o; b--)
                    dp[a][b] = Math.max(dp[a][b], dp[a - z][b - o] + 1);
        }
        return dp[m][n];
    }

    public static void main(String[] args) {
        check("example 1", 4, findMaxForm(new String[]{"10", "0001", "111001", "1", "0"}, 5, 3));
        check("example 2", 2, findMaxForm(new String[]{"10", "0", "1"}, 1, 1));
        Random r = new Random(450);
        for (int t = 0; t < 300; t++) {
            String[] s = new String[1 + r.nextInt(8)]; for (int i = 0; i < s.length; i++) s[i] = randString(r, 1 + r.nextInt(4), "01");
            int m = r.nextInt(7), n = r.nextInt(7); int want = brute(s, m, n);
            same("3-D", want, threeD(s, m, n)); same("2-D", want, findMaxForm(s, m, n));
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
