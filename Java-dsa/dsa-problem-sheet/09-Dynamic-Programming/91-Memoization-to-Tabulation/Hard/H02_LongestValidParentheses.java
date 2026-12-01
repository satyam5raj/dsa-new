/*
 * ============================================================================
 *  HARD 02 : LONGEST VALID PARENTHESES  (revisited as tabulation)   LeetCode #32
 *  https://leetcode.com/problems/longest-valid-parentheses/
 *  Stage 9 · Pattern 91 · Memoization to Tabulation
 *  Run:  java H02_LongestValidParentheses.java
 *  Full write-up (brute, stack of indices, two-pass counters): 02-Core-Data-Structures/16-Stack/Hard/H02_LongestValidParentheses.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The DP view: dp[i] = length of the longest valid substring ENDING at i. Only ')' can end one:
 *      s[i−1] == '('                       -> dp[i] = dp[i−2] + 2          "...()"
 *      s[i−1] == ')' and the char before the
 *      valid block ending at i−1 is '('    -> dp[i] = dp[i−1] + 2 + dp[before that '(' − 1]   "...((...))"
 *    Each dp[i] needs only earlier entries, so a left-to-right table fills it in O(n).
 *      "(()" -> 2      ")()())" -> 4      "" -> 0
 *
 *  APPROACH 1 · CHECK EVERY EVEN-LENGTH SUBSTRING        Time O(n^3)
 *  APPROACH 2 · dp[i] = LONGEST VALID ENDING AT i        Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "A valid string ends with ')'. Either it closes the '(' right before it, or it closes the '(' just
 *     before the valid block that ends at i−1; then I also glue on whatever valid block ended right
 *     before that '('."
 * ============================================================================
 */

import java.util.*;

public class H02_LongestValidParentheses {

    static boolean valid(String s, int l, int r) { int bal = 0; for (int i = l; i < r; i++) { bal += s.charAt(i) == '(' ? 1 : -1; if (bal < 0) return false; } return bal == 0; }
    static int brute(String s) { int best = 0; for (int l = 0; l < s.length(); l++) for (int r = l + 2; r <= s.length(); r += 2) if (valid(s, l, r)) best = Math.max(best, r - l); return best; }

    static int longestValidParentheses(String s) {
        int n = s.length(), best = 0; int[] dp = new int[n];
        for (int i = 1; i < n; i++) {
            if (s.charAt(i) != ')') continue;
            if (s.charAt(i - 1) == '(') dp[i] = (i >= 2 ? dp[i - 2] : 0) + 2;
            else {
                int open = i - dp[i - 1] - 1;                                    // index that should be '('
                if (open >= 0 && s.charAt(open) == '(') dp[i] = dp[i - 1] + 2 + (open >= 1 ? dp[open - 1] : 0);
            }
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 2, longestValidParentheses("(()"));
        check("example 2", 4, longestValidParentheses(")()())"));
        check("example 3", 0, longestValidParentheses(""));
        Random r = new Random(431);
        for (int t = 0; t < 400; t++) { String s = randString(r, r.nextInt(16), "()"); same("random", brute(s), longestValidParentheses(s)); }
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
