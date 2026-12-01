/*
 * ============================================================================
 *  EASY 03 : FIRST BAD VERSION                                LeetCode #278
 *  https://leetcode.com/problems/first-bad-version/
 *  Stage 2 · Pattern 20 · Binary Search
 *  Run:  java E03_FirstBadVersion.java
 * ============================================================================
 *
 *  PROBLEM
 *    Versions 1..n; once a version is bad, all later ones are bad. Using the API
 *    isBadVersion(v), find the first bad version with as few calls as possible.
 *    n can be 2^31 - 1.
 *
 *  HOW TO THINK ABOUT IT
 *    The answers look like  good good good BAD BAD BAD  -> find the first true.
 *
 *      versions  1 2 3 4 5        first bad = 4
 *      lo=1 hi=5 mid=3 good -> lo=4
 *      lo=4 hi=5 mid=4 bad  -> hi=4   -> lo == hi = 4
 *
 *    Overflow trap: (lo + hi) / 2 overflows when both are near 2^31.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Linear: call isBadVersion(1), (2), ... -> O(n) calls (2 billion!).
 *    2. First-true binary search -> O(log n) ≈ 31 calls.
 *
 *  APPROACH 1 · BRUTE FORCE — check versions in order      Calls O(n)
 *  APPROACH 2 · FIRST-TRUE BINARY SEARCH (best)            Calls O(log n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The API is the expensive part; binary search needs ~31 calls for n = 2^31.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Linear: "Call the API from version 1 upward until the first bad one: O(n) calls."
 *    Binary: "Badness is monotone. If mid is bad the first bad is mid or earlier, so hi = mid;
 *             otherwise lo = mid + 1. mid = lo + (hi − lo)/2 to avoid overflow. ~log2(n) calls."
 *
 *  EDGE CASES   first version is bad; only the last is bad; n = 2^31 - 1 (overflow).
 * ============================================================================
 */

import java.util.*;

public class E03_FirstBadVersion {

    static int firstBad;          // the hidden answer behind the API
    static long calls;
    static boolean isBadVersion(int v) { calls++; return v >= firstBad; }

    static int firstBadLinear(int n) {
        for (int v = 1; v <= n; v++) if (isBadVersion(v)) return v;
        return -1;
    }

    static int firstBadVersion(int n) {
        int lo = 1, hi = n;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;            // no overflow
            if (isBadVersion(mid)) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        firstBad = 4; check("n=5 bad=4", 4, firstBadVersion(5));
        firstBad = 1; check("n=1 bad=1", 1, firstBadVersion(1));
        firstBad = Integer.MAX_VALUE; calls = 0;
        check("n=2^31-1, last is bad (overflow trap)", Integer.MAX_VALUE, firstBadVersion(Integer.MAX_VALUE));
        check("needs at most 31 API calls", true, calls <= 31);
        Random r = new Random(3);
        for (int t = 0; t < 500; t++) {
            int n = 1 + r.nextInt(200);
            firstBad = 1 + r.nextInt(n);
            same("n=" + n, firstBadLinear(n), firstBadVersion(n));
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
