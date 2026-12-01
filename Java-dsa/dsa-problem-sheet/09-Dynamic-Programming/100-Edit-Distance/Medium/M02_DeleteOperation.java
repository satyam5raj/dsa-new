/*
 * ============================================================================
 *  MEDIUM 02 : DELETE OPERATION FOR TWO STRINGS  (revisited as edit distance)   LeetCode #583
 *  https://leetcode.com/problems/delete-operation-for-two-strings/
 *  Stage 9 · Pattern 100 · Edit Distance
 *  Run:  java M02_DeleteOperation.java
 *  Full write-up (recursion, direct table, n + m − 2·LCS): 09-Dynamic-Programming/99-LCS/Medium/M02_DeleteOperation.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Edit distance with only ONE operation (delete from either side). Dropping "replace" and turning
 *    "insert into a" into "delete from b" gives:
 *        d[i][j] = a[i−1]==b[j−1] ? d[i−1][j−1] : 1 + min(d[i−1][j], d[i][j−1])
 *    Shows how restricting the operation set changes the recurrence — here with one row.
 *      "sea","eat" -> 2      "leetcode","etco" -> 4
 *
 *  APPROACH 1 · RECURSION                                Time O(2^(n+m))
 *  APPROACH 2 · DELETE-ONLY EDIT DISTANCE, ONE ROW       Time O(n·m)  Space O(m)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "It's edit distance where the only allowed edit is a deletion on either side, so the diagonal is
 *     free on a match and the replace option disappears."
 * ============================================================================
 */

import java.util.*;

public class M02_DeleteOperation {

    static int plain(String a, String b, int i, int j) { if (i == 0) return j; if (j == 0) return i; if (a.charAt(i - 1) == b.charAt(j - 1)) return plain(a, b, i - 1, j - 1); return 1 + Math.min(plain(a, b, i - 1, j), plain(a, b, i, j - 1)); }

    static int minDistance(String a, String b) {
        int m = b.length(); int[] dp = new int[m + 1];
        for (int j = 0; j <= m; j++) dp[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            int diag = dp[0]; dp[0] = i;
            for (int j = 1; j <= m; j++) { int up = dp[j]; dp[j] = a.charAt(i - 1) == b.charAt(j - 1) ? diag : 1 + Math.min(up, dp[j - 1]); diag = up; }
        }
        return dp[m];
    }

    public static void main(String[] args) {
        check("example 1", 2, minDistance("sea", "eat"));
        check("example 2", 4, minDistance("leetcode", "etco"));
        Random r = new Random(488);
        for (int t = 0; t < 300; t++) { String a = randString(r, r.nextInt(8), "abc"), b = randString(r, r.nextInt(8), "abc"); same("random", plain(a, b, a.length(), b.length()), minDistance(a, b)); }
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
