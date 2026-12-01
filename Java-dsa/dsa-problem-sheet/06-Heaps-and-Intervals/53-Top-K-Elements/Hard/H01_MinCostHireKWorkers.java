/*
 * ============================================================================
 *  HARD 01 : MINIMUM COST TO HIRE K WORKERS                   LeetCode #857
 *  https://leetcode.com/problems/minimum-cost-to-hire-k-workers/
 *  Stage 6 · Pattern 53 · Top K Elements
 *  Run:  java H01_MinCostHireKWorkers.java
 * ============================================================================
 *
 *  PROBLEM
 *    Hire exactly k workers. Pay must be PROPORTIONAL to quality within the group, and each
 *    worker gets at least their minimum wage. Minimum total cost.
 *      quality [10,20,5], wage [70,50,30], k 2 -> 105.0   (workers 0 and 2: rate 7)
 *
 *  HOW TO THINK ABOUT IT
 *    The group pays one rate r per unit of quality; each worker needs r >= wage/quality.
 *    So r = MAX ratio in the group, and cost = r × (sum of qualities).
 *
 *    Sort workers by ratio. Sweeping in that order, the current worker has the largest
 *    ratio so far -> they set r. Choose the other k-1 from the earlier workers with the
 *    SMALLEST qualities -> keep the k smallest qualities seen so far in a MAX heap (evict
 *    the largest quality), with their running sum.
 *        cost = ratio[i] × (sum of the k smallest qualities among workers 0..i)
 *
 *        ratios: w0 = 70/10 = 7, w1 = 50/20 = 2.5, w2 = 30/5 = 6
 *        sorted: w1 (2.5, q20), w2 (6, q5), w0 (7, q10)
 *        i = w2: heap {20, 5} sum 25 -> 6 × 25 = 150
 *        i = w0: push 10 -> {20,5,10}, evict 20 -> sum 15 -> 7 × 15 = 105 ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Try every k-subset: cost = max ratio × sum quality -> C(n, k).
 *    2. Fix the "captain" (max ratio) and pick the k-1 cheapest qualities among workers with
 *       lower ratio, each by sorting -> O(n^2 log n).
 *    3. Sweep by ratio with a max heap of qualities -> O(n log n).
 *
 *  APPROACH 1 · ALL k-SUBSETS                            Time O(C(n,k) · k)
 *  APPROACH 2 · FIX CAPTAIN + SORT OTHERS                Time O(n^2 log n)
 *  APPROACH 3 · RATIO SWEEP + MAX HEAP (best)            Time O(n log n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    After sorting by ratio, "workers allowed with this captain" is a growing prefix, and
 *    the best k qualities of a growing set are maintained by a heap in O(log k) per step.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:   "Every group of k: the highest wage/quality ratio sets the pay rate; cost is rate times
 *              total quality."
 *    Captain: "Try each worker as the one with the highest ratio; the others must have lower ratios,
 *              and I want the smallest qualities among them."
 *    Sweep:   "Sort by ratio; keep a max-heap of the k smallest qualities seen so far with their sum;
 *              when the heap has k workers, cost = current ratio × sum."
 *
 *  EDGE CASES   k = 1 (min wage); equal ratios; doubles (compare with tolerance in tests).
 * ============================================================================
 */

import java.util.*;

public class H01_MinCostHireKWorkers {

    static double brute(int[] q, int[] w, int k) {
        int n = q.length; double best = Double.MAX_VALUE;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) != k) continue;
            double r = 0; long sq = 0;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { r = Math.max(r, (double) w[i] / q[i]); sq += q[i]; }
            best = Math.min(best, r * sq);
        }
        return best;
    }

    static double captain(int[] q, int[] w, int k) {
        int n = q.length; double best = Double.MAX_VALUE;
        for (int c = 0; c < n; c++) {
            double r = (double) w[c] / q[c];
            List<Integer> others = new ArrayList<>();
            for (int i = 0; i < n; i++) if (i != c && ((double) w[i] / q[i] < r || ((double) w[i] / q[i] == r && i < c))) others.add(q[i]);
            if (others.size() < k - 1) continue;
            Collections.sort(others);
            long sq = q[c]; for (int i = 0; i < k - 1; i++) sq += others.get(i);
            best = Math.min(best, r * sq);
        }
        return best;
    }

    static double mincostToHireWorkers(int[] quality, int[] wage, int k) {
        int n = quality.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, Comparator.comparingDouble(i -> (double) wage[i] / quality[i]));
        PriorityQueue<Integer> maxQ = new PriorityQueue<>(Collections.reverseOrder());
        long sumQ = 0; double best = Double.MAX_VALUE;
        for (int i : idx) {
            maxQ.offer(quality[i]); sumQ += quality[i];
            if (maxQ.size() > k) sumQ -= maxQ.poll();              // drop the largest quality
            if (maxQ.size() == k) best = Math.min(best, sumQ * (double) wage[i] / quality[i]);
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 105.0, mincostToHireWorkers(new int[]{10, 20, 5}, new int[]{70, 50, 30}, 2));
        check("example 2", 30.66667, Math.round(mincostToHireWorkers(new int[]{3, 1, 10, 10, 1}, new int[]{4, 8, 2, 2, 7}, 3) * 1e5) / 1e5);
        Random r = new Random(154);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10), k = 1 + r.nextInt(n);
            int[] q = randArray(r, n, 1, 20), w = randArray(r, n, 1, 50);
            double want = brute(q, w, k);
            same("captain", true, Math.abs(want - captain(q, w, k)) < 1e-6);
            same("sweep", true, Math.abs(want - mincostToHireWorkers(q, w, k)) < 1e-6);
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
