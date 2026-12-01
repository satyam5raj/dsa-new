/*
 * ============================================================================
 *  EASY 01 : THE K WEAKEST ROWS IN A MATRIX                   LeetCode #1337
 *  https://leetcode.com/problems/the-k-weakest-rows-in-a-matrix/
 *  Stage 6 · Pattern 53 · Top K Elements
 *  Run:  java E01_KWeakestRows.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each row is soldiers (1s) followed by civilians (0s). Row i is weaker than row j if
 *    it has fewer soldiers, or the same number and i < j. Return the k weakest row indices,
 *    weakest first.
 *      [[1,1,0,0,0],[1,1,1,1,0],[1,0,0,0,0],[1,1,0,0,0],[1,1,1,1,1]], k 3 -> [2,0,3]
 *
 *  HOW TO THINK ABOUT IT
 *    Key per row = (soldiers, index). "k smallest keys" -> MAX heap of size k (evict the
 *    strongest of the current weakest k), then pop into the answer in reverse.
 *    Counting soldiers: the 1s are a prefix -> binary search for the first 0, O(log n)
 *    instead of O(n).
 *
 *  APPROACH 1 · COUNT LINEARLY + SORT ALL ROWS            Time O(m·n + m log m)
 *  APPROACH 2 · BINARY SEARCH COUNT + SIZE-k MAX HEAP     Time O(m log n + m log k)  (best)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort: "Count each row's soldiers, sort indices by (count, index), take k."
 *    Heap: "Binary-search each row's soldier count. Keep a max-heap of size k on (count, index);
 *           pop into the result array from the back."
 *
 *  EDGE CASES   equal counts (index breaks ties); all-zero rows; k = m.
 * ============================================================================
 */

import java.util.*;

public class E01_KWeakestRows {

    static int[] viaSort(int[][] mat, int k) {
        Integer[] idx = new Integer[mat.length];
        int[] cnt = new int[mat.length];
        for (int i = 0; i < mat.length; i++) { idx[i] = i; for (int x : mat[i]) cnt[i] += x; }
        Arrays.sort(idx, (a, b) -> cnt[a] != cnt[b] ? cnt[a] - cnt[b] : a - b);
        int[] res = new int[k];
        for (int i = 0; i < k; i++) res[i] = idx[i];
        return res;
    }

    static int soldiers(int[] row) {                                 // first index of 0
        int lo = 0, hi = row.length;
        while (lo < hi) { int mid = (lo + hi) >>> 1; if (row[mid] == 1) lo = mid + 1; else hi = mid; }
        return lo;
    }

    static int[] kWeakestRows(int[][] mat, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] != b[0] ? b[0] - a[0] : b[1] - a[1]);   // strongest on top
        for (int i = 0; i < mat.length; i++) {
            pq.offer(new int[]{soldiers(mat[i]), i});
            if (pq.size() > k) pq.poll();
        }
        int[] res = new int[k];
        for (int i = k - 1; i >= 0; i--) res[i] = pq.poll()[1];
        return res;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{2, 0, 3}, kWeakestRows(new int[][]{{1, 1, 0, 0, 0}, {1, 1, 1, 1, 0}, {1, 0, 0, 0, 0}, {1, 1, 0, 0, 0}, {1, 1, 1, 1, 1}}, 3));
        check("example 2", new int[]{0, 2}, kWeakestRows(new int[][]{{1, 0, 0, 0}, {1, 1, 1, 1}, {1, 0, 0, 0}, {1, 0, 0, 0}}, 2));
        Random r = new Random(148);
        for (int t = 0; t < 300; t++) {
            int m = 2 + r.nextInt(10), n = 2 + r.nextInt(8);
            int[][] mat = new int[m][n];
            for (int[] row : mat) { int s = r.nextInt(n + 1); for (int j = 0; j < s; j++) row[j] = 1; }
            int k = 1 + r.nextInt(m);
            same("random", viaSort(mat, k), kWeakestRows(mat, k));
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
