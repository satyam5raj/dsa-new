/*
 * ============================================================================
 *  HARD 01 : FIND A VALUE OF A MYSTERIOUS FUNCTION CLOSEST TO TARGET   LeetCode #1521
 *  https://leetcode.com/problems/find-a-value-of-a-mysterious-function-closest-to-target/
 *  Stage 10 · Pattern 119 · Sparse Table
 *  Run:  java H01_ClosestAndToTarget.java
 * ============================================================================
 *
 *  PROBLEM
 *    func(l, r) = arr[l] & arr[l+1] & ... & arr[r]. Minimise |func(l, r) − target| over all l <= r.
 *    n <= 10^5, values <= 10^6.
 *      [9,12,3,7,15], target 5 -> 2        [1000000,1000000,1000000], 1 -> 999999        [1,2,4,8,16], 0 -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    For fixed l, AND(l..r) is NON-INCREASING in r. With an O(1) sparse-table AND, binary-search the first r
 *    where the AND drops to <= target; the best for this l is at that r or r − 1. O(n log n).
 *    Even simpler: the set of distinct ANDs of subarrays ENDING at r has at most ~20 values (each new value
 *    loses at least one bit) — carry that set from r − 1 to r.
 *
 *  APPROACH 1 · ALL (l, r) WITH A RUNNING AND            Time O(n^2)
 *  APPROACH 2 · SPARSE-TABLE AND + BINARY SEARCH PER l   Time O(n log n)
 *  APPROACH 3 · DISTINCT ANDs ENDING AT EACH r           Time O(n · 20)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "AND can only lose bits as the range grows, so for each start the values decrease and I can binary
 *     search for the crossing point using O(1) sparse-table ANDs. Alternatively, there are only about 20
 *     distinct AND values ending at any index, so I carry them along."
 *
 *  EDGE CASES   single element; target larger than every AND.
 * ============================================================================
 */

import java.util.*;

public class H01_ClosestAndToTarget {

    static int brute(int[] a, int target) { int best = Integer.MAX_VALUE; for (int l = 0; l < a.length; l++) { int v = -1; for (int r = l; r < a.length; r++) { v &= a[r]; best = Math.min(best, Math.abs(v - target)); } } return best; }

    static int sparse(int[] a, int target) {
        int n = a.length, K = 32 - Integer.numberOfLeadingZeros(n); int[][] st = new int[K][]; st[0] = a.clone();
        for (int k = 1; k < K; k++) { st[k] = new int[n - (1 << k) + 1]; for (int i = 0; i + (1 << k) <= n; i++) st[k][i] = st[k - 1][i] & st[k - 1][i + (1 << (k - 1))]; }
        int best = Integer.MAX_VALUE;
        for (int l = 0; l < n; l++) {
            int lo = l, hi = n - 1;                                         // first r with AND(l..r) <= target
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (and(st, l, mid) <= target) hi = mid; else lo = mid + 1; }
            best = Math.min(best, Math.abs(and(st, l, lo) - target));
            if (lo > l) best = Math.min(best, Math.abs(and(st, l, lo - 1) - target));
        }
        return best;
    }
    private static int and(int[][] st, int l, int r) { int k = 31 - Integer.numberOfLeadingZeros(r - l + 1); return st[k][l] & st[k][r - (1 << k) + 1]; }

    static int closestToTarget(int[] arr, int target) {
        int best = Integer.MAX_VALUE; Set<Integer> ending = new HashSet<>();
        for (int x : arr) {
            Set<Integer> next = new HashSet<>(); next.add(x);
            for (int v : ending) next.add(v & x);
            for (int v : next) best = Math.min(best, Math.abs(v - target));
            ending = next;
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 2, closestToTarget(new int[]{9, 12, 3, 7, 15}, 5));
        check("example 2", 999999, closestToTarget(new int[]{1000000, 1000000, 1000000}, 1));
        check("example 3", 0, closestToTarget(new int[]{1, 2, 4, 8, 16}, 0));
        Random r = new Random(632);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(15), 0, 63); int tg = r.nextInt(70); int want = brute(a, tg); same("sparse", want, sparse(a, tg)); same("sets", want, closestToTarget(a, tg)); }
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
