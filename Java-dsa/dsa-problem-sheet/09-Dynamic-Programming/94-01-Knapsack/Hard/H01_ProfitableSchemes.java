/*
 * ============================================================================
 *  HARD 01 : PROFITABLE SCHEMES                               LeetCode #879
 *  https://leetcode.com/problems/profitable-schemes/
 *  Stage 9 · Pattern 94 · 0/1 Knapsack
 *  Run:  java H01_ProfitableSchemes.java
 * ============================================================================
 *
 *  PROBLEM
 *    n members; crime i needs group[i] members and yields profit[i]; a member joins at most one crime.
 *    Count subsets of crimes using <= n members with total profit >= minProfit, mod 1e9+7.
 *    n, minProfit <= 100, crimes <= 100.
 *      n 5, minProfit 3, group [2,2], profit [2,3] -> 2      n 10, minProfit 5, group [2,3,5], profit [6,7,8] -> 7
 *
 *  HOW TO THINK ABOUT IT
 *    Counting 0/1 knapsack with capacity = members and a second dimension = profit. Profit can be huge,
 *    but only "have we reached minProfit yet" matters beyond it -> CAP the profit at minProfit:
 *        dp[g][p] = number of schemes using exactly g members with profit min(total, minProfit) == p
 *        for each crime (downward in g):  dp[g + grp][min(P, p + pr)] += dp[g][p]
 *    Answer = Σ_g dp[g][minProfit].
 *
 *  APPROACH 1 · ALL SUBSETS                              Time O(2^k · k)
 *  APPROACH 2 · dp[members][capped profit] (best)        Time O(k · n · minProfit)  Space O(n · minProfit)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Members are the knapsack capacity. For profit I only need to know whether I've reached the minimum,
 *     so I clamp profit at minProfit — that turns an unbounded dimension into 101 values. I count ways
 *     instead of maximising, iterating members downward so each crime is used at most once."
 *
 *  EDGE CASES   minProfit 0 -> every subset within n members counts (including the empty one).
 * ============================================================================
 */

import java.util.*;

public class H01_ProfitableSchemes {

    static final int MOD = 1_000_000_007;

    static int brute(int n, int minProfit, int[] g, int[] p) {
        int cnt = 0;
        for (int m = 0; m < 1 << g.length; m++) { int a = 0, b = 0; for (int i = 0; i < g.length; i++) if ((m >> i & 1) == 1) { a += g[i]; b += p[i]; } if (a <= n && b >= minProfit) cnt++; }
        return cnt;
    }

    static int profitableSchemes(int n, int minProfit, int[] group, int[] profit) {
        long[][] dp = new long[n + 1][minProfit + 1];
        dp[0][0] = 1;
        for (int i = 0; i < group.length; i++)
            for (int g = n - group[i]; g >= 0; g--)
                for (int p = minProfit; p >= 0; p--) {
                    if (dp[g][p] == 0) continue;
                    int np = Math.min(minProfit, p + profit[i]);
                    dp[g + group[i]][np] = (dp[g + group[i]][np] + dp[g][p]) % MOD;
                }
        long sum = 0;
        for (int g = 0; g <= n; g++) sum += dp[g][minProfit];
        return (int) (sum % MOD);
    }

    public static void main(String[] args) {
        check("example 1", 2, profitableSchemes(5, 3, new int[]{2, 2}, new int[]{2, 3}));
        check("example 2", 7, profitableSchemes(10, 5, new int[]{2, 3, 5}, new int[]{6, 7, 8}));
        Random r = new Random(451);
        for (int t = 0; t < 300; t++) {
            int k = 1 + r.nextInt(10); int[] g = randArray(r, k, 1, 5), p = randArray(r, k, 0, 6); int n = 1 + r.nextInt(12), mp = r.nextInt(12);
            same("random", brute(n, mp, g, p), profitableSchemes(n, mp, g, p));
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
