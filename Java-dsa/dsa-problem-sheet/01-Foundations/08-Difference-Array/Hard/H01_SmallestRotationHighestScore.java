/*
 * ============================================================================
 *  HARD 01 : SMALLEST ROTATION WITH HIGHEST SCORE             LeetCode #798
 *  https://leetcode.com/problems/smallest-rotation-with-highest-score/
 *  Stage 1 · Pattern 08 · Difference Array
 *  Run:  java H01_SmallestRotationHighestScore.java
 * ============================================================================
 *
 *  PROBLEM
 *    Rotating nums by k moves nums[k] to index 0:  [nums[k], ..., nums[n-1], nums[0], ...].
 *    After rotating, every element with value <= its index earns 1 point.
 *    Return the smallest k with the highest score.  0 <= nums[i] < n.
 *      [2,3,1,4,0] -> 3    (k=3 gives [4,0,2,3,1], score 4)
 *
 *  HOW TO THINK ABOUT IT
 *    Flip the question: for each ELEMENT, which rotations k make it score?
 *    Element at original index i lands at index (i - k + n) % n. It scores when
 *    that index >= v = nums[i]. As k goes 0..n-1, its index moves i, i-1, ..., 0,
 *    n-1, n-2, ... So it FAILS for a contiguous (circular) range of k:
 *        it fails when its new index is in [0, v-1]
 *        new index = v-1 happens at k = i - v + 1 (mod n), index 0 at k = i
 *        => bad k range = [(i - v + 1) mod n, i]   (circular, length v)
 *
 *    That's a range update per element -> difference array over k.
 *
 *      i  v   bad k range (n=5)
 *      0  2   [4, 0] (wraps)
 *      1  3   [4, 1] (wraps)
 *      2  1   [2, 2]
 *      3  4   [0, 3]
 *      4  0   none (v=0 always scores)
 *      score(k) = n - (number of bad ranges containing k)  -> max at k = 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for every k, build the rotation and score it -> O(n^2).
 *    2. Per element, find the k-interval where it does NOT score (length v).
 *    3. Record -1 over that circular interval with a difference array (split if
 *       it wraps), prefix-sum, take the smallest argmax.
 *
 *  APPROACH 1 · BRUTE FORCE — score every rotation        Time O(n^2)  Space O(1)
 *  APPROACH 2 · DIFFERENCE ARRAY OVER k (best)            Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Scores for consecutive k overlap almost entirely. Each element changes its
 *    contribution at only two values of k, so the whole score curve has just 2n
 *    change points — a difference array captures them in O(n).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try each rotation, count elements with value <= index: O(n^2)."
 *    Diff:  "Instead, for each element I compute the range of rotations where it lands
 *            at an index smaller than its value. That's a circular range of length v
 *            ending at k = i. I subtract 1 on it with a difference array (splitting at
 *            the wrap), prefix-sum over k, and pick the smallest k with the max score.
 *            O(n)."
 *
 *  EDGE CASES   v = 0 (always scores); bad range wrapping past n-1; ties -> smallest k.
 * ============================================================================
 */

import java.util.*;

public class H01_SmallestRotationHighestScore {

    static int bestRotationBrute(int[] nums) {
        int n = nums.length, bestK = 0, best = -1;
        for (int k = 0; k < n; k++) {
            int score = 0;
            for (int j = 0; j < n; j++) if (nums[(j + k) % n] <= j) score++;
            if (score > best) { best = score; bestK = k; }
        }
        return bestK;
    }

    static int bestRotation(int[] nums) {
        int n = nums.length;
        int[] diff = new int[n + 1];                 // diff over k: -1 where an element stops scoring
        for (int i = 0; i < n; i++) {
            int v = nums[i];
            if (v == 0) continue;                    // always scores
            int lo = ((i - v + 1) % n + n) % n, hi = i;
            if (lo <= hi) { diff[lo]--; diff[hi + 1]++; }
            else {                                   // wraps: [lo, n-1] and [0, hi]
                diff[lo]--; diff[n]++;
                diff[0]--; diff[hi + 1]++;
            }
        }
        int bestK = 0, best = Integer.MIN_VALUE, run = 0;
        for (int k = 0; k < n; k++) {
            run += diff[k];                          // score(k) = n + run
            if (run > best) { best = run; bestK = k; }
        }
        return bestK;
    }

    public static void main(String[] args) {
        check("[2,3,1,4,0]", 3, bestRotation(new int[]{2, 3, 1, 4, 0}));
        check("[1,3,0,2,4]", 0, bestRotation(new int[]{1, 3, 0, 2, 4}));
        check("[0]", 0, bestRotation(new int[]{0}));
        Random r = new Random(6);
        for (int t = 0; t < 500; t++) {
            int n = 1 + r.nextInt(9);
            int[] a = randArray(r, n, 0, n - 1);
            same(Arrays.toString(a), bestRotationBrute(a), bestRotation(a));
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
