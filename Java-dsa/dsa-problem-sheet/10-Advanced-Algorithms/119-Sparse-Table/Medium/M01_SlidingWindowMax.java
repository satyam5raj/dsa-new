/*
 * ============================================================================
 *  MEDIUM 01 : SLIDING WINDOW MAXIMUM  (revisited with a sparse table)   LeetCode #239
 *  https://leetcode.com/problems/sliding-window-maximum/
 *  Stage 10 · Pattern 119 · Sparse Table
 *  Run:  java M01_SlidingWindowMax.java
 *  Full write-up (brute, heap, monotonic deque): 02-Core-Data-Structures/19-Monotonic-Queue/Easy/E01_SlidingWindowMaximum.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Every window is a static range-max query, so a sparse table answers each in O(1) after O(n log n)
 *    preprocessing. The monotonic deque is still better here (O(n), O(k) space) because windows slide by
 *    one — but the sparse table also handles ARBITRARY ranges, which the deque can't.
 *      [1,3,-1,-3,5,3,6,7], k 3 -> [3,3,5,5,6,7]      [1], k 1 -> [1]
 *
 *  APPROACH 1 · SCAN EACH WINDOW                         Time O(n · k)
 *  APPROACH 2 · SPARSE TABLE RANGE MAX                   Time O(n log n)
 *  APPROACH 3 · MONOTONIC DEQUE (best for sliding windows)   Time O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "With a sparse table each window's max is two lookups. For a window that only slides, the deque does it
 *     in linear time, so I'd mention both and pick the deque."
 * ============================================================================
 */

import java.util.*;

public class M01_SlidingWindowMax {

    static int[] brute(int[] a, int k) { int[] out = new int[a.length - k + 1]; for (int i = 0; i + k <= a.length; i++) { int m = Integer.MIN_VALUE; for (int j = i; j < i + k; j++) m = Math.max(m, a[j]); out[i] = m; } return out; }

    static int[] sparse(int[] a, int k) {
        int n = a.length, K = 32 - Integer.numberOfLeadingZeros(n); int[][] st = new int[K][]; st[0] = a.clone();
        for (int j = 1; j < K; j++) { st[j] = new int[n - (1 << j) + 1]; for (int i = 0; i + (1 << j) <= n; i++) st[j][i] = Math.max(st[j - 1][i], st[j - 1][i + (1 << (j - 1))]); }
        int p = 31 - Integer.numberOfLeadingZeros(k); int[] out = new int[n - k + 1];
        for (int i = 0; i + k <= n; i++) out[i] = Math.max(st[p][i], st[p][i + k - (1 << p)]);
        return out;
    }

    static int[] maxSlidingWindow(int[] nums, int k) {
        Deque<Integer> dq = new ArrayDeque<>(); int[] out = new int[nums.length - k + 1];
        for (int i = 0; i < nums.length; i++) {
            while (!dq.isEmpty() && nums[dq.peekLast()] <= nums[i]) dq.pollLast();
            dq.addLast(i);
            if (dq.peekFirst() <= i - k) dq.pollFirst();
            if (i >= k - 1) out[i - k + 1] = nums[dq.peekFirst()];
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", "[3, 3, 5, 5, 6, 7]", Arrays.toString(sparse(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3)));
        check("example 2", "[1]", Arrays.toString(sparse(new int[]{1}, 1)));
        Random r = new Random(630);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(25), -20, 20); int k = 1 + r.nextInt(a.length); String want = Arrays.toString(brute(a, k)); same("sparse", want, Arrays.toString(sparse(a, k))); same("deque", want, Arrays.toString(maxSlidingWindow(a, k))); }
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
