/*
 * ============================================================================
 *  MEDIUM 03 : NUMBER OF FLOWERS IN FULL BLOOM                LeetCode #2251
 *  https://leetcode.com/problems/number-of-flowers-in-full-bloom/
 *  Stage 10 · Pattern 120 · Line Sweep
 *  Run:  java M03_FlowersInBloom.java
 * ============================================================================
 *
 *  PROBLEM
 *    flowers[i] = [start, end] (inclusive bloom), people[j] = arrival time. For each person, how many flowers
 *    are blooming. n, m <= 5·10^4, times <= 10^9.
 *      flowers [[1,6],[3,7],[9,12],[4,13]], people [2,3,7,11] -> [1,2,2,2]
 *      flowers [[1,10],[3,3]], people [3,3,2] -> [2,2,1]
 *
 *  HOW TO THINK ABOUT IT
 *    Blooming at t = (#starts <= t) − (#ends < t). Sort starts and ends separately; each person is two binary
 *    searches. (Offline alternative: sort people and sweep events — same complexity.)
 *
 *  APPROACH 1 · CHECK EVERY FLOWER FOR EACH PERSON       Time O(n · m)
 *  APPROACH 2 · SORTED STARTS / ENDS + BINARY SEARCH (best)   Time O((n + m) log n)
 *  APPROACH 3 · OFFLINE SWEEP: SORT PEOPLE INTO THE EVENTS    Time O((n + m) log(n + m))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "A flower blooms at t if it started at or before t and hasn't ended before t. Those are two counts I can
 *     read from sorted arrays with binary search."
 *
 *  EDGE CASES   inclusive ends (end == t still blooming); duplicate arrival times.
 * ============================================================================
 */

import java.util.*;

public class M03_FlowersInBloom {

    static int[] brute(int[][] f, int[] p) { int[] out = new int[p.length]; for (int i = 0; i < p.length; i++) for (int[] x : f) if (x[0] <= p[i] && p[i] <= x[1]) out[i]++; return out; }

    static int[] fullBloomFlowers(int[][] flowers, int[] people) {
        int n = flowers.length; int[] starts = new int[n], ends = new int[n];
        for (int i = 0; i < n; i++) { starts[i] = flowers[i][0]; ends[i] = flowers[i][1]; }
        Arrays.sort(starts); Arrays.sort(ends);
        int[] out = new int[people.length];
        for (int i = 0; i < people.length; i++) out[i] = countAtMost(starts, people[i]) - countAtMost(ends, people[i] - 1);
        return out;
    }
    private static int countAtMost(int[] a, int x) { int lo = 0, hi = a.length; while (lo < hi) { int m = (lo + hi) >>> 1; if (a[m] <= x) lo = m + 1; else hi = m; } return lo; }

    static int[] offline(int[][] flowers, int[] people) {
        Integer[] order = new Integer[people.length]; for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> people[i]));
        int[][] st = flowers.clone(); Arrays.sort(st, Comparator.comparingInt(x -> x[0]));
        PriorityQueue<Integer> endHeap = new PriorityQueue<>(); int[] out = new int[people.length]; int p = 0;
        for (int i : order) {
            while (p < st.length && st[p][0] <= people[i]) endHeap.add(st[p++][1]);
            while (!endHeap.isEmpty() && endHeap.peek() < people[i]) endHeap.poll();
            out[i] = endHeap.size();
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", "[1, 2, 2, 2]", Arrays.toString(fullBloomFlowers(new int[][]{{1, 6}, {3, 7}, {9, 12}, {4, 13}}, new int[]{2, 3, 7, 11})));
        check("example 2", "[2, 2, 1]", Arrays.toString(fullBloomFlowers(new int[][]{{1, 10}, {3, 3}}, new int[]{3, 3, 2})));
        Random r = new Random(638);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8); int[][] f = new int[n][]; for (int i = 0; i < n; i++) { int s = r.nextInt(20); f[i] = new int[]{s, s + r.nextInt(10)}; }
            int[] p = randArray(r, 1 + r.nextInt(8), 0, 30); String want = Arrays.toString(brute(f, p));
            same("binary search", want, Arrays.toString(fullBloomFlowers(f, p))); same("offline", want, Arrays.toString(offline(f, p)));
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
