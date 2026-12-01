/*
 * ============================================================================
 *  HARD 01 : SHORTEST SUBARRAY WITH SUM AT LEAST K            LeetCode #862
 *  https://leetcode.com/problems/shortest-subarray-with-sum-at-least-k/
 *  Stage 2 · Pattern 19 · Monotonic Queue
 *  Run:  java H01_ShortestSubarraySumAtLeastK.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums may contain NEGATIVE numbers. Return the length of the shortest non-empty
 *    subarray with sum >= k, or -1.
 *      [1], k=1 -> 1      [1,2], k=4 -> -1      [2,-1,2], k=3 -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    With negatives, the plain sliding window (LC 209) breaks. Use prefix sums P:
 *    we want the largest i < j with P[j] - P[i] >= k.
 *    Keep a deque of prefix indexes with INCREASING P:
 *      - front: while P[j] - P[front] >= k, record j - front and pop the front
 *        (a later j can only give a LONGER answer with that front).
 *      - back: while P[back] >= P[j], pop it (j is a better start: later AND smaller).
 *
 *      nums 2 -1 2     P = 0 2 1 3        k = 3
 *      j=1 P=2: deque [0]      -> 2-0 < 3;   push      [0,1]
 *      j=2 P=1: back P=2 >= 1 -> pop 1;      push      [0,2]
 *      j=3 P=3: 3-0 >= 3 -> length 3, pop 0; 3-1 < 3   [2,3]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all subarrays with running sums -> O(n^2).
 *    2. Explain why the two-pointer window fails (negatives break monotonicity).
 *    3. Prefix sums + monotonic deque -> O(n). Use long prefix sums.
 *
 *  APPROACH 1 · BRUTE FORCE — all subarrays               Time O(n^2)  Space O(1)
 *  APPROACH 2 · PREFIX SUMS + MONOTONIC DEQUE (best)      Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Starts that are both earlier AND have a bigger prefix are never optimal, so the
 *    deque keeps only useful starts in sorted order; each index enters and leaves once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check every subarray: O(n^2)."
 *    Best:  "I want the closest start i with P[i] <= P[j] − k. Starts with a bigger prefix
 *            than a later start are useless, so the deque keeps increasing prefixes. From the
 *            front I pop while the condition holds (recording lengths), since later ends
 *            can't do better with those starts. From the back I pop prefixes >= P[j]. O(n)."
 *
 *  EDGE CASES   all negative -> -1; a single element >= k; long overflow on prefix sums.
 * ============================================================================
 */

import java.util.*;

public class H01_ShortestSubarraySumAtLeastK {

    static int shortestBrute(int[] a, int k) {
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < a.length; i++) {
            long s = 0;
            for (int j = i; j < a.length; j++) if ((s += a[j]) >= k) { best = Math.min(best, j - i + 1); break; }
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    static int shortestSubarray(int[] a, int k) {
        int n = a.length;
        long[] P = new long[n + 1];
        for (int i = 0; i < n; i++) P[i + 1] = P[i] + a[i];
        Deque<Integer> dq = new ArrayDeque<>();              // prefix indexes, P increasing
        int best = Integer.MAX_VALUE;
        for (int j = 0; j <= n; j++) {
            while (!dq.isEmpty() && P[j] - P[dq.peekFirst()] >= k) best = Math.min(best, j - dq.pollFirst());
            while (!dq.isEmpty() && P[dq.peekLast()] >= P[j]) dq.pollLast();
            dq.offerLast(j);
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    public static void main(String[] args) {
        check("[1] k=1", 1, shortestSubarray(new int[]{1}, 1));
        check("[1,2] k=4", -1, shortestSubarray(new int[]{1, 2}, 4));
        check("[2,-1,2] k=3", 3, shortestSubarray(new int[]{2, -1, 2}, 3));
        check("[84,-37,32,40,95] k=167", 3, shortestSubarray(new int[]{84, -37, 32, 40, 95}, 167));
        Random r = new Random(5);
        for (int t = 0; t < 600; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), -6, 8);
            int k = 1 + r.nextInt(15);
            same(Arrays.toString(a) + " k=" + k, shortestBrute(a, k), shortestSubarray(a, k));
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
