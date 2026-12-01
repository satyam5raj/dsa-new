/*
 * ============================================================================
 *  MIXED 09 : LONGEST MOUNTAIN IN ARRAY                       LeetCode #845
 *  https://leetcode.com/problems/longest-mountain-in-array/
 *  Stage 1 · Mixed Test   ->  PATTERN: Array Traversal / Two Pointers
 *  Run:  java X09_LongestMountainInArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    A mountain: length >= 3, strictly increasing up to a peak, then strictly
 *    decreasing. Return the length of the longest mountain subarray (0 if none).
 *      [2,1,4,7,3,2,5] -> 5   ([1,4,7,3,2])
 *
 *  SIGNAL YOU SHOULD SPOT
 *    It's about adjacent comparisons and runs: walk once, measuring an up-run
 *    followed by a down-run.
 *
 *  HOW TO THINK ABOUT IT
 *      2  1  4  7  3  2  5
 *         └up─┘  └down┘          up = 2 steps (1→4→7), down = 2 steps (7→3→2)
 *         mountain length = up + down + 1 = 5
 *
 *    Alternative: up[i] = length of the increasing run ending at i (from the left),
 *    down[i] = decreasing run starting at i (from the right); a peak needs both > 0:
 *    length = up[i] + down[i] + 1.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every peak candidate, expand left and right -> O(n^2) worst.
 *    2. Two arrays up[] and down[] -> O(n) time, O(n) space.
 *    3. One pass with a "base" pointer that climbs then descends -> O(n), O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — expand around each peak     Time O(n^2)  Space O(1)
 *  APPROACH 2 · up[] AND down[] ARRAYS                    Time O(n)    Space O(n)
 *  APPROACH 3 · ONE PASS FROM EACH BASE (best)            Time O(n)    Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "For each index as the peak, walk left while decreasing and right while
 *             decreasing: O(n^2) on long slopes."
 *    Arrays: "Precompute increasing run lengths from the left and decreasing from the right;
 *             any index with both positive is a peak of length up + down + 1."
 *    Pass:   "From a base, climb while increasing, then descend while decreasing; if both
 *             happened, record end − base + 1. The next base is where I stopped. O(n), O(1)."
 *
 *  EDGE CASES   flat parts break mountains; only increasing -> 0; length < 3 -> 0.
 * ============================================================================
 */

import java.util.*;

public class X09_LongestMountainInArray {

    static int longestMountainBrute(int[] a) {
        int best = 0;
        for (int p = 1; p + 1 < a.length; p++) {
            if (!(a[p - 1] < a[p] && a[p] > a[p + 1])) continue;   // p must be a peak
            int L = p, R = p;
            while (L > 0 && a[L - 1] < a[L]) L--;
            while (R + 1 < a.length && a[R + 1] < a[R]) R++;
            best = Math.max(best, R - L + 1);
        }
        return best;
    }

    static int longestMountainArrays(int[] a) {
        int n = a.length, best = 0;
        int[] up = new int[n], down = new int[n];
        for (int i = 1; i < n; i++) if (a[i] > a[i - 1]) up[i] = up[i - 1] + 1;
        for (int i = n - 2; i >= 0; i--) if (a[i] > a[i + 1]) down[i] = down[i + 1] + 1;
        for (int i = 0; i < n; i++) if (up[i] > 0 && down[i] > 0) best = Math.max(best, up[i] + down[i] + 1);
        return best;
    }

    static int longestMountain(int[] a) {
        int n = a.length, best = 0, base = 0;
        while (base < n) {
            int end = base;
            if (end + 1 < n && a[end] < a[end + 1]) {               // can start climbing
                while (end + 1 < n && a[end] < a[end + 1]) end++;  // climb
                if (end + 1 < n && a[end] > a[end + 1]) {          // can descend
                    while (end + 1 < n && a[end] > a[end + 1]) end++;
                    best = Math.max(best, end - base + 1);
                }
            }
            base = Math.max(end, base + 1);                         // next base
        }
        return best;
    }

    public static void main(String[] args) {
        check("[2,1,4,7,3,2,5]", 5, longestMountain(new int[]{2, 1, 4, 7, 3, 2, 5}));
        check("[2,2,2]", 0, longestMountain(new int[]{2, 2, 2}));
        check("[0,1,2,3,4,5,4,3,2,1,0]", 11, longestMountain(new int[]{0, 1, 2, 3, 4, 5, 4, 3, 2, 1, 0}));
        Random r = new Random(9);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 4);
            int want = longestMountainBrute(a);
            same("arrays", want, longestMountainArrays(a));
            same("pass " + Arrays.toString(a), want, longestMountain(a));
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
