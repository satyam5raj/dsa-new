/*
 * ============================================================================
 *  EASY 01 : RANGE ADDITION                                   LeetCode #370 (premium)
 *  https://leetcode.com/problems/range-addition/
 *  Stage 10 · Pattern 118 · Lazy Propagation
 *  Run:  java E01_RangeAddition.java
 * ============================================================================
 *
 *  PROBLEM
 *    Array of `length` zeros; updates [start, end, inc] add inc to every index in [start, end]. Return the
 *    final array.
 *      length 5, [[1,3,2],[2,4,3],[0,2,-2]] -> [-2,0,3,5,3]
 *
 *  HOW TO THINK ABOUT IT
 *    All updates come before the single read -> OFFLINE -> difference array: diff[start] += inc,
 *    diff[end+1] −= inc, prefix-sum at the end. O(n + q).
 *    If reads were interleaved with updates (online), you'd need range-add + point/range query: a lazy
 *    segment tree (or a Fenwick tree on the difference array). Shown here as the bridge to this pattern.
 *
 *  APPROACH 1 · ADD TO EVERY CELL PER UPDATE             Time O(n · q)
 *  APPROACH 2 · DIFFERENCE ARRAY (best, offline)         Time O(n + q)
 *  APPROACH 3 · LAZY SEGMENT TREE (online variant)       Time O((n + q) log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each range add only changes the slope at two points, so I record +inc and −inc and integrate once at
 *     the end. If queries arrived between updates I'd switch to a lazy segment tree."
 *
 *  EDGE CASES   end = length − 1 (diff array of size length + 1).
 * ============================================================================
 */

import java.util.*;

public class E01_RangeAddition {

    static int[] brute(int len, int[][] u) { int[] a = new int[len]; for (int[] x : u) for (int i = x[0]; i <= x[1]; i++) a[i] += x[2]; return a; }

    static int[] getModifiedArray(int length, int[][] updates) {
        int[] diff = new int[length + 1];
        for (int[] u : updates) { diff[u[0]] += u[2]; diff[u[1] + 1] -= u[2]; }
        int[] out = new int[length]; int run = 0;
        for (int i = 0; i < length; i++) { run += diff[i]; out[i] = run; }
        return out;
    }

    // Online version: lazy segment tree with range add and point query.
    static long[] sum; static long[] add;
    static void rangeAdd(int node, int l, int r, int ql, int qr, long v) {
        if (qr < l || r < ql) return;
        if (ql <= l && r <= qr) { sum[node] += v * (r - l + 1); add[node] += v; return; }
        push(node, l, r); int m = (l + r) / 2;
        rangeAdd(2 * node, l, m, ql, qr, v); rangeAdd(2 * node + 1, m + 1, r, ql, qr, v);
        sum[node] = sum[2 * node] + sum[2 * node + 1];
    }
    static void push(int node, int l, int r) {
        if (add[node] == 0) return; int m = (l + r) / 2;
        sum[2 * node] += add[node] * (m - l + 1); add[2 * node] += add[node];
        sum[2 * node + 1] += add[node] * (r - m); add[2 * node + 1] += add[node];
        add[node] = 0;
    }
    static long pointQuery(int node, int l, int r, int i) { if (l == r) return sum[node]; push(node, l, r); int m = (l + r) / 2; return i <= m ? pointQuery(2 * node, l, m, i) : pointQuery(2 * node + 1, m + 1, r, i); }
    static int[] lazyTree(int len, int[][] updates) {
        sum = new long[4 * len]; add = new long[4 * len];
        for (int[] u : updates) rangeAdd(1, 0, len - 1, u[0], u[1], u[2]);
        int[] out = new int[len]; for (int i = 0; i < len; i++) out[i] = (int) pointQuery(1, 0, len - 1, i); return out;
    }

    public static void main(String[] args) {
        check("example", "[-2, 0, 3, 5, 3]", Arrays.toString(getModifiedArray(5, new int[][]{{1, 3, 2}, {2, 4, 3}, {0, 2, -2}})));
        Random r = new Random(623);
        for (int t = 0; t < 300; t++) {
            int len = 1 + r.nextInt(15); int[][] u = new int[r.nextInt(8)][]; for (int i = 0; i < u.length; i++) { int s = r.nextInt(len), e = s + r.nextInt(len - s); u[i] = new int[]{s, e, r.nextInt(21) - 10}; }
            String want = Arrays.toString(brute(len, u));
            same("diff", want, Arrays.toString(getModifiedArray(len, u))); same("lazy", want, Arrays.toString(lazyTree(len, u)));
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
