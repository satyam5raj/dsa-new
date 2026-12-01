/*
 * ============================================================================
 *  MEDIUM 02 : KTH SMALLEST ELEMENT IN A SORTED MATRIX  (revisited)   LeetCode #378
 *  https://leetcode.com/problems/kth-smallest-element-in-a-sorted-matrix/
 *  Stage 6 · Pattern 55 · K-way Merge (heap)
 *  Run:  java M02_KthSmallestSortedMatrix.java
 *  Full write-up: 03-Sorting-and-Searching/31-K-way-Merge/Medium/M03_KthSmallestSortedMatrix.java
 * ============================================================================
 *
 *  WHY IT'S A K-WAY MERGE
 *    Each row is a sorted list -> heap of row heads, pop k times: O(k log n).
 *    Better space: binary search on the VALUE; count elements <= mid with a staircase walk
 *    from the bottom-left (O(n) per count) -> O(n log(max - min)), O(1) space.
 *      [[1,5,9],[10,11,13],[12,13,15]], k 8 -> 13
 *
 *  APPROACH 1 · HEAP OF ROW HEADS                        Time O(k log n)        Space O(n)
 *  APPROACH 2 · BINARY SEARCH VALUE + STAIRCASE COUNT    Time O(n log range)   Space O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Rows are sorted lists, so a heap of their heads yields the matrix in order; the k-th pop is
 *     the answer. To avoid the heap, binary search the value: the count of entries ≤ mid is
 *     monotone, and the sorted columns let me count in O(n) from the bottom-left corner."
 * ============================================================================
 */

import java.util.*;

public class M02_KthSmallestSortedMatrix {

    static int kthSmallest(int[][] m, int k) {
        int n = m.length;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> m[a[0]][a[1]] - m[b[0]][b[1]]);
        for (int r = 0; r < Math.min(n, k); r++) pq.offer(new int[]{r, 0});
        int[] top = null;
        for (int i = 0; i < k; i++) { top = pq.poll(); if (top[1] + 1 < n) pq.offer(new int[]{top[0], top[1] + 1}); }
        return m[top[0]][top[1]];
    }

    static int viaBinarySearch(int[][] m, int k) {
        int n = m.length, lo = m[0][0], hi = m[n - 1][n - 1];
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2, count = 0;
            for (int r = n - 1, c = 0; r >= 0 && c < n; ) { if (m[r][c] <= mid) { count += r + 1; c++; } else r--; }
            if (count >= k) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        check("example 1", 13, kthSmallest(new int[][]{{1, 5, 9}, {10, 11, 13}, {12, 13, 15}}, 8));
        check("example 2", -5, kthSmallest(new int[][]{{-5}}, 1));
        Random r = new Random(166);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(6);
            int[][] m = new int[n][n];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++)
                m[i][j] = Math.max(i > 0 ? m[i - 1][j] : -20, j > 0 ? m[i][j - 1] : -20) + r.nextInt(4);
            int k = 1 + r.nextInt(n * n);
            List<Integer> all = new ArrayList<>(); for (int[] row : m) for (int x : row) all.add(x);
            Collections.sort(all);
            same("heap", all.get(k - 1), kthSmallest(m, k));
            same("binary search", all.get(k - 1), viaBinarySearch(m, k));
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
