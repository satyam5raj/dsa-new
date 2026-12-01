/*
 * ============================================================================
 *  HARD 01 : WILDCARD MATCHING                                LeetCode #44
 *  https://leetcode.com/problems/wildcard-matching/
 *  Stage 9 · Pattern 100 · Edit Distance
 *  Run:  java H01_WildcardMatching.java
 * ============================================================================
 *
 *  PROBLEM
 *    '?' matches any single char; '*' matches any sequence (including empty). Match the WHOLE string.
 *    Lengths <= 2000.
 *      "aa","a" -> false      "aa","*" -> true      "cb","?a" -> false
 *
 *  HOW TO THINK ABOUT IT
 *    dp[i][j] = s[0..i) matches p[0..j):
 *      p[j−1] == '*'        -> dp[i][j−1] (star matches empty) || dp[i−1][j] (star eats s[i−1], stays)
 *      p[j−1] == '?' or ==  -> dp[i−1][j−1]
 *      base: dp[0][0] = true; dp[0][j] = dp[0][j−1] && p[j−1] == '*' (only stars match empty)
 *    Greedy alternative: scan with two pointers; on '*' remember (starIdx, matchPos); on a mismatch,
 *    backtrack to the LAST star and let it eat one more char. Only the last star ever needs revisiting.
 *
 *  APPROACH 1 · RECURSION                                Time exponential
 *  APPROACH 2 · DP TABLE (one row possible)              Time O(n·m)  Space O(n·m)
 *  APPROACH 3 · GREEDY WITH LAST-STAR BACKTRACKING       Time O(n·m) worst, ~linear in practice; Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DP:     "A star either matches nothing — skip it in the pattern — or swallows one more character of s
 *             and stays available. '?' and letters match one-to-one."
 *    Greedy: "Assume each star matches as little as possible; on a dead end, go back to the most recent
 *             star and give it one more character. Earlier stars never need to change because the last star
 *             can absorb anything they could."
 *
 *  EDGE CASES   empty s with "***" -> true; consecutive stars; trailing stars.
 * ============================================================================
 */

import java.util.*;

public class H01_WildcardMatching {

    static boolean plain(String s, String p, int i, int j) {
        if (j == p.length()) return i == s.length();
        if (p.charAt(j) == '*') return plain(s, p, i, j + 1) || (i < s.length() && plain(s, p, i + 1, j));
        return i < s.length() && (p.charAt(j) == '?' || p.charAt(j) == s.charAt(i)) && plain(s, p, i + 1, j + 1);
    }

    static boolean isMatch(String s, String p) {
        int n = s.length(), m = p.length(); boolean[][] dp = new boolean[n + 1][m + 1];
        dp[0][0] = true;
        for (int j = 1; j <= m; j++) dp[0][j] = dp[0][j - 1] && p.charAt(j - 1) == '*';
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++) {
                char c = p.charAt(j - 1);
                if (c == '*') dp[i][j] = dp[i][j - 1] || dp[i - 1][j];
                else dp[i][j] = (c == '?' || c == s.charAt(i - 1)) && dp[i - 1][j - 1];
            }
        return dp[n][m];
    }

    static boolean greedy(String s, String p) {
        int i = 0, j = 0, star = -1, mark = 0;
        while (i < s.length()) {
            if (j < p.length() && (p.charAt(j) == '?' || p.charAt(j) == s.charAt(i))) { i++; j++; }
            else if (j < p.length() && p.charAt(j) == '*') { star = j++; mark = i; }      // star matches empty for now
            else if (star >= 0) { j = star + 1; i = ++mark; }                             // let the last star eat one more
            else return false;
        }
        while (j < p.length() && p.charAt(j) == '*') j++;
        return j == p.length();
    }

    public static void main(String[] args) {
        check("example 1", false, isMatch("aa", "a"));
        check("example 2", true, isMatch("aa", "*"));
        check("example 3", false, isMatch("cb", "?a"));
        check("adceb", true, isMatch("adceb", "*a*b"));
        Random r = new Random(490);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, r.nextInt(8), "ab"), p = randString(r, r.nextInt(7), "ab?*");
            boolean want = plain(s, p, 0, 0);
            same("dp", want, isMatch(s, p)); same("greedy", want, greedy(s, p));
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
