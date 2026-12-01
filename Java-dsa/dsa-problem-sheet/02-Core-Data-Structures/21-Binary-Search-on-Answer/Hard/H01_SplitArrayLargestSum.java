/*
 * ============================================================================
 *  HARD 01 : SPLIT ARRAY LARGEST SUM                          LeetCode #410
 *  https://leetcode.com/problems/split-array-largest-sum/
 *  Stage 2 · Pattern 21 · Binary Search on Answer
 *  Run:  java H01_SplitArrayLargestSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Split nums (non-negative) into k non-empty CONTIGUOUS parts to minimise the
 *    largest part sum.
 *      [7,2,5,10,8], k=2 -> 18   ([7,2,5] | [10,8])
 *
 *  HOW TO THINK ABOUT IT
 *    "Minimise the maximum" -> guess the answer S and ask: can we cut into <= k
 *    parts with every part <= S? Greedy: extend the current part until adding the
 *    next number would exceed S, then cut. Bigger S needs fewer parts -> monotone.
 *    Range: [max(nums), sum(nums)].
 *
 *      S = 18:  [7 2 5] (14) | [10 8] (18)    -> 2 parts ✓
 *      S = 17:  [7 2 5] | [10] | [8]          -> 3 parts ✗      answer 18
 *
 *    (Using <= k parts is fine: any part with 2+ elements can be split further
 *     without increasing the maximum, as long as there are >= k elements.)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try every placement of k-1 cuts -> O(C(n-1, k-1)).
 *    2. DP: dp[j][i] = best for the first i numbers in j parts
 *           = min over p of max(dp[j-1][p], sum(p..i-1)) -> O(k · n^2).
 *    3. Binary search on S + greedy -> O(n log sum).
 *
 *  APPROACH 1 · BRUTE FORCE — all cut positions           Time exponential
 *  APPROACH 2 · DYNAMIC PROGRAMMING                       Time O(k · n^2)   Space O(k · n)
 *  APPROACH 3 · BINARY SEARCH ON THE ANSWER (best)        Time O(n log sum) Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Checking one candidate S is a greedy O(n) pass, and the yes/no answers are
 *    monotone in S, so the DP's search over all cut positions isn't needed.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every way to place k−1 cuts: combinatorial."
 *    DP:    "dp[j][i] is the minimal largest sum for the first i numbers in j parts; try each
 *            position of the last cut. O(k·n²)."
 *    Binary:"Guess the largest allowed sum S. Greedily pack numbers into the current part and
 *            cut when the next one would overflow; if it needs at most k parts, S is
 *            achievable. Binary search the smallest achievable S in [max, sum]. O(n log sum)."
 *
 *  EDGE CASES   k = 1 (sum); k = n (max); zeros in nums.
 * ============================================================================
 */

import java.util.*;

public class H01_SplitArrayLargestSum {

    static int splitBrute(int[] a, int k) { return cuts(a, 0, k); }
    private static int cuts(int[] a, int start, int parts) {
        if (parts == 1) { int s = 0; for (int i = start; i < a.length; i++) s += a[i]; return s; }
        int best = Integer.MAX_VALUE, s = 0;
        for (int end = start; end <= a.length - parts; end++) {     // first part = a[start..end]
            s += a[end];
            best = Math.min(best, Math.max(s, cuts(a, end + 1, parts - 1)));
        }
        return best;
    }

    static int splitDP(int[] a, int k) {
        int n = a.length;
        long[] pre = new long[n + 1];
        for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + a[i];
        long[][] dp = new long[k + 1][n + 1];
        for (long[] row : dp) Arrays.fill(row, Long.MAX_VALUE);
        dp[0][0] = 0;
        for (int j = 1; j <= k; j++)
            for (int i = 1; i <= n; i++)
                for (int p = j - 1; p < i; p++)
                    if (dp[j - 1][p] != Long.MAX_VALUE) dp[j][i] = Math.min(dp[j][i], Math.max(dp[j - 1][p], pre[i] - pre[p]));
        return (int) dp[k][n];
    }

    static boolean fits(int[] a, int k, long S) {
        int parts = 1;
        long cur = 0;
        for (int x : a) {
            if (cur + x > S) { parts++; cur = 0; }
            cur += x;
        }
        return parts <= k;
    }

    static int splitArray(int[] a, int k) {
        long lo = Arrays.stream(a).max().getAsInt(), hi = Arrays.stream(a).asLongStream().sum();
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (fits(a, k, mid)) hi = mid; else lo = mid + 1;
        }
        return (int) lo;
    }

    public static void main(String[] args) {
        check("[7,2,5,10,8] k=2", 18, splitArray(new int[]{7, 2, 5, 10, 8}, 2));
        check("[1,2,3,4,5] k=2", 9, splitArray(new int[]{1, 2, 3, 4, 5}, 2));
        check("[1,4,4] k=3", 4, splitArray(new int[]{1, 4, 4}, 3));
        Random r = new Random(8);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(8), 0, 10);
            int k = 1 + r.nextInt(a.length);
            int want = splitBrute(a, k);
            same("dp", want, splitDP(a, k));
            same("binary " + Arrays.toString(a) + " k=" + k, want, splitArray(a, k));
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
