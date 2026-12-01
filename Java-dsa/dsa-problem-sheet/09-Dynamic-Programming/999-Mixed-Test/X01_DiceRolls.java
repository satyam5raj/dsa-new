/*
 * ============================================================================
 *  MIXED 01 : NUMBER OF DICE ROLLS WITH TARGET SUM            LeetCode #1155
 *  https://leetcode.com/problems/number-of-dice-rolls-with-target-sum/
 *  Stage 9 · Mixed Test   ->  PATTERN: bounded knapsack / distribution of dice sums
 *  Run:  java X01_DiceRolls.java
 * ============================================================================
 *
 *  PROBLEM
 *    n dice (<= 30), each with faces 1..k (<= 30). Number of ways (ordered) to roll a total of target
 *    (<= 1000), mod 1e9+7.
 *      n 1, k 6, target 3 -> 1      n 2, k 6, target 7 -> 6      n 30, k 30, target 500 -> 222616187
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Count ways to reach a sum with n choices, each from a range" -> ways[d][s] = Σ_{f=1..k} ways[d−1][s−f].
 *    Same shape as CSES Dice Probability, counting instead of probability. The inner sum is a sliding
 *    window over the previous row -> prefix sums make each row O(target).
 *
 *  APPROACH 1 · RECURSION OVER EACH DIE'S FACE           Time O(k^n)
 *  APPROACH 2 · ways[d][s] WITH AN INNER LOOP OVER FACES Time O(n · target · k)
 *  APPROACH 3 · SAME WITH A SLIDING-WINDOW SUM           Time O(n · target)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The last die shows some face f; the other d − 1 dice must make s − f. I fill a table over dice and
 *     sums; the k-term sum is a window over the previous row, so I can maintain it in O(1)."
 *
 *  EDGE CASES   target < n or target > n·k -> 0.
 * ============================================================================
 */

import java.util.*;

public class X01_DiceRolls {

    static final int MOD = 1_000_000_007;

    static long plain(int n, int k, int target) { if (n == 0) return target == 0 ? 1 : 0; long w = 0; for (int f = 1; f <= k && f <= target; f++) w += plain(n - 1, k, target - f); return w; }

    static int table(int n, int k, int target) {
        long[] ways = new long[target + 1]; ways[0] = 1;
        for (int d = 1; d <= n; d++) {
            long[] nw = new long[target + 1];
            for (int s = 1; s <= target; s++) for (int f = 1; f <= k && f <= s; f++) nw[s] = (nw[s] + ways[s - f]) % MOD;
            ways = nw;
        }
        return (int) ways[target];
    }

    static int numRollsToTarget(int n, int k, int target) {
        long[] ways = new long[target + 1]; ways[0] = 1;
        for (int d = 1; d <= n; d++) {
            long[] nw = new long[target + 1]; long window = 0;              // Σ ways[s−k .. s−1]
            for (int s = 1; s <= target; s++) {
                window = (window + ways[s - 1]) % MOD;
                if (s - k - 1 >= 0) window = (window - ways[s - k - 1] + MOD) % MOD;
                nw[s] = window;
            }
            ways = nw;
        }
        return (int) ways[target];
    }

    public static void main(String[] args) {
        check("example 1", 1, numRollsToTarget(1, 6, 3));
        check("example 2", 6, numRollsToTarget(2, 6, 7));
        check("example 3", 222616187, numRollsToTarget(30, 30, 500));
        Random r = new Random(548);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(5), k = 1 + r.nextInt(6), tg = 1 + r.nextInt(25); int want = (int) (plain(n, k, tg) % MOD); same("table", want, table(n, k, tg)); same("window", want, numRollsToTarget(n, k, tg)); }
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
