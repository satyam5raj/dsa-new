/*
 * ============================================================================
 *  MEDIUM 04 : BITWISE AND OF NUMBERS RANGE                   LeetCode #201
 *  https://leetcode.com/problems/bitwise-and-of-numbers-range/
 *  Stage 10 · Pattern 109 · Bit Manipulation
 *  Run:  java M04_RangeBitwiseAnd.java
 * ============================================================================
 *
 *  PROBLEM
 *    AND of all numbers in [left, right], 0 <= left <= right <= 2^31 − 1.
 *      5, 7 -> 4      0, 0 -> 0      1, 2147483647 -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Any bit below the highest bit where left and right differ takes both values 0 and 1 somewhere in the
 *    range (the numbers count through it), so it ANDs to 0. The answer is the COMMON BINARY PREFIX of left
 *    and right, padded with zeros.
 *      shift both right until equal (count shifts), shift back; or clear right's lowest bits while right > left.
 *
 *  APPROACH 1 · AND EVERY NUMBER IN THE RANGE            Time O(right − left)
 *  APPROACH 2 · COMMON PREFIX BY SHIFTING (best)         Time O(32)
 *  APPROACH 3 · right &= right − 1 WHILE right > left    Time O(popcount)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Once left and right differ at some bit, every lower bit flips somewhere between them, so only their
 *     shared high-order prefix survives the AND."
 *
 *  EDGE CASES   left == right -> left; ranges crossing a power of two -> 0 below it.
 * ============================================================================
 */

import java.util.*;

public class M04_RangeBitwiseAnd {

    static int brute(int l, int r) { int x = l; for (long v = l; v <= r; v++) x &= (int) v; return x; }

    static int rangeBitwiseAnd(int left, int right) {
        int shift = 0;
        while (left != right) { left >>= 1; right >>= 1; shift++; }
        return left << shift;
    }

    static int clearLow(int left, int right) { while (right > left) right &= right - 1; return right; }

    public static void main(String[] args) {
        check("example 1", 4, rangeBitwiseAnd(5, 7));
        check("example 2", 0, rangeBitwiseAnd(0, 0));
        check("example 3", 0, rangeBitwiseAnd(1, 2147483647));
        Random r = new Random(565);
        for (int t = 0; t < 500; t++) { int l = r.nextInt(1 << 20), rr = l + r.nextInt(3000); int want = brute(l, rr); same("prefix", want, rangeBitwiseAnd(l, rr)); same("clear", want, clearLow(l, rr)); }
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
