/*
 * ============================================================================
 *  HARD 03 : MINIMUM INSERTION STEPS TO MAKE A STRING PALINDROME  (revisited as interval DP)   LeetCode #1312
 *  https://leetcode.com/problems/minimum-insertion-steps-to-make-a-string-palindrome/
 *  Stage 9 · Pattern 102 · String DP
 *  Run:  java H03_MinInsertionsPalindrome.java
 *  Full write-up (recursion, interval table, n − LCS with reverse): 09-Dynamic-Programming/99-LCS/Hard/H02_MinInsertionsPalindrome.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Pure interval DP on one string, filled by INCREASING LENGTH (the other natural order besides
 *    "i downward"):
 *        ins[i][j] = s[i]==s[j] ? ins[i+1][j−1] : 1 + min(ins[i+1][j], ins[i][j−1])
 *    Matching ends cost nothing; otherwise insert a mirror for one end and solve the rest.
 *      "zzazz" -> 0      "mbadm" -> 2      "leetcode" -> 5
 *
 *  APPROACH 1 · INTERVAL RECURSION                       Time O(2^n)
 *  APPROACH 2 · INTERVAL TABLE BY LENGTH                 Time O(n^2)  Space O(n^2)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "For an interval, if the ends match they pair up for free; otherwise I add a copy of one end on the
 *     other side and recurse on the shorter interval. Filling by length guarantees inner intervals are
 *     ready."
 * ============================================================================
 */

import java.util.*;

public class H03_MinInsertionsPalindrome {

    static int plain(String s, int i, int j) { if (i >= j) return 0; return s.charAt(i) == s.charAt(j) ? plain(s, i + 1, j - 1) : 1 + Math.min(plain(s, i + 1, j), plain(s, i, j - 1)); }

    static int minInsertions(String s) {
        int n = s.length(); int[][] ins = new int[n][n];
        for (int len = 2; len <= n; len++)
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                ins[i][j] = s.charAt(i) == s.charAt(j) ? (len == 2 ? 0 : ins[i + 1][j - 1]) : 1 + Math.min(ins[i + 1][j], ins[i][j - 1]);
            }
        return ins[0][n - 1];
    }

    public static void main(String[] args) {
        check("example 1", 0, minInsertions("zzazz"));
        check("example 2", 2, minInsertions("mbadm"));
        check("example 3", 5, minInsertions("leetcode"));
        Random r = new Random(507);
        for (int t = 0; t < 300; t++) { String s = randString(r, 1 + r.nextInt(12), "abc"); same("random", plain(s, 0, s.length() - 1), minInsertions(s)); }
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
