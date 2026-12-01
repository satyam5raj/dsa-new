/*
 * ============================================================================
 *  HARD 02 : TALLEST BILLBOARD                                LeetCode #956
 *  https://leetcode.com/problems/tallest-billboard/
 *  Stage 9 · Pattern 94 · 0/1 Knapsack
 *  Run:  java H02_TallestBillboard.java
 * ============================================================================
 *
 *  PROBLEM
 *    Rods (<= 20, Σ <= 5000). Weld some rods into a LEFT support and some (disjoint) into a RIGHT support
 *    of equal height. Max height, or 0.
 *      [1,2,3,6] -> 6 ({1,2,3} & {6})      [1,2,3,4,5,6] -> 10 ({2,3,5} & {4,6})      [1,2] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Each rod goes LEFT, RIGHT or UNUSED (3^n). Two heights are too many to track, but the future only
 *    cares about their DIFFERENCE. State: dp[d] = the largest SHORTER-side height achievable with
 *    difference d = taller − shorter. For each rod r and each state (d, s):
 *        unused:            (d, s)
 *        onto taller side:  (d + r, s)
 *        onto shorter side: if r <= d: (d − r, s + r)      else: (r − d, s + d)   (it becomes taller)
 *    Answer dp[0]. The difference never exceeds Σ, so the array has Σ + 1 slots.
 *
 *  APPROACH 1 · 3^n ASSIGNMENTS                          Time O(3^n)
 *  APPROACH 2 · DP OVER THE DIFFERENCE (best)            Time O(n · Σ)  Space O(Σ)
 *  (Alternative worth naming: meet in the middle — 3^(n/2) per half, match equal differences.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each rod is left, right or unused. Instead of tracking both heights I track their difference and,
 *     for each difference, the best shorter height. Adding a rod to either side moves the difference;
 *     the answer is the shorter height at difference 0."
 *
 *  EDGE CASES   no equal split -> 0; rods larger than the rest combined.
 * ============================================================================
 */

import java.util.*;

public class H02_TallestBillboard {

    static int brute(int[] r, int i, int left, int right) {
        if (i == r.length) return left == right ? left : 0;
        return Math.max(brute(r, i + 1, left, right), Math.max(brute(r, i + 1, left + r[i], right), brute(r, i + 1, left, right + r[i])));
    }

    static int tallestBillboard(int[] rods) {
        int S = 0; for (int r : rods) S += r;
        int[] dp = new int[S + 1]; Arrays.fill(dp, -1); dp[0] = 0;
        for (int r : rods) {
            int[] next = dp.clone();                                  // "unused" carried over
            for (int d = 0; d <= S; d++) {
                if (dp[d] < 0) continue;
                int s = dp[d];
                if (d + r <= S) next[d + r] = Math.max(next[d + r], s);           // onto the taller side
                if (r <= d) next[d - r] = Math.max(next[d - r], s + r);           // shorter side, still shorter
                else next[r - d] = Math.max(next[r - d], s + d);                  // shorter side becomes taller
            }
            dp = next;
        }
        return dp[0];
    }

    public static void main(String[] args) {
        check("example 1", 6, tallestBillboard(new int[]{1, 2, 3, 6}));
        check("example 2", 10, tallestBillboard(new int[]{1, 2, 3, 4, 5, 6}));
        check("example 3", 0, tallestBillboard(new int[]{1, 2}));
        Random r = new Random(452);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(8), 1, 12); same("random", brute(a, 0, 0, 0), tallestBillboard(a)); }
        int[] big = new int[20]; Arrays.fill(big, 250);
        check("20 rods of 250 (fast)", 2500, tallestBillboard(big));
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
