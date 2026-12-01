/*
 * ============================================================================
 *  HARD 05 : COUNTING NUMBERS                                 CSES 2220
 *  https://cses.fi/problemset/task/2220
 *  Stage 9 · Pattern 106 · Digit DP
 *  Run:  java H05_CountingNumbers.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Count integers in [a, b] (0 <= a <= b <= 10^18) in which no two ADJACENT digits are equal.
 *      a 123, b 321 -> 171
 *
 *  HOW TO THINK ABOUT IT
 *    count(N) for [0, N]: digit DP f(pos, tight, started, prevDigit). A digit equal to prev is forbidden
 *    once started (leading zeros don't count: "0012" is the number 12). Answer = count(b) − count(a − 1)
 *    (with count(−1) = 0). 19 digits × 10 prev × 10 choices — tiny.
 *
 *  APPROACH 1 · LOOP OVER THE RANGE                      Time O((b − a) · digits)
 *  APPROACH 2 · DIGIT DP ON (pos, prev) (best)           Time O(19 · 10 · 10)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Build numbers from the top digit, remembering the previous digit so I never repeat it, a tight flag
 *     for the bound, and a started flag so leading zeros aren't treated as digits."
 *
 *  EDGE CASES   a = 0 (0 itself counts); b = 10^18; single-digit numbers always count.
 * ============================================================================
 */

import java.util.*;

public class H05_CountingNumbers {

    static long brute(long a, long b) { long c = 0; for (long x = a; x <= b; x++) { String s = Long.toString(x); boolean ok = true; for (int i = 1; i < s.length(); i++) if (s.charAt(i) == s.charAt(i - 1)) ok = false; if (ok) c++; } return c; }

    static long count(long N) {
        if (N < 0) return 0;
        String s = Long.toString(N); Long[][] memo = new Long[s.length()][11];
        return f(s, 0, true, false, 10, memo);
    }
    private static long f(String N, int pos, boolean tight, boolean started, int prev, Long[][] memo) {
        if (pos == N.length()) return 1;                                   // includes the number 0 (never started)
        if (!tight && started && memo[pos][prev] != null) return memo[pos][prev];
        int hi = tight ? N.charAt(pos) - '0' : 9; long res = 0;
        for (int d = 0; d <= hi; d++) {
            if (started && d == prev) continue;
            boolean ns = started || d != 0;
            res += f(N, pos + 1, tight && d == hi, ns, ns ? d : 10, memo);
        }
        if (!tight && started) memo[pos][prev] = res;
        return res;
    }

    static long countingNumbers(long a, long b) { return count(b) - count(a - 1); }

    public static void main(String[] args) {
        check("CSES sample", 171L, countingNumbers(123, 321));
        check("[0, 0]", 1L, countingNumbers(0, 0));
        Random r = new Random(537);
        for (int t = 0; t < 300; t++) { long a = r.nextInt(5000), b = a + r.nextInt(5000); same("random", brute(a, b), countingNumbers(a, b)); }
        check("[0, 10^18] (fast)", true, countingNumbers(0, 1_000_000_000_000_000_000L) > 0);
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
