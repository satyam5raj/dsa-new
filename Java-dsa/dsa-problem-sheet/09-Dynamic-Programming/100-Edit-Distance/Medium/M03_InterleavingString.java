/*
 * ============================================================================
 *  MEDIUM 03 : INTERLEAVING STRING                            LeetCode #97
 *  https://leetcode.com/problems/interleaving-string/
 *  Stage 9 · Pattern 100 · Edit Distance
 *  Run:  java M03_InterleavingString.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is s3 formed by interleaving s1 and s2 (keeping each one's internal order)? Lengths <= 100/200.
 *    Follow-up: O(|s2|) extra space.
 *      "aabcc","dbbca","aadbbcbcac" -> true      "aabcc","dbbca","aadbbbaccc" -> false      "","","" -> true
 *
 *  HOW TO THINK ABOUT IT
 *    After using i chars of s1 and j of s2, we've produced s3[0..i+j). The next char of s3 comes from s1 or
 *    s2:  ok[i][j] = (ok[i−1][j] && s1[i−1] == s3[i+j−1]) || (ok[i][j−1] && s2[j−1] == s3[i+j−1]).
 *    Greedy fails when both strings offer the same next char — you must try both -> DP.
 *
 *  APPROACH 1 · RECURSION ON (i, j)                      Time O(2^(n+m))
 *  APPROACH 2 · 2-D TABLE                                Time O(n·m)  Space O(n·m)
 *  APPROACH 3 · ONE ROW (best)                           Time O(n·m)  Space O(m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The state is how many characters I've taken from each string; the position in s3 is implied. The
 *     last character came either from s1 or from s2. One row suffices because row i only reads row i−1
 *     and the cell to its left."
 *
 *  EDGE CASES   |s1| + |s2| != |s3| -> false immediately; empty strings.
 * ============================================================================
 */

import java.util.*;

public class M03_InterleavingString {

    static boolean plain(String a, String b, String c, int i, int j) {
        if (i == a.length() && j == b.length()) return true;
        char x = c.charAt(i + j);
        return (i < a.length() && a.charAt(i) == x && plain(a, b, c, i + 1, j)) || (j < b.length() && b.charAt(j) == x && plain(a, b, c, i, j + 1));
    }
    static boolean brute(String a, String b, String c) { return a.length() + b.length() == c.length() && plain(a, b, c, 0, 0); }

    static boolean table(String a, String b, String c) {
        int n = a.length(), m = b.length(); if (n + m != c.length()) return false;
        boolean[][] ok = new boolean[n + 1][m + 1]; ok[0][0] = true;
        for (int i = 0; i <= n; i++) for (int j = 0; j <= m; j++) {
            if (i > 0 && ok[i - 1][j] && a.charAt(i - 1) == c.charAt(i + j - 1)) ok[i][j] = true;
            if (j > 0 && ok[i][j - 1] && b.charAt(j - 1) == c.charAt(i + j - 1)) ok[i][j] = true;
        }
        return ok[n][m];
    }

    static boolean isInterleave(String s1, String s2, String s3) {
        int n = s1.length(), m = s2.length(); if (n + m != s3.length()) return false;
        boolean[] ok = new boolean[m + 1];
        for (int i = 0; i <= n; i++)
            for (int j = 0; j <= m; j++) {
                if (i == 0 && j == 0) { ok[0] = true; continue; }
                boolean fromA = i > 0 && ok[j] && s1.charAt(i - 1) == s3.charAt(i + j - 1);           // ok[j] still = row i−1
                boolean fromB = j > 0 && ok[j - 1] && s2.charAt(j - 1) == s3.charAt(i + j - 1);       // ok[j−1] already = row i
                ok[j] = fromA || fromB;
            }
        return ok[m];
    }

    public static void main(String[] args) {
        check("example 1", true, isInterleave("aabcc", "dbbca", "aadbbcbcac"));
        check("example 2", false, isInterleave("aabcc", "dbbca", "aadbbbaccc"));
        check("example 3", true, isInterleave("", "", ""));
        Random r = new Random(489);
        for (int t = 0; t < 400; t++) {
            String a = randString(r, r.nextInt(6), "ab"), b = randString(r, r.nextInt(6), "ab");
            String c;
            if (r.nextBoolean()) { StringBuilder sb = new StringBuilder(); int i = 0, j = 0; while (i < a.length() || j < b.length()) { if (j == b.length() || (i < a.length() && r.nextBoolean())) sb.append(a.charAt(i++)); else sb.append(b.charAt(j++)); } c = sb.toString(); }
            else c = randString(r, a.length() + b.length(), "ab");
            boolean want = brute(a, b, c);
            same("table", want, table(a, b, c)); same("one row", want, isInterleave(a, b, c));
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
