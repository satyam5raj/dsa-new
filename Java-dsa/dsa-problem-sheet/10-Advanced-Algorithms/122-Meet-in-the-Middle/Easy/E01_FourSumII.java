/*
 * ============================================================================
 *  EASY 01 : 4SUM II                                          LeetCode #454
 *  https://leetcode.com/problems/4sum-ii/
 *  Stage 10 · Pattern 122 · Meet in the Middle
 *  Run:  java E01_FourSumII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Four arrays of length n (<= 200). Count tuples (i, j, k, l) with A[i] + B[j] + C[k] + D[l] == 0.
 *      [1,2],[-2,-1],[-1,2],[0,2] -> 2        [0],[0],[0],[0] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Split the four arrays into two "halves": (A, B) and (C, D). Count every A+B sum in a hash map (n^2
 *    entries); for every C+D sum s, add count[−s]. n^4 = 1.6·10^9 becomes 2 · n^2 = 8·10^4.
 *
 *  APPROACH 1 · ALL n^4 TUPLES                           Time O(n^4)
 *  APPROACH 2 · HASH MAP OF A+B SUMS (best)              Time O(n^2)  Space O(n^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Meet in the middle: a tuple is a pair from A×B plus a pair from C×D. I tabulate how often each A+B sum
 *     occurs, then each C+D pair needs exactly the negated sum."
 *
 *  EDGE CASES   zeros everywhere -> n^4 (fits in int for n <= 200? 1.6·10^9 < 2^31 − 1 ✓).
 * ============================================================================
 */

import java.util.*;

public class E01_FourSumII {

    static int brute(int[] a, int[] b, int[] c, int[] d) { int cnt = 0; for (int x : a) for (int y : b) for (int z : c) for (int w : d) if (x + y + z + w == 0) cnt++; return cnt; }

    static int fourSumCount(int[] nums1, int[] nums2, int[] nums3, int[] nums4) {
        Map<Integer, Integer> ab = new HashMap<>();
        for (int x : nums1) for (int y : nums2) ab.merge(x + y, 1, Integer::sum);
        int count = 0;
        for (int z : nums3) for (int w : nums4) count += ab.getOrDefault(-(z + w), 0);
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 2, fourSumCount(new int[]{1, 2}, new int[]{-2, -1}, new int[]{-1, 2}, new int[]{0, 2}));
        check("example 2", 1, fourSumCount(new int[]{0}, new int[]{0}, new int[]{0}, new int[]{0}));
        Random r = new Random(654);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(7); int[] a = randArray(r, n, -5, 5), b = randArray(r, n, -5, 5), c = randArray(r, n, -5, 5), d = randArray(r, n, -5, 5); same("random", brute(a, b, c, d), fourSumCount(a, b, c, d)); }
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
