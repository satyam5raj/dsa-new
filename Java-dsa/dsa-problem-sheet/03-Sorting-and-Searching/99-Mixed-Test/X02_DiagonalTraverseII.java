/*
 * ============================================================================
 *  MIXED 02 : DIAGONAL TRAVERSE II                            LeetCode #1424
 *  https://leetcode.com/problems/diagonal-traverse-ii/
 *  Stage 3 · Mixed Test   ->  PATTERN: Bucket by diagonal index (r + c)
 *  Run:  java X02_DiagonalTraverseII.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums is a JAGGED 2D list (rows of different lengths). Return all elements in
 *    anti-diagonal order: diagonal r + c = 0, 1, 2 ..., and within a diagonal from
 *    bottom-left to top-right (larger row first).
 *      [[1,2,3],[4,5,6],[7,8,9]] -> [1,4,2,7,5,3,8,6,9]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Cells on an anti-diagonal share r + c. The output order is "by r + c, then by
 *    row descending": a key we can bucket directly instead of sorting.
 *
 *  HOW TO THINK ABOUT IT
 *    Walk rows from the BOTTOM up and append each value to bucket[r + c]: inside a
 *    bucket, larger rows are appended first, which is exactly the required order.
 *
 *  APPROACH 1 · BRUTE FORCE — iterate d over all diagonals, scan every row   Time O(D · rows)
 *  APPROACH 2 · SORT (r + c, -r) TRIPLES                                     Time O(N log N)
 *  APPROACH 3 · BUCKETS BY r + c, ROWS BOTTOM-UP (best)                      Time O(N)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each diagonal index d, walk rows from the bottom and take nums[r][d − r] if it
 *            exists. With a jagged list that's wasteful (D · rows checks)."
 *    Sort:  "List every cell with key (r + c, −r) and sort: O(N log N)."
 *    Bucket:"Diagonal index is r + c, so I append each value to bucket[r + c], visiting rows
 *            bottom-up so each bucket is already in the right order. Then concatenate. O(N)."
 *
 *  EDGE CASES   rows of very different lengths; a single row; a single column.
 * ============================================================================
 */

import java.util.*;

public class X02_DiagonalTraverseII {

    static int[] diagonalBrute(List<List<Integer>> nums) {
        int maxD = 0, total = 0;
        for (int r = 0; r < nums.size(); r++) { maxD = Math.max(maxD, r + nums.get(r).size() - 1); total += nums.get(r).size(); }
        int[] out = new int[total];
        int w = 0;
        for (int d = 0; d <= maxD; d++)
            for (int r = Math.min(d, nums.size() - 1); r >= 0; r--) {
                int c = d - r;
                if (c < nums.get(r).size()) out[w++] = nums.get(r).get(c);
            }
        return out;
    }

    static int[] diagonalSortKeys(List<List<Integer>> nums) {
        List<int[]> cells = new ArrayList<>();                     // {r+c, -r, value}
        for (int r = 0; r < nums.size(); r++) for (int c = 0; c < nums.get(r).size(); c++) cells.add(new int[]{r + c, -r, nums.get(r).get(c)});
        cells.sort((x, y) -> x[0] != y[0] ? x[0] - y[0] : x[1] - y[1]);
        return cells.stream().mapToInt(x -> x[2]).toArray();
    }

    static int[] findDiagonalOrder(List<List<Integer>> nums) {
        List<List<Integer>> bucket = new ArrayList<>();
        int total = 0;
        for (int r = nums.size() - 1; r >= 0; r--)                 // bottom-up
            for (int c = 0; c < nums.get(r).size(); c++) {
                while (bucket.size() <= r + c) bucket.add(new ArrayList<>());
                bucket.get(r + c).add(nums.get(r).get(c));
                total++;
            }
        int[] out = new int[total];
        int w = 0;
        for (List<Integer> b : bucket) for (int v : b) out[w++] = v;
        return out;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{1, 4, 2, 7, 5, 3, 8, 6, 9}, findDiagonalOrder(List.of(List.of(1, 2, 3), List.of(4, 5, 6), List.of(7, 8, 9))));
        check("example 2", new int[]{1, 6, 2, 8, 7, 3, 9, 4, 12, 10, 5, 13, 11, 14, 15, 16},
                findDiagonalOrder(List.of(List.of(1, 2, 3, 4, 5), List.of(6, 7), List.of(8), List.of(9, 10, 11), List.of(12, 13, 14, 15, 16))));
        Random r = new Random(2);
        for (int t = 0; t < 300; t++) {
            List<List<Integer>> nums = new ArrayList<>();
            for (int i = 1 + r.nextInt(5); i > 0; i--) nums.add(Arrays.stream(randArray(r, 1 + r.nextInt(5), 1, 50)).boxed().toList());
            int[] want = diagonalBrute(nums);
            same("sort", want, diagonalSortKeys(nums));
            same("bucket", want, findDiagonalOrder(nums));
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
