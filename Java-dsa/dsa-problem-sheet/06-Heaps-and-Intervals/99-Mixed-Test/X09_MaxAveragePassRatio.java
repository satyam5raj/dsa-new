/*
 * ============================================================================
 *  MIXED 09 : MAXIMUM AVERAGE PASS RATIO                      LeetCode #1792
 *  https://leetcode.com/problems/maximum-average-pass-ratio/
 *  Stage 6 · Mixed Test   ->  PATTERN: Max heap by marginal gain
 *  Run:  java X09_MaxAveragePassRatio.java
 * ============================================================================
 *
 *  PROBLEM
 *    classes[i] = [pass, total]. Add extraStudents brilliant students (each passes) to any
 *    classes. Maximise the average of pass/total over classes.
 *      [[1,2],[3,5],[2,2]], extra 2 -> 0.78333
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Repeatedly assign one unit where it helps MOST -> max heap keyed by the gain of adding
 *    one student: (p+1)/(t+1) - p/t. The gain shrinks as a class grows (diminishing returns),
 *    which is why the greedy is optimal.
 *
 *  HOW TO THINK ABOUT IT
 *    gain(p, t) = (t - p) / (t (t + 1)).
 *        [1,2]: 2/3 - 1/2 = 0.1667   [3,5]: 4/6 - 3/5 = 0.0667   [2,2]: 0
 *        student 1 -> [1,2] becomes [2,3] (next gain 0.0833); student 2 -> [2,3] again
 *        average = (3/4 + 3/5 + 1) / 3 = 0.78333
 *
 *  APPROACH 1 · SCAN ALL CLASSES FOR THE BEST GAIN PER STUDENT   Time O(extra · n)
 *  APPROACH 2 · MAX HEAP BY GAIN (pattern)                       Time O((n + extra) log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "For every student, compute every class's improvement and pick the largest."
 *    Heap: "Keep classes in a max-heap by the improvement one more student would give; pop the top,
 *           add the student, recompute its gain, push it back. Diminishing gains make greedy optimal."
 *
 *  EDGE CASES   classes already at 100% (gain 0); doubles (compare with tolerance in tests).
 * ============================================================================
 */

import java.util.*;

public class X09_MaxAveragePassRatio {

    static double gain(double p, double t) { return (p + 1) / (t + 1) - p / t; }

    static double viaScan(int[][] classes, int extra) {
        double[][] c = new double[classes.length][];
        for (int i = 0; i < c.length; i++) c[i] = new double[]{classes[i][0], classes[i][1]};
        while (extra-- > 0) {
            int best = 0;
            for (int i = 1; i < c.length; i++) if (gain(c[i][0], c[i][1]) > gain(c[best][0], c[best][1])) best = i;
            c[best][0]++; c[best][1]++;
        }
        double s = 0; for (double[] x : c) s += x[0] / x[1];
        return s / c.length;
    }

    static double maxAverageRatio(int[][] classes, int extraStudents) {
        PriorityQueue<double[]> pq = new PriorityQueue<>((a, b) -> Double.compare(gain(b[0], b[1]), gain(a[0], a[1])));
        for (int[] c : classes) pq.offer(new double[]{c[0], c[1]});
        while (extraStudents-- > 0) { double[] c = pq.poll(); c[0]++; c[1]++; pq.offer(c); }
        double s = 0;
        for (double[] c : pq) s += c[0] / c[1];
        return s / classes.length;
    }

    public static void main(String[] args) {
        check("example 1", 0.78333, maxAverageRatio(new int[][]{{1, 2}, {3, 5}, {2, 2}}, 2));
        check("example 2", 0.53485, maxAverageRatio(new int[][]{{2, 4}, {3, 9}, {4, 5}, {2, 10}}, 4));
        Random r = new Random(233);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(6);
            int[][] c = new int[n][];
            for (int i = 0; i < n; i++) { int tot = 1 + r.nextInt(10); c[i] = new int[]{r.nextInt(tot + 1), tot}; }
            int extra = 1 + r.nextInt(10);
            same("random", true, Math.abs(viaScan(c, extra) - maxAverageRatio(c, extra)) < 1e-9);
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
