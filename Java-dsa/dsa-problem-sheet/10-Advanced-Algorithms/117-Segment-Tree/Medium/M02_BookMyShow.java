/*
 * ============================================================================
 *  MEDIUM 02 : BOOKING CONCERT TICKETS IN GROUPS              LeetCode #2286
 *  https://leetcode.com/problems/booking-concert-tickets-in-groups/
 *  Stage 10 · Pattern 117 · Segment Tree
 *  Run:  java M02_BookMyShow.java
 * ============================================================================
 *
 *  PROBLEM
 *    n rows (<= 5·10^4) of m seats (<= 10^9); seats in a row are filled left to right. Up to 5·10^4 calls:
 *      gather(k, maxRow): k CONSECUTIVE seats in one row r <= maxRow (smallest r); return [r, firstSeat] or [].
 *      scatter(k, maxRow): k seats anywhere in rows 0..maxRow (fill smallest rows first, left to right) if
 *                          enough are free in total -> true, else false (and book nothing).
 *      BookMyShow(2,5): gather(4,0) -> [0,0]; gather(2,0) -> []; scatter(5,1) -> true; scatter(5,1) -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Track used[r]. Segment tree over rows storing MAX free seats (for gather: descend to the leftmost row
 *    with free >= k within [0, maxRow]) and SUM of free seats (for scatter: check the prefix sum, then fill
 *    rows from a pointer to the first non-full row — each row becomes full at most once).
 *
 *  APPROACH 1 · SCAN ROWS FOR EVERY CALL                 Time O(n) per call
 *  APPROACH 2 · MAX + SUM SEGMENT TREE + FIRST-NON-FULL POINTER (best)   Time O(log n) per call amortised
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Gather needs the leftmost row with enough free seats — a max tree I can descend. Scatter needs the total
 *     free seats in a prefix of rows — a sum tree — and then fills rows in order; a pointer skips full rows,
 *     so total filling work is amortised."
 *
 *  EDGE CASES   m up to 10^9 (sums in long); maxRow limits both operations.
 * ============================================================================
 */

import java.util.*;

public class M02_BookMyShow {

    static final class Naive {
        final long[] used; final int m;
        Naive(int n, int m) { used = new long[n]; this.m = m; }
        int[] gather(int k, int maxRow) { for (int r = 0; r <= maxRow; r++) if (m - used[r] >= k) { int s = (int) used[r]; used[r] += k; return new int[]{r, s}; } return new int[0]; }
        boolean scatter(int k, int maxRow) { long free = 0; for (int r = 0; r <= maxRow; r++) free += m - used[r]; if (free < k) return false; for (int r = 0; r <= maxRow && k > 0; r++) { long take = Math.min(k, m - used[r]); used[r] += take; k -= take; } return true; }
    }

    static final class BookMyShow {
        final int n, m; final long[] mx, sum, used; int firstFree = 0;
        BookMyShow(int n, int m) { this.n = n; this.m = m; mx = new long[4 * n]; sum = new long[4 * n]; used = new long[n]; build(1, 0, n - 1); }
        private void build(int node, int l, int r) { if (l == r) { mx[node] = sum[node] = m; return; } int md = (l + r) / 2; build(2 * node, l, md); build(2 * node + 1, md + 1, r); pull(node); }
        private void pull(int node) { mx[node] = Math.max(mx[2 * node], mx[2 * node + 1]); sum[node] = sum[2 * node] + sum[2 * node + 1]; }
        private void set(int node, int l, int r, int i, long free) { if (l == r) { mx[node] = sum[node] = free; return; } int md = (l + r) / 2; if (i <= md) set(2 * node, l, md, i, free); else set(2 * node + 1, md + 1, r, i, free); pull(node); }
        private int leftmost(int node, int l, int r, int maxRow, long k) {          // first row <= maxRow with free >= k
            if (l > maxRow || mx[node] < k) return -1;
            if (l == r) return l;
            int md = (l + r) / 2, res = leftmost(2 * node, l, md, maxRow, k);
            return res >= 0 ? res : leftmost(2 * node + 1, md + 1, r, maxRow, k);
        }
        private long prefixFree(int node, int l, int r, int maxRow) { if (l > maxRow) return 0; if (r <= maxRow) return sum[node]; int md = (l + r) / 2; return prefixFree(2 * node, l, md, maxRow) + prefixFree(2 * node + 1, md + 1, r, maxRow); }

        int[] gather(int k, int maxRow) {
            int row = leftmost(1, 0, n - 1, maxRow, k);
            if (row < 0) return new int[0];
            int start = (int) used[row]; used[row] += k; set(1, 0, n - 1, row, m - used[row]);
            return new int[]{row, start};
        }
        boolean scatter(int k, int maxRow) {
            if (prefixFree(1, 0, n - 1, maxRow) < k) return false;
            while (k > 0) {
                long take = Math.min(k, m - used[firstFree]);
                used[firstFree] += take; k -= take; set(1, 0, n - 1, firstFree, m - used[firstFree]);
                if (used[firstFree] == m) firstFree++;
            }
            return true;
        }
    }

    public static void main(String[] args) {
        BookMyShow b = new BookMyShow(2, 5);
        check("gather(4,0)", "[0, 0]", Arrays.toString(b.gather(4, 0)));
        check("gather(2,0)", "[]", Arrays.toString(b.gather(2, 0)));
        check("scatter(5,1)", true, b.scatter(5, 1));
        check("scatter(5,1) again", false, b.scatter(5, 1));
        Random r = new Random(619);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(6), m = 1 + r.nextInt(8); Naive nv = new Naive(n, m); BookMyShow f = new BookMyShow(n, m);
            for (int k = 0; k < 15; k++) {
                int kk = 1 + r.nextInt(m + 2), mr = r.nextInt(n);
                if (r.nextBoolean()) same("gather", Arrays.toString(nv.gather(kk, mr)), Arrays.toString(f.gather(kk, mr)));
                else same("scatter", nv.scatter(kk, mr), f.scatter(kk, mr));
            }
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
