/*
 * ============================================================================
 *  MEDIUM 02 : CONTAINER WITH MOST WATER                      LeetCode #11
 *  https://leetcode.com/problems/container-with-most-water/
 *  Stage 1 · Pattern 06 · Two Pointers
 *  Run:  java M02_ContainerWithMostWater.java
 * ============================================================================
 *
 *  PROBLEM
 *    height[i] is a vertical wall at x = i. Pick two walls; water held =
 *    (j - i) * min(height[i], height[j]). Return the maximum.
 *      [1,8,6,2,5,4,8,3,7] -> 49   (walls at 1 and 8: width 7 × height 7)
 *
 *  HOW TO THINK ABOUT IT
 *    Start with the WIDEST container (both ends). To find something better, width
 *    shrinks, so height must grow. The SHORTER wall limits the water: moving the
 *    taller wall can never help (height stays <= the short wall, width shrinks).
 *    So always move the shorter one.
 *
 *       8 │  █           █
 *       7 │  █           █   █
 *         │  █ █   █     █   █
 *         │  █ █   █ █   █ █ █
 *         │█ █ █ █ █ █ █ █ █ █
 *            L                 R      h=min(1,7)=1 w=8 -> 8;   1 is shorter -> L++
 *              L               R      min(8,7)=7  w=7 -> 49 ✓; 7 shorter   -> R--
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every pair -> O(n^2).
 *    2. Two pointers from the ends; move the shorter wall. Justify it: every
 *       container using the shorter wall with a closer partner is no better.
 *
 *  APPROACH 1 · BRUTE FORCE — all pairs                   Time O(n^2)  Space O(1)
 *  APPROACH 2 · TWO POINTERS, MOVE THE SHORTER (best)     Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each step discards the shorter wall together with ALL its remaining pairs,
 *    which are provably no better than the one just measured.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try all pairs: O(n^2)."
 *    Two:   "Start at both ends. The area is limited by the shorter wall; any narrower
 *            container with that same wall can't be taller, so I can drop it and move
 *            inward from that side. Each step drops one wall: O(n), O(1)."
 *
 *  EDGE CASES   two walls; equal heights (moving either is fine).
 * ============================================================================
 */

import java.util.*;

public class M02_ContainerWithMostWater {

    static int maxAreaBrute(int[] h) {
        int best = 0;
        for (int i = 0; i < h.length; i++)
            for (int j = i + 1; j < h.length; j++) best = Math.max(best, (j - i) * Math.min(h[i], h[j]));
        return best;
    }

    static int maxArea(int[] h) {
        int L = 0, R = h.length - 1, best = 0;
        while (L < R) {
            best = Math.max(best, (R - L) * Math.min(h[L], h[R]));
            if (h[L] < h[R]) L++;        // the shorter wall can't do better with a closer partner
            else R--;
        }
        return best;
    }

    public static void main(String[] args) {
        check("[1,8,6,2,5,4,8,3,7]", 49, maxArea(new int[]{1, 8, 6, 2, 5, 4, 8, 3, 7}));
        check("[1,1]", 1, maxArea(new int[]{1, 1}));
        check("[4,3,2,1,4]", 16, maxArea(new int[]{4, 3, 2, 1, 4}));
        Random r = new Random(5);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 2 + r.nextInt(10), 0, 10);
            same(Arrays.toString(a), maxAreaBrute(a), maxArea(a));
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
