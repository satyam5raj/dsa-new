/*
 * ============================================================================
 *  HARD 02 : REGULAR EXPRESSION MATCHING  (revisited as a prefix table)   LeetCode #10
 *  https://leetcode.com/problems/regular-expression-matching/
 *  Stage 9 · Pattern 100 · Edit Distance
 *  Run:  java H02_RegexMatching.java
 *  Full write-up (recursion, memo, suffix table): 09-Dynamic-Programming/90-Recursion-to-Memoization/Hard/H01_RegexMatching.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Same (i, j) table as Wildcard Matching but over PREFIXES, which is how most interviewers expect it:
 *      dp[i][j] = s[0..i) matches p[0..j)
 *      p[j−1] == '*' (applies to x = p[j−2]):
 *          dp[i][j−2]                                  (x* matches zero copies)
 *       || (x matches s[i−1]) && dp[i−1][j]            (x* eats one more char, stays)
 *      else: (p[j−1] == '.' || p[j−1] == s[i−1]) && dp[i−1][j−1]
 *      base: dp[0][j] = p[j−1] == '*' && dp[0][j−2]   ("a*b*c*" matches empty)
 *    Contrast with '*' in wildcards: there '*' stands alone; here it modifies the previous element.
 *      "aa","a" -> false      "aa","a*" -> true      "ab",".*" -> true
 *
 *  APPROACH 1 · RECURSION                                Time exponential
 *  APPROACH 2 · PREFIX TABLE                             Time O(n·m)  Space O(n·m)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Two cases at a star: the pair 'x*' disappears, or it consumes one matching character and stays.
 *     Everything else is a single-character match. Base row: only patterns made of x* pairs match empty."
 * ============================================================================
 */

import java.util.*;

public class H02_RegexMatching {

    static boolean plain(String s, String p, int i, int j) {
        if (j == p.length()) return i == s.length();
        boolean first = i < s.length() && (p.charAt(j) == s.charAt(i) || p.charAt(j) == '.');
        if (j + 1 < p.length() && p.charAt(j + 1) == '*') return plain(s, p, i, j + 2) || (first && plain(s, p, i + 1, j));
        return first && plain(s, p, i + 1, j + 1);
    }

    static boolean isMatch(String s, String p) {
        int n = s.length(), m = p.length(); boolean[][] dp = new boolean[n + 1][m + 1];
        dp[0][0] = true;
        for (int j = 2; j <= m; j++) dp[0][j] = p.charAt(j - 1) == '*' && dp[0][j - 2];
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++) {
                char c = p.charAt(j - 1);
                if (c == '*') {
                    char x = p.charAt(j - 2);
                    dp[i][j] = dp[i][j - 2] || ((x == '.' || x == s.charAt(i - 1)) && dp[i - 1][j]);
                } else dp[i][j] = (c == '.' || c == s.charAt(i - 1)) && dp[i - 1][j - 1];
            }
        return dp[n][m];
    }

    public static void main(String[] args) {
        check("example 1", false, isMatch("aa", "a"));
        check("example 2", true, isMatch("aa", "a*"));
        check("example 3", true, isMatch("ab", ".*"));
        check("aab vs c*a*b", true, isMatch("aab", "c*a*b"));
        Random r = new Random(491);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, r.nextInt(8), "ab");
            StringBuilder p = new StringBuilder(); for (int k = r.nextInt(6); k > 0; k--) { p.append("ab.".charAt(r.nextInt(3))); if (r.nextBoolean()) p.append('*'); }
            same("random", plain(s, p.toString(), 0, 0), isMatch(s, p.toString()));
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
