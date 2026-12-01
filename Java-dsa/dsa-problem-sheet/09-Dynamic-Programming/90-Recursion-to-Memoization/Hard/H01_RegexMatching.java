/*
 * ============================================================================
 *  HARD 01 : REGULAR EXPRESSION MATCHING                      LeetCode #10
 *  https://leetcode.com/problems/regular-expression-matching/
 *  Stage 9 · Pattern 90 · Recursion to Memoization
 *  Run:  java H01_RegexMatching.java
 * ============================================================================
 *
 *  PROBLEM
 *    Match the WHOLE string s against pattern p with '.' (any one char) and '*' (zero or more of the
 *    preceding element). |s|, |p| <= 20.
 *      "aa","a" -> false      "aa","a*" -> true      "ab",".*" -> true
 *
 *  HOW TO THINK ABOUT IT
 *    match(i, j) = does s[i..] match p[j..]?
 *      first = i < |s| && (p[j] == s[i] || p[j] == '.')
 *      if p[j+1] == '*':  match(i, j+2)                 // use "x*" zero times
 *                      || first && match(i+1, j)        // use it once more, stay on "x*"
 *      else:              first && match(i+1, j+1)
 *      base: j == |p| -> i == |s|
 *    The '*' branch makes the recursion exponential ("aaaaaaaaab" vs "a*a*a*a*c"), but there are only
 *    (|s|+1)(|p|+1) distinct (i, j) pairs -> memo.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Handle "next char is '*'" FIRST: it decides how p[j] is consumed.
 *    2. Write the two-way branch for '*'. 3. Memo on (i, j). 4. Mention the bottom-up table.
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time exponential
 *  APPROACH 2 · MEMO ON (i, j)                           Time O(|s|·|p|)  Space O(|s|·|p|)
 *  APPROACH 3 · BOTTOM-UP TABLE (from the end)           same, iterative
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The state is a position in s and a position in p. A starred element either matches nothing — skip
 *     two pattern chars — or matches one char and stays. Everything else is a one-to-one match. Caching
 *     on (i, j) makes it quadratic."
 *
 *  EDGE CASES   empty s with "a*b*" -> true; ".*" at the end; '*' after '.'.
 * ============================================================================
 */

import java.util.*;

public class H01_RegexMatching {

    static boolean plain(String s, String p, int i, int j) {
        if (j == p.length()) return i == s.length();
        boolean first = i < s.length() && (p.charAt(j) == s.charAt(i) || p.charAt(j) == '.');
        if (j + 1 < p.length() && p.charAt(j + 1) == '*') return plain(s, p, i, j + 2) || (first && plain(s, p, i + 1, j));
        return first && plain(s, p, i + 1, j + 1);
    }

    static boolean isMatch(String s, String p) { return memo(s, p, 0, 0, new Boolean[s.length() + 1][p.length() + 1]); }
    private static boolean memo(String s, String p, int i, int j, Boolean[][] m) {
        if (j == p.length()) return i == s.length();
        if (m[i][j] != null) return m[i][j];
        boolean first = i < s.length() && (p.charAt(j) == s.charAt(i) || p.charAt(j) == '.');
        boolean ans;
        if (j + 1 < p.length() && p.charAt(j + 1) == '*') ans = memo(s, p, i, j + 2, m) || (first && memo(s, p, i + 1, j, m));
        else ans = first && memo(s, p, i + 1, j + 1, m);
        return m[i][j] = ans;
    }

    static boolean table(String s, String p) {
        int n = s.length(), k = p.length();
        boolean[][] dp = new boolean[n + 1][k + 1]; dp[n][k] = true;
        for (int i = n; i >= 0; i--) for (int j = k - 1; j >= 0; j--) {
            boolean first = i < n && (p.charAt(j) == s.charAt(i) || p.charAt(j) == '.');
            if (j + 1 < k && p.charAt(j + 1) == '*') dp[i][j] = dp[i][j + 2] || (first && dp[i + 1][j]);
            else dp[i][j] = first && dp[i + 1][j + 1];
        }
        return dp[0][0];
    }

    public static void main(String[] args) {
        check("example 1", false, isMatch("aa", "a"));
        check("example 2", true, isMatch("aa", "a*"));
        check("example 3", true, isMatch("ab", ".*"));
        check("mississippi", false, isMatch("mississippi", "mis*is*p*."));
        check("slow case fast", false, isMatch("aaaaaaaaaaaaaaaaaaab", "a*a*a*a*a*a*a*a*a*c"));
        Random r = new Random(424);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, r.nextInt(8), "ab");
            StringBuilder p = new StringBuilder(); for (int k = r.nextInt(6); k > 0; k--) { p.append("ab.".charAt(r.nextInt(3))); if (r.nextBoolean()) p.append('*'); }
            boolean want = s.matches(p.toString());                          // java.util.regex agrees on this subset
            same("plain", want, plain(s, p.toString(), 0, 0));
            same("memo", want, isMatch(s, p.toString()));
            same("table", want, table(s, p.toString()));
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
