/*
 * ============================================================================
 *  MEDIUM 02 : COIN CHANGE                                    LeetCode #322
 *  https://leetcode.com/problems/coin-change/
 *  Stage 9 · Pattern 91 · Memoization to Tabulation
 *  Run:  java M02_CoinChange.java
 * ============================================================================
 *
 *  PROBLEM
 *    Fewest coins (unlimited supply of each denomination) to make amount, or -1. amount <= 10^4.
 *      [1,2,5], 11 -> 3 (5+5+1)      [2], 3 -> -1      [1], 0 -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Greedy "largest coin first" FAILS: [1,3,4], 6 -> greedy 4+1+1 = 3 coins, optimal 3+3 = 2.
 *    fewest(a) = 1 + min over coins c <= a of fewest(a − c), fewest(0) = 0.
 *    Memo on a; table: fill a = 1..amount (each needs smaller amounts only).
 *    BFS view: amounts are nodes, each coin is an edge of weight 1 — shortest path from amount to 0.
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(k^(amount/minCoin))
 *  APPROACH 2 · MEMO ON REMAINING AMOUNT                 Time O(amount · k)
 *  APPROACH 3 · BOTTOM-UP TABLE (best)                   Time O(amount · k)  Space O(amount)
 *  APPROACH 4 · BFS OVER AMOUNTS                         same bound, stops at the first level that hits 0
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Greedy fails on [1,3,4] for 6. The last coin used is one of k choices, leaving a smaller amount, so
 *     fewest(a) = 1 + min fewest(a − c). I fill that for a from 1 up, with 'infinity' for unreachable."
 *
 *  EDGE CASES   amount 0 -> 0; unreachable -> -1; coin larger than amount.
 * ============================================================================
 */

import java.util.*;

public class M02_CoinChange {

    static int plain(int[] coins, int a) {
        if (a == 0) return 0;
        int best = -1;
        for (int c : coins) if (c <= a) { int sub = plain(coins, a - c); if (sub >= 0 && (best < 0 || sub + 1 < best)) best = sub + 1; }
        return best;
    }

    static int memo(int[] coins, int amount) { int[] m = new int[amount + 1]; Arrays.fill(m, -2); return go(coins, amount, m); }
    private static int go(int[] coins, int a, int[] m) {
        if (a == 0) return 0;
        if (m[a] != -2) return m[a];
        int best = -1;
        for (int c : coins) if (c <= a) { int sub = go(coins, a - c, m); if (sub >= 0 && (best < 0 || sub + 1 < best)) best = sub + 1; }
        return m[a] = best;
    }

    static int coinChange(int[] coins, int amount) {
        int INF = amount + 1; int[] dp = new int[amount + 1];
        Arrays.fill(dp, INF); dp[0] = 0;
        for (int a = 1; a <= amount; a++) for (int c : coins) if (c <= a) dp[a] = Math.min(dp[a], dp[a - c] + 1);
        return dp[amount] > amount ? -1 : dp[amount];
    }

    static int bfs(int[] coins, int amount) {
        boolean[] seen = new boolean[amount + 1]; Deque<Integer> q = new ArrayDeque<>(List.of(amount)); seen[amount] = true;
        for (int steps = 0; !q.isEmpty(); steps++) for (int k = q.size(); k > 0; k--) {
            int a = q.poll(); if (a == 0) return steps;
            for (int c : coins) if (c <= a && !seen[a - c]) { seen[a - c] = true; q.add(a - c); }
        }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 3, coinChange(new int[]{1, 2, 5}, 11));
        check("example 2", -1, coinChange(new int[]{2}, 3));
        check("example 3", 0, coinChange(new int[]{1}, 0));
        check("greedy trap [1,3,4] 6", 2, coinChange(new int[]{1, 3, 4}, 6));
        Random r = new Random(428);
        for (int t = 0; t < 300; t++) {
            int[] coins = r.ints(1 + r.nextInt(3), 2, 9).distinct().toArray(); int amt = r.nextInt(22);
            int want = plain(coins, amt);
            same("memo", want, memo(coins, amt)); same("table", want, coinChange(coins, amt)); same("bfs", want, bfs(coins, amt));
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
