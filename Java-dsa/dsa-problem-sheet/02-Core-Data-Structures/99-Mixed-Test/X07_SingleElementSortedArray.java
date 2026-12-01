/*
 * ============================================================================
 *  MIXED 07 : SINGLE ELEMENT IN A SORTED ARRAY                LeetCode #540
 *  https://leetcode.com/problems/single-element-in-a-sorted-array/
 *  Stage 2 · Mixed Test   ->  PATTERN: Binary Search (on pair parity)
 *  Run:  java X07_SingleElementSortedArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted array where every value appears exactly twice except one. Find it in
 *    O(log n) time, O(1) space.
 *      [1,1,2,3,3,4,4,8,8] -> 2       [3,3,7,7,10,11,11] -> 10
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Sorted + O(log n) -> binary search, but on what? BEFORE the single element,
 *    each pair starts at an EVEN index; AFTER it, pairs start at odd indexes.
 *
 *      index  0 1 2 3 4 5 6 7 8
 *      value  1 1 2 3 3 4 4 8 8
 *      pairs  (0,1) | 2 alone | (3,4) (5,6) (7,8)   -> shifted by one after the single
 *
 *    Look at an EVEN mid: if a[mid] == a[mid+1], the single is to the RIGHT;
 *    otherwise it's at mid or to the LEFT.
 *
 *  APPROACH 1 · BRUTE FORCE — XOR everything              Time O(n)      Space O(1)
 *  APPROACH 2 · LINEAR PAIR SCAN (step by 2)              Time O(n)      Space O(1)
 *  APPROACH 3 · BINARY SEARCH ON EVEN INDEXES (best)      Time O(log n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    XOR:    "Pairs cancel under XOR, leaving the single: O(n), ignores the sorting."
 *    Binary: "Before the single element, pairs start at even indexes. I binary search over
 *             even mids: if a[mid] equals a[mid+1] the pairing is still intact, so the single
 *             is after mid+1; otherwise it's at mid or before. O(log n)."
 *
 *  EDGE CASES   single at index 0; single at the last index; length 1.
 * ============================================================================
 */

import java.util.*;

public class X07_SingleElementSortedArray {

    static int singleXor(int[] a) { int x = 0; for (int v : a) x ^= v; return x; }

    static int singlePairs(int[] a) {
        for (int i = 0; i + 1 < a.length; i += 2) if (a[i] != a[i + 1]) return a[i];
        return a[a.length - 1];
    }

    static int singleNonDuplicate(int[] a) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (mid % 2 == 1) mid--;                       // look at even indexes only
            if (a[mid] == a[mid + 1]) lo = mid + 2;        // pairing intact: single is to the right
            else hi = mid;                                 // pairing broken at or before mid
        }
        return a[lo];
    }

    public static void main(String[] args) {
        check("[1,1,2,3,3,4,4,8,8]", 2, singleNonDuplicate(new int[]{1, 1, 2, 3, 3, 4, 4, 8, 8}));
        check("[3,3,7,7,10,11,11]", 10, singleNonDuplicate(new int[]{3, 3, 7, 7, 10, 11, 11}));
        check("[1]", 1, singleNonDuplicate(new int[]{1}));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int pairs = r.nextInt(6), single = r.nextInt(pairs + 1);
            List<Integer> v = new ArrayList<>();
            for (int p = 0; p <= pairs; p++) { v.add(2 * p); if (p != single) v.add(2 * p); }
            int[] a = v.stream().mapToInt(Integer::intValue).toArray();
            int want = singleXor(a);
            same("pairs", want, singlePairs(a));
            same("binary " + Arrays.toString(a), want, singleNonDuplicate(a));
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
