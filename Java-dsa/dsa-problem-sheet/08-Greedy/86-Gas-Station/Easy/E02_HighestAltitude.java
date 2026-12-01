/*
 * ============================================================================
 *  EASY 02 : FIND THE HIGHEST ALTITUDE  (revisited as a running balance)   LeetCode #1732
 *  https://leetcode.com/problems/find-the-highest-altitude/
 *  Stage 8 · Pattern 86 · Gas Station
 *  Run:  java E02_HighestAltitude.java
 *  Full write-up (prefix sums): 01-Foundations/07-Prefix-Sum/Easy/E03_FindHighestAltitude.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Same running balance as Gas Station, but asking for its MAXIMUM instead of its minimum (and the
 *    start altitude 0 counts). Gas-station problems are all variations of "watch a running sum".
 *      gain [-5,1,5,0,-7] -> altitudes 0,-5,-4,1,1,-6 -> 1
 *
 *  APPROACH 1 · BUILD THE ALTITUDE ARRAY, TAKE MAX       Time O(n)  Space O(n)
 *  APPROACH 2 · RUNNING SUM + RUNNING MAX                Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Altitude is the running sum of gains; track it and its maximum, starting from 0."
 * ============================================================================
 */

import java.util.*;

public class E02_HighestAltitude {

    static int viaArray(int[] g) { int[] alt = new int[g.length + 1]; for (int i = 0; i < g.length; i++) alt[i + 1] = alt[i] + g[i]; int m = 0; for (int x : alt) m = Math.max(m, x); return m; }

    static int largestAltitude(int[] gain) { int alt = 0, best = 0; for (int g : gain) { alt += g; best = Math.max(best, alt); } return best; }

    public static void main(String[] args) {
        check("example 1", 1, largestAltitude(new int[]{-5, 1, 5, 0, -7}));
        check("example 2", 0, largestAltitude(new int[]{-4, -3, -2, -1, 4, 3, 2}));
        Random r = new Random(388);
        for (int t = 0; t < 300; t++) { int[] g = randArray(r, 1 + r.nextInt(12), -10, 10); same("random", viaArray(g), largestAltitude(g)); }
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
