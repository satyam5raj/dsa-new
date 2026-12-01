/*
 * ============================================================================
 *  EASY 03 : LONGEST COMMON PREFIX                            LeetCode #14
 *  https://leetcode.com/problems/longest-common-prefix/
 *  Stage 1 · Pattern 03 · String Manipulation
 *  Run:  java E03_LongestCommonPrefix.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the longest prefix shared by all strings ("" if none).
 *      ["flower","flow","flight"] -> "fl"
 *
 *  HOW TO THINK ABOUT IT
 *    Line the words up and read COLUMN by column; stop at the first column
 *    where some word differs or ends:
 *
 *        col:   0 1 2
 *        flower f l o ...
 *        flow   f l o ...
 *        flight f l i  ← mismatch at column 2  -> "fl"
 *
 *    Shortcut: after sorting, the first and last strings are the MOST
 *    different; their common prefix is everyone's common prefix.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for every length L from longest down, test whether all words
 *       start with the first word's prefix of length L.
 *    2. Horizontal: prefix = words[0]; shrink it until each next word starts with it.
 *    3. Vertical: compare column by column; stops at the first mismatch, so the
 *       work is bounded by n * (length of the answer + 1).
 *    4. Mention sorting first+last, and a Trie if there are many queries.
 *
 *  APPROACH 1 · BRUTE FORCE — test every prefix length    Time O(S * m)  (S = total chars)
 *  APPROACH 2 · HORIZONTAL SHRINK                         Time O(S)      Space O(1)
 *  APPROACH 3 · VERTICAL SCAN (best in practice)          Time O(n * L)  Space O(1)
 *  APPROACH 4 · SORT, COMPARE FIRST AND LAST              Time O(S log n) — neat, not faster
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Vertical scan never looks past the first mismatching column, so for
 *    ["a", "bbbbbbbbbbbb...", ...] it stops immediately; horizontal may compare
 *    long strings before shrinking.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Try every prefix length of the first word and check all words."
 *    Horiz:  "Start with the first word and chop characters off the end until the
 *             next word starts with it, word by word."
 *    Vert:   "Compare the i-th character of every word, column by column; return
 *             as soon as a word ends or differs. O(n·L) where L is the answer."
 *    Sort:   "After sorting, only the first and last words matter."
 *
 *  EDGE CASES   a single word; an empty string in the list; no common prefix.
 * ============================================================================
 */

import java.util.*;

public class E03_LongestCommonPrefix {

    // APPROACH 1: test every prefix length, longest first
    static String lcpBrute(String[] strs) {
        for (int len = strs[0].length(); len >= 0; len--) {
            String p = strs[0].substring(0, len);
            boolean ok = true;
            for (String s : strs) if (!s.startsWith(p)) { ok = false; break; }
            if (ok) return p;
        }
        return "";
    }

    // APPROACH 2: horizontal shrink
    static String lcpHorizontal(String[] strs) {
        String prefix = strs[0];
        for (int i = 1; i < strs.length; i++)
            while (!strs[i].startsWith(prefix)) prefix = prefix.substring(0, prefix.length() - 1);
        return prefix;
    }

    // APPROACH 3: vertical scan
    static String longestCommonPrefix(String[] strs) {
        String first = strs[0];
        for (int col = 0; col < first.length(); col++) {
            char c = first.charAt(col);
            for (String s : strs)
                if (col == s.length() || s.charAt(col) != c) return first.substring(0, col);
        }
        return first;
    }

    // APPROACH 4: sort, compare first and last
    static String lcpSort(String[] strs) {
        String[] a = strs.clone();
        Arrays.sort(a);
        String f = a[0], l = a[a.length - 1];
        int i = 0;
        while (i < f.length() && i < l.length() && f.charAt(i) == l.charAt(i)) i++;
        return f.substring(0, i);
    }

    public static void main(String[] args) {
        check("flower,flow,flight", "fl", longestCommonPrefix(new String[]{"flower", "flow", "flight"}));
        check("dog,racecar,car", "", longestCommonPrefix(new String[]{"dog", "racecar", "car"}));
        check("single word", "alone", longestCommonPrefix(new String[]{"alone"}));
        check("contains empty", "", longestCommonPrefix(new String[]{"ab", ""}));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            String[] a = new String[1 + r.nextInt(4)];
            for (int i = 0; i < a.length; i++) a[i] = randString(r, r.nextInt(5), "ab");
            String want = lcpBrute(a);
            same("horizontal " + Arrays.toString(a), want, lcpHorizontal(a));
            same("vertical " + Arrays.toString(a), want, longestCommonPrefix(a));
            same("sort " + Arrays.toString(a), want, lcpSort(a));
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
