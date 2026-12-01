/*
 * ============================================================================
 *  HARD 02 : FIND THE KTH SMALLEST SUM OF A MATRIX WITH SORTED ROWS   LeetCode #1439
 *  https://leetcode.com/problems/find-the-kth-smallest-sum-of-a-matrix-with-sorted-rows/
 *  Stage 6 · Pattern 55 · K-way Merge (heap)
 *  Run:  java H02_KthSmallestSumMatrix.java
 * ============================================================================
 *
 *  PROBLEM
 *    m rows (≤ 40), each sorted, length n (≤ 40). Pick one element per row; the "array sum"
 *    is the total. Return the k-th smallest array sum (k ≤ 200).
 *      [[1,3,11],[2,4,6]], k 5 -> 7     ([1,2]3, [1,4]5, [3,2]5, [1,6]7, [3,4]7 ...)
 *
 *  HOW TO THINK ABOUT IT
 *    n^m combinations is hopeless. But only the k smallest sums of the first r rows can
 *    contribute to the k smallest sums of the first r+1 rows (any sum built from a
 *    prefix-sum outside the top k has at least k smaller ones).
 *    So merge ROW BY ROW, keeping only the k smallest sums each time:
 *        cur = [0]
 *        for each row: cur = k smallest of { a + b : a in cur, b in row }
 *    "k smallest pair sums of two sorted lists" is exactly LC 373 -> heap of heads.
 *
 *        row 1: [1,3,11] -> cur [1,3,11]
 *        row 2: pairs with [2,4,6]: 3,5,5,7,7,... -> k=5 -> [3,5,5,7,7] -> answer 7
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Enumerate all combinations (tiny inputs).
 *    2. Row-by-row: all |cur|·n sums, sort, keep k -> O(m · k·n log(k·n)).
 *    3. Row-by-row with a heap (LC 373) -> O(m · k log k).
 *    (Also possible: binary search on the sum + DFS counting with pruning.)
 *
 *  APPROACH 1 · ALL COMBINATIONS                        Time O(n^m)
 *  APPROACH 2 · ROW MERGE, SORT ALL PAIRS, KEEP k       Time O(m · k n log(k n))
 *  APPROACH 3 · ROW MERGE WITH A HEAP (best)            Time O(m · k log k)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The answer space is capped at k per row, and the heap only explores the pairs that can
 *    be among the k smallest.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every choice of one element per row."
 *    Merge: "Fold rows in one at a time keeping only the k smallest partial sums — any partial sum
 *            beyond the k-th can't produce one of the final k smallest."
 *    Heap:  "Each fold is 'k smallest pair sums of two sorted arrays', which a heap of heads does in
 *            O(k log k)."
 *
 *  EDGE CASES   k larger than the number of combinations (n^m >= k is guaranteed); one row.
 * ============================================================================
 */

import java.util.*;

public class H02_KthSmallestSumMatrix {

    static int brute(int[][] mat, int k) {
        List<Integer> sums = new ArrayList<>(List.of(0));
        for (int[] row : mat) { List<Integer> next = new ArrayList<>(); for (int s : sums) for (int x : row) next.add(s + x); sums = next; }
        Collections.sort(sums);
        return sums.get(k - 1);
    }

    static int viaSort(int[][] mat, int k) {
        List<Integer> cur = new ArrayList<>(List.of(0));
        for (int[] row : mat) {
            List<Integer> next = new ArrayList<>();
            for (int s : cur) for (int x : row) next.add(s + x);
            Collections.sort(next);
            cur = new ArrayList<>(next.subList(0, Math.min(k, next.size())));
        }
        return cur.get(k - 1);
    }

    static int kthSmallest(int[][] mat, int k) {
        int[] cur = {0};
        for (int[] row : mat) cur = kSmallestPairSums(cur, row, k);
        return cur[k - 1];
    }
    static int[] kSmallestPairSums(int[] a, int[] b, int k) {           // LC 373 on sums
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> (a[x[0]] + b[x[1]]) - (a[y[0]] + b[y[1]]));
        for (int i = 0; i < Math.min(k, a.length); i++) pq.offer(new int[]{i, 0});
        int size = Math.min(k, a.length * b.length);
        int[] res = new int[size];
        for (int c = 0; c < size; c++) {
            int[] p = pq.poll();
            res[c] = a[p[0]] + b[p[1]];
            if (p[1] + 1 < b.length) pq.offer(new int[]{p[0], p[1] + 1});
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", 7, kthSmallest(new int[][]{{1, 3, 11}, {2, 4, 6}}, 5));
        check("example 2", 17, kthSmallest(new int[][]{{1, 3, 11}, {2, 4, 6}}, 9));
        check("example 3", 9, kthSmallest(new int[][]{{1, 10, 10}, {1, 4, 5}, {2, 3, 6}}, 7));
        Random r = new Random(168);
        for (int t = 0; t < 300; t++) {
            int m = 1 + r.nextInt(4), n = 1 + r.nextInt(4);
            int[][] mat = new int[m][];
            for (int i = 0; i < m; i++) { mat[i] = randArray(r, n, 1, 20); Arrays.sort(mat[i]); }
            int total = (int) Math.pow(n, m), k = 1 + r.nextInt(Math.min(total, 200));
            int want = brute(mat, k);
            same("sort merge", want, viaSort(mat, k));
            same("heap merge", want, kthSmallest(mat, k));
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
