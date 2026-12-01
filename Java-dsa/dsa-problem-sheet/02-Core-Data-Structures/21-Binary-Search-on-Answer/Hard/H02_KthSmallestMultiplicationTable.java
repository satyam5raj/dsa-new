/*
 * ============================================================================
 *  HARD 02 : KTH SMALLEST NUMBER IN MULTIPLICATION TABLE      LeetCode #668
 *  https://leetcode.com/problems/kth-smallest-number-in-multiplication-table/
 *  Stage 2 · Pattern 21 · Binary Search on Answer
 *  Run:  java H02_KthSmallestMultiplicationTable.java
 * ============================================================================
 *
 *  PROBLEM
 *    m x n table with table[i][j] = i * j (1-indexed). Return the k-th smallest
 *    entry. m, n up to 3·10^4 (the table has up to 9·10^8 entries!).
 *      m=3, n=3, k=5 -> 3      (1 2 2 3 3 4 6 6 9)
 *
 *  HOW TO THINK ABOUT IT
 *    "k-th smallest" = the smallest value X such that at least k entries are <= X.
 *    count(X) is easy WITHOUT building the table: row i contains i, 2i, ..., n·i,
 *    so it has min(X / i, n) entries <= X.
 *
 *      3x3, X = 3:  row1: min(3,3)=3  row2: min(1,3)=1  row3: min(1,3)=1   -> 5 >= 5 ✓
 *               X = 2:  2 + 1 + 0 = 3 < 5 ✗           -> answer 3
 *
 *    The smallest X with count >= k is automatically a value in the table.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: build all m·n products, sort, take index k-1 -> O(mn log mn).
 *    2. Heap: pop k times from a min-heap seeded with each row's first value -> O(k log m).
 *    3. Binary search on X in [1, m·n] with an O(m) count -> O(m log(mn)).
 *
 *  APPROACH 1 · BRUTE FORCE — build and sort             Time O(mn log mn)   Space O(mn)
 *  APPROACH 2 · MIN-HEAP OVER ROWS (k-way merge)          Time O(k log m)     Space O(m)
 *  APPROACH 3 · BINARY SEARCH ON VALUE (best)             Time O(m log(mn))   Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    We never materialise the table: counting entries <= X per row is a division.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Generate every product, sort, pick the k-th: up to 9·10^8 values, too big."
 *    Heap:  "Rows are sorted lists; merge them with a heap and stop after k pops."
 *    Binary:"The answer is the smallest X with at least k entries <= X. Row i contributes
 *            min(X / i, n), so counting is O(m). Binary search X between 1 and m·n."
 *
 *  EDGE CASES   k = 1 -> 1; k = m·n -> m·n; m > n (loop over the smaller dimension).
 * ============================================================================
 */

import java.util.*;

public class H02_KthSmallestMultiplicationTable {

    static int findKthBrute(int m, int n, int k) {
        int[] all = new int[m * n];
        int w = 0;
        for (int i = 1; i <= m; i++) for (int j = 1; j <= n; j++) all[w++] = i * j;
        Arrays.sort(all);
        return all[k - 1];
    }

    static int findKthHeap(int m, int n, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(x -> x[0]));   // {value, row, col}
        for (int i = 1; i <= m; i++) pq.offer(new int[]{i, i, 1});
        int[] cur = null;
        for (int c = 0; c < k; c++) {
            cur = pq.poll();
            if (cur[2] < n) pq.offer(new int[]{cur[1] * (cur[2] + 1), cur[1], cur[2] + 1});
        }
        return cur[0];
    }

    static int findKthNumber(int m, int n, int k) {
        int lo = 1, hi = m * n;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            long cnt = 0;
            for (int i = 1; i <= m; i++) cnt += Math.min(mid / i, n);   // entries <= mid in row i
            if (cnt >= k) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        check("3x3 k=5", 3, findKthNumber(3, 3, 5));
        check("2x3 k=6", 6, findKthNumber(2, 3, 6));
        check("30000x30000 k=1", 1, findKthNumber(30000, 30000, 1));
        Random r = new Random(9);
        for (int t = 0; t < 500; t++) {
            int m = 1 + r.nextInt(10), n = 1 + r.nextInt(10), k = 1 + r.nextInt(m * n);
            int want = findKthBrute(m, n, k);
            same("heap", want, findKthHeap(m, n, k));
            same("binary " + m + "x" + n + " k=" + k, want, findKthNumber(m, n, k));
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
