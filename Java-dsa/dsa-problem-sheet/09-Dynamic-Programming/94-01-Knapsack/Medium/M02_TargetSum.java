/*
 * ============================================================================
 *  MEDIUM 02 : TARGET SUM                                     LeetCode #494
 *  https://leetcode.com/problems/target-sum/
 *  Stage 9 · Pattern 94 · 0/1 Knapsack
 *  Run:  java M02_TargetSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Put '+' or '−' before each number (n <= 20, Σ <= 1000). Count expressions that evaluate to target.
 *      [1,1,1,1,1], 3 -> 5        [1], 1 -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Let P = sum of the '+' numbers, N = sum of the '−' numbers. P − N = target and P + N = S
 *        -> P = (S + target) / 2.
 *    So: count SUBSETS with sum P (counting 0/1 knapsack). Impossible if S + target is odd or |target| > S.
 *        ways[c] += ways[c − x]   for c downward,   ways[0] = 1   (zeros double the count automatically)
 *
 *  APPROACH 1 · TRY ALL 2^n SIGN CHOICES                 Time O(2^n)
 *  APPROACH 2 · MEMO ON (i, running sum)                 Time O(n · S)  (offset sums by S)
 *  APPROACH 3 · COUNT SUBSETS WITH SUM (S+target)/2 (best)   Time O(n · S)  Space O(S)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The plus-numbers minus the minus-numbers is target and together they sum to S, so the plus-group
 *     must sum to (S + target)/2. That's counting subsets with a given sum — a 0/1 knapsack where I add
 *     ways instead of taking a max."
 *
 *  EDGE CASES   zeros (each doubles the count); parity; target negative.
 * ============================================================================
 */

import java.util.*;

public class M02_TargetSum {

    static int brute(int[] a, int i, int sum, int target) { return i == a.length ? (sum == target ? 1 : 0) : brute(a, i + 1, sum + a[i], target) + brute(a, i + 1, sum - a[i], target); }

    static int memo(int[] a, int target) { int S = Arrays.stream(a).sum(); Integer[][] m = new Integer[a.length][2 * S + 1]; return go(a, 0, 0, target, S, m); }
    private static int go(int[] a, int i, int sum, int target, int S, Integer[][] m) {
        if (i == a.length) return sum == target ? 1 : 0;
        if (m[i][sum + S] != null) return m[i][sum + S];
        return m[i][sum + S] = go(a, i + 1, sum + a[i], target, S, m) + go(a, i + 1, sum - a[i], target, S, m);
    }

    static int findTargetSumWays(int[] nums, int target) {
        int S = 0; for (int x : nums) S += x;
        if (Math.abs(target) > S || (S + target) % 2 != 0) return 0;
        int P = (S + target) / 2; int[] ways = new int[P + 1]; ways[0] = 1;
        for (int x : nums) for (int c = P; c >= x; c--) ways[c] += ways[c - x];
        return ways[P];
    }

    public static void main(String[] args) {
        check("example 1", 5, findTargetSumWays(new int[]{1, 1, 1, 1, 1}, 3));
        check("example 2", 1, findTargetSumWays(new int[]{1}, 1));
        Random r = new Random(448);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 6); int target = r.nextInt(21) - 10;
            int want = brute(a, 0, 0, target);
            same("memo", want, memo(a, target)); same("subset count", want, findTargetSumWays(a, target));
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
