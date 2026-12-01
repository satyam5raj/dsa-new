/*
 * ============================================================================
 *  EASY 01 : REVERSE STRING                                   LeetCode #344
 *  https://leetcode.com/problems/reverse-string/
 *  Stage 1 · Pattern 03 · String Manipulation
 *  Run:  java E01_ReverseString.java
 * ============================================================================
 *
 *  PROBLEM
 *    Reverse a char[] in place with O(1) extra memory.
 *      ['h','e','l','l','o'] -> ['o','l','l','e','h']
 *
 *  HOW TO THINK ABOUT IT
 *    Swap the outermost pair, then move inward:
 *
 *        h  e  l  l  o        swap h,o  ->  o e l l h
 *        L           R        swap e,l  ->  o l l e h
 *           L     R           L meets R ->  stop
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: copy backwards into a new array, copy back (O(n) space).
 *    2. In place: two pointers, swap, L++, R--, until they meet.
 *    3. Mention recursion is possible but uses O(n) stack.
 *
 *  APPROACH 1 · BRUTE FORCE — new array                   Time O(n)  Space O(n)
 *  APPROACH 2 · RECURSIVE SWAP                            Time O(n)  Space O(n) stack
 *  APPROACH 3 · TWO POINTERS IN PLACE (best)              Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Same time, but n/2 swaps on the original array need no extra memory, which
 *    is exactly what the problem demands.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Copy:  "Write characters backwards into a new array: O(n) extra space."
 *    Rec:   "Swap the ends and recurse on the middle: still O(n) stack space."
 *    Two:   "Two pointers from both ends, swap and move inward until they meet:
 *            n/2 swaps, O(n) time, O(1) space."
 *
 *  EDGE CASES   length 0 or 1; even vs odd length.
 * ============================================================================
 */

import java.util.*;

public class E01_ReverseString {

    // APPROACH 1: copy into a new array — O(n) space
    static void reverseCopy(char[] s) {
        char[] out = new char[s.length];
        for (int i = 0; i < s.length; i++) out[i] = s[s.length - 1 - i];
        System.arraycopy(out, 0, s, 0, s.length);
    }

    // APPROACH 2: recursion — O(n) stack
    static void reverseRec(char[] s) { rec(s, 0, s.length - 1); }
    private static void rec(char[] s, int L, int R) {
        if (L >= R) return;
        char t = s[L]; s[L] = s[R]; s[R] = t;
        rec(s, L + 1, R - 1);
    }

    // APPROACH 3: two pointers — O(1) space
    static void reverseString(char[] s) {
        for (int L = 0, R = s.length - 1; L < R; L++, R--) {
            char t = s[L]; s[L] = s[R]; s[R] = t;
        }
    }

    public static void main(String[] args) {
        char[] a = "hello".toCharArray(); reverseString(a);
        check("hello", "olleh", new String(a));
        char[] b = "Hannah".toCharArray(); reverseString(b);
        check("Hannah", "hannaH", new String(b));
        char[] c = "x".toCharArray(); reverseString(c);
        check("single char", "x", new String(c));
        Random r = new Random(1);
        for (int t = 0; t < 300; t++) {
            String s = randString(r, r.nextInt(10), "abcxyz");
            char[] x1 = s.toCharArray(), x2 = s.toCharArray(), x3 = s.toCharArray();
            reverseCopy(x1); reverseRec(x2); reverseString(x3);
            same("rec " + s, new String(x1), new String(x2));
            same("two pointers " + s, new String(x1), new String(x3));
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
