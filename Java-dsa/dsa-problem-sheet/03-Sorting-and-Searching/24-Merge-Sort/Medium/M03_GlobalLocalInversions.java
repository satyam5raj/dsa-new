/*
 * ============================================================================
 *  MEDIUM 03 : GLOBAL AND LOCAL INVERSIONS                    LeetCode #775
 *  https://leetcode.com/problems/global-and-local-inversions/
 *  Stage 3 · Pattern 24 · Merge Sort
 *  Run:  java M03_GlobalLocalInversions.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums is a permutation of 0..n-1.
 *      global inversions: pairs i < j with nums[i] > nums[j]
 *      local inversions:  indexes i with nums[i] > nums[i+1]
 *    Return true if the two counts are equal.
 *      [1,0,2] -> true       [1,2,0] -> false  (global 2, local 1)
 *
 *  HOW TO THINK ABOUT IT
 *    Every local inversion is also a global one. So they're equal iff there's NO
 *    non-local inversion: no i < j - 1 with nums[i] > nums[j].
 *
 *    Merge-sort view: count all inversions in O(n log n) (classic), count local ones
 *    in O(n), compare.
 *
 *    O(n) view: keep max(nums[0..j-2]); if it ever exceeds nums[j], a non-local
 *    inversion exists.   Even simpler for a permutation: equal iff |nums[i] - i| <= 1
 *    for every i (each value is at most one step from its sorted position).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: count global inversions with two loops -> O(n^2).
 *    2. Merge-sort inversion count -> O(n log n).
 *    3. Reframe: "no non-local inversion" -> prefix max check -> O(n), O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — count all pairs             Time O(n^2)      Space O(1)
 *  APPROACH 2 · MERGE-SORT INVERSION COUNT                Time O(n log n)  Space O(n)
 *  APPROACH 3 · PREFIX MAX TWO STEPS BACK (best)          Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Counting all inversions is more than we need; we only need to know whether a
 *    single "far" inversion exists, which a running maximum detects.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Count every inverted pair and every adjacent inversion: O(n^2)."
 *    Merge: "Inversions are counted during merge sort: when an element from the right half is
 *            placed, it's smaller than all remaining left elements. O(n log n)."
 *    Max:   "Local ⊆ global, so equality means no inversion with a gap of 2 or more. Track the
 *            max of nums[0..j−2]; if it's greater than nums[j], return false. O(n)."
 *
 *  EDGE CASES   n = 1 or 2 (always true).
 * ============================================================================
 */

import java.util.*;

public class M03_GlobalLocalInversions {

    static boolean idealBrute(int[] a) {
        long global = 0, local = 0;
        for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] > a[j]) global++;
        for (int i = 0; i + 1 < a.length; i++) if (a[i] > a[i + 1]) local++;
        return global == local;
    }

    static long countInversions(int[] a, int[] buf, int lo, int hi) {
        if (lo >= hi) return 0;
        int mid = (lo + hi) >>> 1;
        long cnt = countInversions(a, buf, lo, mid) + countInversions(a, buf, mid + 1, hi);
        System.arraycopy(a, lo, buf, lo, hi - lo + 1);
        int i = lo, j = mid + 1;
        for (int k = lo; k <= hi; k++) {
            if (i > mid) a[k] = buf[j++];
            else if (j > hi) a[k] = buf[i++];
            else if (buf[i] <= buf[j]) a[k] = buf[i++];
            else { a[k] = buf[j++]; cnt += mid - i + 1; }    // buf[j] < every remaining left element
        }
        return cnt;
    }

    static boolean idealMerge(int[] nums) {
        long local = 0;
        for (int i = 0; i + 1 < nums.length; i++) if (nums[i] > nums[i + 1]) local++;
        int[] a = nums.clone();
        return countInversions(a, new int[a.length], 0, a.length - 1) == local;
    }

    static boolean isIdealPermutation(int[] a) {
        int maxBefore = -1;                                   // max of a[0..j-2]
        for (int j = 2; j < a.length; j++) {
            maxBefore = Math.max(maxBefore, a[j - 2]);
            if (maxBefore > a[j]) return false;               // a far (non-local) inversion
        }
        return true;
    }

    public static void main(String[] args) {
        check("[1,0,2]", true, isIdealPermutation(new int[]{1, 0, 2}));
        check("[1,2,0]", false, isIdealPermutation(new int[]{1, 2, 0}));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            int n = 1 + r.nextInt(10);
            List<Integer> p = new ArrayList<>();
            for (int i = 0; i < n; i++) p.add(i);
            if (r.nextBoolean()) Collections.shuffle(p, r);
            else for (int i = 0; i + 1 < n; i++) if (r.nextBoolean()) { Collections.swap(p, i, i + 1); i++; }   // often ideal
            int[] a = p.stream().mapToInt(Integer::intValue).toArray();
            boolean want = idealBrute(a);
            same("merge", want, idealMerge(a));
            same("prefix max " + Arrays.toString(a), want, isIdealPermutation(a));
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
