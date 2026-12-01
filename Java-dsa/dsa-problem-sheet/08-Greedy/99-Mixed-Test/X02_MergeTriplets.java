/*
 * ============================================================================
 *  MIXED 02 : MERGE TRIPLETS TO FORM TARGET TRIPLET           LeetCode #1899
 *  https://leetcode.com/problems/merge-triplets-to-form-target-triplet/
 *  Stage 8 · Mixed Test   ->  PATTERN: greedy filter
 *  Run:  java X02_MergeTriplets.java
 * ============================================================================
 *
 *  PROBLEM
 *    An operation replaces triplet j with the element-wise MAX of triplets i and j. Can some triplet
 *    become exactly target?
 *      [[2,5,3],[1,8,4],[1,7,5]], [2,7,5] -> true
 *      [[3,4,5],[4,5,6]], [3,2,5] -> false
 *      [[2,5,3],[2,3,4],[1,2,5],[5,2,3]], [5,5,5] -> true
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Max only grows. A triplet with ANY coordinate above the target poisons whatever it touches — never
 *    use it. Every other triplet is harmless to merge, so merge them all and check whether each target
 *    coordinate was hit by someone.
 *
 *  APPROACH 1 · TRY EVERY SUBSET, TAKE ELEMENT-WISE MAX  Time O(2^n)
 *  APPROACH 2 · FILTER + "WHICH COORDINATES DID WE HIT" (pattern)   Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Since merging takes maxima, any triplet exceeding the target somewhere is unusable, and any other
 *     triplet can only help. So I scan once, keep only safe triplets, and record which target coordinates
 *     appear exactly."
 *
 *  EDGE CASES   target equal to one triplet; nothing safe -> false.
 * ============================================================================
 */

import java.util.*;

public class X02_MergeTriplets {

    static boolean brute(int[][] t, int[] target) {
        int n = t.length;
        for (int m = 1; m < 1 << n; m++) { int[] mx = new int[3]; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) for (int k = 0; k < 3; k++) mx[k] = Math.max(mx[k], t[i][k]); if (Arrays.equals(mx, target)) return true; }
        return false;
    }

    static boolean mergeTriplets(int[][] triplets, int[] target) {
        boolean[] hit = new boolean[3];
        for (int[] t : triplets) {
            if (t[0] > target[0] || t[1] > target[1] || t[2] > target[2]) continue;   // poisonous
            for (int k = 0; k < 3; k++) if (t[k] == target[k]) hit[k] = true;
        }
        return hit[0] && hit[1] && hit[2];
    }

    public static void main(String[] args) {
        check("example 1", true, mergeTriplets(new int[][]{{2, 5, 3}, {1, 8, 4}, {1, 7, 5}}, new int[]{2, 7, 5}));
        check("example 2", false, mergeTriplets(new int[][]{{3, 4, 5}, {4, 5, 6}}, new int[]{3, 2, 5}));
        check("example 3", true, mergeTriplets(new int[][]{{2, 5, 3}, {2, 3, 4}, {1, 2, 5}, {5, 2, 3}}, new int[]{5, 5, 5}));
        Random r = new Random(414);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(8); int[][] a = new int[n][]; for (int i = 0; i < n; i++) a[i] = randArray(r, 3, 1, 5);
            int[] target = randArray(r, 3, 1, 5);
            same("random", brute(a, target), mergeTriplets(a, target));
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
