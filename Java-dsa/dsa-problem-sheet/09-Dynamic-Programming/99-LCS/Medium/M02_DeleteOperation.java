/*
 * ============================================================================
 *  MEDIUM 02 : DELETE OPERATION FOR TWO STRINGS               LeetCode #583
 *  https://leetcode.com/problems/delete-operation-for-two-strings/
 *  Stage 9 · Pattern 99 · LCS
 *  Run:  java M02_DeleteOperation.java
 * ============================================================================
 *
 *  PROBLEM
 *    One step deletes one character from either string. Minimum steps to make them equal. Lengths <= 500.
 *      "sea","eat" -> 2 ("ea")        "leetcode","etco" -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Whatever survives is a common subsequence; to delete as little as possible keep the LONGEST one:
 *        answer = n + m − 2 · LCS(a, b)
 *    Or a direct DP (deletion-only edit distance):
 *        d[i][j] = a[i−1]==b[j−1] ? d[i−1][j−1] : 1 + min(d[i−1][j], d[i][j−1]);  d[i][0] = i, d[0][j] = j
 *
 *  APPROACH 1 · RECURSION ON THE LAST CHARACTERS         Time O(2^(n+m))
 *  APPROACH 2 · DIRECT DELETE-DISTANCE TABLE             Time O(n·m)
 *  APPROACH 3 · n + m − 2·LCS (best to explain)          Time O(n·m)  Space O(min(n, m))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The final common string is a common subsequence, and every character not in it gets deleted.
 *     Keeping the longest common subsequence minimises deletions: n + m − 2·LCS."
 *
 *  EDGE CASES   no common characters -> n + m; equal strings -> 0.
 * ============================================================================
 */

import java.util.*;

public class M02_DeleteOperation {

    static int plain(String a, String b, int i, int j) {
        if (i == 0) return j; if (j == 0) return i;
        if (a.charAt(i - 1) == b.charAt(j - 1)) return plain(a, b, i - 1, j - 1);
        return 1 + Math.min(plain(a, b, i - 1, j), plain(a, b, i, j - 1));
    }

    static int direct(String a, String b) {
        int n = a.length(), m = b.length(); int[][] d = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) d[i][0] = i; for (int j = 0; j <= m; j++) d[0][j] = j;
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++) d[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? d[i - 1][j - 1] : 1 + Math.min(d[i - 1][j], d[i][j - 1]);
        return d[n][m];
    }

    static int minDistance(String word1, String word2) {
        int m = word2.length(); int[] dp = new int[m + 1];
        for (int i = 1; i <= word1.length(); i++) { int diag = 0; for (int j = 1; j <= m; j++) { int up = dp[j]; dp[j] = word1.charAt(i - 1) == word2.charAt(j - 1) ? diag + 1 : Math.max(up, dp[j - 1]); diag = up; } }
        return word1.length() + m - 2 * dp[m];
    }

    public static void main(String[] args) {
        check("example 1", 2, minDistance("sea", "eat"));
        check("example 2", 4, minDistance("leetcode", "etco"));
        Random r = new Random(480);
        for (int t = 0; t < 300; t++) { String a = randString(r, 1 + r.nextInt(8), "abc"), b = randString(r, 1 + r.nextInt(8), "abc"); int want = plain(a, b, a.length(), b.length()); same("direct", want, direct(a, b)); same("lcs", want, minDistance(a, b)); }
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
