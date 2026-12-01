/*
 * ============================================================================
 *  HARD 02 : ZERO ARRAY TRANSFORMATION II                     LeetCode #3356
 *  https://leetcode.com/problems/zero-array-transformation-ii/
 *  Stage 1 · Pattern 08 · Difference Array
 *  Run:  java H02_ZeroArrayTransformationII.java
 * ============================================================================
 *
 *  PROBLEM
 *    queries[i] = [l, r, val]: every index in [l, r] may be decreased by ANY
 *    amount from 0 to val (independently per index). Return the minimum k such
 *    that after processing the first k queries nums can be all zeros, else -1.
 *      nums = [2,0,2], queries [[0,2,1],[0,2,1],[1,1,3]] -> 2
 *      nums = [4,3,2,1], queries [[1,3,2],[0,2,1]] -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    Since each index can take "up to val", index i can reach 0 iff the TOTAL
 *    val of the chosen queries covering i is >= nums[i]. With k queries applied,
 *    that total per index is a difference-array range sum.
 *
 *    Feasibility is MONOTONE in k (more queries never hurt) -> binary search k.
 *
 *    Even better, one sweep: walk i = 0..n-1 keeping `cover` = total val covering
 *    i from queries taken so far (difference array). While cover < nums[i], take
 *    the NEXT query k: if it covers i, add to cover now and schedule -val at r+1;
 *    if it starts after i, schedule +val at l; if it ended before i, it's useless
 *    for i (and all later indices) but still counts as processed.
 *
 *      nums 2 0 2   queries q0=[0,2,1] q1=[0,2,1] q2=[1,1,3]
 *      i=0 need 2: take q0 (cover 1), take q1 (cover 2)  k=2
 *      i=1 need 0: ok      i=2 need 2: cover 2 ok        -> answer 2
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Reformulate: "up to val" per index -> just compare coverage sums.
 *    2. Brute: for k = 0..q, build coverage with a difference array and test
 *       -> O(q · (n + q)).
 *    3. Monotone -> binary search k: O((n + q) log q).
 *    4. Greedy sweep that pulls queries in only when needed: O(n + q).
 *
 *  APPROACH 1 · BRUTE FORCE — test every k                Time O(q · (n + q))  Space O(n)
 *  APPROACH 2 · BINARY SEARCH ON k + DIFF CHECK           Time O((n + q) log q) Space O(n)
 *  APPROACH 3 · ONE SWEEP WITH A QUERY POINTER (best)     Time O(n + q)        Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The binary search reuses the monotone structure; the sweep goes further:
 *    the answer k only ever increases as i moves right, so each query is applied
 *    exactly once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Index i can be zeroed iff the sum of vals covering it is at least nums[i].
 *             For each k I compute coverage with a difference array: O(q·(n+q))."
 *    Binary: "If k queries work, k+1 also do, so I binary search k with the same O(n+q)
 *             check: O((n+q) log q)."
 *    Sweep:  "I walk the indices once with a running coverage. Whenever coverage is
 *             below nums[i] I take the next query, adding its val now if it covers i or
 *             scheduling it with the difference array if it starts later. If I run out
 *             of queries, return −1. Each query is processed once: O(n + q)."
 *
 *  EDGE CASES   nums already zero -> 0; not enough queries -> -1; query ending before i.
 * ============================================================================
 */

import java.util.*;

public class H02_ZeroArrayTransformationII {

    static boolean feasible(int[] nums, int[][] q, int k) {
        int n = nums.length;
        long[] diff = new long[n + 1];
        for (int j = 0; j < k; j++) { diff[q[j][0]] += q[j][2]; diff[q[j][1] + 1] -= q[j][2]; }
        long cover = 0;
        for (int i = 0; i < n; i++) if ((cover += diff[i]) < nums[i]) return false;
        return true;
    }

    // APPROACH 1: try k = 0, 1, 2, ...
    static int minZeroArrayBrute(int[] nums, int[][] q) {
        for (int k = 0; k <= q.length; k++) if (feasible(nums, q, k)) return k;
        return -1;
    }

    // APPROACH 2: binary search the smallest feasible k
    static int minZeroArrayBinary(int[] nums, int[][] q) {
        if (!feasible(nums, q, q.length)) return -1;
        int lo = 0, hi = q.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (feasible(nums, q, mid)) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // APPROACH 3: one sweep, pull in queries only when needed
    static int minZeroArray(int[] nums, int[][] q) {
        int n = nums.length, k = 0;
        long[] diff = new long[n + 1];
        long cover = 0;
        for (int i = 0; i < n; i++) {
            cover += diff[i];
            while (cover < nums[i]) {
                if (k == q.length) return -1;
                int l = q[k][0], r = q[k][1], v = q[k][2];
                k++;
                if (r < i) continue;                         // ended before i: no help from here on
                if (l <= i) { cover += v; diff[r + 1] -= v; } // covers i: counts immediately
                else { diff[l] += v; diff[r + 1] -= v; }      // starts later: schedule it
            }
        }
        return k;
    }

    public static void main(String[] args) {
        check("example 1", 2, minZeroArray(new int[]{2, 0, 2}, new int[][]{{0, 2, 1}, {0, 2, 1}, {1, 1, 3}}));
        check("example 2", -1, minZeroArray(new int[]{4, 3, 2, 1}, new int[][]{{1, 3, 2}, {0, 2, 1}}));
        check("already zero", 0, minZeroArray(new int[]{0, 0}, new int[][]{{0, 1, 5}}));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int n = 1 + r.nextInt(6);
            int[] nums = randArray(r, n, 0, 4);
            int[][] q = new int[r.nextInt(8)][];
            for (int j = 0; j < q.length; j++) { int l = r.nextInt(n); q[j] = new int[]{l, l + r.nextInt(n - l), 1 + r.nextInt(3)}; }
            int want = minZeroArrayBrute(nums, q);
            same("binary #" + t, want, minZeroArrayBinary(nums, q));
            same("sweep #" + t, want, minZeroArray(nums, q));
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
