/*
 * ============================================================================
 *  MIXED 02 : MAKE SUM DIVISIBLE BY P                         LeetCode #1590
 *  https://leetcode.com/problems/make-sum-divisible-by-p/
 *  Stage 10 · Mixed Test   ->  PATTERN: modular prefix sums + hash map
 *  Run:  java X02_MakeSumDivisibleByP.java
 * ============================================================================
 *
 *  PROBLEM
 *    Remove the SHORTEST (possibly empty) contiguous subarray so the remaining sum is divisible by p; you may
 *    not remove the whole array. Return its length or -1. n <= 10^5, values <= 10^9, p <= 10^9.
 *      [3,1,4,2], 6 -> 1      [6,3,5,2], 9 -> 2      [1,2,3], 3 -> 0
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Let need = total mod p. Remove a subarray with sum ≡ need (mod p): (P[j] − P[i]) ≡ need  <=>
 *    P[i] ≡ P[j] − need. Keep last index of each prefix remainder; for each j look up (P[j] − need) mod p.
 *
 *  APPROACH 1 · TRY EVERY SUBARRAY                       Time O(n^2)
 *  APPROACH 2 · PREFIX REMAINDERS + LAST-INDEX MAP (pattern)   Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The removed part must carry exactly the extra remainder. A subarray's sum mod p is a difference of
 *     prefix remainders, so for each end I look up the most recent prefix with the right remainder — most
 *     recent gives the shortest subarray."
 *
 *  EDGE CASES   need = 0 -> 0; only the full array works -> -1; remainders with longs.
 * ============================================================================
 */

import java.util.*;

public class X02_MakeSumDivisibleByP {

    static int brute(int[] a, int p) {
        long total = 0; for (int x : a) total += x; if (total % p == 0) return 0;
        int n = a.length, best = Integer.MAX_VALUE;
        for (int i = 0; i < n; i++) { long s = 0; for (int j = i; j < n; j++) { s += a[j]; if (j - i + 1 < n && (total - s) % p == 0) best = Math.min(best, j - i + 1); } }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    static int minSubarray(int[] nums, int p) {
        long total = 0; for (int x : nums) total += x;
        int need = (int) (total % p); if (need == 0) return 0;
        Map<Integer, Integer> last = new HashMap<>(); last.put(0, -1);
        int best = nums.length; long pre = 0;
        for (int j = 0; j < nums.length; j++) {
            pre = (pre + nums[j]) % p;
            int want = (int) ((pre - need + p) % p);
            Integer i = last.get(want);
            if (i != null) best = Math.min(best, j - i);
            last.put((int) pre, j);
        }
        return best == nums.length ? -1 : best;
    }

    public static void main(String[] args) {
        check("example 1", 1, minSubarray(new int[]{3, 1, 4, 2}, 6));
        check("example 2", 2, minSubarray(new int[]{6, 3, 5, 2}, 9));
        check("example 3", 0, minSubarray(new int[]{1, 2, 3}, 3));
        Random r = new Random(676);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(10), 1, 20); int p = 1 + r.nextInt(12); same("random", brute(a, p), minSubarray(a, p)); }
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
