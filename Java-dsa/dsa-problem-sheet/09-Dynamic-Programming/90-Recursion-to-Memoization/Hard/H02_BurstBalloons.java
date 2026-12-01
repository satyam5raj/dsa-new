/*
 * ============================================================================
 *  HARD 02 : BURST BALLOONS                                   LeetCode #312
 *  https://leetcode.com/problems/burst-balloons/
 *  Stage 9 · Pattern 90 · Recursion to Memoization
 *  Run:  java H02_BurstBalloons.java
 * ============================================================================
 *
 *  PROBLEM
 *    Bursting balloon i earns nums[left] · nums[i] · nums[right] where left/right are its CURRENT
 *    neighbours (out of range counts as 1). Burst all; maximise coins. n <= 300.
 *      [3,1,5,8] -> 167        [1,5] -> 10
 *
 *  HOW TO THINK ABOUT IT
 *    Choosing the FIRST balloon to burst is hopeless: its neighbours change, so the two sides interact.
 *    Choose the LAST balloon k to burst inside the open interval (l, r): when k goes last, its neighbours
 *    are exactly the fixed walls a[l] and a[r], and the balloons on its left and right were burst
 *    independently (k separates them).
 *        pad a = [1] + nums + [1]
 *        best(l, r) = max over l < k < r of best(l, k) + a[l]·a[k]·a[r] + best(k, r),   best(l, l+1) = 0
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Show the brute force over burst orders. 2. Explain why "first burst" doesn't split the problem.
 *    3. Flip to "last burst" -> independent intervals. 4. Memo on (l, r): O(n^2) states × O(n).
 *
 *  APPROACH 1 · TRY EVERY BURST ORDER                    Time O(n!)
 *  APPROACH 2 · INTERVAL MEMO ON "LAST BALLOON"          Time O(n^3)  Space O(n^2)
 *  APPROACH 3 · BOTTOM-UP BY INTERVAL LENGTH             same, iterative
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "If I fix which balloon in an interval is burst LAST, its neighbours at that moment are the interval's
 *     walls, and the left and right parts never see each other. That gives a clean interval DP over
 *     (l, r) with the last balloon as the choice."
 *
 *  EDGE CASES   single balloon -> its value; zeros.
 * ============================================================================
 */

import java.util.*;

public class H02_BurstBalloons {

    static int brute(List<Integer> b) {
        if (b.isEmpty()) return 0;
        int best = 0;
        for (int i = 0; i < b.size(); i++) {
            int gain = (i > 0 ? b.get(i - 1) : 1) * b.get(i) * (i + 1 < b.size() ? b.get(i + 1) : 1);
            List<Integer> rest = new ArrayList<>(b); rest.remove(i);
            best = Math.max(best, gain + brute(rest));
        }
        return best;
    }

    static int maxCoins(int[] nums) {
        int n = nums.length; int[] a = new int[n + 2];
        a[0] = a[n + 1] = 1;
        for (int i = 0; i < n; i++) a[i + 1] = nums[i];
        return memo(a, 0, n + 1, new int[n + 2][n + 2]);
    }
    private static int memo(int[] a, int l, int r, int[][] m) {
        if (l + 1 == r) return 0;
        if (m[l][r] != 0) return m[l][r];
        int best = 0;
        for (int k = l + 1; k < r; k++) best = Math.max(best, memo(a, l, k, m) + a[l] * a[k] * a[r] + memo(a, k, r, m));
        return m[l][r] = best;
    }

    static int bottomUp(int[] nums) {
        int n = nums.length; int[] a = new int[n + 2]; a[0] = a[n + 1] = 1; for (int i = 0; i < n; i++) a[i + 1] = nums[i];
        int[][] dp = new int[n + 2][n + 2];
        for (int len = 2; len <= n + 1; len++) for (int l = 0; l + len <= n + 1; l++) { int r = l + len; for (int k = l + 1; k < r; k++) dp[l][r] = Math.max(dp[l][r], dp[l][k] + a[l] * a[k] * a[r] + dp[k][r]); }
        return dp[0][n + 1];
    }

    public static void main(String[] args) {
        check("example 1", 167, maxCoins(new int[]{3, 1, 5, 8}));
        check("example 2", 10, maxCoins(new int[]{1, 5}));
        Random r = new Random(425);
        for (int t = 0; t < 200; t++) {
            int[] a = randArray(r, 1 + r.nextInt(6), 0, 9);
            List<Integer> l = new ArrayList<>(); for (int x : a) l.add(x);
            int want = brute(l);
            same("memo", want, maxCoins(a));
            same("bottom-up", want, bottomUp(a));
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
