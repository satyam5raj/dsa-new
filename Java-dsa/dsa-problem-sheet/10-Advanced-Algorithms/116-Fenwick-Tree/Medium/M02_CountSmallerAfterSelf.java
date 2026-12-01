/*
 * ============================================================================
 *  MEDIUM 02 : COUNT OF SMALLER NUMBERS AFTER SELF  (revisited with a Fenwick tree)   LeetCode #315
 *  https://leetcode.com/problems/count-of-smaller-numbers-after-self/
 *  Stage 10 · Pattern 116 · Fenwick Tree
 *  Run:  java M02_CountSmallerAfterSelf.java
 *  Full write-up (brute, merge sort with indices): 03-Sorting-and-Searching/24-Merge-Sort/Hard/H01_CountSmallerAfterSelf.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Scan from the RIGHT, keeping a Fenwick tree of counts indexed by value (shifted by 10^4 to be
 *    positive, or compressed). For nums[i], the answer is prefix(value − 1) = how many seen values are
 *    smaller; then add nums[i].
 *      [5,2,6,1] -> [2,1,1,0]      [-1] -> [0]      [-1,-1] -> [0,0]
 *
 *  APPROACH 1 · FOR EACH i, SCAN THE RIGHT SIDE          Time O(n^2)
 *  APPROACH 2 · FENWICK OVER VALUES, RIGHT TO LEFT       Time O(n log V)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Walking from the right, the tree holds exactly the elements after i. Counting how many of them are
 *     smaller is a prefix sum over values."
 * ============================================================================
 */

import java.util.*;

public class M02_CountSmallerAfterSelf {

    static List<Integer> brute(int[] a) { List<Integer> out = new ArrayList<>(); for (int i = 0; i < a.length; i++) { int c = 0; for (int j = i + 1; j < a.length; j++) if (a[j] < a[i]) c++; out.add(c); } return out; }

    static List<Integer> countSmaller(int[] nums) {
        final int OFF = 10_001, N = 20_002; int[] bit = new int[N + 1];
        Integer[] out = new Integer[nums.length];
        for (int i = nums.length - 1; i >= 0; i--) {
            int v = nums[i] + OFF, c = 0;
            for (int j = v - 1; j > 0; j -= j & -j) c += bit[j];
            out[i] = c;
            for (int j = v; j <= N; j += j & -j) bit[j]++;
        }
        return Arrays.asList(out);
    }

    public static void main(String[] args) {
        check("example 1", List.of(2, 1, 1, 0), countSmaller(new int[]{5, 2, 6, 1}));
        check("example 2", List.of(0), countSmaller(new int[]{-1}));
        check("example 3", List.of(0, 0), countSmaller(new int[]{-1, -1}));
        Random r = new Random(611);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(20), -10000, 10000); same("random", brute(a), countSmaller(a)); }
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
