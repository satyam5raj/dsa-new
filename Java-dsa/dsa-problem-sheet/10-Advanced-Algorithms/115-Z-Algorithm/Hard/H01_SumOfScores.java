/*
 * ============================================================================
 *  HARD 01 : SUM OF SCORES OF BUILT STRINGS                   LeetCode #2223
 *  https://leetcode.com/problems/sum-of-scores-of-built-strings/
 *  Stage 10 · Pattern 115 · Z Algorithm
 *  Run:  java H01_SumOfScores.java
 * ============================================================================
 *
 *  PROBLEM
 *    s is built by prepending characters one at a time; s_i = the string after i steps = the suffix of length
 *    i. Score of s_i = longest common prefix of s_i and s. Return the sum of all scores. |s| <= 10^5.
 *      "babab" -> 9 (1 + 0 + 3 + 0 + 5)        "azbazbzaz" -> 14
 *
 *  HOW TO THINK ABOUT IT
 *    Every s_i is a suffix of s, and its score is the LCP of that suffix with s — literally z[n − i]. So the
 *    answer is Σ z[i] over all i, with z[0] = n (the whole string scores n). Use long.
 *
 *  APPROACH 1 · LCP OF EACH SUFFIX WITH s DIRECTLY       Time O(n^2)
 *  APPROACH 2 · SUM OF THE Z ARRAY (best)                Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The built strings are exactly the suffixes, and 'common prefix with s' is the definition of the
 *     Z-function. Summing z — with z[0] = n — is the answer in linear time."
 *
 *  EDGE CASES   all same characters -> n(n+1)/2; long sums -> long.
 * ============================================================================
 */

import java.util.*;

public class H01_SumOfScores {

    static long brute(String s) { long sum = 0; int n = s.length(); for (int i = 0; i < n; i++) { int k = 0; while (i + k < n && s.charAt(k) == s.charAt(i + k)) k++; sum += k; } return sum; }

    static long sumScores(String s) {
        int n = s.length(); int[] z = new int[n]; long sum = n;
        for (int i = 1, l = 0, r = 0; i < n; i++) {
            if (i < r) z[i] = Math.min(r - i, z[i - l]);
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
            if (i + z[i] > r) { l = i; r = i + z[i]; }
            sum += z[i];
        }
        return sum;
    }

    public static void main(String[] args) {
        check("example 1", 9L, sumScores("babab"));
        check("example 2", 14L, sumScores("azbazbzaz"));
        Random r = new Random(606);
        for (int t = 0; t < 500; t++) { String s = randString(r, 1 + r.nextInt(20), "ab"); same("random", brute(s), sumScores(s)); }
        check("10^5 a's", 100000L * 100001 / 2, sumScores("a".repeat(100000)));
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
