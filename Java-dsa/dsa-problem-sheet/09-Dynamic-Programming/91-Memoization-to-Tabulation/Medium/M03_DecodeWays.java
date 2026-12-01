/*
 * ============================================================================
 *  MEDIUM 03 : DECODE WAYS                                    LeetCode #91
 *  https://leetcode.com/problems/decode-ways/
 *  Stage 9 · Pattern 91 · Memoization to Tabulation
 *  Run:  java M03_DecodeWays.java
 * ============================================================================
 *
 *  PROBLEM
 *    'A'..'Z' are encoded as "1".."26". Count the ways to decode a digit string (answer fits in int).
 *      "12" -> 2 (AB, L)      "226" -> 3 (BZ, VF, BBF)      "06" -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    ways(i) = ways to decode s[i..]:
 *      s[i] == '0'                    -> 0 (no letter starts with 0)
 *      else ways(i+1)                 (one digit)
 *         + ways(i+2) if s[i..i+1] in 10..26   (two digits)
 *    ways(n) = 1. Memo on i; table from i = n−1 DOWN to 0 (dependencies are to the right).
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(φ^n)
 *  APPROACH 2 · MEMO ON i                                Time O(n)  Space O(n)
 *  APPROACH 3 · TABLE FILLED RIGHT TO LEFT               Time O(n)  Space O(n)
 *  APPROACH 4 · TWO VARIABLES                            Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "At each position I take one digit (if it isn't 0) or two digits (if they form 10–26). The count from
 *     i depends on i+1 and i+2, so the table is filled from the end backwards."
 *
 *  EDGE CASES   leading '0'; "100" -> 0; "27" -> 1; "10" -> 1.
 * ============================================================================
 */

import java.util.*;

public class M03_DecodeWays {

    static int plain(String s, int i) {
        if (i == s.length()) return 1;
        if (s.charAt(i) == '0') return 0;
        int w = plain(s, i + 1);
        if (i + 1 < s.length() && Integer.parseInt(s.substring(i, i + 2)) <= 26) w += plain(s, i + 2);
        return w;
    }

    static int memo(String s) { Integer[] m = new Integer[s.length() + 1]; return go(s, 0, m); }
    private static int go(String s, int i, Integer[] m) {
        if (i == s.length()) return 1;
        if (m[i] != null) return m[i];
        if (s.charAt(i) == '0') return m[i] = 0;
        int w = go(s, i + 1, m);
        if (i + 1 < s.length() && (s.charAt(i) == '1' || (s.charAt(i) == '2' && s.charAt(i + 1) <= '6'))) w += go(s, i + 2, m);
        return m[i] = w;
    }

    static int numDecodings(String s) {
        int n = s.length(); int[] dp = new int[n + 1]; dp[n] = 1;
        for (int i = n - 1; i >= 0; i--) {
            if (s.charAt(i) == '0') continue;                                          // dp[i] = 0
            dp[i] = dp[i + 1];
            if (i + 1 < n && (s.charAt(i) == '1' || (s.charAt(i) == '2' && s.charAt(i + 1) <= '6'))) dp[i] += dp[i + 2];
        }
        return dp[0];
    }

    static int twoVars(String s) {
        int n = s.length(), next1 = 1, next2 = 0;                                       // dp[i+1], dp[i+2]
        for (int i = n - 1; i >= 0; i--) {
            int cur = 0;
            if (s.charAt(i) != '0') { cur = next1; if (i + 1 < n && (s.charAt(i) == '1' || (s.charAt(i) == '2' && s.charAt(i + 1) <= '6'))) cur += next2; }
            next2 = next1; next1 = cur;
        }
        return next1;
    }

    public static void main(String[] args) {
        check("example 1", 2, numDecodings("12"));
        check("example 2", 3, numDecodings("226"));
        check("example 3", 0, numDecodings("06"));
        Random r = new Random(429);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, 1 + r.nextInt(14), "0112223456789");
            int want = plain(s, 0);
            same("memo", want, memo(s)); same("table", want, numDecodings(s)); same("two vars", want, twoVars(s));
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
