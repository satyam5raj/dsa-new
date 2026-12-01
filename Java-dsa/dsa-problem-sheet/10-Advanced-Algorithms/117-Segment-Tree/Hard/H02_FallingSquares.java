/*
 * ============================================================================
 *  HARD 02 : FALLING SQUARES                                  LeetCode #699
 *  https://leetcode.com/problems/falling-squares/
 *  Stage 10 · Pattern 117 · Segment Tree
 *  Run:  java H02_FallingSquares.java
 * ============================================================================
 *
 *  PROBLEM
 *    Squares [left, side] drop one at a time onto the x-axis and stick to whatever is below (touching edges
 *    don't support). After each drop, report the tallest stack height. n <= 1000, coordinates <= 10^8.
 *      [[1,2],[2,3],[6,1]] -> [2,5,5]        [[100,100],[200,100]] -> [100,100]
 *
 *  HOW TO THINK ABOUT IT
 *    A square over the half-open span [left, left + side) lands at base = max height over that span, and
 *    then the whole span becomes base + side. That's "range max query" + "range assign".
 *    Coordinates are huge -> compress all endpoints. Range assign needs a lazy tag (preview of Pattern 118).
 *    For n <= 1000, comparing each square with all earlier ones (O(n^2)) is also accepted.
 *
 *  APPROACH 1 · COMPARE WITH EVERY EARLIER SQUARE        Time O(n^2)
 *  APPROACH 2 · COMPRESSED SEGMENT TREE, RANGE MAX + LAZY ASSIGN   Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each drop asks the current maximum over its span and then raises the whole span to base + side. After
 *     compressing coordinates, that's a segment tree with range-max and lazy range-assignment."
 *
 *  EDGE CASES   squares touching only at an edge don't stack (half-open spans).
 * ============================================================================
 */

import java.util.*;

public class H02_FallingSquares {

    static List<Integer> brute(int[][] sq) {
        int n = sq.length; int[] h = new int[n]; List<Integer> out = new ArrayList<>(); int best = 0;
        for (int i = 0; i < n; i++) {
            int l = sq[i][0], r = l + sq[i][1], base = 0;
            for (int j = 0; j < i; j++) if (sq[j][0] < r && l < sq[j][0] + sq[j][1]) base = Math.max(base, h[j]);
            h[i] = base + sq[i][1]; best = Math.max(best, h[i]); out.add(best);
        }
        return out;
    }

    static int[] mx, lazy;                                                 // lazy = pending assignment (0 = none; heights > 0)
    static void push(int node) { if (lazy[node] != 0) { for (int c : new int[]{2 * node, 2 * node + 1}) { mx[c] = lazy[node]; lazy[c] = lazy[node]; } lazy[node] = 0; } }
    static int query(int node, int l, int r, int ql, int qr) { if (qr < l || r < ql) return 0; if (ql <= l && r <= qr) return mx[node]; push(node); int m = (l + r) / 2; return Math.max(query(2 * node, l, m, ql, qr), query(2 * node + 1, m + 1, r, ql, qr)); }
    static void assign(int node, int l, int r, int ql, int qr, int v) { if (qr < l || r < ql) return; if (ql <= l && r <= qr) { mx[node] = v; lazy[node] = v; return; } push(node); int m = (l + r) / 2; assign(2 * node, l, m, ql, qr, v); assign(2 * node + 1, m + 1, r, ql, qr, v); mx[node] = Math.max(mx[2 * node], mx[2 * node + 1]); }

    static List<Integer> fallingSquares(int[][] positions) {
        TreeSet<Integer> xs = new TreeSet<>(); for (int[] p : positions) { xs.add(p[0]); xs.add(p[0] + p[1]); }
        Map<Integer, Integer> id = new HashMap<>(); int k = 0; for (int x : xs) id.put(x, k++);
        int cells = Math.max(1, k - 1);                                    // cell i = [x_i, x_{i+1})
        mx = new int[4 * cells]; lazy = new int[4 * cells];
        List<Integer> out = new ArrayList<>(); int best = 0;
        for (int[] p : positions) {
            int l = id.get(p[0]), r = id.get(p[0] + p[1]) - 1;              // cells covered
            int h = query(1, 0, cells - 1, l, r) + p[1];
            assign(1, 0, cells - 1, l, r, h);
            best = Math.max(best, h); out.add(best);
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", List.of(2, 5, 5), fallingSquares(new int[][]{{1, 2}, {2, 3}, {6, 1}}));
        check("example 2", List.of(100, 100), fallingSquares(new int[][]{{100, 100}, {200, 100}}));
        Random r = new Random(621);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(10); int[][] sq = new int[n][]; for (int i = 0; i < n; i++) sq[i] = new int[]{r.nextInt(20), 1 + r.nextInt(6)}; same("random", brute(sq), fallingSquares(sq)); }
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
