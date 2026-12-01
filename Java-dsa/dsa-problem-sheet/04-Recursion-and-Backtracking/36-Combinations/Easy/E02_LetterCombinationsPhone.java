/*
 * ============================================================================
 *  EASY 02 : LETTER COMBINATIONS OF A PHONE NUMBER            LeetCode #17
 *  https://leetcode.com/problems/letter-combinations-of-a-phone-number/
 *  Stage 4 · Pattern 36 · Combinations
 *  Run:  java E02_LetterCombinationsPhone.java
 * ============================================================================
 *
 *  PROBLEM
 *    digits 2-9, each maps to letters as on a phone keypad. Return all letter strings.
 *      "23" -> ["ad","ae","af","bd","be","bf","cd","ce","cf"]      "" -> []
 *
 *  HOW TO THINK ABOUT IT
 *    One choice per digit, independent of the others: a CARTESIAN PRODUCT. A recursion
 *    tree with depth = number of digits; branching = letters of that digit (3 or 4).
 *
 *              ""
 *        a/    b|    \c          digit 2
 *      ad ae af  bd be bf ...    digit 3
 *
 *    Iterative version: start with [""]; for each digit, replace the list by every
 *    string extended with every letter of that digit.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Recursion with a StringBuilder (append, recurse, delete).
 *    2. Iterative cascading (BFS by levels).
 *    Both are O(4^n · n) — the size of the output; there's nothing to prune.
 *
 *  APPROACH 1 · BACKTRACKING                               Time O(4^n · n)  Space O(n) stack
 *  APPROACH 2 · ITERATIVE CASCADE                          Time O(4^n · n)  Space O(output)
 *
 *  WHY THERE IS NO FASTER WAY
 *    Every one of the up to 4^n strings must be produced; the work per string is its length.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Recursion: "For the i-th digit, try each of its letters, append, recurse to i+1, remove.
 *                At the end of the digits, record the string."
 *    Cascade:   "Keep a list of partial strings; for each digit, extend every partial string
 *                with each of that digit's letters."
 *
 *  EDGE CASES   empty input -> [] (not [""]); digits 7 and 9 have 4 letters.
 * ============================================================================
 */

import java.util.*;

public class E02_LetterCombinationsPhone {

    static final String[] KEYS = {"", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"};

    static List<String> letterCombinationsRec(String digits) {
        List<String> res = new ArrayList<>();
        if (digits.isEmpty()) return res;
        dfs(digits, 0, new StringBuilder(), res);
        return res;
    }
    private static void dfs(String d, int i, StringBuilder sb, List<String> res) {
        if (i == d.length()) { res.add(sb.toString()); return; }
        for (char c : KEYS[d.charAt(i) - '0'].toCharArray()) {
            sb.append(c);
            dfs(d, i + 1, sb, res);
            sb.deleteCharAt(sb.length() - 1);
        }
    }

    static List<String> letterCombinations(String digits) {
        if (digits.isEmpty()) return new ArrayList<>();
        List<String> res = new ArrayList<>(List.of(""));
        for (char d : digits.toCharArray()) {
            List<String> next = new ArrayList<>();
            for (String prefix : res) for (char c : KEYS[d - '0'].toCharArray()) next.add(prefix + c);
            res = next;
        }
        return res;
    }

    public static void main(String[] args) {
        check("23", List.of("ad", "ae", "af", "bd", "be", "bf", "cd", "ce", "cf"), letterCombinations("23"));
        check("empty", List.of(), letterCombinations(""));
        check("2", List.of("a", "b", "c"), letterCombinations("2"));
        check("79 has 16", 16, letterCombinations("79").size());
        Random r = new Random(1);
        for (int t = 0; t < 200; t++) {
            String d = randString(r, r.nextInt(5), "23456789");
            same(d, letterCombinationsRec(d), letterCombinations(d));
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
