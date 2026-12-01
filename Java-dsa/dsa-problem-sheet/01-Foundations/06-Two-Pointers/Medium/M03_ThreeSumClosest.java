/*
 * ============================================================================
 *  MEDIUM 03 : 3SUM CLOSEST                                   LeetCode #16
 *  https://leetcode.com/problems/3sum-closest/
 *  Stage 1 · Pattern 06 · Two Pointers
 *  Run:  java M03_ThreeSumClosest.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the sum of three numbers closest to target (exactly one answer).
 *      [-1,2,1,-4], target 1 -> 2   (-1 + 2 + 1)
 *
 *  HOW TO THINK ABOUT IT
 *    Same skeleton as 3Sum: sort, fix i, two pointers on the rest. Instead of
 *    "== 0", keep the sum with the smallest |sum - target|. Move L if the sum is
 *    below target (need bigger), R if above. Exact hit -> return immediately.
 *
 *      sorted [-4 -1 1 2], target 1
 *      i=-4: L=-1 R=2 -> -3 (dist 4) -> L++ -> -1 (dist 2) -> L++ stop
 *      i=-1: L=1  R=2 ->  2 (dist 1) best -> R-- stop        answer 2
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all triples, track the closest -> O(n^3).
 *    2. Sort + two pointers -> O(n^2). Early exit on an exact match.
 *    3. Optional speed-ups: skip duplicate i; if the smallest possible sum for i
 *       (a[i]+a[i+1]+a[i+2]) is already > target, nothing later is closer.
 *
 *  APPROACH 1 · BRUTE FORCE — all triples                 Time O(n^3)  Space O(1)
 *  APPROACH 2 · SORT + TWO POINTERS (best)                Time O(n^2)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    For fixed i, the two-pointer sweep visits each candidate pair "boundary" once;
 *    pairs it skips are provably farther from the target in the same direction.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Every triple, keep the one closest to target: O(n^3)."
 *    Best:  "Sort, fix the first number, then two pointers: if the sum is too small,
 *            move L right; too big, move R left; update the closest sum each step.
 *            Return early on an exact match. O(n^2)."
 *
 *  EDGE CASES   exactly 3 numbers; exact match; large negative values.
 * ============================================================================
 */

import java.util.*;

public class M03_ThreeSumClosest {

    static int threeSumClosestBrute(int[] a, int target) {
        int best = a[0] + a[1] + a[2];
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++)
                for (int k = j + 1; k < a.length; k++) {
                    int s = a[i] + a[j] + a[k];
                    if (Math.abs(s - target) < Math.abs(best - target)) best = s;
                }
        return best;
    }

    static int threeSumClosest(int[] nums, int target) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int best = a[0] + a[1] + a[2];
        for (int i = 0; i < a.length - 2; i++) {
            int L = i + 1, R = a.length - 1;
            while (L < R) {
                int s = a[i] + a[L] + a[R];
                if (Math.abs(s - target) < Math.abs(best - target)) best = s;
                if (s == target) return s;       // can't get closer than 0
                if (s < target) L++; else R--;
            }
        }
        return best;
    }

    public static void main(String[] args) {
        check("[-1,2,1,-4] t=1", 2, threeSumClosest(new int[]{-1, 2, 1, -4}, 1));
        check("[0,0,0] t=1", 0, threeSumClosest(new int[]{0, 0, 0}, 1));
        check("[1,1,1,0] t=-100", 2, threeSumClosest(new int[]{1, 1, 1, 0}, -100));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 3 + r.nextInt(8), -10, 10);
            int target = r.nextInt(41) - 20;
            int want = threeSumClosestBrute(a, target), got = threeSumClosest(a, target);
            // ties (two sums equally close) are possible, so compare the DISTANCE
            same(Arrays.toString(a) + " t=" + target, Math.abs(want - target), Math.abs(got - target));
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
