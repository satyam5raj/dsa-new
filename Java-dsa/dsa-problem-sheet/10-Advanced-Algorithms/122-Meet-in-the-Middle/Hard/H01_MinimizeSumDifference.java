/*
 * ============================================================================
 *  HARD 01 : PARTITION ARRAY INTO TWO ARRAYS TO MINIMIZE SUM DIFFERENCE  (revisited)   LeetCode #2035
 *  https://leetcode.com/problems/partition-array-into-two-arrays-to-minimize-sum-difference/
 *  Stage 10 · Pattern 122 · Meet in the Middle
 *  Run:  java H01_MinimizeSumDifference.java
 *  Full write-up (brute, MITM grouped by size): 09-Dynamic-Programming/96-Subset-Sum/Hard/H01_MinimizeSumDifference.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The canonical "MITM with an extra constraint": exactly n of the 2n elements go to the first array, so the
 *    half-lists must be grouped BY SIZE — a left subset of size k pairs only with right subsets of size n − k.
 *    Within each pair of groups: sorted right sums, binary search the best partner for S/2. Here written
 *    with two pointers on both sorted groups (a small variation of the original's binary search).
 *      [3,9,7,3] -> 2      [-36,36] -> 72      [2,-1,0,4,-2,-9] -> 0
 *
 *  APPROACH 1 · ALL C(2n, n) CHOICES                     Time O(C(2n,n) · n)
 *  APPROACH 2 · MITM GROUPED BY SIZE + TWO POINTERS      Time O(2^n · n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Same halves trick, but I must pick exactly n elements, so I bucket each half's subset sums by how many
 *     elements they use and only combine size k with size n − k."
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
        List<List<Long>> L = bySize(nums, 0, n), R = bySize(nums, n, n);
        long best = Long.MAX_VALUE;
        for (int k = 0; k <= n; k++) {
            List<Long> a = L.get(k), b = R.get(n - k); Collections.sort(a); Collections.sort(b);
            for (int i = 0, j = b.size() - 1; i < a.size() && j >= 0; ) {               // want 2(a + b) close to S
                long twice = 2 * (a.get(i) + b.get(j));
                best = Math.min(best, Math.abs(S - twice));
                if (twice < S) i++; else j--;
            }
        }
        return (int) best;
    }
    private static List<List<Long>> bySize(int[] a, int from, int len) {
        List<List<Long>> out = new ArrayList<>(); for (int k = 0; k <= len; k++) out.add(new ArrayList<>());
        for (int m = 0; m < 1 << len; m++) { long s = 0; for (int i = 0; i < len; i++) if ((m >> i & 1) == 1) s += a[from + i]; out.get(Integer.bitCount(m)).add(s); }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", 2, minimumDifference(new int[]{3, 9, 7, 3}));
        check("example 2", 72, minimumDifference(new int[]{-36, 36}));
        check("example 3", 0, minimumDifference(new int[]{2, -1, 0, 4, -2, -9}));
        Random r = new Random(657);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 2 * (1 + r.nextInt(6)), -50, 50); same("random", brute(a), minimumDifference(a)); }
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
