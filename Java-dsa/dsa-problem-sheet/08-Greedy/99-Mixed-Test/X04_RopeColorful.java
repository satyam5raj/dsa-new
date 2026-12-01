/*
 * ============================================================================
 *  MIXED 04 : MINIMUM TIME TO MAKE ROPE COLORFUL              LeetCode #1578
 *  https://leetcode.com/problems/minimum-time-to-make-rope-colorful/
 *  Stage 8 · Mixed Test   ->  PATTERN: greedy over groups
 *  Run:  java X04_RopeColorful.java
 * ============================================================================
 *
 *  PROBLEM
 *    Balloons in a row with colors; removing balloon i costs neededTime[i]. Minimum total time so that no
 *    two ADJACENT remaining balloons share a color.
 *      "abaac", [1,2,3,4,5] -> 3      "abc", [1,2,3] -> 0      "aabaa", [1,2,3,4,1] -> 2
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Removing balloons never makes two different runs touch with the same color (runs are maximal, so
 *    neighbouring runs have different colors). Each run is independent: keep exactly one balloon — the
 *    most expensive — and pay for the rest: cost(run) = sum − max.
 *
 *  APPROACH 1 · TRY EVERY SUBSET TO REMOVE               Time O(2^n · n)
 *  APPROACH 2 · PER RUN: SUM − MAX (pattern)             Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Within a run of equal colors exactly one balloon can stay, so I keep the one that's most expensive
 *     to remove. Runs don't affect each other, so the answer is the sum over runs of (total − max), done
 *     in one pass."
 *
 *  EDGE CASES   all one color -> sum − max; already colorful -> 0.
 * ============================================================================
 */

import java.util.*;

public class X04_RopeColorful {

    static int brute(String c, int[] t) {
        int n = c.length(), best = Integer.MAX_VALUE;
        for (int m = 0; m < 1 << n; m++) {                         // m = removed set
            int cost = 0; char prev = 0; boolean ok = true;
            for (int i = 0; i < n; i++) { if ((m >> i & 1) == 1) { cost += t[i]; continue; } if (c.charAt(i) == prev) { ok = false; break; } prev = c.charAt(i); }
            if (ok) best = Math.min(best, cost);
        }
        return best;
    }

    static int minCost(String colors, int[] neededTime) {
        int cost = 0, runMax = 0;
        for (int i = 0; i < colors.length(); i++) {
            if (i > 0 && colors.charAt(i) != colors.charAt(i - 1)) runMax = 0;   // new run
            cost += Math.min(runMax, neededTime[i]);                           // the cheaper of the two goes
            runMax = Math.max(runMax, neededTime[i]);
        }
        return cost;
    }

    public static void main(String[] args) {
        check("example 1", 3, minCost("abaac", new int[]{1, 2, 3, 4, 5}));
        check("example 2", 0, minCost("abc", new int[]{1, 2, 3}));
        check("example 3", 2, minCost("aabaa", new int[]{1, 2, 3, 4, 1}));
        Random r = new Random(416);
        for (int t = 0; t < 400; t++) { String s = randString(r, 1 + r.nextInt(10), "aab"); int[] a = randArray(r, s.length(), 1, 10); same("random", brute(s, a), minCost(s, a)); }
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
