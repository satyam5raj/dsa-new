/*
 * ============================================================================
 *  HARD 02 : JUMP GAME V                                      LeetCode #1340
 *  https://leetcode.com/problems/jump-game-v/
 *  Stage 8 · Pattern 85 · Jump Game
 *  Run:  java H02_JumpGameV.java
 * ============================================================================
 *
 *  PROBLEM
 *    From i you may jump to i ± x (1 <= x <= d) if arr[i] > arr[j] AND arr[i] > every value strictly
 *    between them. Start anywhere; maximum number of indices visited.
 *      arr [6,4,14,6,8,13,9,7,10,6,12], d 2 -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Jumps go strictly DOWN, so there are no cycles: it's a DAG and
 *        best(i) = 1 + max(best(j)) over valid jumps j
 *    Scan left and right from i up to d steps, stopping at the first value >= arr[i] (it blocks).
 *    Memoise: O(n · d). Or process indices in increasing height order (bottom-up DP).
 *
 *  APPROACH 1 · DFS WITHOUT MEMO                         exponential worst
 *  APPROACH 2 · DFS + MEMO (best)                        Time O(n · d)
 *  APPROACH 3 · BOTTOM-UP BY INCREASING HEIGHT           Time O(n log n + n · d)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Every jump lands on a lower value, so the moves form a DAG and the best path from i depends only on
 *     i. I memoise it: scan up to d cells each way, stop at the first blocker, take 1 + best neighbour."
 *
 *  EDGE CASES   equal heights block; d larger than the array.
 * ============================================================================
 */

import java.util.*;

public class H02_JumpGameV {

    static int plain(int[] a, int d, int i) {
        int best = 1;
        for (int dir : new int[]{-1, 1}) for (int x = 1; x <= d; x++) { int j = i + dir * x; if (j < 0 || j >= a.length || a[j] >= a[i]) break; best = Math.max(best, 1 + plain(a, d, j)); }
        return best;
    }
    static int brute(int[] a, int d) { int b = 0; for (int i = 0; i < a.length; i++) b = Math.max(b, plain(a, d, i)); return b; }

    static int maxJumps(int[] arr, int d) {
        int[] memo = new int[arr.length]; int best = 0;
        for (int i = 0; i < arr.length; i++) best = Math.max(best, dfs(arr, d, i, memo));
        return best;
    }
    private static int dfs(int[] a, int d, int i, int[] memo) {
        if (memo[i] != 0) return memo[i];
        int best = 1;
        for (int dir : new int[]{-1, 1})
            for (int x = 1; x <= d; x++) {
                int j = i + dir * x;
                if (j < 0 || j >= a.length || a[j] >= a[i]) break;   // blocked
                best = Math.max(best, 1 + dfs(a, d, j, memo));
            }
        return memo[i] = best;
    }

    static int byHeight(int[] a, int d) {
        int n = a.length; Integer[] idx = new Integer[n]; for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, Comparator.comparingInt(i -> a[i]));
        int[] dp = new int[n]; int best = 0;
        for (int i : idx) {
            dp[i] = 1;
            for (int dir : new int[]{-1, 1}) for (int x = 1; x <= d; x++) { int j = i + dir * x; if (j < 0 || j >= n || a[j] >= a[i]) break; dp[i] = Math.max(dp[i], 1 + dp[j]); }
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 4, maxJumps(new int[]{6, 4, 14, 6, 8, 13, 9, 7, 10, 6, 12}, 2));
        check("example 2", 1, maxJumps(new int[]{3, 3, 3, 3, 3}, 3));
        check("example 3", 7, maxJumps(new int[]{7, 6, 5, 4, 3, 2, 1}, 1));
        Random r = new Random(386);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 1, 10); int d = 1 + r.nextInt(4);
            int want = brute(a, d);
            same("memo", want, maxJumps(a, d));
            same("by height", want, byHeight(a, d));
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
