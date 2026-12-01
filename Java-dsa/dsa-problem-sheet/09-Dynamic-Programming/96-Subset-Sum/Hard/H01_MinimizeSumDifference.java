/*
 * ============================================================================
 *  HARD 01 : PARTITION ARRAY INTO TWO ARRAYS TO MINIMIZE SUM DIFFERENCE   LeetCode #2035
 *  https://leetcode.com/problems/partition-array-into-two-arrays-to-minimize-sum-difference/
 *  Stage 9 · Pattern 96 · Subset Sum
 *  Run:  java H01_MinimizeSumDifference.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums has 2n elements (n <= 15), values in [−10^7, 10^7]. Split into two arrays of n elements each;
 *    minimise |sum1 − sum2|.
 *      [3,9,7,3] -> 2      [-36,36] -> 72      [2,-1,0,4,-2,-9] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    A sum table is impossible (values up to 10^7, negatives). But 2n <= 30 -> MEET IN THE MIDDLE.
 *    Split nums into halves L and R (n elements each). A chosen n-subset takes k from L and n − k from R.
 *      For each k: leftSums[k] = sums of all k-subsets of L;  rightSums[n−k] = sums of (n−k)-subsets of R
 *      We want lsum + rsum as close as possible to S/2  ->  sort rightSums[n−k] and binary search
 *      for (S/2 − lsum) (work with 2·sums to stay in integers: minimise |S − 2(lsum + rsum)|).
 *
 *  APPROACH 1 · ALL C(2n, n) CHOICES                     Time O(C(2n,n) · n) ≈ 1.5·10^8 for n = 15
 *  APPROACH 2 · MEET IN THE MIDDLE BY SUBSET SIZE (best) Time O(2^n · n)    Space O(2^n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Values are too large for subset-sum DP, but there are only 30 elements. I split into halves, list
 *     every subset sum of each half grouped by how many elements it uses, and for each left subset of
 *     size k binary-search the right subsets of size n−k for the sum closest to half the total."
 *
 *  EDGE CASES   negative numbers; n = 1.
 * ============================================================================
 */

import java.util.*;

public class H01_MinimizeSumDifference {

    static int brute(int[] a) {
        int m = a.length, n = m / 2; long S = 0; for (int x : a) S += x; long best = Long.MAX_VALUE;
        for (int mask = 0; mask < 1 << m; mask++) if (Integer.bitCount(mask) == n) { long s = 0; for (int i = 0; i < m; i++) if ((mask >> i & 1) == 1) s += a[i]; best = Math.min(best, Math.abs(S - 2 * s)); }
        return (int) best;
    }

    static int minimumDifference(int[] nums) {
        int n = nums.length / 2; long S = 0; for (int x : nums) S += x;
        List<List<Long>> left = sumsBySize(nums, 0, n), right = sumsBySize(nums, n, n);
        for (List<Long> l : right) Collections.sort(l);
        long best = Long.MAX_VALUE;
        for (int k = 0; k <= n; k++) {
            List<Long> rs = right.get(n - k);
            for (long ls : left.get(k)) {
                // want rsum closest to S/2 − ls, i.e. minimise |S − 2(ls + rsum)|
                double goal = S / 2.0 - ls;
                int pos = lowerBound(rs, goal);
                for (int p = pos - 1; p <= pos; p++) if (p >= 0 && p < rs.size()) best = Math.min(best, Math.abs(S - 2 * (ls + rs.get(p))));
            }
        }
        return (int) best;
    }
    private static List<List<Long>> sumsBySize(int[] a, int from, int len) {
        List<List<Long>> out = new ArrayList<>(); for (int k = 0; k <= len; k++) out.add(new ArrayList<>());
        for (int mask = 0; mask < 1 << len; mask++) { long s = 0; for (int i = 0; i < len; i++) if ((mask >> i & 1) == 1) s += a[from + i]; out.get(Integer.bitCount(mask)).add(s); }
        return out;
    }
    private static int lowerBound(List<Long> l, double x) { int lo = 0, hi = l.size(); while (lo < hi) { int mid = (lo + hi) >>> 1; if (l.get(mid) < x) lo = mid + 1; else hi = mid; } return lo; }

    public static void main(String[] args) {
        check("example 1", 2, minimumDifference(new int[]{3, 9, 7, 3}));
        check("example 2", 72, minimumDifference(new int[]{-36, 36}));
        check("example 3", 0, minimumDifference(new int[]{2, -1, 0, 4, -2, -9}));
        Random r = new Random(461);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 2 * (1 + r.nextInt(6)), -50, 50); same("random", brute(a), minimumDifference(a)); }
        int[] big = randArray(new Random(2), 30, -10_000_000, 10_000_000);
        check("2n = 30 (fast)", true, minimumDifference(big) >= 0);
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
