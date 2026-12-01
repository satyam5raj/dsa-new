/*
 * ============================================================================
 *  HARD 01 : NUMBER OF WAYS TO EARN POINTS                    LeetCode #2585
 *  https://leetcode.com/problems/number-of-ways-to-earn-points/
 *  Stage 9 · Pattern 97 · Coin Change
 *  Run:  java H01_WaysToEarnPoints.java
 * ============================================================================
 *
 *  PROBLEM
 *    types[i] = [count, marks]: there are count questions worth marks each (questions of a type are
 *    indistinguishable). Number of ways to score EXACTLY target, mod 1e9+7. target <= 1000, types <= 50,
 *    count, marks <= 50.
 *      target 6, [[6,1],[3,2],[2,3]] -> 7      target 5, [[50,1],[50,2],[50,5]] -> 4      target 18, [[6,1],[3,2],[2,3]] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Coin change for combinations, but each coin type has a LIMITED count -> bounded knapsack:
 *        for each type, for t from target DOWN to 0: dp[t] = Σ_{k=0..count, k·marks <= t} dp_old[t − k·marks]
 *    Going downward and reading only smaller t keeps "old" values (each type processed once).
 *
 *  APPROACH 1 · RECURSION: HOW MANY OF TYPE i, THEN TYPE i+1   Time Π(count_i + 1)
 *  APPROACH 2 · BOUNDED KNAPSACK COUNT (best)                  Time O(target · Σ count)  Space O(target)
 *  (A sliding-window sum per residue class makes it O(types · target); not needed at these limits.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Process question types one by one; for a type, decide how many of its questions to solve (0 up to
 *     count). Updating the target from high to low means each type's choice is applied once."
 *
 *  EDGE CASES   target unreachable -> 0; count large enough to be effectively unbounded.
 * ============================================================================
 */

import java.util.*;

public class H01_WaysToEarnPoints {

    static final int MOD = 1_000_000_007;

    static long plain(int[][] types, int i, int left) {
        if (left == 0) return 1;
        if (i == types.length) return 0;
        long w = 0;
        for (int k = 0; k <= types[i][0] && k * types[i][1] <= left; k++) w += plain(types, i + 1, left - k * types[i][1]);
        return w;
    }

    static int waysToReachTarget(int target, int[][] types) {
        long[] dp = new long[target + 1]; dp[0] = 1;
        for (int[] ty : types) {
            int count = ty[0], marks = ty[1];
            for (int t = target; t >= 1; t--)
                for (int k = 1; k <= count && k * marks <= t; k++)
                    dp[t] = (dp[t] + dp[t - k * marks]) % MOD;          // dp[t − k·marks] is still the old row (smaller index)
        }
        return (int) dp[target];
    }

    public static void main(String[] args) {
        check("example 1", 7, waysToReachTarget(6, new int[][]{{6, 1}, {3, 2}, {2, 3}}));
        check("example 2", 4, waysToReachTarget(5, new int[][]{{50, 1}, {50, 2}, {50, 5}}));
        check("example 3", 1, waysToReachTarget(18, new int[][]{{6, 1}, {3, 2}, {2, 3}}));
        Random r = new Random(468);
        for (int t = 0; t < 300; t++) {
            int k = 1 + r.nextInt(4); int[][] ty = new int[k][]; for (int i = 0; i < k; i++) ty[i] = new int[]{1 + r.nextInt(4), 1 + r.nextInt(5)};
            int target = 1 + r.nextInt(20);
            same("random", (int) (plain(ty, 0, target) % MOD), waysToReachTarget(target, ty));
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
