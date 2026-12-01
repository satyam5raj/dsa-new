/*
 * ============================================================================
 *  MEDIUM 01 : COIN CHANGE  (revisited: which coins?)         LeetCode #322
 *  https://leetcode.com/problems/coin-change/
 *  Stage 9 · Pattern 97 · Coin Change
 *  Run:  java M01_CoinChange.java
 *  Full write-up (recursion, memo, table, BFS, greedy trap): 09-Dynamic-Programming/91-Memoization-to-Tabulation/Medium/M02_CoinChange.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The "fewest coins" member of the family. Follow-up interviewers like: "which coins?" Keep, for each
 *    amount, the coin that achieved the optimum (choice[a]); then walk a -> a − choice[a] down to 0.
 *      [1,2,5], 11 -> 3 coins: 5, 5, 1      [2], 3 -> -1
 *
 *  APPROACH 1 · RECURSION                                Time exponential
 *  APPROACH 2 · dp[a] + choice[a] FOR RECONSTRUCTION     Time O(k · amount)  Space O(amount)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Same min-coins DP; whenever dp[a] improves I record the coin. Following those pointers from the
 *     amount back to 0 lists an optimal set of coins."
 * ============================================================================
 */

import java.util.*;

public class M01_CoinChange {

    static int plain(int[] c, int a) { if (a == 0) return 0; int best = -1; for (int v : c) if (v <= a) { int s = plain(c, a - v); if (s >= 0 && (best < 0 || s + 1 < best)) best = s + 1; } return best; }

    static List<Integer> coinsUsed(int[] coins, int amount) {
        int INF = Integer.MAX_VALUE; int[] dp = new int[amount + 1], choice = new int[amount + 1];
        Arrays.fill(dp, INF); dp[0] = 0;
        for (int a = 1; a <= amount; a++)
            for (int c : coins)
                if (c <= a && dp[a - c] != INF && dp[a - c] + 1 < dp[a]) { dp[a] = dp[a - c] + 1; choice[a] = c; }
        if (dp[amount] == INF) return null;
        List<Integer> used = new ArrayList<>();
        for (int a = amount; a > 0; a -= choice[a]) used.add(choice[a]);
        return used;
    }
    static int coinChange(int[] coins, int amount) { List<Integer> u = coinsUsed(coins, amount); return u == null ? -1 : u.size(); }

    public static void main(String[] args) {
        check("example 1", 3, coinChange(new int[]{1, 2, 5}, 11));
        check("example 1 coins", "[1, 5, 5]", sorted(coinsUsed(new int[]{1, 2, 5}, 11)));
        check("example 2", -1, coinChange(new int[]{2}, 3));
        check("example 3", 0, coinChange(new int[]{1}, 0));
        Random r = new Random(465);
        for (int t = 0; t < 300; t++) {
            int[] c = r.ints(1 + r.nextInt(3), 2, 9).distinct().toArray(); int a = r.nextInt(22);
            int want = plain(c, a); List<Integer> u = coinsUsed(c, a);
            same("count", want, u == null ? -1 : u.size());
            if (u != null) same("coins add up", a, u.stream().mapToInt(Integer::intValue).sum());
        }
        summary();
    }
    static String sorted(List<Integer> l) { List<Integer> c = new ArrayList<>(l); Collections.sort(c); return c.toString(); }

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
