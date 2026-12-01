/*
 * ============================================================================
 *  HARD 03 : MAXIMUM PERFORMANCE OF A TEAM                    LeetCode #1383
 *  https://leetcode.com/problems/maximum-performance-of-a-team/
 *  Stage 6 · Pattern 53 · Top K Elements
 *  Run:  java H03_MaxPerformanceTeam.java
 * ============================================================================
 *
 *  PROBLEM
 *    Choose AT MOST k engineers. performance = (sum of speeds) × (min efficiency). Return
 *    the max modulo 1e9+7 (maximise before the modulo).
 *      n 6, speed [2,10,3,1,5,8], efficiency [5,4,3,9,7,2], k 2 -> 60   (10 + 5) × 4
 *
 *  HOW TO THINK ABOUT IT
 *    Twin of LC 2542 with "at most k": sort by efficiency DESC; the current engineer sets
 *    the min; add their speed to a MIN heap of speeds capped at k (evict the slowest); the
 *    candidate is (sum of heap) × efficiency[i] at EVERY step (any size ≤ k is allowed).
 *
 *  APPROACH 1 · ALL SUBSETS OF SIZE ≤ k                  Time O(2^n · n)
 *  APPROACH 2 · SORT BY EFFICIENCY + MIN HEAP (best)     Time O(n log n)  Space O(k)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every team of up to k engineers."
 *    Sweep: "Process engineers from most to least efficient; the current one is the team's minimum
 *            efficiency. Keep the k fastest seen so far in a min-heap with their speed sum, and
 *            evaluate sum × current efficiency after each insertion."
 *
 *  EDGE CASES   k = 1; long arithmetic before the modulo.
 * ============================================================================
 */

import java.util.*;

public class H03_MaxPerformanceTeam {

    static final long MOD = 1_000_000_007L;

    static long brute(int[] speed, int[] eff, int k) {
        int n = speed.length; long best = 0;
        for (int mask = 1; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) > k) continue;
            long s = 0; int m = Integer.MAX_VALUE;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { s += speed[i]; m = Math.min(m, eff[i]); }
            best = Math.max(best, s * m);
        }
        return best % MOD;
    }

    static int maxPerformance(int n, int[] speed, int[] efficiency, int k) {
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> efficiency[b] - efficiency[a]);
        PriorityQueue<Integer> speeds = new PriorityQueue<>();
        long sum = 0, best = 0;
        for (int i : idx) {
            speeds.offer(speed[i]); sum += speed[i];
            if (speeds.size() > k) sum -= speeds.poll();           // drop the slowest
            best = Math.max(best, sum * efficiency[i]);
        }
        return (int) (best % MOD);
    }

    public static void main(String[] args) {
        check("example 1", 60, maxPerformance(6, new int[]{2, 10, 3, 1, 5, 8}, new int[]{5, 4, 3, 9, 7, 2}, 2));
        check("example 2", 68, maxPerformance(6, new int[]{2, 10, 3, 1, 5, 8}, new int[]{5, 4, 3, 9, 7, 2}, 3));
        check("example 3", 72, maxPerformance(6, new int[]{2, 10, 3, 1, 5, 8}, new int[]{5, 4, 3, 9, 7, 2}, 4));
        Random r = new Random(156);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12), k = 1 + r.nextInt(n);
            int[] s = randArray(r, n, 1, 100000), e = randArray(r, n, 1, 100000000);
            same("random", brute(s, e, k), (long) maxPerformance(n, s, e, k));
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
