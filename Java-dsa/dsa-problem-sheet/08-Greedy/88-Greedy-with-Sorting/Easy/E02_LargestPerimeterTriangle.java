/*
 * ============================================================================
 *  EASY 02 : LARGEST PERIMETER TRIANGLE                       LeetCode #976
 *  https://leetcode.com/problems/largest-perimeter-triangle/
 *  Stage 8 · Pattern 88 · Greedy with Sorting
 *  Run:  java E02_LargestPerimeterTriangle.java
 * ============================================================================
 *
 *  PROBLEM
 *    Largest perimeter of a non-degenerate triangle using three of the lengths, or 0.
 *      [2,1,2] -> 5        [1,2,1,10] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Sorted a <= b <= c: valid iff a + b > c. Fix the largest side c = nums[i]. The best partners are the
 *    two next-largest values (they maximise a + b AND the perimeter). If even they fail, no pair works
 *    with this c, so move to the next smaller c. Only ADJACENT triples in sorted order matter.
 *
 *  APPROACH 1 · ALL TRIPLES                              Time O(n^3)
 *  APPROACH 2 · SORT, SCAN ADJACENT TRIPLES FROM THE TOP Time O(n log n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "For a fixed longest side, the two largest smaller sides are the best chance to pass a + b > c and
 *     also give the biggest perimeter. So I check consecutive triples from the largest down; the first
 *     valid one is the answer."
 *
 *  EDGE CASES   all equal; no valid triangle -> 0.
 * ============================================================================
 */

import java.util.*;

public class E02_LargestPerimeterTriangle {

    static int brute(int[] a) {
        int best = 0;
        for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) for (int k = j + 1; k < a.length; k++) {
            int[] s = {a[i], a[j], a[k]}; Arrays.sort(s);
            if (s[0] + s[1] > s[2]) best = Math.max(best, s[0] + s[1] + s[2]);
        }
        return best;
    }

    static int largestPerimeter(int[] nums) {
        int[] a = nums.clone(); Arrays.sort(a);
        for (int i = a.length - 1; i >= 2; i--) if (a[i - 2] + a[i - 1] > a[i]) return a[i - 2] + a[i - 1] + a[i];
        return 0;
    }

    public static void main(String[] args) {
        check("example 1", 5, largestPerimeter(new int[]{2, 1, 2}));
        check("example 2", 0, largestPerimeter(new int[]{1, 2, 1, 10}));
        Random r = new Random(397);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 3 + r.nextInt(8), 1, 20); same("random", brute(a), largestPerimeter(a)); }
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
