/*
 * ============================================================================
 *  MEDIUM 02 : REMOVE INTERVAL                                LeetCode #1272 (premium)
 *  https://leetcode.com/problems/remove-interval/
 *  Stage 6 · Pattern 57 · Insert Intervals
 *  Run:  java M02_RemoveInterval.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted disjoint HALF-OPEN intervals [a, b). Remove the real-number range
 *    toBeRemoved = [x, y) and return what's left (sorted, disjoint).
 *      [[0,2],[3,4],[5,7]], [1,6] -> [[0,1],[6,7]]
 *      [[0,5]], [2,3] -> [[0,2],[3,5]]
 *
 *  HOW TO THINK ABOUT IT
 *    Each interval is independent: clip it against [x, y).
 *      no overlap (b <= x or a >= y)   -> keep whole
 *      left piece  [a, x) if a < x     -> keep
 *      right piece [y, b) if b > y     -> keep
 *    An interval can produce 0, 1 or 2 pieces (a removal in its middle splits it).
 *
 *  APPROACH 1 · PAINT INTEGER POINTS (integers only)     Time O(range)
 *  APPROACH 2 · CLIP EACH INTERVAL (best)                Time O(n)  Space O(n) output
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Paint: "Mark covered unit cells, clear the removed ones, read the runs back (only works on
 *            small integer coordinates — shown for testing)."
 *    Clip:  "For each interval, keep the part left of x and the part right of y, if non-empty."
 *
 *  EDGE CASES   removal covers everything; removal inside one interval (split); touching ends.
 * ============================================================================
 */

import java.util.*;

public class M02_RemoveInterval {

    static List<List<Integer>> viaPaint(int[][] iv, int[] rem) {
        boolean[] cell = new boolean[60];                              // cell c = [c, c+1)
        for (int[] a : iv) for (int c = a[0]; c < a[1]; c++) cell[c] = true;
        for (int c = rem[0]; c < rem[1]; c++) cell[c] = false;
        List<List<Integer>> res = new ArrayList<>();
        for (int c = 0; c < 60; ) {
            if (!cell[c]) { c++; continue; }
            int s = c; while (c < 60 && cell[c]) c++;
            res.add(List.of(s, c));
        }
        return res;
    }

    static List<List<Integer>> removeInterval(int[][] intervals, int[] toBeRemoved) {
        int x = toBeRemoved[0], y = toBeRemoved[1];
        List<List<Integer>> res = new ArrayList<>();
        for (int[] iv : intervals) {
            int a = iv[0], b = iv[1];
            if (b <= x || a >= y) { res.add(List.of(a, b)); continue; }   // untouched
            if (a < x) res.add(List.of(a, x));                             // left remainder
            if (b > y) res.add(List.of(y, b));                             // right remainder
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of(List.of(0, 1), List.of(6, 7)), removeInterval(new int[][]{{0, 2}, {3, 4}, {5, 7}}, new int[]{1, 6}));
        check("example 2", List.of(List.of(0, 2), List.of(3, 5)), removeInterval(new int[][]{{0, 5}}, new int[]{2, 3}));
        check("example 3", List.of(List.of(-5, -4), List.of(-3, -2), List.of(4, 5), List.of(8, 9)),
              removeInterval(new int[][]{{-5, -4}, {-3, -2}, {1, 2}, {3, 5}, {8, 9}}, new int[]{-1, 4}));
        Random r = new Random(180);
        for (int t = 0; t < 300; t++) {
            List<int[]> l = new ArrayList<>(); int x = r.nextInt(3);
            for (int k = r.nextInt(6); k > 0; k--) { int a = x, b = a + 1 + r.nextInt(4); l.add(new int[]{a, b}); x = b + 1 + r.nextInt(3); }
            int[][] iv = l.toArray(new int[0][]);
            int a = r.nextInt(40); int[] rem = {a, a + 1 + r.nextInt(8)};
            same("random", viaPaint(iv, rem), removeInterval(iv, rem));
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
