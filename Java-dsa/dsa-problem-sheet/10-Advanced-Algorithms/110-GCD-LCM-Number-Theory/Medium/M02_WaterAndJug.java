/*
 * ============================================================================
 *  MEDIUM 02 : WATER AND JUG PROBLEM                          LeetCode #365
 *  https://leetcode.com/problems/water-and-jug-problem/
 *  Stage 10 · Pattern 110 · GCD, LCM and Number Theory
 *  Run:  java M02_WaterAndJug.java
 * ============================================================================
 *
 *  PROBLEM
 *    Jugs of capacity x and y (<= 10^3), unlimited water. Fill a jug, empty a jug, or pour one into the
 *    other until one is full/empty. Can you end with exactly target liters in the two jugs combined?
 *      x 3, y 5, target 4 -> true        2, 6, 5 -> false        1, 2, 3 -> true
 *
 *  HOW TO THINK ABOUT IT
 *    State search works: BFS over (a, b) with 6 moves — (x+1)(y+1) states.
 *    Number theory: every operation keeps the total a multiple of g = gcd(x, y), and by Bézout every
 *    multiple of g up to x + y is reachable. So: target <= x + y and target % g == 0.
 *
 *  APPROACH 1 · BFS OVER (a, b)                          Time O(x · y)
 *  APPROACH 2 · BÉZOUT: target % gcd == 0 (best)         Time O(log min(x, y))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Filling and emptying adds or removes x or y liters in total, and pouring doesn't change the total.
 *     So totals are integer combinations of x and y — exactly the multiples of gcd(x, y) — capped by
 *     the combined capacity."
 *
 *  EDGE CASES   target 0 -> true; target > x + y -> false.
 * ============================================================================
 */

import java.util.*;

public class M02_WaterAndJug {

    static boolean bfs(int x, int y, int target) {
        boolean[][] seen = new boolean[x + 1][y + 1]; Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0}); seen[0][0] = true;
        while (!q.isEmpty()) {
            int[] s = q.poll(); int a = s[0], b = s[1];
            if (a + b == target) return true;
            int pourAB = Math.min(a, y - b), pourBA = Math.min(b, x - a);
            int[][] next = {{x, b}, {a, y}, {0, b}, {a, 0}, {a - pourAB, b + pourAB}, {a + pourBA, b - pourBA}};
            for (int[] nx : next) if (!seen[nx[0]][nx[1]]) { seen[nx[0]][nx[1]] = true; q.add(nx); }
        }
        return false;
    }

    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }
    static boolean canMeasureWater(int x, int y, int target) { return target <= x + y && target % gcd(x, y) == 0; }

    public static void main(String[] args) {
        check("example 1", true, canMeasureWater(3, 5, 4));
        check("example 2", false, canMeasureWater(2, 6, 5));
        check("example 3", true, canMeasureWater(1, 2, 3));
        Random r = new Random(572);
        for (int t = 0; t < 400; t++) { int x = 1 + r.nextInt(20), y = 1 + r.nextInt(20), tg = r.nextInt(45); same("random", bfs(x, y, tg), canMeasureWater(x, y, tg)); }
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
