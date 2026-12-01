/*
 * ============================================================================
 *  EASY 01 : SUBSET SUM PROBLEM                               GeeksforGeeks
 *  https://www.geeksforgeeks.org/problems/subset-sum-problem-1611555638/1
 *  Stage 9 · Pattern 96 · Subset Sum
 *  Run:  java E01_SubsetSum.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Non-negative integers arr and a target sum. Is there a subset whose elements add up to sum?
 *      [3,34,4,12,5,2], 9 -> true (4+5)      [3,34,4,12,5,2], 30 -> false      [1,2,3], 6 -> true
 *
 *  HOW TO THINK ABOUT IT
 *    can(i, s) = can(i−1, s) || can(i−1, s − arr[i−1]).  Table over (elements used, target).
 *    Collapse to one boolean array with the sum loop DOWNWARD (0/1 — each element once).
 *
 *  APPROACH 1 · ALL SUBSETS                              Time O(2^n · n)
 *  APPROACH 2 · 2-D BOOLEAN TABLE                        Time O(n · sum)  Space O(n · sum)
 *  APPROACH 3 · 1-D BOOLEAN ARRAY (best)                 Time O(n · sum)  Space O(sum)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Either the last element is in the subset or not; the question becomes the same with a smaller
 *     array and maybe a smaller target. I keep a set of reachable sums and grow it element by element."
 *
 *  EDGE CASES   sum 0 -> true (empty set); elements larger than sum.
 * ============================================================================
 */

import java.util.*;

public class E01_SubsetSum {

    static boolean brute(int[] a, int sum) { for (int m = 0; m < 1 << a.length; m++) { int s = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s += a[i]; if (s == sum) return true; } return false; }

    static boolean table(int[] a, int sum) {
        int n = a.length; boolean[][] can = new boolean[n + 1][sum + 1];
        for (int i = 0; i <= n; i++) can[i][0] = true;
        for (int i = 1; i <= n; i++) for (int s = 1; s <= sum; s++) can[i][s] = can[i - 1][s] || (a[i - 1] <= s && can[i - 1][s - a[i - 1]]);
        return can[n][sum];
    }

    static boolean isSubsetSum(int[] arr, int sum) {
        boolean[] reach = new boolean[sum + 1]; reach[0] = true;
        for (int x : arr) for (int s = sum; s >= x; s--) reach[s] |= reach[s - x];
        return reach[sum];
    }

    public static void main(String[] args) {
        check("GFG example 1", true, isSubsetSum(new int[]{3, 34, 4, 12, 5, 2}, 9));
        check("GFG example 2", false, isSubsetSum(new int[]{3, 34, 4, 12, 5, 2}, 30));
        check("GFG example 3", true, isSubsetSum(new int[]{1, 2, 3}, 6));
        Random r = new Random(458);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 0, 20); int s = r.nextInt(50); boolean want = brute(a, s); same("table", want, table(a, s)); same("1-D", want, isSubsetSum(a, s)); }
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
