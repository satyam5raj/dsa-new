/*
 * ============================================================================
 *  EASY 02 : VALID PALINDROME                                 LeetCode #125
 *  https://leetcode.com/problems/valid-palindrome/
 *  Stage 1 · Pattern 03 · String Manipulation
 *  Run:  java E02_ValidPalindrome.java
 * ============================================================================
 *
 *  PROBLEM
 *    Ignoring case and non-alphanumeric characters, is s a palindrome?
 *      "A man, a plan, a canal: Panama" -> true       "race a car" -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Compare from both ends, skipping characters that don't count:
 *
 *      "A man, a plan, a canal: Panama"
 *       L→                          ←R      'A' vs 'a' -> equal (lower-cased)
 *         L→ (skip ' ')        ←R           'm' vs 'm' ...
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Clarify: digits count, case is ignored, empty string is a palindrome.
 *    2. Brute: build a cleaned lowercase copy, compare with its reverse.
 *    3. Optimize space: two pointers on the original, skipping junk.
 *
 *  APPROACH 1 · BRUTE FORCE — clean + reverse copy        Time O(n)  Space O(n)
 *  APPROACH 2 · TWO POINTERS WITH SKIPPING (best)         Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The copy costs O(n) memory and two extra passes. Two pointers do the
 *    filtering and comparing on the fly, and stop at the first mismatch.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Filter to lowercase alphanumerics in a StringBuilder, then check it
 *            equals its reverse: O(n) time and space."
 *    Two:   "Two pointers from the ends. Each pointer skips non-alphanumerics,
 *            then I compare lower-cased characters and move inward. O(n) time,
 *            O(1) space, early exit on the first mismatch."
 *
 *  EDGE CASES   " " -> true; "0P" -> false (digit vs letter); all punctuation.
 * ============================================================================
 */

import java.util.*;

public class E02_ValidPalindrome {

    // APPROACH 1: cleaned copy compared with its reverse — O(n) space
    static boolean isPalindromeBrute(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) if (Character.isLetterOrDigit(c)) sb.append(Character.toLowerCase(c));
        String clean = sb.toString();
        return clean.equals(sb.reverse().toString());
    }

    // APPROACH 2: two pointers — O(1) space
    static boolean isPalindrome(String s) {
        int L = 0, R = s.length() - 1;
        while (L < R) {
            while (L < R && !Character.isLetterOrDigit(s.charAt(L))) L++;   // skip junk on the left
            while (L < R && !Character.isLetterOrDigit(s.charAt(R))) R--;   // skip junk on the right
            if (Character.toLowerCase(s.charAt(L)) != Character.toLowerCase(s.charAt(R))) return false;
            L++; R--;
        }
        return true;
    }

    public static void main(String[] args) {
        check("Panama", true, isPalindrome("A man, a plan, a canal: Panama"));
        check("race a car", false, isPalindrome("race a car"));
        check("single space", true, isPalindrome(" "));
        check("0P (digit vs letter)", false, isPalindrome("0P"));
        Random r = new Random(2);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, r.nextInt(8), "aAb ,1");
            same("'" + s + "'", isPalindromeBrute(s), isPalindrome(s));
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
