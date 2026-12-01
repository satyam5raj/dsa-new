/*
 * ============================================================================
 *  EASY 01 : IS SUBSEQUENCE  (revisited through LCS)          LeetCode #392
 *  https://leetcode.com/problems/is-subsequence/
 *  Stage 9 · Pattern 99 · LCS
 *  Run:  java E01_IsSubsequence.java
 *  Full write-up (two pointers, recursion): 04-Recursion-and-Backtracking/34-Subsequences/Easy/E01_IsSubsequence.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    s is a subsequence of t  <=>  LCS(s, t) == |s|. The LCS table answers it in O(|s|·|t|) — overkill,
 *    but it shows the connection. Two pointers is O(|t|). The follow-up (billions of s against one t):
 *    pre-index t as char -> sorted positions, then for each char of s binary-search the next position.
 *      "abc","ahbgdc" -> true      "axc","ahbgdc" -> false
 *
 *  APPROACH 1 · LCS TABLE, COMPARE WITH |s|              Time O(|s|·|t|)
 *  APPROACH 2 · TWO POINTERS                             Time O(|t|)
 *  APPROACH 3 · POSITION LISTS + BINARY SEARCH (many queries)   Time O(|s| log |t|) per query
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Greedy two pointers: match each char of s at its earliest possible spot in t. For many queries I
 *     precompute where each letter occurs in t and jump with binary search."
 * ============================================================================
 */

import java.util.*;

public class E01_IsSubsequence {

    static boolean viaLCS(String s, String t) {
        int[][] dp = new int[s.length() + 1][t.length() + 1];
        for (int i = 1; i <= s.length(); i++) for (int j = 1; j <= t.length(); j++) dp[i][j] = s.charAt(i - 1) == t.charAt(j - 1) ? dp[i - 1][j - 1] + 1 : Math.max(dp[i - 1][j], dp[i][j - 1]);
        return dp[s.length()][t.length()] == s.length();
    }

    static boolean isSubsequence(String s, String t) { int i = 0; for (int j = 0; j < t.length() && i < s.length(); j++) if (s.charAt(i) == t.charAt(j)) i++; return i == s.length(); }

    static final class Indexed {
        final List<List<Integer>> pos = new ArrayList<>();
        Indexed(String t) { for (int c = 0; c < 26; c++) pos.add(new ArrayList<>()); for (int j = 0; j < t.length(); j++) pos.get(t.charAt(j) - 'a').add(j); }
        boolean query(String s) {
            int at = 0;                                                     // next usable index in t
            for (char ch : s.toCharArray()) {
                List<Integer> p = pos.get(ch - 'a'); int lo = 0, hi = p.size();
                while (lo < hi) { int mid = (lo + hi) >>> 1; if (p.get(mid) < at) lo = mid + 1; else hi = mid; }
                if (lo == p.size()) return false;
                at = p.get(lo) + 1;
            }
            return true;
        }
    }

    public static void main(String[] args) {
        check("example 1", true, isSubsequence("abc", "ahbgdc"));
        check("example 2", false, isSubsequence("axc", "ahbgdc"));
        Random r = new Random(478);
        for (int t = 0; t < 300; t++) {
            String tt = randString(r, r.nextInt(12), "abc"); Indexed idx = new Indexed(tt);
            for (int q = 0; q < 3; q++) { String s = randString(r, r.nextInt(5), "abc"); boolean want = viaLCS(s, tt); same("two pointers", want, isSubsequence(s, tt)); same("indexed", want, idx.query(s)); }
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
