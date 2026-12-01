/*
 * ============================================================================
 *  EASY 01 : HEIGHT CHECKER                                   LeetCode #1051
 *  https://leetcode.com/problems/height-checker/
 *  Stage 3 · Pattern 27 · Counting Sort
 *  Run:  java E01_HeightChecker.java
 * ============================================================================
 *
 *  PROBLEM
 *    Students should stand in non-decreasing height order. Count how many indexes
 *    have a different height than in the sorted order. Heights are 1..100.
 *      [1,1,4,2,1,3] -> 3     (expected [1,1,1,2,3,4])
 *
 *  HOW TO THINK ABOUT IT
 *    Build the expected order and compare position by position. Heights are tiny
 *    (1..100), so produce the sorted order by COUNTING and walk the buckets while
 *    scanning the original array — no sorted copy needed:
 *
 *      counts: 1→3, 2→1, 3→1, 4→1
 *      expected stream: 1 1 1 2 3 4
 *      actual:          1 1 4 2 1 3       mismatches at indexes 2, 4, 5 -> 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Sort a copy, compare -> O(n log n).
 *    2. Counting sort the copy -> O(n + 100).
 *    3. Stream the expected heights from the counts while scanning -> O(n + 100), O(100) space.
 *
 *  APPROACH 1 · BRUTE FORCE — sorted copy                 Time O(n log n)   Space O(n)
 *  APPROACH 2 · COUNTING, COMPARE ON THE FLY (best)       Time O(n + 100)   Space O(100)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The value range (100) is smaller than log factors would cost, and counts let us
 *    generate the sorted sequence lazily.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "Sort a copy and count positions that differ."
 *    Count: "Heights are at most 100, so I count them, then walk the original array while a
 *            pointer moves through the count buckets, producing the expected height for each
 *            position. Count mismatches. O(n)."
 *
 *  EDGE CASES   already sorted -> 0; all equal -> 0.
 * ============================================================================
 */

import java.util.*;

public class E01_HeightChecker {

    static int heightCheckerSort(int[] h) {
        int[] s = h.clone();
        Arrays.sort(s);
        int c = 0;
        for (int i = 0; i < h.length; i++) if (h[i] != s[i]) c++;
        return c;
    }

    static int heightChecker(int[] h) {
        int[] cnt = new int[101];
        for (int x : h) cnt[x]++;
        int c = 0, v = 1;
        for (int x : h) {
            while (cnt[v] == 0) v++;            // next expected height
            if (x != v) c++;
            cnt[v]--;
        }
        return c;
    }

    public static void main(String[] args) {
        check("[1,1,4,2,1,3]", 3, heightChecker(new int[]{1, 1, 4, 2, 1, 3}));
        check("[5,1,2,3,4]", 5, heightChecker(new int[]{5, 1, 2, 3, 4}));
        check("[1,2,3,4,5]", 0, heightChecker(new int[]{1, 2, 3, 4, 5}));
        Random r = new Random(1);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 1, 100);
            same(Arrays.toString(a), heightCheckerSort(a), heightChecker(a));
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
