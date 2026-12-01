/*
 * ============================================================================
 *  EASY 01 : THIRD MAXIMUM NUMBER                             LeetCode #414
 *  https://leetcode.com/problems/third-maximum-number/
 *  Stage 3 · Pattern 26 · Quick Select
 *  Run:  java E01_ThirdMaximumNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the third DISTINCT maximum; if it doesn't exist, return the maximum.
 *      [3,2,1] -> 1      [1,2] -> 2      [2,2,3,1] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    A selection problem with k = 3 and "distinct". For a tiny fixed k, keep the
 *    top three distinct values in variables while scanning:
 *
 *      x:      2   2   3   1
 *      first   2   2   3   3
 *      second  -   -   2   2
 *      third   -   -   -   1      -> 1
 *
 *    Use Long (or null) as "empty" so Integer.MIN_VALUE in the input still works.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: distinct values, sort descending, pick index 2 -> O(n log n).
 *    2. TreeSet that keeps at most 3 values -> O(n log 3) = O(n).
 *    3. Three variables -> O(n), O(1). (Quickselect is overkill for k = 3, say so.)
 *
 *  APPROACH 1 · BRUTE FORCE — distinct + sort             Time O(n log n)  Space O(n)
 *  APPROACH 2 · TREESET CAPPED AT 3                       Time O(n)        Space O(1)
 *  APPROACH 3 · THREE VARIABLES (best)                    Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    We only ever need the best three distinct values, so everything else can be
 *    discarded immediately.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:    "Remove duplicates, sort descending, take the third or the first."
 *    TreeSet: "Add each value; if the set grows past 3, drop the smallest. O(n)."
 *    Vars:    "Keep first > second > third; skip values equal to any of them; shift down when
 *              a bigger value arrives. Nullable/long sentinels handle Integer.MIN_VALUE."
 *
 *  EDGE CASES   fewer than 3 distinct values; Integer.MIN_VALUE in the input.
 * ============================================================================
 */

import java.util.*;

public class E01_ThirdMaximumNumber {

    static int thirdMaxSort(int[] a) {
        int[] d = Arrays.stream(a).distinct().sorted().toArray();
        return d.length >= 3 ? d[d.length - 3] : d[d.length - 1];
    }

    static int thirdMaxTreeSet(int[] a) {
        TreeSet<Integer> top = new TreeSet<>();
        for (int x : a) { top.add(x); if (top.size() > 3) top.pollFirst(); }
        return top.size() == 3 ? top.first() : top.last();
    }

    static int thirdMax(int[] a) {
        Long first = null, second = null, third = null;
        for (int v : a) {
            long x = v;
            if ((first != null && x == first) || (second != null && x == second) || (third != null && x == third)) continue;
            if (first == null || x > first) { third = second; second = first; first = x; }
            else if (second == null || x > second) { third = second; second = x; }
            else if (third == null || x > third) third = x;
        }
        return (int) (third != null ? third : first).longValue();
    }

    public static void main(String[] args) {
        check("[3,2,1]", 1, thirdMax(new int[]{3, 2, 1}));
        check("[1,2]", 2, thirdMax(new int[]{1, 2}));
        check("[2,2,3,1]", 1, thirdMax(new int[]{2, 2, 3, 1}));
        check("[1,2,MIN]", Integer.MIN_VALUE, thirdMax(new int[]{1, 2, Integer.MIN_VALUE}));
        Random r = new Random(1);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -5, 5);
            int want = thirdMaxSort(a);
            same("treeset", want, thirdMaxTreeSet(a));
            same("vars " + Arrays.toString(a), want, thirdMax(a));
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
