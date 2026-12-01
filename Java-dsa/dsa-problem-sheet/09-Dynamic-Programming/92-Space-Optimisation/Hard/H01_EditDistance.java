/*
 * ============================================================================
 *  HARD 01 : EDIT DISTANCE                                    LeetCode #72
 *  https://leetcode.com/problems/edit-distance/
 *  Stage 9 · Pattern 92 · Space Optimisation
 *  Run:  java H01_EditDistance.java
 * ============================================================================
 *
 *  PROBLEM
 *    Minimum insertions, deletions and replacements (one char each) to turn word1 into word2. Lengths <= 500.
 *      "horse","ros" -> 3 (horse→rorse→rose→ros)      "intention","execution" -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    d(i, j) = edit distance between prefixes a[0..i) and b[0..j):
 *      a[i−1] == b[j−1] -> d(i−1, j−1)                       (nothing to do for the last chars)
 *      else 1 + min( d(i−1, j)     delete a[i−1]
 *                    d(i, j−1)     insert b[j−1]
 *                    d(i−1, j−1) ) replace a[i−1] by b[j−1]
 *      d(i, 0) = i, d(0, j) = j
 *    Same dependency shape as LCS (up, left, diagonal) -> one row + saved diagonal.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Look at the LAST characters; three operations = three smaller subproblems.
 *    2. Base cases: transforming to/from empty costs the length.
 *    3. Table, then compress to one row (note the base column: dp[0] for row i is i).
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(3^(n+m))
 *  APPROACH 2 · FULL TABLE                               Time O(n·m)  Space O(n·m)
 *  APPROACH 3 · ONE ROW + DIAGONAL (best)                Time O(n·m)  Space O(m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "If the last characters match, they cost nothing. Otherwise the last operation was a delete, an insert
 *     or a replace — one each — leading to three smaller prefix pairs. The row only depends on the previous
 *     row, so I keep one array plus the diagonal value."
 *
 *  EDGE CASES   one empty string -> the other's length; identical -> 0.
 * ============================================================================
 */

import java.util.*;

public class H01_EditDistance {

    static int plain(String a, String b, int i, int j) {
        if (i == 0) return j;
        if (j == 0) return i;
        if (a.charAt(i - 1) == b.charAt(j - 1)) return plain(a, b, i - 1, j - 1);
        return 1 + Math.min(plain(a, b, i - 1, j - 1), Math.min(plain(a, b, i - 1, j), plain(a, b, i, j - 1)));
    }

    static int table(String a, String b) {
        int n = a.length(), m = b.length(); int[][] d = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) d[i][0] = i;
        for (int j = 0; j <= m; j++) d[0][j] = j;
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++)
            d[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? d[i - 1][j - 1] : 1 + Math.min(d[i - 1][j - 1], Math.min(d[i - 1][j], d[i][j - 1]));
        return d[n][m];
    }

    static int minDistance(String word1, String word2) {
        int m = word2.length(); int[] dp = new int[m + 1];
        for (int j = 0; j <= m; j++) dp[j] = j;                              // row 0
        for (int i = 1; i <= word1.length(); i++) {
            int diag = dp[0];                                                 // d[i−1][0]
            dp[0] = i;                                                        // d[i][0]
            for (int j = 1; j <= m; j++) {
                int up = dp[j];
                dp[j] = word1.charAt(i - 1) == word2.charAt(j - 1) ? diag : 1 + Math.min(diag, Math.min(up, dp[j - 1]));
                diag = up;
            }
        }
        return dp[m];
    }

    public static void main(String[] args) {
        check("example 1", 3, minDistance("horse", "ros"));
        check("example 2", 5, minDistance("intention", "execution"));
        check("empty", 3, minDistance("", "abc"));
        Random r = new Random(434);
        for (int t = 0; t < 300; t++) {
            String a = randString(r, r.nextInt(7), "abc"), b = randString(r, r.nextInt(7), "abc");
            int want = plain(a, b, a.length(), b.length());
            same("table", want, table(a, b)); same("one row", want, minDistance(a, b));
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
