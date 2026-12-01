/*
 * ============================================================================
 *  HARD 02 : DISTINCT SUBSEQUENCES                            LeetCode #115
 *  https://leetcode.com/problems/distinct-subsequences/
 *  Stage 4 · Pattern 34 · Subsequences
 *  Run:  java H02_DistinctSubsequences.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count the number of DIFFERENT WAYS (sets of positions) t appears as a
 *    subsequence of s. The answer fits in a 32-bit int.
 *      s = "rabbbit", t = "rabbit" -> 3       s = "babgbag", t = "bag" -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    ways(i, j) = number of ways to form t[j..] from s[i..]
 *      if j == |t|: 1 (matched everything)
 *      if i == |s|: 0
 *      skip s[i]:            ways(i+1, j)
 *      + use s[i] if equal:  ways(i+1, j+1)
 *
 *    The same (i, j) pairs repeat -> memoize, or fill a table. Each row of the table
 *    depends only on the next row -> 1D array iterated with j DESCENDING.
 *
 *      t = "bag", s = "babgbag": the 'g's at positions 3 and 6 combine with the earlier
 *      b's and a's in 5 different ways.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Plain recursion -> exponential (it's a subsequence enumeration).
 *    2. Memoization on (i, j) -> O(|s|·|t|).
 *    3. Bottom-up 2D DP, then compress to 1D.
 *
 *  APPROACH 1 · PLAIN RECURSION                           Time O(2^|s|)        Space O(|s|)
 *  APPROACH 2 · MEMOIZATION                               Time O(|s|·|t|)      Space O(|s|·|t|)
 *  APPROACH 3 · 2D DP                                     Time O(|s|·|t|)      Space O(|s|·|t|)
 *  APPROACH 4 · 1D DP (best)                              Time O(|s|·|t|)      Space O(|t|)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    There are only |s|·|t| distinct states; recursion revisits them exponentially
 *    many times.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Recursion: "At each character of s, either skip it or, if it matches the next character of t,
 *                use it. Count the ways that consume all of t."
 *    Memo/DP:   "dp[i][j] = ways to build t[j..] from s[i..] = dp[i+1][j] + (s[i]==t[j] ? dp[i+1][j+1] : 0),
 *                with dp[*][|t|] = 1."
 *    1D:        "Forward version: dp[j] = ways to build the first j characters of t from the part
 *                of s read so far (dp[0] = 1). For each new character c of s, every j with
 *                t[j−1] == c gains dp[j−1]. I loop j from high to low so c isn't reused for two
 *                positions in the same step. O(|s|·|t|) time, O(|t|) space."
 *
 *  EDGE CASES   t longer than s -> 0; t empty -> 1; large counts (use long internally).
 * ============================================================================
 */

import java.util.*;

public class H02_DistinctSubsequences {

    static int numDistinctRec(String s, String t, int i, int j) {
        if (j == t.length()) return 1;
        if (i == s.length()) return 0;
        int ways = numDistinctRec(s, t, i + 1, j);                                  // skip s[i]
        if (s.charAt(i) == t.charAt(j)) ways += numDistinctRec(s, t, i + 1, j + 1); // use s[i]
        return ways;
    }

    static long numDistinctMemo(String s, String t) {
        long[][] memo = new long[s.length() + 1][t.length() + 1];
        for (long[] row : memo) Arrays.fill(row, -1);
        return memo(s, t, 0, 0, memo);
    }
    private static long memo(String s, String t, int i, int j, long[][] m) {
        if (j == t.length()) return 1;
        if (i == s.length()) return 0;
        if (m[i][j] >= 0) return m[i][j];
        long w = memo(s, t, i + 1, j, m);
        if (s.charAt(i) == t.charAt(j)) w += memo(s, t, i + 1, j + 1, m);
        return m[i][j] = w;
    }

    static long numDistinct2D(String s, String t) {
        int n = s.length(), m = t.length();
        long[][] dp = new long[n + 1][m + 1];
        for (int i = 0; i <= n; i++) dp[i][m] = 1;
        for (int i = n - 1; i >= 0; i--)
            for (int j = m - 1; j >= 0; j--)
                dp[i][j] = dp[i + 1][j] + (s.charAt(i) == t.charAt(j) ? dp[i + 1][j + 1] : 0);
        return dp[0][0];
    }

    static int numDistinct(String s, String t) {
        int m = t.length();
        long[] dp = new long[m + 1];                 // dp[j] = ways to form t[0..j) from the prefix of s seen so far
        dp[0] = 1;
        for (char c : s.toCharArray())
            for (int j = m; j >= 1; j--)             // descending so each s char is used once per j
                if (t.charAt(j - 1) == c) dp[j] += dp[j - 1];
        return (int) dp[m];
    }

    public static void main(String[] args) {
        check("rabbbit / rabbit", 3, numDistinct("rabbbit", "rabbit"));
        check("babgbag / bag", 5, numDistinct("babgbag", "bag"));
        check("t longer", 0, numDistinct("ab", "abc"));
        Random r = new Random(8);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, r.nextInt(12), "ab"), tt = randString(r, r.nextInt(4), "ab");
            int want = numDistinctRec(s, tt, 0, 0);
            same("memo", (long) want, numDistinctMemo(s, tt));
            same("2D", (long) want, numDistinct2D(s, tt));
            same("1D " + s + "/" + tt, want, numDistinct(s, tt));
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
