/*
 * ============================================================================
 *  MEDIUM 03 : VALID PARENTHESIS STRING                       LeetCode #678
 *  https://leetcode.com/problems/valid-parenthesis-string/
 *  Stage 8 · Pattern 82 · Greedy Fundamentals
 *  Run:  java M03_ValidParenthesisString.java
 * ============================================================================
 *
 *  PROBLEM
 *    '(' ')' and '*', where '*' may be '(' or ')' or empty. Is the string valid?
 *      "()" true    "(*)" true    "(*))" true    ")(" false
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: try all 3^stars interpretations.
 *    DP: dp[i][open] = can prefix i end with `open` unmatched '(' -> O(n^2).
 *    Greedy RANGE: keep lo..hi = the possible numbers of open brackets.
 *        '('  -> lo++, hi++
 *        ')'  -> lo--, hi--
 *        '*'  -> lo--, hi++      ('*' as ')' or '(')
 *      if hi < 0 -> too many ')' whatever we do -> false;  lo = max(lo, 0) (can't go negative)
 *    Valid iff lo == 0 at the end (some interpretation closes everything). Every value between lo and
 *    hi is achievable, which is why tracking only the range is exact.
 *
 *  APPROACH 1 · TRY ALL 3^k INTERPRETATIONS              Time O(3^k · n)
 *  APPROACH 2 · DP OVER (index, open count)              Time O(n^2)
 *  APPROACH 3 · GREEDY lo/hi RANGE (best)                Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I track the minimum and maximum possible number of unmatched '('. A star widens the range in both
 *     directions. If even the maximum goes negative, fail; clamp the minimum at zero. At the end zero
 *     must be within the range, i.e. lo == 0."
 *
 *  EDGE CASES   only stars -> true; leading ')'.
 * ============================================================================
 */

import java.util.*;

public class M03_ValidParenthesisString {

    static boolean brute(String s) { return tryAll(s.toCharArray(), 0, 0); }
    private static boolean tryAll(char[] c, int i, int open) {
        if (open < 0) return false;
        if (i == c.length) return open == 0;
        if (c[i] == '(') return tryAll(c, i + 1, open + 1);
        if (c[i] == ')') return tryAll(c, i + 1, open - 1);
        return tryAll(c, i + 1, open + 1) || tryAll(c, i + 1, open - 1) || tryAll(c, i + 1, open);
    }

    static boolean viaDP(String s) {
        int n = s.length(); boolean[] dp = new boolean[n + 2]; dp[0] = true;
        for (char ch : s.toCharArray()) {
            boolean[] nx = new boolean[n + 2];
            for (int o = 0; o <= n; o++) if (dp[o]) {
                if (ch != ')') nx[o + 1] = true;
                if (ch != '(' && o > 0) nx[o - 1] = true;
                if (ch == '*') nx[o] = true;
            }
            dp = nx;
        }
        return dp[0];
    }

    static boolean checkValidString(String s) {
        int lo = 0, hi = 0;
        for (char c : s.toCharArray()) {
            if (c == '(') { lo++; hi++; }
            else if (c == ')') { lo--; hi--; }
            else { lo--; hi++; }
            if (hi < 0) return false;
            lo = Math.max(lo, 0);
        }
        return lo == 0;
    }

    public static void main(String[] args) {
        check("example 1", true, checkValidString("()"));
        check("example 2", true, checkValidString("(*)"));
        check("example 3", true, checkValidString("(*))"));
        check("bad order", false, checkValidString(")("));
        Random r = new Random(366);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, r.nextInt(10), "()*");
            boolean want = brute(s);
            same("dp", want, viaDP(s));
            same("greedy", want, checkValidString(s));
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
