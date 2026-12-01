/*
 * ============================================================================
 *  MEDIUM 03 : SORT COLORS                                    LeetCode #75
 *  https://leetcode.com/problems/sort-colors/
 *  Stage 3 · Pattern 25 · Quick Sort (Partitioning)
 *  Run:  java M03_SortColors.java
 *  Deep dive (invariants, dry run, variants): 29-Dutch-National-Flag/Medium/M01_SortColors.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sort an array of 0s, 1s and 2s in place, one pass, O(1) space.
 *      [2,0,2,1,1,0] -> [0,0,1,1,2,2]
 *
 *  WHY IT'S A QUICKSORT PROBLEM
 *    It's ONE 3-way partition around the pivot value 1:  < 1 | == 1 | > 1.
 *    Three pointers: low (end of 0s), mid (scanner), high (start of 2s).
 *
 *  APPROACH 1 · BRUTE FORCE — count, then overwrite (two passes)   Time O(n)  Space O(1)
 *  APPROACH 2 · 3-WAY PARTITION, ONE PASS (best)                   Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Count: "Count 0s, 1s, 2s, then rewrite the array: two passes."
 *    3-way: "Quicksort's 3-way partition with pivot 1: a 0 swaps to low (both advance), a 2
 *            swaps to high (only high moves, the swapped-in value is unchecked), a 1 just
 *            advances mid. One pass, O(1) space."
 * ============================================================================
 */

import java.util.*;

public class M03_SortColors {

    static void sortColorsCount(int[] a) {
        int[] c = new int[3];
        for (int x : a) c[x]++;
        int w = 0;
        for (int v = 0; v < 3; v++) while (c[v]-- > 0) a[w++] = v;
    }

    static void sortColors(int[] a) {
        int low = 0, mid = 0, high = a.length - 1;
        while (mid <= high) {
            if (a[mid] == 0) { int t = a[low]; a[low++] = a[mid]; a[mid++] = t; }
            else if (a[mid] == 2) { int t = a[high]; a[high--] = a[mid]; a[mid] = t; }   // don't advance mid
            else mid++;
        }
    }

    public static void main(String[] args) {
        int[] a = {2, 0, 2, 1, 1, 0};
        sortColors(a);
        check("[2,0,2,1,1,0]", new int[]{0, 0, 1, 1, 2, 2}, a);
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            int[] x = randArray(r, 1 + r.nextInt(12), 0, 2), y = x.clone(), z = x.clone();
            sortColorsCount(y); sortColors(z);
            same(Arrays.toString(x), y, z);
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
