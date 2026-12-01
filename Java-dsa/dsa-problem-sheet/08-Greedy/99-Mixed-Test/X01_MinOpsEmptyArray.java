/*
 * ============================================================================
 *  MIXED 01 : MINIMUM NUMBER OF OPERATIONS TO MAKE ARRAY EMPTY   LeetCode #2870
 *  https://leetcode.com/problems/minimum-number-of-operations-to-make-array-empty/
 *  Stage 8 · Mixed Test   ->  PATTERN: frequency counting + greedy
 *  Run:  java X01_MinOpsEmptyArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    One operation deletes 2 or 3 EQUAL elements. Minimum operations to empty the array, or -1.
 *      [2,3,3,2,2,4,2,3,4] -> 4        [2,1,2,2,3,3] -> -1
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Operations only ever touch equal values -> each value is an independent subproblem on its COUNT f.
 *    Minimise the number of 2s and 3s summing to f: use as many 3s as possible -> ceil(f / 3); f == 1 is
 *    impossible. (f % 3 == 1 -> trade one 3 for two 2s; f % 3 == 2 -> one extra 2: both give ceil.)
 *
 *  APPROACH 1 · COUNT + DP PER COUNT (dp[f] = 1 + min(dp[f−2], dp[f−3]))   Time O(n)
 *  APPROACH 2 · COUNT + ceil(f / 3) (pattern)                              Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Values don't interact, so I count them. For a count f I want the fewest parts of size 2 or 3: greedy
 *     on 3s, fixing a remainder of 1 by using two 2s instead of a 3 — which is just ceil(f/3). Count 1 means
 *     it's impossible."
 *
 *  EDGE CASES   any value appearing once -> -1.
 * ============================================================================
 */

import java.util.*;

public class X01_MinOpsEmptyArray {

    static int viaDP(int[] nums) {
        Map<Integer, Integer> cnt = new HashMap<>(); for (int x : nums) cnt.merge(x, 1, Integer::sum);
        int max = Collections.max(cnt.values()), INF = 1 << 29; int[] dp = new int[max + 1];
        for (int f = 1; f <= max; f++) { dp[f] = INF; if (f >= 2) dp[f] = Math.min(dp[f], dp[f - 2] + 1); if (f >= 3) dp[f] = Math.min(dp[f], dp[f - 3] + 1); }
        int ops = 0; for (int f : cnt.values()) { if (dp[f] >= INF) return -1; ops += dp[f]; } return ops;
    }

    static int minOperations(int[] nums) {
        Map<Integer, Integer> cnt = new HashMap<>();
        for (int x : nums) cnt.merge(x, 1, Integer::sum);
        int ops = 0;
        for (int f : cnt.values()) { if (f == 1) return -1; ops += (f + 2) / 3; }
        return ops;
    }

    public static void main(String[] args) {
        check("example 1", 4, minOperations(new int[]{2, 3, 3, 2, 2, 4, 2, 3, 4}));
        check("example 2", -1, minOperations(new int[]{2, 1, 2, 2, 3, 3}));
        Random r = new Random(413);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 2 + r.nextInt(20), 1, 4); same("random", viaDP(a), minOperations(a)); }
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
