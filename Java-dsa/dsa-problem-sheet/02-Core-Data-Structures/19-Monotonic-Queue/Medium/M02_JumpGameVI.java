/*
 * ============================================================================
 *  MEDIUM 02 : JUMP GAME VI                                   LeetCode #1696
 *  https://leetcode.com/problems/jump-game-vi/
 *  Stage 2 · Pattern 19 · Monotonic Queue
 *  Run:  java M02_JumpGameVI.java
 * ============================================================================
 *
 *  PROBLEM
 *    Start at index 0; each move jumps forward 1..k steps. Score = sum of the
 *    values you land on (including first and last). Maximise the score at n-1.
 *      [1,-1,-2,4,-7,3], k=2 -> 7   (1 -> -1 -> 4 -> 3)
 *
 *  HOW TO THINK ABOUT IT
 *    dp[i] = best score ending at i = nums[i] + max(dp[i-k .. i-1]).
 *    That inner max is a SLIDING WINDOW MAXIMUM over the dp array itself:
 *
 *      i      0   1   2   3   4   5
 *      nums   1  -1  -2   4  -7   3        k = 2
 *      dp     1   0  -1   4  -3   7        dp[5] = 3 + max(dp[3], dp[4]) = 3 + 4
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Recursion / DP with a loop over the last k -> O(n·k): too slow (1e5 × 1e5).
 *    2. Max-heap of (dp, index) with lazy deletion -> O(n log n).
 *    3. Monotonic deque over dp -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — DP scanning the last k      Time O(n·k)      Space O(n)
 *  APPROACH 2 · DP + MAX-HEAP                             Time O(n log n)  Space O(n)
 *  APPROACH 3 · DP + MONOTONIC DEQUE (best)               Time O(n)        Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The DP transition is "max of the last k values", exactly what a monotonic
 *    deque answers in O(1) amortized.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DP:    "dp[i] = nums[i] + the best dp among the previous k indexes; scanning them is
 *            O(n·k)."
 *    Heap:  "Keep (dp, index) in a max-heap and discard tops that are more than k back."
 *    Deque: "A deque of indexes with decreasing dp values: the front is the best reachable
 *            predecessor. Drop it when it's more than k behind; drop worse dp values from
 *            the back before adding i. O(n)."
 *
 *  EDGE CASES   n = 1; k >= n; all negative values.
 * ============================================================================
 */

import java.util.*;

public class M02_JumpGameVI {

    static int maxResultBrute(int[] a, int k) {
        int n = a.length;
        int[] dp = new int[n];
        dp[0] = a[0];
        for (int i = 1; i < n; i++) {
            int best = Integer.MIN_VALUE;
            for (int j = Math.max(0, i - k); j < i; j++) best = Math.max(best, dp[j]);
            dp[i] = a[i] + best;
        }
        return dp[n - 1];
    }

    static int maxResultHeap(int[] a, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> Integer.compare(y[0], x[0]));
        pq.offer(new int[]{a[0], 0});
        int last = a[0];
        for (int i = 1; i < a.length; i++) {
            while (pq.peek()[1] < i - k) pq.poll();
            last = a[i] + pq.peek()[0];
            pq.offer(new int[]{last, i});
        }
        return last;
    }

    static int maxResult(int[] a, int k) {
        int n = a.length;
        int[] dp = new int[n];
        Deque<Integer> dq = new ArrayDeque<>();             // indexes, dp decreasing
        dp[0] = a[0];
        dq.offer(0);
        for (int i = 1; i < n; i++) {
            if (dq.peekFirst() < i - k) dq.pollFirst();    // too far back to jump from
            dp[i] = a[i] + dp[dq.peekFirst()];
            while (!dq.isEmpty() && dp[dq.peekLast()] <= dp[i]) dq.pollLast();
            dq.offerLast(i);
        }
        return dp[n - 1];
    }

    public static void main(String[] args) {
        check("[1,-1,-2,4,-7,3] k=2", 7, maxResult(new int[]{1, -1, -2, 4, -7, 3}, 2));
        check("[10,-5,-2,4,0,3] k=3", 17, maxResult(new int[]{10, -5, -2, 4, 0, 3}, 3));
        check("[1,-5,-20,4,-1,3,-6,-3] k=2", 0, maxResult(new int[]{1, -5, -20, 4, -1, 3, -6, -3}, 2));
        Random r = new Random(3);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), -9, 9);
            int k = 1 + r.nextInt(5);
            int want = maxResultBrute(a, k);
            same("heap", want, maxResultHeap(a, k));
            same("deque " + Arrays.toString(a) + " k=" + k, want, maxResult(a, k));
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
