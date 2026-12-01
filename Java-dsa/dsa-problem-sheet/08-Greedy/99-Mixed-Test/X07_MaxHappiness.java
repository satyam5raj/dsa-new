/*
 * ============================================================================
 *  MIXED 07 : MAXIMIZE HAPPINESS OF SELECTED CHILDREN         LeetCode #3075
 *  https://leetcode.com/problems/maximize-happiness-of-selected-children/
 *  Stage 8 · Mixed Test   ->  PATTERN: greedy with sorting
 *  Run:  java X07_MaxHappiness.java
 * ============================================================================
 *
 *  PROBLEM
 *    Select k children one by one. Each time you select one, every UNSELECTED child's happiness drops by
 *    1 (never below 0). Maximise the sum of selected happiness values.
 *      [1,2,3], 2 -> 4      [1,1,1,1], 2 -> 1      [2,3,4,5], 1 -> 5
 *
 *  SIGNAL YOU SHOULD SPOT
 *    The i-th pick (0-based) has lost exactly i, whoever it is. So pick the k largest, in descending order:
 *    answer = Σ max(h_sorted_desc[i] − i, 0). Exchange: swapping a larger value to a later slot can only
 *    lose more to the 0-floor.
 *
 *  APPROACH 1 · TRY EVERY ORDERED SELECTION OF k          Time O(n^k)
 *  APPROACH 2 · SORT DESC, SUM max(h[i] − i, 0) (pattern) Time O(n log n)
 *  APPROACH 3 · MIN-HEAP OF SIZE k (top k only)            Time O(n log k)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Whoever I pick i-th has decayed by i, so the only choice is which values to put in which slots. The
 *     biggest values should go first; sort descending and add h[i] − i while positive."
 *
 *  EDGE CASES   sums up to 2·10^5 · 10^8 -> long; decay floored at 0.
 * ============================================================================
 */

import java.util.*;

public class X07_MaxHappiness {

    static long brute(int[] h, boolean[] used, int k, int picked) {
        if (picked == k) return 0;
        long best = 0;
        for (int i = 0; i < h.length; i++) if (!used[i]) { used[i] = true; best = Math.max(best, Math.max(h[i] - picked, 0) + brute(h, used, k, picked + 1)); used[i] = false; }
        return best;
    }

    static long maximumHappinessSum(int[] happiness, int k) {
        int[] h = happiness.clone(); Arrays.sort(h);
        long sum = 0;
        for (int i = 0; i < k; i++) sum += Math.max(h[h.length - 1 - i] - i, 0);
        return sum;
    }

    static long topK(int[] h, int k) {
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int x : h) { pq.offer(x); if (pq.size() > k) pq.poll(); }
        Integer[] top = pq.toArray(new Integer[0]); Arrays.sort(top, Collections.reverseOrder());
        long sum = 0; for (int i = 0; i < k; i++) sum += Math.max(top[i] - i, 0); return sum;
    }

    public static void main(String[] args) {
        check("example 1", 4L, maximumHappinessSum(new int[]{1, 2, 3}, 2));
        check("example 2", 1L, maximumHappinessSum(new int[]{1, 1, 1, 1}, 2));
        check("example 3", 5L, maximumHappinessSum(new int[]{2, 3, 4, 5}, 1));
        Random r = new Random(419);
        for (int t = 0; t < 300; t++) {
            int[] h = randArray(r, 1 + r.nextInt(6), 1, 6); int k = 1 + r.nextInt(h.length);
            long want = brute(h, new boolean[h.length], k, 0);
            same("sort", want, maximumHappinessSum(h, k));
            same("heap", want, topK(h, k));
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
