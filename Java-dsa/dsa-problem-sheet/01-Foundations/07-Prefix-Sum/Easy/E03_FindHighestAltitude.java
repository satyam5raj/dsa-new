/*
 * ============================================================================
 *  EASY 03 : FIND THE HIGHEST ALTITUDE                        LeetCode #1732
 *  https://leetcode.com/problems/find-the-highest-altitude/
 *  Stage 1 · Pattern 07 · Prefix Sum
 *  Run:  java E03_FindHighestAltitude.java
 * ============================================================================
 *
 *  PROBLEM
 *    A biker starts at altitude 0; gain[i] is the change between point i and i+1.
 *    Return the highest altitude reached.
 *      [-5,1,5,0,-7] -> 1     altitudes 0,-5,-4,1,1,-6
 *
 *  HOW TO THINK ABOUT IT
 *    Each altitude IS a prefix sum of gain (with the starting 0):
 *
 *      gain        -5   1   5   0  -7
 *      altitude  0  -5  -4   1   1  -6       max = 1
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each point, re-add the gains from the start -> O(n^2).
 *    2. Build the prefix (altitude) array and take its max -> O(n) space.
 *    3. Keep only the running altitude and the best -> O(1) space.
 *
 *  APPROACH 1 · BRUTE FORCE — re-add gains per point      Time O(n^2)  Space O(1)
 *  APPROACH 2 · ALTITUDE (PREFIX) ARRAY                   Time O(n)    Space O(n)
 *  APPROACH 3 · RUNNING SUM + MAX (best)                  Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each altitude is the previous altitude plus one gain, so it is carried
 *    forward instead of recomputed; and we only ever need the maximum, not the list.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Altitude at point i is the sum of the first i gains; recomputing each is O(n^2)."
 *    Prefix: "Those are prefix sums: build them in one pass and take the max."
 *    Running:"I don't need the array, just a running altitude and the best so far,
 *             starting at 0 so a trip that only descends returns 0."
 *
 *  EDGE CASES   all negative gains -> 0 (the start); single gain.
 * ============================================================================
 */

import java.util.*;

public class E03_FindHighestAltitude {

    static int largestAltitudeBrute(int[] gain) {
        int best = 0;
        for (int i = 1; i <= gain.length; i++) {
            int alt = 0;
            for (int j = 0; j < i; j++) alt += gain[j];
            best = Math.max(best, alt);
        }
        return best;
    }

    static int largestAltitudePrefix(int[] gain) {
        int[] alt = new int[gain.length + 1];
        for (int i = 0; i < gain.length; i++) alt[i + 1] = alt[i] + gain[i];
        return Arrays.stream(alt).max().getAsInt();
    }

    static int largestAltitude(int[] gain) {
        int alt = 0, best = 0;
        for (int g : gain) best = Math.max(best, alt += g);
        return best;
    }

    public static void main(String[] args) {
        check("[-5,1,5,0,-7]", 1, largestAltitude(new int[]{-5, 1, 5, 0, -7}));
        check("[-4,-3,-2,-1,4,3,2]", 0, largestAltitude(new int[]{-4, -3, -2, -1, 4, 3, 2}));
        check("all negative", 0, largestAltitude(new int[]{-1, -2}));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -5, 5);
            int want = largestAltitudeBrute(a);
            same("prefix " + Arrays.toString(a), want, largestAltitudePrefix(a));
            same("running " + Arrays.toString(a), want, largestAltitude(a));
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
