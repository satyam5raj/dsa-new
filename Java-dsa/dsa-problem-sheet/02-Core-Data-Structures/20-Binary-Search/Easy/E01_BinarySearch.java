/*
 * ============================================================================
 *  EASY 01 : BINARY SEARCH                                    LeetCode #704
 *  https://leetcode.com/problems/binary-search/
 *  Stage 2 · Pattern 20 · Binary Search
 *  Run:  java E01_BinarySearch.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted, distinct nums. Return the index of target or -1, in O(log n).
 *      [-1,0,3,5,9,12], target 9 -> 4       target 2 -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    Compare with the middle; the sorted order tells you which half to drop:
 *
 *      [-1 0 3 5 9 12]  t=9
 *        L    M     R     3 < 9 -> L = M+1
 *               L M R     9 == 9 -> found at 4
 *
 *    Loop invariant: if target exists, it's inside [L, R].
 *    mid = lo + (hi - lo) / 2 avoids int overflow for huge indexes.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Linear scan -> O(n) (ignores "sorted").
 *    2. Iterative binary search with a clear invariant -> O(log n), O(1).
 *    3. Recursive version (same time, O(log n) stack).
 *
 *  APPROACH 1 · BRUTE FORCE — linear scan                 Time O(n)      Space O(1)
 *  APPROACH 2 · ITERATIVE BINARY SEARCH (best)            Time O(log n)  Space O(1)
 *  APPROACH 3 · RECURSIVE BINARY SEARCH                   Time O(log n)  Space O(log n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    log2(10^4) ≈ 14 comparisons vs 10^4.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Linear:  "Check each element: O(n)."
 *    Binary:  "Keep [lo, hi] containing the target if present. Compare with the middle: equal
 *              returns, smaller moves lo past mid, larger moves hi before mid. The range halves
 *              each step: O(log n). I compute mid as lo + (hi − lo)/2 to avoid overflow."
 *
 *  EDGE CASES   one element; target smaller/larger than all; first/last index.
 * ============================================================================
 */

import java.util.*;

public class E01_BinarySearch {

    static int searchLinear(int[] a, int t) {
        for (int i = 0; i < a.length; i++) if (a[i] == t) return i;
        return -1;
    }

    static int search(int[] a, int t) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] == t) return mid;
            if (a[mid] < t) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    static int searchRecursive(int[] a, int t) { return rec(a, t, 0, a.length - 1); }
    private static int rec(int[] a, int t, int lo, int hi) {
        if (lo > hi) return -1;
        int mid = lo + (hi - lo) / 2;
        if (a[mid] == t) return mid;
        return a[mid] < t ? rec(a, t, mid + 1, hi) : rec(a, t, lo, mid - 1);
    }

    public static void main(String[] args) {
        check("find 9", 4, search(new int[]{-1, 0, 3, 5, 9, 12}, 9));
        check("missing 2", -1, search(new int[]{-1, 0, 3, 5, 9, 12}, 2));
        check("single", 0, search(new int[]{5}, 5));
        Random r = new Random(1);
        for (int t = 0; t < 500; t++) {
            int[] a = new TreeSet<>(Arrays.stream(randArray(r, 1 + r.nextInt(12), -20, 20)).boxed().toList()).stream().mapToInt(Integer::intValue).toArray();
            int target = r.nextInt(45) - 22;
            int want = searchLinear(a, target);
            same("iterative", want, search(a, target));
            same("recursive", want, searchRecursive(a, target));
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
