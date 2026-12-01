/*
 * ============================================================================
 *  HARD 01 : K-CONCATENATION MAXIMUM SUM                      LeetCode #1191
 *  https://leetcode.com/problems/k-concatenation-maximum-sum/
 *  Stage 1 · Pattern 11 · Kadane's Algorithm
 *  Run:  java H01_KConcatenationMaxSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Repeat arr k times. Return the max subarray sum of the result (empty allowed,
 *    so the answer is >= 0), modulo 10^9 + 7.  n, k up to 10^5.
 *      [1,2], k=3 -> 9      [1,-2,1], k=5 -> 2      [-1,-2], k=7 -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Building n·k = 10^10 elements is impossible. Look at the shape of the best
 *    subarray:
 *
 *      copy1        copy2  ...  copy k
 *      [ ... suffix ][ full ][ full ][ prefix ... ]
 *
 *    - If total(arr) <= 0, full copies never help, and the best subarray spans at
 *      most 2 copies -> Kadane on arr+arr.
 *    - If total > 0, take as many middle copies as possible:
 *        best = maxSuffix + (k-2)·total + maxPrefix  = Kadane(arr+arr) + (k-2)·total
 *      (Kadane on two copies already finds maxSuffix + maxPrefix.)
 *    - k == 1 -> plain Kadane.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: literally concatenate and run Kadane -> O(n·k) (fine for tiny k only).
 *    2. Argue the answer uses at most 2 partial copies plus some full copies.
 *    3. Case on the sign of total; use long and mod only at the end.
 *
 *  APPROACH 1 · BRUTE FORCE — build k copies + Kadane     Time O(n·k)  Space O(n·k)
 *  APPROACH 2 · KADANE ON 2 COPIES + (k-2)·total (best)   Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The middle of a long concatenation is just repeated full copies, whose
 *    contribution is a multiplication, not a scan.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Concatenate k copies and run Kadane: O(n·k), up to 10^10 here."
 *    Best:  "A best subarray is a suffix of one copy, some full copies, and a prefix of
 *            another. Full copies only help when the total is positive. So the answer is
 *            Kadane over two copies, plus (k−2)·total if the total is positive and k ≥ 2.
 *            I use long arithmetic and take the modulo at the end."
 *
 *  EDGE CASES   k = 1; total <= 0; all negative -> 0 (empty subarray).
 * ============================================================================
 */

import java.util.*;

public class H01_KConcatenationMaxSum {

    static final long MOD = 1_000_000_007L;

    static int kConcatenationMaxSumBrute(int[] arr, int k) {
        long cur = 0, best = 0;
        for (int c = 0; c < k; c++)
            for (int x : arr) { cur = Math.max(x, cur + x); best = Math.max(best, cur); }
        return (int) (best % MOD);
    }

    static long kadane(int[] arr, int copies) {
        long cur = 0, best = 0;                            // empty subarray allowed -> floor at 0
        for (int c = 0; c < copies; c++)
            for (int x : arr) { cur = Math.max(x, cur + x); best = Math.max(best, cur); }
        return best;
    }

    static int kConcatenationMaxSum(int[] arr, int k) {
        if (k == 1) return (int) (kadane(arr, 1) % MOD);
        long total = 0;
        for (int x : arr) total += x;
        long best = kadane(arr, 2);                        // suffix + prefix across one boundary
        if (total > 0) best += (k - 2) * total;            // fill the middle with full copies
        return (int) (best % MOD);
    }

    public static void main(String[] args) {
        check("[1,2] k=3", 9, kConcatenationMaxSum(new int[]{1, 2}, 3));
        check("[1,-2,1] k=5", 2, kConcatenationMaxSum(new int[]{1, -2, 1}, 5));
        check("[-1,-2] k=7", 0, kConcatenationMaxSum(new int[]{-1, -2}, 7));
        check("large k (mod)", (int) (100000L * 10000 * 100000 % MOD), kConcatenationMaxSum(fill(100000, 10000), 100000));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(6), -5, 5);
            int k = 1 + r.nextInt(5);
            same(Arrays.toString(a) + " k=" + k, kConcatenationMaxSumBrute(a, k), kConcatenationMaxSum(a, k));
        }
        summary();
    }
    static int[] fill(int n, int v) { int[] a = new int[n]; Arrays.fill(a, v); return a; }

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
