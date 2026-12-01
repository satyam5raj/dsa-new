/*
 * ============================================================================
 *  HARD 01 : THE SKYLINE PROBLEM  (revisited as a sweep)      LeetCode #218
 *  https://leetcode.com/problems/the-skyline-problem/
 *  Stage 10 · Pattern 120 · Line Sweep
 *  Run:  java H01_Skyline.java
 *  Full write-up (divide and conquer merge, heap sweep): 03-Sorting-and-Searching/30-Divide-and-Conquer/Hard/H02_SkylineProblem.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Sweep x; events: building start (add height), building end (remove height). Active set = multiset of
 *    heights (TreeMap height -> count). After processing ALL events at one x, the current max height is the
 *    skyline height from x on; emit [x, h] when it differs from the last emitted height.
 *    Processing all events at the same x together avoids the classic tie bugs.
 *      [[2,9,10],[3,7,15],[5,12,12],[15,20,10],[19,24,8]] -> [[2,10],[3,15],[7,12],[12,0],[15,10],[20,8],[24,0]]
 *      [[0,2,3],[2,5,3]] -> [[0,3],[5,0]]
 *
 *  APPROACH 1 · HEIGHT AT EVERY INTEGER x                Time O(range · n)
 *  APPROACH 2 · SWEEP + HEIGHT MULTISET                  Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "The outline only changes where a building starts or ends. At each such x, I apply all changes to a
 *     multiset of active heights and look at its maximum; if it changed, that's a key point."
 * ============================================================================
 */

import java.util.*;

public class H01_Skyline {

    static List<List<Integer>> brute(int[][] b) {
        List<List<Integer>> out = new ArrayList<>(); int prev = 0;
        for (int x = 0; x <= 60; x++) { int h = 0; for (int[] q : b) if (q[0] <= x && x < q[1]) h = Math.max(h, q[2]); if (h != prev) { out.add(List.of(x, h)); prev = h; } }
        return out;
    }

    static List<List<Integer>> getSkyline(int[][] buildings) {
        TreeMap<Integer, List<int[]>> events = new TreeMap<>();               // x -> {height, +1/−1}
        for (int[] b : buildings) { events.computeIfAbsent(b[0], k -> new ArrayList<>()).add(new int[]{b[2], 1}); events.computeIfAbsent(b[1], k -> new ArrayList<>()).add(new int[]{b[2], -1}); }
        TreeMap<Integer, Integer> heights = new TreeMap<>(); heights.put(0, 1);
        List<List<Integer>> out = new ArrayList<>(); int prev = 0;
        for (Map.Entry<Integer, List<int[]>> e : events.entrySet()) {
            for (int[] ev : e.getValue()) {
                if (ev[1] == 1) heights.merge(ev[0], 1, Integer::sum);
                else if (heights.merge(ev[0], -1, Integer::sum) == 0) heights.remove(ev[0]);
            }
            int h = heights.lastKey();
            if (h != prev) { out.add(List.of(e.getKey(), h)); prev = h; }
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", "[[2, 10], [3, 15], [7, 12], [12, 0], [15, 10], [20, 8], [24, 0]]", getSkyline(new int[][]{{2, 9, 10}, {3, 7, 15}, {5, 12, 12}, {15, 20, 10}, {19, 24, 8}}).toString());
        check("example 2", "[[0, 3], [5, 0]]", getSkyline(new int[][]{{0, 2, 3}, {2, 5, 3}}).toString());
        Random r = new Random(640);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(6); int[][] b = new int[n][]; for (int i = 0; i < n; i++) { int s = r.nextInt(40); b[i] = new int[]{s, s + 1 + r.nextInt(15), 1 + r.nextInt(10)}; } same("random", brute(b).toString(), getSkyline(b).toString()); }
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
