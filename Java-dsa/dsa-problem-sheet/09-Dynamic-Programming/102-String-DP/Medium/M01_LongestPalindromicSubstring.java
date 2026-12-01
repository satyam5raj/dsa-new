/*
 * ============================================================================
 *  MEDIUM 01 : LONGEST PALINDROMIC SUBSTRING                  LeetCode #5
 *  https://leetcode.com/problems/longest-palindromic-substring/
 *  Stage 9 · Pattern 102 · String DP
 *  Run:  java M01_LongestPalindromicSubstring.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the longest palindromic substring (any one if tied). |s| <= 1000.
 *      "babad" -> "bab" (or "aba")        "cbbd" -> "bb"
 *
 *  HOW TO THINK ABOUT IT
 *    Same tools as 647, keeping the best (start, length) instead of a count:
 *      isPal table — remember the widest true cell;
 *      expand around centres — remember the widest expansion;
 *      Manacher — the max radius gives the answer in O(n).
 *
 *  APPROACH 1 · CHECK EVERY SUBSTRING                    Time O(n^3)
 *  APPROACH 2 · isPal TABLE                              Time O(n^2)  Space O(n^2)
 *  APPROACH 3 · EXPAND AROUND CENTRES (best to code)     Time O(n^2)  Space O(1)
 *  APPROACH 4 · MANACHER                                 Time O(n)    Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Try every centre — each character and each gap — and expand while the ends match; keep the longest.
 *     The DP table gives the same result with O(n^2) memory; Manacher gets O(n) by reusing mirror
 *     radii inside the rightmost palindrome."
 *
 *  EDGE CASES   single char; even-length answer ("bb"); whole string is a palindrome.
 * ============================================================================
 */

import java.util.*;

public class M01_LongestPalindromicSubstring {

    static boolean isPal(String s, int i, int j) { while (i < j) if (s.charAt(i++) != s.charAt(j--)) return false; return true; }
    static int bruteLen(String s) { int best = 0; for (int i = 0; i < s.length(); i++) for (int j = i; j < s.length(); j++) if (isPal(s, i, j)) best = Math.max(best, j - i + 1); return best; }

    static String table(String s) {
        int n = s.length(), bs = 0, bl = 1; boolean[][] pal = new boolean[n][n];
        for (int i = n - 1; i >= 0; i--) for (int j = i; j < n; j++) { pal[i][j] = s.charAt(i) == s.charAt(j) && (j - i < 2 || pal[i + 1][j - 1]); if (pal[i][j] && j - i + 1 > bl) { bl = j - i + 1; bs = i; } }
        return s.substring(bs, bs + bl);
    }

    static String longestPalindrome(String s) {
        int bs = 0, bl = 0;
        for (int centre = 0; centre < 2 * s.length() - 1; centre++) {
            int l = centre / 2, r = l + centre % 2;
            while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) { l--; r++; }
            if (r - l - 1 > bl) { bl = r - l - 1; bs = l + 1; }
        }
        return s.substring(bs, bs + bl);
    }

    static String manacher(String s) {
        StringBuilder t = new StringBuilder("^"); for (char c : s.toCharArray()) t.append('#').append(c); t.append("#$");
        int m = t.length(); int[] p = new int[m]; int centre = 0, right = 0, bestI = 0;
        for (int i = 1; i < m - 1; i++) {
            if (i < right) p[i] = Math.min(right - i, p[2 * centre - i]);
            while (t.charAt(i + p[i] + 1) == t.charAt(i - p[i] - 1)) p[i]++;
            if (i + p[i] > right) { centre = i; right = i + p[i]; }
            if (p[i] > p[bestI]) bestI = i;
        }
        int start = (bestI - p[bestI]) / 2;                          // map back to the original string
        return s.substring(start, start + p[bestI]);
    }

    public static void main(String[] args) {
        String e1 = longestPalindrome("babad");
        check("example 1", true, e1.equals("bab") || e1.equals("aba"));
        check("example 2", "bb", longestPalindrome("cbbd"));
        Random r = new Random(502);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, 1 + r.nextInt(14), "abc"); int want = bruteLen(s);
            for (String got : new String[]{table(s), longestPalindrome(s), manacher(s)}) { same("length", want, got.length()); same("palindrome", true, isPal(got, 0, got.length() - 1) && s.contains(got)); }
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
