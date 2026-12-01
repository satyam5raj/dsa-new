/*
 * ============================================================================
 *  HARD 01 : HANDLING SUM QUERIES AFTER UPDATE                LeetCode #2569
 *  https://leetcode.com/problems/handling-sum-queries-after-update/
 *  Stage 10 · Pattern 118 · Lazy Propagation
 *  Run:  java H01_HandlingSumQueries.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums1 (bits) and nums2, n <= 10^5, queries <= 10^5:
 *      [1, l, r]: flip nums1[l..r];   [2, p, 0]: nums2[i] += nums1[i] · p for all i;   [3, 0, 0]: report Σ nums2.
 *      nums1 [1,0,1], nums2 [0,0,0], [[1,1,1],[2,1,0],[3,0,0]] -> [3]
 *      nums1 [1], nums2 [5], [[2,0,0],[3,0,0]] -> [5]
 *
 *  HOW TO THINK ABOUT IT
 *    Type 2 adds p · (number of ones in nums1) to Σ nums2 — we never need individual nums2 values, just a
 *    running total. So the real problem: maintain the COUNT OF ONES under RANGE FLIPS.
 *    Segment tree storing ones per node; a flip on a fully covered node: ones = len − ones, tag ^= 1
 *    (two flips cancel). Push the flip tag to children when descending.
 *
 *  APPROACH 1 · FLIP EVERY BIT, RECOUNT                  Time O(n) per query
 *  APPROACH 2 · LAZY FLIP SEGMENT TREE COUNTING ONES (best)   Time O(log n) per query
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Type 2 only depends on how many ones nums1 has, so I keep Σ nums2 as one number. The hard part is
 *     counting ones under range flips: a flipped segment's count becomes length minus count, and a flip tag
 *     XORs, so lazy propagation handles it in log time."
 *
 *  EDGE CASES   sums up to 10^5 · 10^6 · 10^5 -> long.
 * ============================================================================
 */

import java.util.*;

public class H01_HandlingSumQueries {

    static long[] brute(int[] n1, int[] n2, int[][] qs) {
        int[] a = n1.clone(); long[] b = new long[n2.length]; for (int i = 0; i < n2.length; i++) b[i] = n2[i]; List<Long> out = new ArrayList<>();
        for (int[] q : qs) { if (q[0] == 1) for (int i = q[1]; i <= q[2]; i++) a[i] ^= 1; else if (q[0] == 2) for (int i = 0; i < a.length; i++) b[i] += (long) a[i] * q[1]; else { long s = 0; for (long v : b) s += v; out.add(s); } }
        return out.stream().mapToLong(Long::longValue).toArray();
    }

    static int[] ones; static boolean[] flip;
    static void build(int node, int l, int r, int[] a) { if (l == r) { ones[node] = a[l]; return; } int m = (l + r) / 2; build(2 * node, l, m, a); build(2 * node + 1, m + 1, r, a); ones[node] = ones[2 * node] + ones[2 * node + 1]; }
    static void applyFlip(int node, int l, int r) { ones[node] = (r - l + 1) - ones[node]; flip[node] = !flip[node]; }
    static void update(int node, int l, int r, int ql, int qr) {
        if (qr < l || r < ql) return;
        if (ql <= l && r <= qr) { applyFlip(node, l, r); return; }
        int m = (l + r) / 2;
        if (flip[node]) { applyFlip(2 * node, l, m); applyFlip(2 * node + 1, m + 1, r); flip[node] = false; }
        update(2 * node, l, m, ql, qr); update(2 * node + 1, m + 1, r, ql, qr);
        ones[node] = ones[2 * node] + ones[2 * node + 1];
    }

    static long[] handleQuery(int[] nums1, int[] nums2, int[][] queries) {
        int n = nums1.length; ones = new int[4 * n]; flip = new boolean[4 * n]; build(1, 0, n - 1, nums1);
        long total = 0; for (int v : nums2) total += v;
        List<Long> out = new ArrayList<>();
        for (int[] q : queries) {
            if (q[0] == 1) update(1, 0, n - 1, q[1], q[2]);
            else if (q[0] == 2) total += (long) q[1] * ones[1];
            else out.add(total);
        }
        return out.stream().mapToLong(Long::longValue).toArray();
    }

    public static void main(String[] args) {
        check("example 1", "[3]", Arrays.toString(handleQuery(new int[]{1, 0, 1}, new int[]{0, 0, 0}, new int[][]{{1, 1, 1}, {2, 1, 0}, {3, 0, 0}})));
        check("example 2", "[5]", Arrays.toString(handleQuery(new int[]{1}, new int[]{5}, new int[][]{{2, 0, 0}, {3, 0, 0}})));
        Random r = new Random(626);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12); int[] a = randArray(r, n, 0, 1), b = randArray(r, n, 0, 10); int[][] qs = new int[15][];
            for (int i = 0; i < 15; i++) { int type = 1 + r.nextInt(3); if (type == 1) { int l = r.nextInt(n); qs[i] = new int[]{1, l, l + r.nextInt(n - l)}; } else qs[i] = new int[]{type, r.nextInt(10), 0}; }
            same("random", Arrays.toString(brute(a, b, qs)), Arrays.toString(handleQuery(a, b, qs)));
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
