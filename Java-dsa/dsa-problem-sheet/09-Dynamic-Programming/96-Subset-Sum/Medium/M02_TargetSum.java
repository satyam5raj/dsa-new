/*
 * ============================================================================
 *  MEDIUM 02 : TARGET SUM  (revisited: dp over signed sums)   LeetCode #494
 *  https://leetcode.com/problems/target-sum/
 *  Stage 9 · Pattern 96 · Subset Sum
 *  Run:  java M02_TargetSum.java
 *  Full write-up (brute, memo, subset-count reduction): 09-Dynamic-Programming/94-01-Knapsack/Medium/M02_TargetSum.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Without the algebra trick, it's still a "reachable sums" DP — just over SIGNED sums in [−S, S].
 *    Shift by S so index = sum + S:
 *        next[s + x] += cur[s],  next[s − x] += cur[s]
 *    Same O(n·S) as the subset-count reduction, but it works directly from the problem statement —
 *    the safer thing to code first if you don't spot P = (S + target)/2 in the interview.
 *      [1,1,1,1,1], 3 -> 5      [1], 1 -> 1
 *
 *  APPROACH 1 · ALL 2^n SIGN CHOICES                     Time O(2^n)
 *  APPROACH 2 · COUNTS OVER SIGNED SUMS (offset by S)    Time O(n · S)  Space O(S)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "I keep, for every possible running total, how many sign choices produce it. Each number moves every
 *     total up or down by its value. Totals range over [−S, S], so I offset the index by S."
 * ============================================================================
 */

import java.util.*;

public class M02_TargetSum {

    static int brute(int[] a, int i, int sum, int target) { return i == a.length ? (sum == target ? 1 : 0) : brute(a, i + 1, sum + a[i], target) + brute(a, i + 1, sum - a[i], target); }

    static int findTargetSumWays(int[] nums, int target) {
        int S = 0; for (int x : nums) S += x;
        if (Math.abs(target) > S) return 0;
        int[] cur = new int[2 * S + 1]; cur[S] = 1;                       // sum 0
        for (int x : nums) {
            int[] next = new int[2 * S + 1];
            for (int s = 0; s <= 2 * S; s++) if (cur[s] != 0) { next[s + x] += cur[s]; next[s - x] += cur[s]; }
            cur = next;
        }
        return cur[target + S];
    }

    public static void main(String[] args) {
        check("example 1", 5, findTargetSumWays(new int[]{1, 1, 1, 1, 1}, 3));
        check("example 2", 1, findTargetSumWays(new int[]{1}, 1));
        Random r = new Random(460);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 0, 6); int target = r.nextInt(21) - 10; same("random", brute(a, 0, 0, target), findTargetSumWays(a, target)); }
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
