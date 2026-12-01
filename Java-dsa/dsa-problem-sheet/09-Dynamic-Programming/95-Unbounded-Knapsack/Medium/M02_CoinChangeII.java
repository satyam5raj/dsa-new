/*
 * ============================================================================
 *  MEDIUM 02 : COIN CHANGE II                                 LeetCode #518
 *  https://leetcode.com/problems/coin-change-ii/
 *  Stage 9 · Pattern 95 · Unbounded Knapsack
 *  Run:  java M02_CoinChangeII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Number of COMBINATIONS (order doesn't matter) of coins that make amount. Answer fits in int.
 *      amount 5, [1,2,5] -> 4 (5, 2+2+1, 2+1+1+1, 1+1+1+1+1)      3, [2] -> 0      10, [10] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    To avoid counting 1+2 and 2+1 separately, decide coins IN A FIXED ORDER:
 *        ways(i, a) = ways(i+1, a)            (never use coin i again)
 *                   + ways(i, a − coins[i])   (use coin i once more, stay on it)
 *    1-D: coins in the OUTER loop, amount upward:  dp[a] += dp[a − c].
 *    Swapping the loops (amount outer) counts ORDERED sequences — that's LC 377, a different problem.
 *
 *  APPROACH 1 · RECURSION WITH A COIN INDEX              Time exponential
 *  APPROACH 2 · 2-D TABLE dp[i][a]                       Time O(k · amount)  Space O(k · amount)
 *  APPROACH 3 · 1-D, COINS OUTER (best)                  Time O(k · amount)  Space O(amount)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I process coin types one by one. After coin c is processed, dp[a] counts combinations of the coins
 *     so far — so each multiset is built in one canonical order and counted once. Amount goes upward
 *     because a coin can repeat."
 *
 *  EDGE CASES   amount 0 -> 1 (empty combination).
 * ============================================================================
 */

import java.util.*;

public class M02_CoinChangeII {

    static int plain(int[] c, int i, int a) { if (a == 0) return 1; if (i == c.length) return 0; return plain(c, i + 1, a) + (c[i] <= a ? plain(c, i, a - c[i]) : 0); }

    static int table(int amount, int[] coins) {
        int k = coins.length; int[][] dp = new int[k + 1][amount + 1];
        for (int i = 0; i <= k; i++) dp[i][0] = 1;
        for (int i = 1; i <= k; i++) for (int a = 1; a <= amount; a++) dp[i][a] = dp[i - 1][a] + (coins[i - 1] <= a ? dp[i][a - coins[i - 1]] : 0);
        return dp[k][amount];
    }

    static int change(int amount, int[] coins) {
        int[] dp = new int[amount + 1]; dp[0] = 1;
        for (int c : coins)
            for (int a = c; a <= amount; a++)
                dp[a] += dp[a - c];
        return dp[amount];
    }

    static int permutationsByMistake(int amount, int[] coins) {        // loops swapped -> counts orders
        int[] dp = new int[amount + 1]; dp[0] = 1;
        for (int a = 1; a <= amount; a++) for (int c : coins) if (c <= a) dp[a] += dp[a - c];
        return dp[amount];
    }

    public static void main(String[] args) {
        check("example 1", 4, change(5, new int[]{1, 2, 5}));
        check("example 2", 0, change(3, new int[]{2}));
        check("example 3", 1, change(10, new int[]{10}));
        check("swapped loops count orders (9, not 4)", 9, permutationsByMistake(5, new int[]{1, 2, 5}));
        Random r = new Random(455);
        for (int t = 0; t < 300; t++) {
            int[] c = r.ints(1 + r.nextInt(4), 1, 8).distinct().toArray(); int a = r.nextInt(25);
            int want = plain(c, 0, a);
            same("table", want, table(a, c)); same("1-D", want, change(a, c));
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
