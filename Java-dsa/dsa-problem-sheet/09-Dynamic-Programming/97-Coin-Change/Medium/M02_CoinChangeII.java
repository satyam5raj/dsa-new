/*
 * ============================================================================
 *  MEDIUM 02 : COIN CHANGE II  (revisited: memo view)         LeetCode #518
 *  https://leetcode.com/problems/coin-change-ii/
 *  Stage 9 · Pattern 97 · Coin Change
 *  Run:  java M02_CoinChangeII.java
 *  Full write-up (recursion, 2-D, 1-D, loop-swap trap): 09-Dynamic-Programming/95-Unbounded-Knapsack/Medium/M02_CoinChangeII.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The "combinations" member. The memo view makes the coin index explicit — that index is what
 *    prevents counting 1+2 and 2+1 twice:
 *        ways(i, a) = ways(i+1, a) + ways(i, a − coins[i])
 *    The 1-D "coins outer" loop is exactly this memo filled bottom-up with the i dimension rolled away.
 *      amount 5, [1,2,5] -> 4
 *
 *  APPROACH 1 · MEMO ON (coin index, amount)             Time O(k · amount)  Space O(k · amount)
 *  APPROACH 2 · 1-D, COINS OUTER                         Time O(k · amount)  Space O(amount)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "I decide coin types in order: use another copy of the current coin, or move to the next coin for
 *     good. Each multiset has exactly one such path, so it's counted once."
 * ============================================================================
 */

import java.util.*;

public class M02_CoinChangeII {

    static int memo(int amount, int[] coins) { Integer[][] m = new Integer[coins.length][amount + 1]; return go(coins, 0, amount, m); }
    private static int go(int[] c, int i, int a, Integer[][] m) {
        if (a == 0) return 1;
        if (i == c.length) return 0;
        if (m[i][a] != null) return m[i][a];
        return m[i][a] = go(c, i + 1, a, m) + (c[i] <= a ? go(c, i, a - c[i], m) : 0);
    }

    static int change(int amount, int[] coins) {
        int[] dp = new int[amount + 1]; dp[0] = 1;
        for (int c : coins) for (int a = c; a <= amount; a++) dp[a] += dp[a - c];
        return dp[amount];
    }

    public static void main(String[] args) {
        check("example 1", 4, change(5, new int[]{1, 2, 5}));
        check("example 2", 0, change(3, new int[]{2}));
        check("example 3", 1, change(10, new int[]{10}));
        Random r = new Random(466);
        for (int t = 0; t < 300; t++) { int[] c = r.ints(1 + r.nextInt(4), 1, 9).distinct().toArray(); int a = r.nextInt(40); same("random", memo(a, c), change(a, c)); }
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
