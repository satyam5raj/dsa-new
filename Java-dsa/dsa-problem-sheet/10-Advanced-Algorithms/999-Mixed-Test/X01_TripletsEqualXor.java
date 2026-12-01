/*
 * ============================================================================
 *  MIXED 01 : COUNT TRIPLETS THAT CAN FORM TWO ARRAYS OF EQUAL XOR   LeetCode #1442
 *  https://leetcode.com/problems/count-triplets-that-can-form-two-arrays-of-equal-xor/
 *  Stage 10 · Mixed Test   ->  PATTERN: prefix XOR + hashing
 *  Run:  java X01_TripletsEqualXor.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count (i, j, k) with i < j <= k and a == b, where a = arr[i] ^ ... ^ arr[j−1], b = arr[j] ^ ... ^ arr[k].
 *      [2,3,1,6,7] -> 4        [1,1,1,1,1] -> 10
 *
 *  SIGNAL YOU SHOULD SPOT
 *    a == b  <=>  a ^ b == 0  <=>  XOR(arr[i..k]) == 0  <=>  P[i] == P[k+1] (prefix XORs). Then j can be ANY of
 *    i+1..k — that's k − i choices. So: Σ over pairs x < y with P[x] == P[y] of (y − 1 − x).
 *    One pass with per-value (count, sum of indices): contribution of y = count·(y − 1) − sumIdx.
 *
 *  APPROACH 1 · ALL (i, j, k) WITH PREFIX XORS           Time O(n^3)
 *  APPROACH 2 · PAIRS (i, k) WITH XOR 0, ADD k − i       Time O(n^2)
 *  APPROACH 3 · HASH MAP OF (count, index sum) PER PREFIX VALUE (pattern)   Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "a equals b exactly when the whole range XORs to zero, and then the split point j is free. Equal prefix
 *     XORs mark those ranges; for each right end I add up (right − left − 1) over earlier equal prefixes using
 *     a running count and index sum."
 *
 *  EDGE CASES   all equal pairs; zeros.
 * ============================================================================
 */

import java.util.*;

public class X01_TripletsEqualXor {

    static int brute(int[] a) { int n = a.length, c = 0; for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j; k < n; k++) { int x = 0, y = 0; for (int t = i; t < j; t++) x ^= a[t]; for (int t = j; t <= k; t++) y ^= a[t]; if (x == y) c++; } return c; }

    static int quadratic(int[] a) { int n = a.length, c = 0; for (int i = 0; i < n; i++) { int x = 0; for (int k = i; k < n; k++) { x ^= a[k]; if (x == 0 && k > i) c += k - i; } } return c; }

    static int countTriplets(int[] arr) {
        Map<Integer, int[]> seen = new HashMap<>();                     // prefix value -> {count, sum of indices}
        seen.put(0, new int[]{1, 0});                                   // P[0] = 0 at index 0
        int p = 0, total = 0;
        for (int y = 1; y <= arr.length; y++) {
            p ^= arr[y - 1];
            int[] cs = seen.computeIfAbsent(p, k -> new int[2]);
            total += cs[0] * (y - 1) - cs[1];
            cs[0]++; cs[1] += y;
        }
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 4, countTriplets(new int[]{2, 3, 1, 6, 7}));
        check("example 2", 10, countTriplets(new int[]{1, 1, 1, 1, 1}));
        Random r = new Random(675);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(10), 1, 7); int want = brute(a); same("quadratic", want, quadratic(a)); same("hash", want, countTriplets(a)); }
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
