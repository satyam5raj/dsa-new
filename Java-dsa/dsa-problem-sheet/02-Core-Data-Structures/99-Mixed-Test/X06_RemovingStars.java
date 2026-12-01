/*
 * ============================================================================
 *  MIXED 06 : REMOVING STARS FROM A STRING                    LeetCode #2390
 *  https://leetcode.com/problems/removing-stars-from-a-string/
 *  Stage 2 · Mixed Test   ->  PATTERN: Stack
 *  Run:  java X06_RemovingStars.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each '*' removes itself and the closest non-star character to its LEFT.
 *    (Always possible.)   "leet**cod*e" -> "lecoe"
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Closest to the left that's still there" = the top of a stack (same as backspace).
 *
 *  HOW TO THINK ABOUT IT
 *      l e e t * * c o d * e
 *      push l,e,e,t -> pop t -> pop e -> push c,o,d -> pop d -> push e  ->  "lecoe"
 *
 *  APPROACH 1 · BRUTE FORCE — find a star, delete it and its left neighbour, repeat   O(n^2)
 *  APPROACH 2 · STACK (StringBuilder) (best)                                          O(n)
 *  APPROACH 3 · TWO POINTERS ON A char[] (write pointer moves back on '*')            O(n), O(1) extra
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Repeatedly remove the first star and the character before it: O(n^2)."
 *    Stack: "Letters push, a star pops. A StringBuilder is a perfect char stack. O(n)."
 *    Write: "In place: copy letters forward with a write index, and on a star move the write
 *            index back by one."
 *
 *  EDGE CASES   all letters removed -> ""; no stars.
 * ============================================================================
 */

import java.util.*;

public class X06_RemovingStars {

    static String removeStarsBrute(String s) {
        StringBuilder sb = new StringBuilder(s);
        int i;
        while ((i = sb.indexOf("*")) >= 0) sb.delete(i - 1, i + 1);
        return sb.toString();
    }

    static String removeStars(String s) {
        StringBuilder st = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '*') st.deleteCharAt(st.length() - 1);
            else st.append(c);
        }
        return st.toString();
    }

    static String removeStarsInPlace(String s) {
        char[] a = s.toCharArray();
        int w = 0;
        for (char c : a) { if (c == '*') w--; else a[w++] = c; }
        return new String(a, 0, w);
    }

    public static void main(String[] args) {
        check("leet**cod*e", "lecoe", removeStars("leet**cod*e"));
        check("erase*****", "", removeStars("erase*****"));
        Random r = new Random(6);
        for (int t = 0; t < 500; t++) {
            StringBuilder sb = new StringBuilder();
            int letters = 0;
            for (int k = r.nextInt(14); k > 0; k--) {
                if (letters > 0 && r.nextInt(3) == 0) { sb.append('*'); letters--; }   // always valid
                else { sb.append((char) ('a' + r.nextInt(3))); letters++; }
            }
            String s = sb.toString(), want = removeStarsBrute(s);
            same("stack " + s, want, removeStars(s));
            same("in place " + s, want, removeStarsInPlace(s));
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
