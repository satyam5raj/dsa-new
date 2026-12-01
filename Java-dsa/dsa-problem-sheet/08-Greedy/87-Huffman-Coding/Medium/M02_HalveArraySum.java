/*
 * ============================================================================
 *  MEDIUM 02 : MINIMUM OPERATIONS TO HALVE ARRAY SUM          LeetCode #2208
 *  https://leetcode.com/problems/minimum-operations-to-halve-array-sum/
 *  Stage 8 · Pattern 87 · Huffman Coding
 *  Run:  java M02_HalveArraySum.java
 * ============================================================================
 *
 *  PROBLEM
 *    One operation: pick any number and replace it with exactly half of it (it may become fractional and
 *    may be picked again). Minimum operations to reduce the array's sum by AT LEAST half.
 *      [5,19,8,1] -> 3        [3,8,20] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Halving x reduces the sum by x/2, so the best single move is halving the CURRENT maximum. After that
 *    the multiset changes, so keep a max-heap of doubles and repeat until reduced >= sum/2.
 *    Same "always act on the extreme element, push the result back" loop as Huffman, with a max-heap.
 *
 *  APPROACH 1 · TRY EVERY SEQUENCE (iterative deepening)  exponential; answer <= n so depth is bounded
 *  APPROACH 2 · MAX-HEAP GREEDY (best)                    Time O(n log n)  (answer <= n)
 *
 *  WHY THE GREEDY IS SAFE
 *    Exchange: any sequence of k halvings removes at most what "halve the current max k times" removes —
 *    replacing a halving of a smaller value with one of the max never reduces the total reduction.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each operation should remove as much as possible, which means halving the largest current value.
 *     A max-heap gives that each time. It's at most n operations because halving every element once
 *     already removes exactly half."
 *
 *  EDGE CASES   single element -> 1; use doubles (values become fractional).
 * ============================================================================
 */

import java.util.*;

public class M02_HalveArraySum {

    static int brute(int[] a) {
        double sum = 0; for (int x : a) sum += x;
        double[] v = new double[a.length]; for (int i = 0; i < a.length; i++) v[i] = a[i];
        for (int k = 0; ; k++) if (can(v, k, 0, sum / 2)) return k;
    }
    private static boolean can(double[] v, int left, double reduced, double need) {
        if (reduced >= need) return true;
        if (left == 0) return false;
        for (int i = 0; i < v.length; i++) { double old = v[i]; v[i] = old / 2; boolean ok = can(v, left - 1, reduced + old / 2, need); v[i] = old; if (ok) return true; }
        return false;
    }

    static int halveArray(int[] nums) {
        PriorityQueue<Double> pq = new PriorityQueue<>(Collections.reverseOrder());
        double sum = 0;
        for (int x : nums) { pq.offer((double) x); sum += x; }
        double reduced = 0; int ops = 0;
        while (reduced < sum / 2) {
            double top = pq.poll() / 2;
            reduced += top; pq.offer(top); ops++;
        }
        return ops;
    }

    public static void main(String[] args) {
        check("example 1", 3, halveArray(new int[]{5, 19, 8, 1}));
        check("example 2", 3, halveArray(new int[]{3, 8, 20}));
        Random r = new Random(394);
        for (int t = 0; t < 200; t++) { int[] a = randArray(r, 1 + r.nextInt(4), 1, 30); same("random", brute(a), halveArray(a)); }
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
