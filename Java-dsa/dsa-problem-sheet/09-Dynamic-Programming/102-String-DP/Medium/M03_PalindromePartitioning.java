/*
 * ============================================================================
 *  MEDIUM 03 : PALINDROME PARTITIONING  (revisited: DP-backed checks)   LeetCode #131
 *  https://leetcode.com/problems/palindrome-partitioning/
 *  Stage 9 · Pattern 102 · String DP
 *  Run:  java M03_PalindromePartitioning.java
 *  Full write-up (backtracking): 04-Recursion-and-Backtracking/38-Backtracking-with-Constraints/Medium/M02_PalindromePartitioning.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The backtracking tries every next piece s[start..end]; checking "is it a palindrome" naively costs
 *    O(n) each time. Precompute isPal[i][j] once in O(n^2) — every check becomes O(1). The output is
 *    still exponential (it lists all partitions), but the per-node work drops.
 *      "aab" -> [["a","a","b"],["aa","b"]]      "a" -> [["a"]]
 *
 *  APPROACH 1 · BACKTRACKING WITH TWO-POINTER CHECKS     Time O(n · 2^n)
 *  APPROACH 2 · BACKTRACKING + isPal TABLE               Time O(2^n) + O(n^2) precompute
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Same backtracking, but the palindrome test is a table lookup built with the interval recurrence."
 * ============================================================================
 */

import java.util.*;

public class M03_PalindromePartitioning {

    static List<List<String>> naive(String s) { List<List<String>> out = new ArrayList<>(); goNaive(s, 0, new ArrayList<>(), out); return out; }
    private static void goNaive(String s, int start, List<String> cur, List<List<String>> out) {
        if (start == s.length()) { out.add(new ArrayList<>(cur)); return; }
        for (int end = start; end < s.length(); end++) { int a = start, b = end; boolean ok = true; while (a < b) if (s.charAt(a++) != s.charAt(b--)) { ok = false; break; } if (ok) { cur.add(s.substring(start, end + 1)); goNaive(s, end + 1, cur, out); cur.remove(cur.size() - 1); } }
    }

    static List<List<String>> partition(String s) {
        int n = s.length(); boolean[][] pal = new boolean[n][n];
        for (int i = n - 1; i >= 0; i--) for (int j = i; j < n; j++) pal[i][j] = s.charAt(i) == s.charAt(j) && (j - i < 2 || pal[i + 1][j - 1]);
        List<List<String>> out = new ArrayList<>();
        go(s, 0, pal, new ArrayList<>(), out);
        return out;
    }
    private static void go(String s, int start, boolean[][] pal, List<String> cur, List<List<String>> out) {
        if (start == s.length()) { out.add(new ArrayList<>(cur)); return; }
        for (int end = start; end < s.length(); end++)
            if (pal[start][end]) { cur.add(s.substring(start, end + 1)); go(s, end + 1, pal, cur, out); cur.remove(cur.size() - 1); }
    }

    public static void main(String[] args) {
        check("example 1", "[[a, a, b], [aa, b]]", partition("aab").toString());
        check("example 2", "[[a]]", partition("a").toString());
        Random r = new Random(504);
        for (int t = 0; t < 200; t++) { String s = randString(r, 1 + r.nextInt(10), "ab"); same("random", naive(s).toString(), partition(s).toString()); }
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
