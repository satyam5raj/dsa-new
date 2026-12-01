/*
 * ============================================================================
 *  MEDIUM 03 : MINIMUM ASCII DELETE SUM FOR TWO STRINGS       LeetCode #712
 *  https://leetcode.com/problems/minimum-ascii-delete-sum-for-two-strings/
 *  Stage 9 · Pattern 99 · LCS
 *  Run:  java M03_MinAsciiDeleteSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Make s1 and s2 equal by deleting characters; minimise the sum of ASCII values deleted.
 *      "sea","eat" -> 231 (delete 's' 115 and 't' 116)        "delete","leet" -> 403
 *
 *  HOW TO THINK ABOUT IT
 *    Weighted version of 583: deleting char c costs ascii(c).
 *        d[i][j] = a[i−1]==b[j−1] ? d[i−1][j−1]
 *                                 : min(d[i−1][j] + a[i−1], d[i][j−1] + b[j−1])
 *        d[i][0] = Σ ascii(a[0..i)),  d[0][j] = Σ ascii(b[0..j))
 *    Equivalently: total ASCII − 2 · (max ASCII sum of a common subsequence). Note it's NOT just the
 *    plain LCS — two common subsequences of equal length can have different ASCII sums.
 *
 *  APPROACH 1 · RECURSION                                Time O(2^(n+m))
 *  APPROACH 2 · WEIGHTED DELETE TABLE (best)             Time O(n·m)  Space O(n·m) (one row possible)
 *  APPROACH 3 · TOTAL − 2 · MAX-ASCII COMMON SUBSEQUENCE same complexity
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Same table as 'delete to make equal', but each deletion costs the character's code. The base row
 *     and column are prefix sums because the only option is to delete everything."
 *
 *  EDGE CASES   no common chars -> sum of both; one string empty.
 * ============================================================================
 */

import java.util.*;

public class M03_MinAsciiDeleteSum {

    static int plain(String a, String b, int i, int j) {
        if (i == 0) { int s = 0; for (int k = 0; k < j; k++) s += b.charAt(k); return s; }
        if (j == 0) { int s = 0; for (int k = 0; k < i; k++) s += a.charAt(k); return s; }
        if (a.charAt(i - 1) == b.charAt(j - 1)) return plain(a, b, i - 1, j - 1);
        return Math.min(plain(a, b, i - 1, j) + a.charAt(i - 1), plain(a, b, i, j - 1) + b.charAt(j - 1));
    }

    static int minimumDeleteSum(String s1, String s2) {
        int n = s1.length(), m = s2.length(); int[][] d = new int[n + 1][m + 1];
        for (int i = 1; i <= n; i++) d[i][0] = d[i - 1][0] + s1.charAt(i - 1);
        for (int j = 1; j <= m; j++) d[0][j] = d[0][j - 1] + s2.charAt(j - 1);
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++)
            d[i][j] = s1.charAt(i - 1) == s2.charAt(j - 1) ? d[i - 1][j - 1] : Math.min(d[i - 1][j] + s1.charAt(i - 1), d[i][j - 1] + s2.charAt(j - 1));
        return d[n][m];
    }

    static int viaKeep(String a, String b) {
        int n = a.length(), m = b.length(); int[][] keep = new int[n + 1][m + 1];
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++) keep[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? keep[i - 1][j - 1] + a.charAt(i - 1) : Math.max(keep[i - 1][j], keep[i][j - 1]);
        int total = 0; for (char c : (a + b).toCharArray()) total += c;
        return total - 2 * keep[n][m];
    }

    public static void main(String[] args) {
        check("example 1", 231, minimumDeleteSum("sea", "eat"));
        check("example 2", 403, minimumDeleteSum("delete", "leet"));
        Random r = new Random(481);
        for (int t = 0; t < 300; t++) { String a = randString(r, 1 + r.nextInt(8), "abcz"), b = randString(r, 1 + r.nextInt(8), "abcz"); int want = plain(a, b, a.length(), b.length()); same("table", want, minimumDeleteSum(a, b)); same("keep", want, viaKeep(a, b)); }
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
