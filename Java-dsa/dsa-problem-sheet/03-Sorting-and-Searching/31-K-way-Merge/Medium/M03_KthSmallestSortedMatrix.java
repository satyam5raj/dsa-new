/*
 * ============================================================================
 *  MEDIUM 03 : KTH SMALLEST ELEMENT IN A SORTED MATRIX        LeetCode #378
 *  https://leetcode.com/problems/kth-smallest-element-in-a-sorted-matrix/
 *  Stage 3 · Pattern 31 · K-way Merge
 *  Run:  java M03_KthSmallestSortedMatrix.java
 * ============================================================================
 *
 *  PROBLEM
 *    n x n matrix, every row and every column sorted ascending. Return the k-th
 *    smallest element (duplicates count). Better than O(n^2) memory.
 *      [[1,5,9],[10,11,13],[12,13,15]], k=8 -> 13
 *
 *  HOW TO THINK ABOUT IT
 *    K-WAY MERGE: rows are n sorted lists. Heap of row heads; pop k times.
 *
 *    BINARY SEARCH ON VALUE (pattern 21): count(x) = number of entries <= x can be
 *    computed in O(n) with a staircase walk from the bottom-left corner (columns
 *    are sorted too). Find the smallest x with count(x) >= k.
 *
 *      count(13): row 0 -> 3, row 1 -> 3, row 2 -> 2 (12,13)  = 8 >= 8 ✓
 *      count(12): 3 + 2 + 1 = 6 < 8                          -> answer 13
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: flatten, sort -> O(n^2 log n), O(n^2).
 *    2. Min-heap of row heads, pop k times -> O(k log n), O(n).
 *    3. Binary search on the value range + staircase count -> O(n log(max - min)), O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — flatten + sort              Time O(n^2 log n)          Space O(n^2)
 *  APPROACH 2 · K-WAY MERGE WITH A HEAP                   Time O(k log n)            Space O(n)
 *  APPROACH 3 · BINARY SEARCH ON VALUE (best for big k)   Time O(n log(max - min))   Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The heap only ever holds one candidate per row. Binary search goes further: it
 *    uses BOTH sort directions to count in O(n) without touching most cells.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Copy all n² values, sort, index k−1."
 *    Heap:  "Rows are sorted lists: seed a min-heap with each row's first element and pop k
 *            times, pushing the next element of the popped row. O(k log n)."
 *    Binary:"The k-th smallest is the smallest value v with at least k entries <= v. Counting
 *            entries <= v takes O(n) walking from the bottom-left. Binary search v between the
 *            min and max. O(n log range), constant space."
 *
 *  EDGE CASES   k = 1 or n²; duplicates; negative values.
 * ============================================================================
 */

import java.util.*;

public class M03_KthSmallestSortedMatrix {

    static int kthBrute(int[][] m, int k) {
        int n = m.length;
        int[] all = new int[n * n];
        for (int i = 0; i < n; i++) System.arraycopy(m[i], 0, all, i * n, n);
        Arrays.sort(all);
        return all[k - 1];
    }

    static int kthHeap(int[][] m, int k) {
        int n = m.length;
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(p -> m[p[0]][p[1]]));   // {row, col}
        for (int r = 0; r < n; r++) pq.offer(new int[]{r, 0});
        int[] cur = null;
        for (int c = 0; c < k; c++) {
            cur = pq.poll();
            if (cur[1] + 1 < n) pq.offer(new int[]{cur[0], cur[1] + 1});
        }
        return m[cur[0]][cur[1]];
    }

    static int kthSmallest(int[][] m, int k) {
        int n = m.length, lo = m[0][0], hi = m[n - 1][n - 1];
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            int count = 0;
            for (int r = n - 1, c = 0; r >= 0 && c < n; ) {       // staircase from bottom-left
                if (m[r][c] <= mid) { count += r + 1; c++; }        // whole column up to row r counts
                else r--;
            }
            if (count >= k) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        check("example 1", 13, kthSmallest(new int[][]{{1, 5, 9}, {10, 11, 13}, {12, 13, 15}}, 8));
        check("[[-5]] k=1", -5, kthSmallest(new int[][]{{-5}}, 1));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(5);
            int[][] m = new int[n][n];
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    m[i][j] = Math.max(i > 0 ? m[i - 1][j] : -10, j > 0 ? m[i][j - 1] : -10) + r.nextInt(3);   // rows & cols sorted
            int k = 1 + r.nextInt(n * n);
            int want = kthBrute(m, k);
            same("heap", want, kthHeap(m, k));
            same("binary #" + t, want, kthSmallest(m, k));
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
