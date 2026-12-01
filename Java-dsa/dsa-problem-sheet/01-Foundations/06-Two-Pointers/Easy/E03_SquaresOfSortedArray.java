/*
 * ============================================================================
 *  EASY 03 : SQUARES OF A SORTED ARRAY                        LeetCode #977
 *  https://leetcode.com/problems/squares-of-a-sorted-array/
 *  Stage 1 · Pattern 06 · Two Pointers
 *  Run:  java E03_SquaresOfSortedArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted nums (may include negatives). Return the squares, sorted. Aim for O(n).
 *      [-4,-1,0,3,10] -> [0,1,9,16,100]
 *
 *  HOW TO THINK ABOUT IT
 *    The LARGEST square is always at one of the two ends (most negative or most
 *    positive). So fill the result from the BACK, taking the bigger end each time:
 *
 *      [-4  -1   0   3   10]
 *        L               R     16 vs 100 -> 100 goes last, R--
 *        L           R         16 vs 9   -> 16, L++
 *            L       R         1  vs 9   -> 9,  R--   ...
 *      result filled right-to-left: [0, 1, 9, 16, 100]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: square everything, sort -> O(n log n).
 *    2. Observe "biggest square is at an end" -> two pointers writing backwards.
 *    3. (Alternative: find the first non-negative, merge outward — same O(n).)
 *
 *  APPROACH 1 · BRUTE FORCE — square then sort            Time O(n log n)  Space O(n)
 *  APPROACH 2 · TWO ENDS, FILL FROM THE BACK (best)       Time O(n)        Space O(n) output
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The input is already "two sorted runs" in disguise (negatives reversed and
 *    positives). Merging two sorted runs is linear; re-sorting throws that away.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Square and sort: O(n log n)."
 *    Two:   "The largest square must be at the left or right end, so I compare the
 *            ends, write the bigger square into the last free slot, and move that
 *            pointer inward. O(n)."
 *
 *  EDGE CASES   all negative; all positive; single element; zeros.
 * ============================================================================
 */

import java.util.*;

public class E03_SquaresOfSortedArray {

    static int[] sortedSquaresBrute(int[] nums) {
        int[] out = new int[nums.length];
        for (int i = 0; i < nums.length; i++) out[i] = nums[i] * nums[i];
        Arrays.sort(out);
        return out;
    }

    static int[] sortedSquares(int[] nums) {
        int n = nums.length;
        int[] out = new int[n];
        int L = 0, R = n - 1;
        for (int w = n - 1; w >= 0; w--) {                 // fill from the back
            int l2 = nums[L] * nums[L], r2 = nums[R] * nums[R];
            if (l2 > r2) { out[w] = l2; L++; }
            else { out[w] = r2; R--; }
        }
        return out;
    }

    public static void main(String[] args) {
        check("[-4,-1,0,3,10]", new int[]{0, 1, 9, 16, 100}, sortedSquares(new int[]{-4, -1, 0, 3, 10}));
        check("[-7,-3,2,3,11]", new int[]{4, 9, 9, 49, 121}, sortedSquares(new int[]{-7, -3, 2, 3, 11}));
        check("all negative", new int[]{1, 4, 9}, sortedSquares(new int[]{-3, -2, -1}));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -10, 10);
            Arrays.sort(a);
            same(Arrays.toString(a), sortedSquaresBrute(a), sortedSquares(a));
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
