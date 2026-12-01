/*
 * ============================================================================
 *  MEDIUM 05 : XOR QUERIES OF A SUBARRAY                      LeetCode #1310
 *  https://leetcode.com/problems/xor-queries-of-a-subarray/
 *  Stage 10 · Pattern 109 · Bit Manipulation
 *  Run:  java M05_XorQueries.java
 * ============================================================================
 *
 *  PROBLEM
 *    For each query [l, r], return arr[l] ^ ... ^ arr[r]. n, q <= 3·10^4.
 *      arr [1,3,4,8], queries [[0,1],[1,2],[0,3],[3,3]] -> [2,7,14,8]
 *
 *  HOW TO THINK ABOUT IT
 *    Prefix XOR works like prefix sums because XOR is its own inverse:
 *        P[0] = 0, P[i+1] = P[i] ^ arr[i];   xor(l..r) = P[r+1] ^ P[l]   (the shared prefix cancels)
 *
 *  APPROACH 1 · XOR EACH RANGE DIRECTLY                  Time O(n · q)
 *  APPROACH 2 · PREFIX XOR (best)                        Time O(n + q)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Exactly prefix sums with XOR instead of +: XOR-ing two prefixes cancels the common part and leaves
 *     the range."
 *
 *  EDGE CASES   l == r -> arr[l].
 * ============================================================================
 */

import java.util.*;

public class M05_XorQueries {

    static int[] brute(int[] a, int[][] q) { int[] out = new int[q.length]; for (int i = 0; i < q.length; i++) for (int j = q[i][0]; j <= q[i][1]; j++) out[i] ^= a[j]; return out; }

    static int[] xorQueries(int[] arr, int[][] queries) {
        int[] P = new int[arr.length + 1];
        for (int i = 0; i < arr.length; i++) P[i + 1] = P[i] ^ arr[i];
        int[] out = new int[queries.length];
        for (int i = 0; i < queries.length; i++) out[i] = P[queries[i][1] + 1] ^ P[queries[i][0]];
        return out;
    }

    public static void main(String[] args) {
        check("example 1", "[2, 7, 14, 8]", Arrays.toString(xorQueries(new int[]{1, 3, 4, 8}, new int[][]{{0, 1}, {1, 2}, {0, 3}, {3, 3}})));
        check("example 2", "[8, 0, 4, 4]", Arrays.toString(xorQueries(new int[]{4, 8, 2, 10}, new int[][]{{2, 3}, {1, 3}, {0, 0}, {0, 3}})));
        Random r = new Random(566);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(15), 0, 1000); int[][] q = new int[5][];
            for (int i = 0; i < 5; i++) { int l = r.nextInt(a.length), rr = l + r.nextInt(a.length - l); q[i] = new int[]{l, rr}; }
            same("random", Arrays.toString(brute(a, q)), Arrays.toString(xorQueries(a, q)));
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
