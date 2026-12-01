/*
 * ============================================================================
 *  HARD 02 : SCRAMBLE STRING                                  LeetCode #87
 *  https://leetcode.com/problems/scramble-string/
 *  Stage 9 · Pattern 102 · String DP
 *  Run:  java H02_ScrambleString.java
 * ============================================================================
 *
 *  PROBLEM
 *    Scramble s: split it into two non-empty parts x + y, optionally swap them (y + x), and recursively
 *    scramble each part. Is s2 a scramble of s1? Lengths equal, <= 30.
 *      "great","rgeat" -> true      "abcde","caebd" -> false      "a","a" -> true
 *
 *  HOW TO THINK ABOUT IT
 *    scr(a, b) for equal-length substrings: try every split k:
 *        no swap: scr(a[0..k), b[0..k)) && scr(a[k..), b[k..))
 *        swap:    scr(a[0..k), b[len−k..)) && scr(a[k..), b[0..len−k))
 *    State = (i in s1, j in s2, len) -> O(n^3) states, O(n) splits each -> O(n^4).
 *    Prune: if the two substrings don't have the same letter counts, answer false immediately.
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time exponential
 *  APPROACH 2 · MEMO ON (i, j, len) + COUNT PRUNING      Time O(n^4)  Space O(n^3)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The top-level split puts the first k chars of s1 either at the front of s2 (no swap) or at the back
 *     (swap); both halves must then be scrambles of each other. The subproblems are identified by two
 *     start indices and a length, so I memoise on that triple and prune with letter counts."
 *
 *  EDGE CASES   single char; identical strings -> true quickly.
 * ============================================================================
 */

import java.util.*;

public class H02_ScrambleString {

    static boolean plain(String a, String b) {
        if (a.equals(b)) return true;
        int n = a.length();
        for (int k = 1; k < n; k++) {
            if (plain(a.substring(0, k), b.substring(0, k)) && plain(a.substring(k), b.substring(k))) return true;
            if (plain(a.substring(0, k), b.substring(n - k)) && plain(a.substring(k), b.substring(0, n - k))) return true;
        }
        return false;
    }

    static boolean isScramble(String s1, String s2) {
        int n = s1.length();
        return go(s1, s2, 0, 0, n, new Boolean[n][n][n + 1]);
    }
    private static boolean go(String a, String b, int i, int j, int len, Boolean[][][] m) {
        if (m[i][j][len] != null) return m[i][j][len];
        if (a.regionMatches(i, b, j, len)) return m[i][j][len] = true;
        int[] cnt = new int[26];
        for (int k = 0; k < len; k++) { cnt[a.charAt(i + k) - 'a']++; cnt[b.charAt(j + k) - 'a']--; }
        for (int c : cnt) if (c != 0) return m[i][j][len] = false;      // different letters: impossible
        for (int k = 1; k < len; k++) {
            if (go(a, b, i, j, k, m) && go(a, b, i + k, j + k, len - k, m)) return m[i][j][len] = true;
            if (go(a, b, i, j + len - k, k, m) && go(a, b, i + k, j, len - k, m)) return m[i][j][len] = true;
        }
        return m[i][j][len] = false;
    }

    static String scramble(String s, Random r) {
        if (s.length() <= 1) return s;
        int k = 1 + r.nextInt(s.length() - 1); String x = scramble(s.substring(0, k), r), y = scramble(s.substring(k), r);
        return r.nextBoolean() ? x + y : y + x;
    }

    public static void main(String[] args) {
        check("example 1", true, isScramble("great", "rgeat"));
        check("example 2", false, isScramble("abcde", "caebd"));
        check("example 3", true, isScramble("a", "a"));
        Random r = new Random(506);
        for (int t = 0; t < 300; t++) {
            String a = randString(r, 1 + r.nextInt(6), "abc");
            String b = r.nextBoolean() ? scramble(a, r) : randString(r, a.length(), "abc");
            same("random", plain(a, b), isScramble(a, b));
        }
        check("length 30 (fast)", true, isScramble("abcdefghijklmnopqrstuvwxyzabcd", scramble("abcdefghijklmnopqrstuvwxyzabcd", new Random(1))));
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
