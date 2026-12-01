/*
 * ============================================================================
 *  HARD 02 : ERECT THE FENCE                                  LeetCode #587
 *  https://leetcode.com/problems/erect-the-fence/
 *  Stage 10 · Pattern 121 · Computational Geometry
 *  Run:  java H02_ErectTheFence.java
 * ============================================================================
 *
 *  PROBLEM
 *    Trees at distinct points (n <= 3000). Return every tree located ON the fence = boundary of the convex
 *    hull, INCLUDING trees that lie on a hull edge (collinear).
 *      [[1,1],[2,2],[2,0],[2,4],[3,3],[4,2]] -> [[1,1],[2,0],[4,2],[3,3],[2,4]]   (any order)
 *      [[1,2],[2,2],[4,2]] -> [[4,2],[2,2],[1,2]]
 *
 *  HOW TO THINK ABOUT IT
 *    Monotone chain: sort by (x, y); build the lower hull left→right and the upper hull right→left,
 *    popping while the last turn is CLOCKWISE (cross < 0). Popping only on strictly clockwise turns keeps
 *    collinear boundary points. Deduplicate at the end (all-collinear inputs revisit points).
 *
 *  APPROACH 1 · FOR EVERY PAIR (a, b): IF ALL POINTS ARE ON ONE SIDE, a–b IS A HULL EDGE; KEEP EVERY POINT
 *               ON THAT SEGMENT                                    Time O(n^3)
 *  APPROACH 2 · MONOTONE CHAIN KEEPING COLLINEAR POINTS (best)    Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Sorted by x, I walk left to right maintaining a chain that only turns counter-clockwise; a clockwise
 *     turn means the middle point is inside, so I pop it. Straight continuations are kept because those
 *     trees are on the fence. Then the same right to left for the top."
 *
 *  EDGE CASES   all points collinear; n <= 3 (all on the fence).
 * ============================================================================
 */

import java.util.*;

public class H02_ErectTheFence {

    static long cross(int[] o, int[] a, int[] b) { return (long) (a[0] - o[0]) * (b[1] - o[1]) - (long) (a[1] - o[1]) * (b[0] - o[0]); }

    static Set<String> brute(int[][] p) {
        int n = p.length; Set<String> out = new TreeSet<>();
        if (n <= 2) { for (int[] q : p) out.add(q[0] + "," + q[1]); return out; }
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
            if (i == j) continue; boolean allLeft = true;
            for (int[] q : p) if (cross(p[i], p[j], q) < 0) { allLeft = false; break; }
            if (!allLeft) continue;
            for (int[] q : p) if (cross(p[i], p[j], q) == 0 && Math.min(p[i][0], p[j][0]) <= q[0] && q[0] <= Math.max(p[i][0], p[j][0]) && Math.min(p[i][1], p[j][1]) <= q[1] && q[1] <= Math.max(p[i][1], p[j][1])) out.add(q[0] + "," + q[1]);
        }
        return out;
    }

    static int[][] outerTrees(int[][] trees) {
        int[][] p = trees.clone(); Arrays.sort(p, (a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);
        int n = p.length; if (n <= 3) return p;
        int[][] hull = new int[2 * n][]; int k = 0;
        for (int[] q : p) { while (k >= 2 && cross(hull[k - 2], hull[k - 1], q) < 0) k--; hull[k++] = q; }               // lower
        for (int i = n - 2, lower = k + 1; i >= 0; i--) { while (k >= lower && cross(hull[k - 2], hull[k - 1], p[i]) < 0) k--; hull[k++] = p[i]; }   // upper
        Set<int[]> uniq = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int i = 0; i < k; i++) uniq.add(hull[i]);
        return uniq.toArray(new int[0][]);
    }

    static Set<String> keys(int[][] p) { Set<String> s = new TreeSet<>(); for (int[] q : p) s.add(q[0] + "," + q[1]); return s; }

    public static void main(String[] args) {
        check("example 1", keys(new int[][]{{1, 1}, {2, 0}, {4, 2}, {3, 3}, {2, 4}}), keys(outerTrees(new int[][]{{1, 1}, {2, 2}, {2, 0}, {2, 4}, {3, 3}, {4, 2}})));
        check("example 2", keys(new int[][]{{4, 2}, {2, 2}, {1, 2}}), keys(outerTrees(new int[][]{{1, 2}, {2, 2}, {4, 2}})));
        Random r = new Random(651);
        for (int t = 0; t < 300; t++) {
            Set<String> used = new HashSet<>(); List<int[]> l = new ArrayList<>();
            for (int k = 0; k < 1 + r.nextInt(12); k++) { int[] q = {r.nextInt(6), r.nextInt(6)}; if (used.add(q[0] + "," + q[1])) l.add(q); }
            int[][] p = l.toArray(new int[0][]); same("random", brute(p), keys(outerTrees(p)));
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
