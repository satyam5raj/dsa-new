/*
 * ============================================================================
 *  HARD 01 : PALINDROME PARTITIONING II                       LeetCode #132
 *  https://leetcode.com/problems/palindrome-partitioning-ii/
 *  Stage 9 · Pattern 102 · String DP
 *  Run:  java H01_PalindromePartitioningII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Minimum cuts so that every piece is a palindrome. |s| <= 2000.
 *      "aab" -> 1 ("aa" | "b")      "a" -> 0      "ab" -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Partition DP on prefixes: cuts[i] = min cuts for s[0..i)
 *        cuts[i] = min over j < i with isPal(j, i−1) of (j == 0 ? 0 : cuts[j] + 1)
 *    isPal from the interval table -> O(n^2) total.
 *    Table-free variant: expand around every centre; each palindrome s[l..r] found relaxes
 *    cuts[r+1] = min(cuts[r+1], cuts[l] + 1)  — O(n^2) time, O(n) space.
 *
 *  APPROACH 1 · TRY ALL PARTITIONS                       Time O(2^n · n)
 *  APPROACH 2 · isPal TABLE + CUT DP                     Time O(n^2)  Space O(n^2)
 *  APPROACH 3 · CENTRE EXPANSION FEEDING THE CUT DP      Time O(n^2)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The last piece of an optimal partition of s[0..i) is some palindrome s[j..i). So the cuts for i are
 *     one more than the cuts for j, minimised over valid j. A precomputed palindrome table makes each
 *     check O(1)."
 *
 *  EDGE CASES   whole string a palindrome -> 0; all distinct -> n − 1.
 * ============================================================================
 */

import java.util.*;

public class H01_PalindromePartitioningII {

    static boolean isPal(String s, int i, int j) { while (i < j) if (s.charAt(i++) != s.charAt(j--)) return false; return true; }
    static int brute(String s, int start) { if (start == s.length()) return -1; int best = Integer.MAX_VALUE; for (int end = start; end < s.length(); end++) if (isPal(s, start, end)) best = Math.min(best, 1 + brute(s, end + 1)); return best; }

    static int minCut(String s) {
        int n = s.length(); boolean[][] pal = new boolean[n][n];
        for (int i = n - 1; i >= 0; i--) for (int j = i; j < n; j++) pal[i][j] = s.charAt(i) == s.charAt(j) && (j - i < 2 || pal[i + 1][j - 1]);
        int[] cuts = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            cuts[i] = Integer.MAX_VALUE;
            for (int j = 0; j < i; j++) if (pal[j][i - 1]) cuts[i] = Math.min(cuts[i], j == 0 ? 0 : cuts[j] + 1);
        }
        return cuts[n];
    }

    static int centres(String s) {
        int n = s.length(); int[] cuts = new int[n + 1];                   // cuts[i] for prefix length i; cuts[0] = −1 trick
        for (int i = 0; i <= n; i++) cuts[i] = i - 1;
        for (int c = 0; c < n; c++) {
            for (int l = c, r = c; l >= 0 && r < n && s.charAt(l) == s.charAt(r); l--, r++) cuts[r + 1] = Math.min(cuts[r + 1], cuts[l] + 1);
            for (int l = c, r = c + 1; l >= 0 && r < n && s.charAt(l) == s.charAt(r); l--, r++) cuts[r + 1] = Math.min(cuts[r + 1], cuts[l] + 1);
        }
        return cuts[n];
    }

    public static void main(String[] args) {
        check("example 1", 1, minCut("aab"));
        check("example 2", 0, minCut("a"));
        check("example 3", 1, minCut("ab"));
        Random r = new Random(505);
        for (int t = 0; t < 300; t++) { String s = randString(r, 1 + r.nextInt(12), "ab"); int want = brute(s, 0); same("table", want, minCut(s)); same("centres", want, centres(s)); }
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
