/*
 * ============================================================================
 *  MEDIUM 01 : LONGEST HAPPY PREFIX  (revisited with the Z-function)   LeetCode #1392
 *  https://leetcode.com/problems/longest-happy-prefix/
 *  Stage 10 · Pattern 115 · Z Algorithm
 *  Run:  java M01_LongestHappyPrefix.java
 *  Full write-up (brute, prefix function): 10-Advanced-Algorithms/113-KMP/Hard/H02_LongestHappyPrefix.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    A suffix s[i..] is also a prefix exactly when z[i] == n − i (it matches the prefix all the way to the
 *    end). The LONGEST such suffix comes from the SMALLEST such i >= 1.
 *      "level" -> "l"      "ababab" -> "abab"
 *
 *  APPROACH 1 · COMPARE PREFIX/SUFFIX FOR EVERY LENGTH   Time O(n^2)
 *  APPROACH 2 · FIRST i WITH z[i] == n − i               Time O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "z tells me how long each suffix agrees with the prefix. A suffix that agrees all the way to the end is a
 *     border; scanning i from 1, the first one is the longest."
 * ============================================================================
 */

import java.util.*;

public class M01_LongestHappyPrefix {

    static String brute(String s) { for (int L = s.length() - 1; L > 0; L--) if (s.startsWith(s.substring(s.length() - L))) return s.substring(0, L); return ""; }

    static String longestPrefix(String s) {
        int n = s.length(); int[] z = new int[n];
        for (int i = 1, l = 0, r = 0; i < n; i++) {
            if (i < r) z[i] = Math.min(r - i, z[i - l]);
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
            if (i + z[i] > r) { l = i; r = i + z[i]; }
            if (z[i] == n - i) return s.substring(0, n - i);            // first such i = longest border
        }
        return "";
    }

    public static void main(String[] args) {
        check("example 1", "l", longestPrefix("level"));
        check("example 2", "abab", longestPrefix("ababab"));
        Random r = new Random(604);
        for (int t = 0; t < 500; t++) { String s = randString(r, 1 + r.nextInt(16), "ab"); same("random", brute(s), longestPrefix(s)); }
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
