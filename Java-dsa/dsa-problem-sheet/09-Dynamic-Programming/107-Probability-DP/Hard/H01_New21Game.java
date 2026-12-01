/*
 * ============================================================================
 *  HARD 01 : NEW 21 GAME                                      LeetCode #837
 *  https://leetcode.com/problems/new-21-game/
 *  Stage 9 · Pattern 107 · Probability DP
 *  Run:  java H01_New21Game.java
 * ============================================================================
 *
 *  PROBLEM
 *    Start at 0 points. While points < k, draw uniformly from [1, maxPts] and add it. Stop at >= k.
 *    Probability the final score is <= n. (k, n, maxPts <= 10^4)
 *      n 10, k 1, maxPts 10 -> 1.0      n 6, k 1, maxPts 10 -> 0.6      n 21, k 17, maxPts 10 -> 0.73278
 *
 *  HOW TO THINK ABOUT IT
 *    P[x] = probability of ever having exactly x points.
 *        P[0] = 1;   P[x] = (1 / maxPts) · Σ P[x − j] for j = 1..maxPts with 0 <= x − j < k
 *    (only states below k keep drawing). Answer = Σ P[x] for k <= x <= n.
 *    The inner sum is a SLIDING WINDOW over the last maxPts values that are < k -> maintain it in O(1).
 *
 *  APPROACH 1 · DIRECT DP (inner loop over the window)   Time O((k + maxPts) · maxPts)
 *  APPROACH 2 · SLIDING-WINDOW SUM (best)                Time O(k + maxPts)  Space O(k + maxPts)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The chance of landing on x is the average of the chances of the previous maxPts scores that were still
 *     drawing. That average is a sliding window: add P[x] when x is below k, drop P[x − maxPts] as it leaves."
 *
 *  EDGE CASES   k = 0 or n >= k − 1 + maxPts -> 1.0 (every final score is <= n).
 * ============================================================================
 */

import java.util.*;

public class H01_New21Game {

    static double direct(int n, int k, int maxPts) {
        if (k == 0) return 1.0;
        int top = k - 1 + maxPts; double[] P = new double[top + 1]; P[0] = 1;
        for (int x = 1; x <= top; x++) for (int j = 1; j <= maxPts; j++) if (x - j >= 0 && x - j < k) P[x] += P[x - j] / maxPts;
        double res = 0; for (int x = k; x <= Math.min(n, top); x++) res += P[x]; return res;
    }

    static double new21Game(int n, int k, int maxPts) {
        if (k == 0 || n >= k - 1 + maxPts) return 1.0;
        double[] P = new double[n + 1]; P[0] = 1;
        double window = 1, res = 0;                                     // window = Σ P[x − maxPts .. x − 1] restricted to < k
        for (int x = 1; x <= n; x++) {
            P[x] = window / maxPts;
            if (x < k) window += P[x]; else res += P[x];
            if (x - maxPts >= 0 && x - maxPts < k) window -= P[x - maxPts];
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", true, Math.abs(new21Game(10, 1, 10) - 1.0) < 1e-5);
        check("example 2", true, Math.abs(new21Game(6, 1, 10) - 0.6) < 1e-5);
        check("example 3", true, Math.abs(new21Game(21, 17, 10) - 0.73278) < 1e-5);
        Random r = new Random(540);
        for (int t = 0; t < 400; t++) { int k = r.nextInt(30), maxPts = 1 + r.nextInt(15), n = r.nextInt(50); same("random", true, Math.abs(direct(n, k, maxPts) - new21Game(n, k, maxPts)) < 1e-9); }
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
