/*
 * ============================================================================
 *  EASY 02 : POWER OF TWO                                     LeetCode #231
 *  https://leetcode.com/problems/power-of-two/
 *  Stage 4 · Pattern 32 · Recursion Fundamentals
 *  Run:  java E02_PowerOfTwo.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is n a power of two (n = 2^x for some x >= 0)? n is any 32-bit int.
 *      1 -> true (2^0)     16 -> true     3 -> false     0 / negatives -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Recursive definition:
 *      base cases:  n == 1 -> true;  n <= 0 or n odd -> false
 *      recursive:   isPowerOfTwo(n) = isPowerOfTwo(n / 2)
 *
 *      16 -> 8 -> 4 -> 2 -> 1 ✓        12 -> 6 -> 3 (odd) ✗
 *
 *    Bit view: a power of two has exactly ONE set bit:  16 = 10000b.
 *    n & (n - 1) clears the lowest set bit, so for a power of two it becomes 0:
 *      10000 & 01111 = 0
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Recursion halving n -> O(log n) time, O(log n) stack.
 *    2. Same as a loop -> O(log n), O(1).
 *    3. n > 0 && (n & (n - 1)) == 0 -> O(1).
 *
 *  APPROACH 1 · RECURSION (divide by 2)                   Time O(log n)  Space O(log n)
 *  APPROACH 2 · LOOP                                      Time O(log n)  Space O(1)
 *  APPROACH 3 · BIT TRICK (best)                          Time O(1)      Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The bit trick inspects the binary representation directly instead of peeling
 *    off one factor of two at a time.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Recursion: "1 is a power of two; an odd number > 1 or a non-positive number isn't;
 *                otherwise the answer is the same as for n / 2."
 *    Bits:      "Powers of two have exactly one bit set, and n & (n−1) removes the lowest set
 *                bit, so it's zero exactly for powers of two (with n > 0)."
 *
 *  EDGE CASES   0; negative numbers (Integer.MIN_VALUE has one bit set but is negative!).
 * ============================================================================
 */

import java.util.*;

public class E02_PowerOfTwo {

    static boolean isPowerRec(int n) {
        if (n == 1) return true;                         // base case
        if (n <= 0 || n % 2 != 0) return false;          // base case
        return isPowerRec(n / 2);                        // smaller problem
    }

    static boolean isPowerLoop(int n) {
        if (n <= 0) return false;
        while (n % 2 == 0) n /= 2;
        return n == 1;
    }

    static boolean isPowerOfTwo(int n) { return n > 0 && (n & (n - 1)) == 0; }

    public static void main(String[] args) {
        check("1", true, isPowerOfTwo(1));
        check("16", true, isPowerOfTwo(16));
        check("3", false, isPowerOfTwo(3));
        check("0", false, isPowerOfTwo(0));
        check("MIN_VALUE", false, isPowerOfTwo(Integer.MIN_VALUE));
        Random r = new Random(1);
        for (int t = 0; t < 2000; t++) {
            int n = t < 70 ? (t < 35 ? 1 << (t % 31) : -t) : r.nextInt();
            boolean want = isPowerRec(n);
            same("loop " + n, want, isPowerLoop(n));
            same("bits " + n, want, isPowerOfTwo(n));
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
