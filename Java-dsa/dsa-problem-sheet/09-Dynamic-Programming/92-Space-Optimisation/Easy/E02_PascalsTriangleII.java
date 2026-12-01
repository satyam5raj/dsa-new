/*
 * ============================================================================
 *  EASY 02 : PASCAL'S TRIANGLE II                             LeetCode #119
 *  https://leetcode.com/problems/pascals-triangle-ii/
 *  Stage 9 · Pattern 92 · Space Optimisation
 *  Run:  java E02_PascalsTriangleII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return row rowIndex (0-indexed, <= 33) of Pascal's triangle. Follow-up: O(rowIndex) extra space.
 *      3 -> [1,3,3,1]      0 -> [1]      1 -> [1,1]
 *
 *  HOW TO THINK ABOUT IT
 *    row[c] (new) = row[c] (old) + row[c−1] (old). Keep ONE array. If we update LEFT to RIGHT, row[c−1]
 *    is already the NEW value when we compute row[c] — wrong. Update RIGHT to LEFT: row[c−1] is still old.
 *        [1,2,1] -> append 1 -> [1,2,1,1] -> c=2: 1+2=3 -> c=1: 2+1=3 -> [1,3,3,1]
 *    Even better: row[c] = C(k, c), and C(k, c) = C(k, c−1) · (k − c + 1) / c.
 *
 *  APPROACH 1 · BUILD THE WHOLE TRIANGLE                 Time O(k^2)  Space O(k^2)
 *  APPROACH 2 · ONE ROW, UPDATED RIGHT TO LEFT           Time O(k^2)  Space O(k)
 *  APPROACH 3 · BINOMIAL RECURRENCE                      Time O(k)    Space O(k)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each row only needs the previous one, so I update a single list in place. Going right to left
 *     means the value to my left is still from the previous row when I read it."
 *
 *  EDGE CASES   rowIndex 0; C(33,16) = 1166803110 fits in int but the product before dividing doesn't — use long.
 * ============================================================================
 */

import java.util.*;

public class E02_PascalsTriangleII {

    static List<Integer> wholeTriangle(int k) {
        List<List<Integer>> rows = new ArrayList<>();
        for (int r = 0; r <= k; r++) { List<Integer> row = new ArrayList<>(); for (int c = 0; c <= r; c++) row.add(c == 0 || c == r ? 1 : rows.get(r - 1).get(c - 1) + rows.get(r - 1).get(c)); rows.add(row); }
        return rows.get(k);
    }

    static List<Integer> getRow(int rowIndex) {
        List<Integer> row = new ArrayList<>();
        for (int r = 0; r <= rowIndex; r++) {
            row.add(1);
            for (int c = r - 1; c >= 1; c--) row.set(c, row.get(c) + row.get(c - 1));   // right to left
        }
        return row;
    }

    static List<Integer> binomial(int k) {
        List<Integer> row = new ArrayList<>(); long v = 1;
        for (int c = 0; c <= k; c++) { row.add((int) v); v = v * (k - c) / (c + 1); }
        return row;
    }

    public static void main(String[] args) {
        check("example 1", List.of(1, 3, 3, 1), getRow(3));
        check("example 2", List.of(1), getRow(0));
        check("example 3", List.of(1, 1), getRow(1));
        for (int k = 0; k <= 33; k++) { List<Integer> want = wholeTriangle(k); same("one row", want, getRow(k)); same("binomial", want, binomial(k)); }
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
