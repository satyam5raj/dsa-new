/*
 * ============================================================================
 *  MEDIUM 04 : MAXIMUM ALTERNATING SUBSEQUENCE SUM            LeetCode #1911
 *  https://leetcode.com/problems/maximum-alternating-subsequence-sum/
 *  Stage 9 · Pattern 104 · State Machine DP
 *  Run:  java M04_MaxAlternatingSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Alternating sum of a sequence = a0 − a1 + a2 − a3 + ... Choose a subsequence (keep order) with the
 *    maximum alternating sum. n <= 10^5.
 *      [4,2,5,3] -> 7 (4 − 2 + 5)      [5,6,7,8] -> 8      [6,2,1,2,4,5] -> 10 (6 − 1 + 5)
 *
 *  HOW TO THINK ABOUT IT
 *    Two states: the next chosen element will be ADDED (even count so far) or SUBTRACTED (odd).
 *        even = max(even, odd − x)    (x taken as a minus: we had an odd-length subsequence)
 *        odd  = max(odd, even + x)    (x taken as a plus)
 *    It's Stock II in disguise: '+' = sell, '−' = buy, starting by "selling" for free.
 *    Closed form: first element + Σ max(0, a[i] − a[i−1]).
 *
 *  APPROACH 1 · ALL SUBSEQUENCES                         Time O(2^n · n)
 *  APPROACH 2 · EVEN/ODD STATE MACHINE                   Time O(n)  Space O(1)
 *  APPROACH 3 · a[0] + SUM OF RISES                      Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I track the best sum where the last chosen element was added, and where it was subtracted. Each
 *     element can extend either one, flipping the sign. It's the stock-trading machine with the first
 *     purchase free."
 *
 *  EDGE CASES   single element; long increasing run (just take the max).
 * ============================================================================
 */

import java.util.*;

public class M04_MaxAlternatingSum {

    static long brute(int[] a) {
        long best = 0;
        for (int m = 1; m < 1 << a.length; m++) { long s = 0; int k = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s += (k++ % 2 == 0) ? a[i] : -a[i]; best = Math.max(best, s); }
        return best;
    }

    static long maxAlternatingSum(int[] nums) {
        long plus = 0, minus = 0;                       // best ending with a '+' term, best ending with a '−' term (or empty)
        for (int x : nums) { long p = plus; plus = Math.max(plus, minus + x); minus = Math.max(minus, p - x); }
        return plus;
    }

    static long rises(int[] a) { long s = a[0]; for (int i = 1; i < a.length; i++) s += Math.max(0, a[i] - a[i - 1]); return s; }

    public static void main(String[] args) {
        check("example 1", 7L, maxAlternatingSum(new int[]{4, 2, 5, 3}));
        check("example 2", 8L, maxAlternatingSum(new int[]{5, 6, 7, 8}));
        check("example 3", 10L, maxAlternatingSum(new int[]{6, 2, 1, 2, 4, 5}));
        Random r = new Random(519);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 1, 20); long want = brute(a); same("machine", want, maxAlternatingSum(a)); same("rises", want, rises(a)); }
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
