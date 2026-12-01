/*
 * ============================================================================
 *  HARD 02 : RANDOM POINT IN NON-OVERLAPPING RECTANGLES       LeetCode #497
 *  https://leetcode.com/problems/random-point-in-non-overlapping-rectangles/
 *  Stage 10 · Pattern 123 · Reservoir Sampling
 *  Run:  java H02_RandomPointInRects.java
 * ============================================================================
 *
 *  PROBLEM
 *    Non-overlapping axis-aligned rectangles [a, b, x, y] (corners inclusive). pick() returns a uniformly
 *    random INTEGER point covered by some rectangle.
 *      [[-2,-2,1,1],[2,2,4,6]]: 16 + 15 = 31 integer points, each with probability 1/31
 *
 *  HOW TO THINK ABOUT IT
 *    Uniform over POINTS, not rectangles: weight rectangle i by its point count (x−a+1)(y−b+1) (NOT its area —
 *    a 0-width rectangle still has points). Weighted pick (prefix sums + binary search, as in LC 528), then a
 *    uniform point inside. Equivalent and slicker: draw k uniform in [0, total) and decode k inside the chosen
 *    rectangle as (a + off % w, b + off / w) — one random call.
 *
 *  APPROACH 1 · LIST EVERY INTEGER POINT, PICK ONE        Time O(1) per pick, Space O(total points)
 *  APPROACH 2 · PREFIX POINT COUNTS + BINARY SEARCH + DECODE (best)   O(log n) per pick, O(n) space
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Every integer point should be equally likely, so each rectangle is chosen proportionally to how many
 *     points it has — weighted sampling with prefix sums. Then I pick a uniform point inside it; drawing one
 *     global index and decoding it does both at once."
 *
 *  EDGE CASES   degenerate rectangles (a line or a point); weighting by area would be wrong.
 * ============================================================================
 */

import java.util.*;

public class H02_RandomPointInRects {

    static final class ListAll { final List<int[]> pts = new ArrayList<>(); final Random rnd; ListAll(int[][] rects, Random r) { for (int[] q : rects) for (int x = q[0]; x <= q[2]; x++) for (int y = q[1]; y <= q[3]; y++) pts.add(new int[]{x, y}); rnd = r; } int[] pick() { return pts.get(rnd.nextInt(pts.size())); } }

    static final class Solution {
        final int[][] rects; final long[] prefix; final Random rnd;
        Solution(int[][] rects, Random rnd) {
            this.rects = rects; this.rnd = rnd; prefix = new long[rects.length]; long s = 0;
            for (int i = 0; i < rects.length; i++) { int[] q = rects[i]; s += (long) (q[2] - q[0] + 1) * (q[3] - q[1] + 1); prefix[i] = s; }
        }
        int[] pick() {
            long k = (long) (rnd.nextDouble() * prefix[prefix.length - 1]);
            int lo = 0, hi = prefix.length - 1;
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (prefix[mid] > k) hi = mid; else lo = mid + 1; }
            int[] q = rects[lo]; long off = k - (lo == 0 ? 0 : prefix[lo - 1]); int w = q[2] - q[0] + 1;
            return new int[]{q[0] + (int) (off % w), q[1] + (int) (off / w)};
        }
    }

    public static void main(String[] args) {
        int[][] rects = {{-2, -2, 1, 1}, {2, 2, 4, 6}};
        Solution s = new Solution(rects, new Random(673)); ListAll la = new ListAll(rects, new Random(674));
        check("31 points in total", 31, la.pts.size());
        int T = 62000; Map<String, Integer> cs = new HashMap<>(), cl = new HashMap<>();
        for (int t = 0; t < T; t++) { int[] p = s.pick(); cs.merge(p[0] + "," + p[1], 1, Integer::sum); int[] q = la.pick(); cl.merge(q[0] + "," + q[1], 1, Integer::sum); }
        Set<String> valid = new HashSet<>(); for (int[] p : la.pts) valid.add(p[0] + "," + p[1]);
        check("only covered points", true, valid.containsAll(cs.keySet()));
        boolean ok = cs.size() == 31, okL = cl.size() == 31; double e = T / 31.0;
        for (int c : cs.values()) if (Math.abs(c - e) > 5 * Math.sqrt(e)) ok = false;
        for (int c : cl.values()) if (Math.abs(c - e) > 5 * Math.sqrt(e)) okL = false;
        check("decode method uniform over points", true, ok); check("list-all uniform over points", true, okL);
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
