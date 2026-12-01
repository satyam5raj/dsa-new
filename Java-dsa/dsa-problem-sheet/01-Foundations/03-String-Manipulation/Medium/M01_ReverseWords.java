/*
 * ============================================================================
 *  MEDIUM 01 : REVERSE WORDS IN A STRING                      LeetCode #151
 *  https://leetcode.com/problems/reverse-words-in-a-string/
 *  Stage 1 · Pattern 03 · String Manipulation
 *  Run:  java M01_ReverseWords.java
 * ============================================================================
 *
 *  PROBLEM
 *    Reverse the order of words. Remove leading/trailing spaces and collapse
 *    multiple spaces to one.
 *      "  hello   world  " -> "world hello"
 *
 *  HOW TO THINK ABOUT IT
 *    Option A: read words from the END of the string and append them.
 *    Option B (in place on a char[]): reverse the whole thing, then reverse
 *    each word back, then squeeze out extra spaces:
 *
 *      "the sky is blue"
 *      reverse all     ->  "eulb si yks eht"
 *      reverse words   ->  "blue is sky the"
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Built-ins: trim, split("\\s+"), reverse the list, join. Say it, but
 *       expect "now do it without split".
 *    2. Manual scan from the right, collecting words into a StringBuilder.
 *    3. If they ask for O(1) extra space (mutable char array): reverse all,
 *       reverse each word, compact spaces.
 *
 *  APPROACH 1 · BRUTE FORCE — split + reverse + join      Time O(n)  Space O(n)
 *  APPROACH 2 · SCAN FROM THE END                         Time O(n)  Space O(n) output
 *  APPROACH 3 · IN-PLACE char[] REVERSALS (best space)    Time O(n)  Space O(1) extra*
 *       (*Java Strings are immutable, so we still need one char[] copy.)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    split() builds a regex, an array and n Strings. The manual versions do
 *    one pass and no regex; the char[] version needs no per-word objects.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Split:   "Trim, split on runs of spaces, reverse, join with one space: O(n)
 *              but creates many objects."
 *    Scan:    "I walk from the end: skip spaces, find a word's start, append it
 *              with a separator. One pass, O(n)."
 *    In place:"On a char array I reverse everything, then reverse each word, then
 *              shift characters left to remove extra spaces: O(n) time, O(1)
 *              extra space beyond the array."
 *
 *  EDGE CASES   leading/trailing spaces; multiple spaces; single word.
 * ============================================================================
 */

import java.util.*;

public class M01_ReverseWords {

    // APPROACH 1: built-ins
    static String reverseWordsSplit(String s) {
        List<String> words = new ArrayList<>(Arrays.asList(s.trim().split("\\s+")));
        Collections.reverse(words);
        return String.join(" ", words);
    }

    // APPROACH 2: scan from the end
    static String reverseWords(String s) {
        StringBuilder sb = new StringBuilder();
        int i = s.length() - 1;
        while (i >= 0) {
            while (i >= 0 && s.charAt(i) == ' ') i--;          // skip spaces
            if (i < 0) break;
            int end = i;
            while (i >= 0 && s.charAt(i) != ' ') i--;          // find the word's start
            if (sb.length() > 0) sb.append(' ');
            sb.append(s, i + 1, end + 1);
        }
        return sb.toString();
    }

    // APPROACH 3: reverse all, reverse each word, compact spaces — on a char[]
    static String reverseWordsInPlace(String s) {
        char[] a = s.toCharArray();
        int n = a.length;
        reverse(a, 0, n - 1);
        int write = 0;
        for (int read = 0; read < n; ) {
            if (a[read] == ' ') { read++; continue; }
            if (write > 0) a[write++] = ' ';                   // one space between words
            int start = write;
            while (read < n && a[read] != ' ') a[write++] = a[read++];
            reverse(a, start, write - 1);                      // fix the word's letters
        }
        return new String(a, 0, write);
    }
    private static void reverse(char[] a, int L, int R) {
        while (L < R) { char t = a[L]; a[L++] = a[R]; a[R--] = t; }
    }

    public static void main(String[] args) {
        check("the sky is blue", "blue is sky the", reverseWords("the sky is blue"));
        check("  hello world  ", "world hello", reverseWords("  hello world  "));
        check("a good   example", "example good a", reverseWords("a good   example"));
        check("in place", "example good a", reverseWordsInPlace("a good   example"));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, 1 + r.nextInt(12), "ab  c");
            if (s.isBlank()) s = s + "x";
            String want = reverseWordsSplit(s);
            same("scan '" + s + "'", want, reverseWords(s));
            same("in place '" + s + "'", want, reverseWordsInPlace(s));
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
