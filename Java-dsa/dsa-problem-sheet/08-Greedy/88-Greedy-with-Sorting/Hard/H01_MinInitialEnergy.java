/*
 * ============================================================================
 *  HARD 01 : MINIMUM INITIAL ENERGY TO FINISH TASKS           LeetCode #1665
 *  https://leetcode.com/problems/minimum-initial-energy-to-finish-tasks/
 *  Stage 8 · Pattern 88 · Greedy with Sorting
 *  Run:  java H01_MinInitialEnergy.java
 * ============================================================================
 *
 *  PROBLEM
 *    tasks[i] = [actual, minimum]: you need >= minimum energy to START it, and it consumes actual.
 *    Do the tasks in any order. Minimum initial energy to finish all.
 *      [[1,2],[2,4],[4,8]] -> 8
 *      [[1,3],[2,4],[10,11],[10,12],[8,9]] -> 32
 *      [[1,7],[2,8],[3,9],[4,10],[5,11],[6,12]] -> 27
 *
 *  HOW TO THINK ABOUT IT
 *    For a fixed order, compute the requirement BACKWARDS: need = max(need + actual, minimum).
 *    Which order? Exchange two adjacent tasks x then y. Task x leaves (minimum − actual) energy "spare"
 *    after it; you want the task with the BIGGER spare (minimum − actual) FIRST, because its high entry
 *    bar is met while energy is still high, and its leftover covers later tasks.
 *    Sort by (minimum − actual) descending.
 *
 *  APPROACH 1 · TRY ALL ORDERS                           Time O(n! · n)
 *  APPROACH 2 · SORT BY (minimum − actual) DESC (best)   Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "For any fixed order I can compute the needed energy backwards. Swapping two neighbours shows the
 *     one with the larger gap (minimum − actual) should go first. So I sort by gap descending and run
 *     the backward formula, which is the same as a forward pass on the reversed order."
 *
 *  EDGE CASES   actual == minimum for all -> Σ actual.
 * ============================================================================
 */

import java.util.*;

public class H01_MinInitialEnergy {

    static int need(int[][] order) { int need = 0; for (int i = order.length - 1; i >= 0; i--) need = Math.max(need + order[i][0], order[i][1]); return need; }

    static int brute(int[][] t) { return perm(t, 0); }
    private static int perm(int[][] t, int i) {
        if (i == t.length) return need(t);
        int best = Integer.MAX_VALUE;
        for (int j = i; j < t.length; j++) { int[] x = t[i]; t[i] = t[j]; t[j] = x; best = Math.min(best, perm(t, i + 1)); x = t[i]; t[i] = t[j]; t[j] = x; }
        return best;
    }

    static int minimumEffort(int[][] tasks) {
        int[][] t = tasks.clone();
        Arrays.sort(t, (a, b) -> (a[1] - a[0]) - (b[1] - b[0]));       // smallest gap first = done LAST
        int need = 0;
        for (int[] x : t) need = Math.max(need + x[0], x[1]);          // build backwards from the last task
        return need;
    }

    public static void main(String[] args) {
        check("example 1", 8, minimumEffort(new int[][]{{1, 2}, {2, 4}, {4, 8}}));
        check("example 2", 32, minimumEffort(new int[][]{{1, 3}, {2, 4}, {10, 11}, {10, 12}, {8, 9}}));
        check("example 3", 27, minimumEffort(new int[][]{{1, 7}, {2, 8}, {3, 9}, {4, 10}, {5, 11}, {6, 12}}));
        Random r = new Random(402);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(6); int[][] a = new int[n][];
            for (int i = 0; i < n; i++) { int act = 1 + r.nextInt(10); a[i] = new int[]{act, act + r.nextInt(10)}; }
            same("random", brute(a.clone()), minimumEffort(a));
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
