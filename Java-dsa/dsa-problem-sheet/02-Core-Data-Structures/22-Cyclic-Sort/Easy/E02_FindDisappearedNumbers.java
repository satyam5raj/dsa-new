/*
 * ============================================================================
 *  EASY 02 : FIND ALL NUMBERS DISAPPEARED IN AN ARRAY         LeetCode #448
 *  https://leetcode.com/problems/find-all-numbers-disappeared-in-an-array/
 *  Stage 2 · Pattern 22 · Cyclic Sort
 *  Run:  java E02_FindDisappearedNumbers.java
 * ============================================================================
 *
 *  PROBLEM
 *    n numbers, each in 1..n (some appear twice, some are missing). Return the
 *    missing ones, with O(1) extra space (output not counted).
 *      [4,3,2,7,8,2,3,1] -> [5,6]
 *
 *  HOW TO THINK ABOUT IT
 *    Cyclic sort: swap each value into index v-1; when its home already holds a
 *    copy, it's a duplicate, so leave it where it is.
 *
 *      [4 3 2 7 8 2 3 1]  -> after placing:  [1 2 3 4 3 2 7 8]
 *       index 4 holds 3 (≠5), index 5 holds 2 (≠6)   -> missing 5, 6
 *
 *    (Pattern 23 solves the same problem by NEGATING nums[v-1] instead of moving
 *     elements.)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: boolean seen[n+1] or a HashSet -> O(n) extra space.
 *    2. Cyclic sort in place, then scan -> O(n) time, O(1) extra.
 *
 *  APPROACH 1 · BRUTE FORCE — seen array                  Time O(n)  Space O(n)
 *  APPROACH 2 · CYCLIC SORT (best)                        Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The array itself becomes the "seen" table: position v-1 answers "is v present?".
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Seen:   "Mark seen values in a boolean array and collect the unmarked ones: O(n) space."
 *    Cyclic: "Swap each value into slot v−1 unless that slot already has v. Each swap fixes a
 *             value, so at most n swaps. Afterwards slot i not holding i+1 means i+1 is
 *             missing."
 *
 *  EDGE CASES   nothing missing; all the same value.
 * ============================================================================
 */

import java.util.*;

public class E02_FindDisappearedNumbers {

    static List<Integer> disappearedSeen(int[] a) {
        boolean[] seen = new boolean[a.length + 1];
        for (int x : a) seen[x] = true;
        List<Integer> out = new ArrayList<>();
        for (int v = 1; v <= a.length; v++) if (!seen[v]) out.add(v);
        return out;
    }

    static List<Integer> findDisappearedNumbers(int[] nums) {
        int[] a = nums.clone();
        int i = 0;
        while (i < a.length) {
            int home = a[i] - 1;
            if (a[i] != a[home]) { int t = a[i]; a[i] = a[home]; a[home] = t; }   // send it home
            else i++;                                                             // home or duplicate
        }
        List<Integer> out = new ArrayList<>();
        for (i = 0; i < a.length; i++) if (a[i] != i + 1) out.add(i + 1);
        return out;
    }

    public static void main(String[] args) {
        check("[4,3,2,7,8,2,3,1]", List.of(5, 6), findDisappearedNumbers(new int[]{4, 3, 2, 7, 8, 2, 3, 1}));
        check("[1,1]", List.of(2), findDisappearedNumbers(new int[]{1, 1}));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(10);
            int[] a = randArray(r, n, 1, n);
            same(Arrays.toString(a), disappearedSeen(a), findDisappearedNumbers(a));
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
