/*
 * ============================================================================
 *  MEDIUM 01 : PARTITION EQUAL SUBSET SUM  (revisited: rebuild the subset)   LeetCode #416
 *  https://leetcode.com/problems/partition-equal-subset-sum/
 *  Stage 9 · Pattern 96 · Subset Sum
 *  Run:  java M01_PartitionEqualSubsetSum.java
 *  Full write-up (subsets, 1-D knapsack, bitset): 09-Dynamic-Programming/94-01-Knapsack/Medium/M01_PartitionEqualSubsetSum.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The subset-sum angle: target S/2. A common follow-up is "show me the two halves". The 1-D array
 *    can't do that, but the 2-D table can: walk back from (n, S/2); if can[i−1][s] is true, element i−1
 *    wasn't needed; otherwise it was taken and s −= nums[i−1].
 *      [1,5,11,5] -> true, e.g. {11} and {1,5,5}      [1,2,3,5] -> false
 *
 *  APPROACH 1 · ALL SUBSETS                              Time O(2^n)
 *  APPROACH 2 · 2-D TABLE + BACKTRACK THE CHOICES        Time O(n · S)  Space O(n · S)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "To output the partition I keep the full table and walk it backwards: whenever the sum was already
 *     reachable without the element I skip it, otherwise I take it."
 * ============================================================================
 */

import java.util.*;

public class M01_PartitionEqualSubsetSum {

    static boolean brute(int[] a) { int S = Arrays.stream(a).sum(); if (S % 2 == 1) return false; for (int m = 0; m < 1 << a.length; m++) { int s = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s += a[i]; if (2 * s == S) return true; } return false; }

    /** Returns the indices of one half, or null if impossible. */
    static List<Integer> partition(int[] nums) {
        int S = Arrays.stream(nums).sum(); if (S % 2 == 1) return null;
        int n = nums.length, half = S / 2; boolean[][] can = new boolean[n + 1][half + 1];
        for (int i = 0; i <= n; i++) can[i][0] = true;
        for (int i = 1; i <= n; i++) for (int s = 1; s <= half; s++) can[i][s] = can[i - 1][s] || (nums[i - 1] <= s && can[i - 1][s - nums[i - 1]]);
        if (!can[n][half]) return null;
        List<Integer> pick = new ArrayList<>();
        for (int i = n, s = half; i > 0 && s > 0; i--) if (!can[i - 1][s]) { pick.add(i - 1); s -= nums[i - 1]; }
        return pick;
    }
    static boolean canPartition(int[] nums) { return partition(nums) != null; }

    public static void main(String[] args) {
        check("example 1", true, canPartition(new int[]{1, 5, 11, 5}));
        check("example 2", false, canPartition(new int[]{1, 2, 3, 5}));
        Random r = new Random(459);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 1, 20); boolean want = brute(a); List<Integer> p = partition(a);
            same("feasible", want, p != null);
            if (p != null) { int s = 0; for (int i : p) s += a[i]; same("half really sums to S/2", Arrays.stream(a).sum(), 2 * s); }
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
