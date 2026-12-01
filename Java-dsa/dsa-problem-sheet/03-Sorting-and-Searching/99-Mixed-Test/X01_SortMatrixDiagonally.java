/*
 * ============================================================================
 *  MIXED 01 : SORT THE MATRIX DIAGONALLY                      LeetCode #1329
 *  https://leetcode.com/problems/sort-the-matrix-diagonally/
 *  Stage 3 · Mixed Test   ->  PATTERN: Counting sort per diagonal (key = r - c)
 *  Run:  java X01_SortMatrixDiagonally.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sort every top-left -> bottom-right diagonal ascending. Values 1..100.
 *      [[3,3,1,1],[2,2,1,2],[1,1,1,2]] -> [[1,1,1,1],[1,2,2,2],[1,2,3,3]]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Cells on the same diagonal share r - c. Values are tiny (<= 100) -> counting sort.
 *
 *  HOW TO THINK ABOUT IT
 *      r - c:   0 -1 -2 -3
 *               1  0 -1 -2       collect each diagonal, sort it, write it back
 *               2  1  0 -1
 *
 *  APPROACH 1 · BRUTE FORCE — bubble sort along each diagonal       Time O(d · L^2)
 *  APPROACH 2 · COLLECT, Arrays.sort, WRITE BACK                    Time O(mn log min(m,n))
 *  APPROACH 3 · COUNTING SORT PER DIAGONAL (best)                   Time O(mn + 100 · (m+n))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Bubble: "Repeatedly swap out-of-order neighbours along each diagonal."
 *    Sort:   "Group cells by r − c (or start each diagonal from the top row / left column),
 *             sort each group, write back in order."
 *    Count:  "Values are at most 100, so for each diagonal I count values and rewrite the
 *             diagonal from the counts: linear in the matrix size."
 *
 *  EDGE CASES   one row; one column; 1x1.
 * ============================================================================
 */

import java.util.*;

public class X01_SortMatrixDiagonally {

    static int[][] diagonalSortBubble(int[][] mat) {
        int m = mat.length, n = mat[0].length;
        int[][] a = copy(mat);
        boolean swapped = true;
        while (swapped) {
            swapped = false;
            for (int r = 0; r + 1 < m; r++)
                for (int c = 0; c + 1 < n; c++)
                    if (a[r][c] > a[r + 1][c + 1]) { int t = a[r][c]; a[r][c] = a[r + 1][c + 1]; a[r + 1][c + 1] = t; swapped = true; }
        }
        return a;
    }

    static int[][] diagonalSortLib(int[][] mat) {
        int m = mat.length, n = mat[0].length;
        int[][] a = copy(mat);
        Map<Integer, List<Integer>> diag = new HashMap<>();
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) diag.computeIfAbsent(r - c, k -> new ArrayList<>()).add(a[r][c]);
        for (List<Integer> l : diag.values()) Collections.sort(l, Collections.reverseOrder());   // pop from the end
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) { List<Integer> l = diag.get(r - c); a[r][c] = l.remove(l.size() - 1); }
        return a;
    }

    static int[][] diagonalSort(int[][] mat) {
        int m = mat.length, n = mat[0].length;
        int[][] a = copy(mat);
        List<int[]> starts = new ArrayList<>();
        for (int c = 0; c < n; c++) starts.add(new int[]{0, c});
        for (int r = 1; r < m; r++) starts.add(new int[]{r, 0});
        for (int[] s : starts) {
            int[] cnt = new int[101];
            for (int r = s[0], c = s[1]; r < m && c < n; r++, c++) cnt[a[r][c]]++;
            int v = 1;
            for (int r = s[0], c = s[1]; r < m && c < n; r++, c++) {
                while (cnt[v] == 0) v++;
                a[r][c] = v; cnt[v]--;
            }
        }
        return a;
    }

    static int[][] copy(int[][] g) { int[][] c = new int[g.length][]; for (int i = 0; i < g.length; i++) c[i] = g[i].clone(); return c; }

    public static void main(String[] args) {
        check("example 1", new int[][]{{1, 1, 1, 1}, {1, 2, 2, 2}, {1, 2, 3, 3}}, diagonalSort(new int[][]{{3, 3, 1, 1}, {2, 2, 1, 2}, {1, 1, 1, 2}}));
        Random r = new Random(1);
        for (int t = 0; t < 300; t++) {
            int m = 1 + r.nextInt(5), n = 1 + r.nextInt(5);
            int[][] g = new int[m][n];
            for (int[] row : g) for (int j = 0; j < n; j++) row[j] = 1 + r.nextInt(100);
            int[][] want = diagonalSortBubble(g);
            same("lib", want, diagonalSortLib(g));
            same("counting", want, diagonalSort(g));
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
