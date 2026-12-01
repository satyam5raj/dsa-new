/*
 * ============================================================================
 *  HARD 03 : CONSTRAINED SUBSEQUENCE SUM                      LeetCode #1425
 *  https://leetcode.com/problems/constrained-subsequence-sum/
 *  Stage 2 · Pattern 19 · Monotonic Queue
 *  Run:  java H03_ConstrainedSubsequenceSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Choose a non-empty subsequence where consecutive chosen indexes differ by at
 *    most k. Maximise its sum.
 *      [10,2,-10,5,20], k=2 -> 37  (10, 2, 5, 20)      [-1,-2,-3], k=1 -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    dp[i] = best sum of a valid subsequence ENDING at i
 *          = nums[i] + max(0, dp[i-k .. i-1])      (0 = start fresh at i)
 *    The inner max is a sliding window maximum over dp -> monotonic deque.
 *
 *      nums  10   2  -10   5  20      k = 2
 *      dp    10  12    2  17  37      dp[4] = 20 + max(dp[2], dp[3]) = 20 + 17
 *
 *    Small trick: only push dp[i] if it's positive (a negative predecessor is never
 *    useful because we can start fresh with 0).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Recurrence with a loop over the last k -> O(n·k).
 *    2. Notice the "max of the last k dp values" -> deque -> O(n).
 *    (Same structure as Jump Game VI, plus the "start fresh" option.)
 *
 *  APPROACH 1 · BRUTE FORCE — DP scanning the last k      Time O(n·k)  Space O(n)
 *  APPROACH 2 · DP + MONOTONIC DEQUE (best)               Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each dp needs a window maximum; the deque supplies it in O(1) amortized.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DP:    "dp[i] is nums[i] plus the best dp among the previous k positions, or nothing if
 *            they're all negative. The answer is max dp. Scanning k each time is O(n·k)."
 *    Deque: "Keep a deque of indexes with decreasing dp. Drop the front when it's more than
 *            k behind, use it (if positive) for dp[i], then pop smaller dp values from the
 *            back and push i. O(n)."
 *
 *  EDGE CASES   all negative -> the largest single element; k >= n.
 * ============================================================================
 */

import java.util.*;

public class H03_ConstrainedSubsequenceSum {

    static int constrainedBrute(int[] a, int k) {
        int n = a.length, best = Integer.MIN_VALUE;
        int[] dp = new int[n];
        for (int i = 0; i < n; i++) {
            int prev = 0;
            for (int j = Math.max(0, i - k); j < i; j++) prev = Math.max(prev, dp[j]);
            dp[i] = a[i] + prev;
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    static int constrainedSubsetSum(int[] a, int k) {
        int n = a.length, best = Integer.MIN_VALUE;
        int[] dp = new int[n];
        Deque<Integer> dq = new ArrayDeque<>();              // indexes, dp decreasing
        for (int i = 0; i < n; i++) {
            if (!dq.isEmpty() && dq.peekFirst() < i - k) dq.pollFirst();
            dp[i] = a[i] + (dq.isEmpty() ? 0 : Math.max(0, dp[dq.peekFirst()]));
            best = Math.max(best, dp[i]);
            while (!dq.isEmpty() && dp[dq.peekLast()] <= dp[i]) dq.pollLast();
            dq.offerLast(i);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[10,2,-10,5,20] k=2", 37, constrainedSubsetSum(new int[]{10, 2, -10, 5, 20}, 2));
        check("[-1,-2,-3] k=1", -1, constrainedSubsetSum(new int[]{-1, -2, -3}, 1));
        check("[10,-2,-10,-5,20] k=2", 23, constrainedSubsetSum(new int[]{10, -2, -10, -5, 20}, 2));
        Random r = new Random(7);
        for (int t = 0; t < 600; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), -9, 9);
            int k = 1 + r.nextInt(5);
            same(Arrays.toString(a) + " k=" + k, constrainedBrute(a, k), constrainedSubsetSum(a, k));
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
