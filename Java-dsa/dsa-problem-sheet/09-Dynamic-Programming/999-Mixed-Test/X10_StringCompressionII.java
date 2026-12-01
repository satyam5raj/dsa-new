/*
 * ============================================================================
 *  MIXED 10 : STRING COMPRESSION II                           LeetCode #1531
 *  https://leetcode.com/problems/string-compression-ii/
 *  Stage 9 · Mixed Test   ->  PATTERN: string DP with deletions (keep a run of one character)
 *  Run:  java X10_StringCompressionII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Run-length encoding: "aabccc" -> "a2bc3" (runs of length 1 have no number). Delete at most k characters
 *    (|s| <= 100) to minimise the encoded length.
 *      "aaabcccd", k 2 -> 4 (delete b and d: "aaaccc" -> "a3c3")
 *      "aabbaa", k 2 -> 2 ("aaaa" -> "a4")      "aaaaaaaaaaa", k 0 -> 3 ("a11")
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Deletions + a length that depends on RUNS -> dp(i, k) = best encoded length of s[i..] with k deletions
 *    left. Choices at i:
 *      1. delete s[i]:                     dp(i+1, k−1)
 *      2. make s[i] the START of a run: scan j from i, keep every char equal to s[i], DELETE the others
 *         (cost: number of different chars seen so far); after keeping `same` copies the run costs
 *         len(same) = 1 / 2 / 3 / 4 for 1 / 2–9 / 10–99 / 100; continue with dp(j+1, k − deleted).
 *
 *  APPROACH 1 · TRY EVERY SET OF <= k DELETIONS          Time O(C(n, <=k) · n)
 *  APPROACH 2 · dp(i, k) WITH "KEEP ONE CHAR'S RUN" (pattern)   Time O(n^2 · k)  Space O(n · k)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "At position i I either delete it, or decide it starts a run: I walk right keeping only that letter and
 *     paying deletions for everything else in between, and at every possible end of the run I recurse.
 *     The run's encoded length depends only on how many copies I kept."
 *
 *  EDGE CASES   k >= n -> 0; run lengths crossing 9 and 99 (encoded length jumps).
 * ============================================================================
 */

import java.util.*;

public class X10_StringCompressionII {

    static int encodedLen(String s) {
        int len = 0;
        for (int i = 0; i < s.length(); ) { int j = i; while (j < s.length() && s.charAt(j) == s.charAt(i)) j++; int run = j - i; len += 1 + (run == 1 ? 0 : String.valueOf(run).length()); i = j; }
        return len;
    }
    static int brute(String s, int k) {
        int n = s.length(), best = Integer.MAX_VALUE;
        for (int m = 0; m < 1 << n; m++) { if (Integer.bitCount(m) > k) continue; StringBuilder sb = new StringBuilder(); for (int i = 0; i < n; i++) if ((m >> i & 1) == 0) sb.append(s.charAt(i)); best = Math.min(best, encodedLen(sb.toString())); }
        return best;
    }

    static int getLengthOfOptimalCompression(String s, int k) { return dp(s, 0, k, new Integer[s.length() + 1][k + 1]); }
    private static int dp(String s, int i, int k, Integer[][] memo) {
        if (k < 0) return 1000;
        if (s.length() - i <= k) return 0;                                   // delete everything left
        if (memo[i][k] != null) return memo[i][k];
        int best = dp(s, i + 1, k - 1, memo);                                // delete s[i]
        int same = 0, diff = 0;
        for (int j = i; j < s.length() && diff <= k; j++) {
            if (s.charAt(j) == s.charAt(i)) same++; else diff++;
            if (diff <= k) best = Math.min(best, runLen(same) + dp(s, j + 1, k - diff, memo));
        }
        return memo[i][k] = best;
    }
    private static int runLen(int c) { return c == 1 ? 1 : c < 10 ? 2 : c < 100 ? 3 : 4; }

    public static void main(String[] args) {
        check("example 1", 4, getLengthOfOptimalCompression("aaabcccd", 2));
        check("example 2", 2, getLengthOfOptimalCompression("aabbaa", 2));
        check("example 3", 3, getLengthOfOptimalCompression("aaaaaaaaaaa", 0));
        Random r = new Random(556);
        for (int t = 0; t < 300; t++) { String s = randString(r, 1 + r.nextInt(12), "aab"); int k = r.nextInt(4); same("random", brute(s, k), getLengthOfOptimalCompression(s, k)); }
        check("100 chars (fast)", true, getLengthOfOptimalCompression("ab".repeat(50), 50) >= 0);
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
