/*
 * ============================================================================
 *  MIXED 03 : COUNT ARRAY PAIRS DIVISIBLE BY K                LeetCode #2183
 *  https://leetcode.com/problems/count-array-pairs-divisible-by-k/
 *  Stage 10 · Mixed Test   ->  PATTERN: GCD counting
 *  Run:  java X03_PairsDivisibleByK.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count pairs i < j with nums[i] · nums[j] divisible by k. n <= 10^5, values and k <= 10^5.
 *      [1,2,3,4,5], k 2 -> 7        [1,2,3,4], k 5 -> 0
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Whether x · y is divisible by k depends only on gcd(x, k) and gcd(y, k): x·y ≡ 0 (mod k) iff
 *    gcd(x,k) · gcd(y,k) ≡ 0 (mod k). k has at most ~128 divisors -> count elements per gcd class, then
 *    pair classes (d1, d2) with d1·d2 % k == 0.
 *
 *  APPROACH 1 · ALL PAIRS                                Time O(n^2)
 *  APPROACH 2 · COUNT BY gcd(x, k), PAIR THE CLASSES (pattern)   Time O(n log k + d(k)^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Only the part of each number that it shares with k matters for divisibility by k. So I bucket numbers
 *     by gcd with k — few buckets because they're divisors of k — and count compatible bucket pairs."
 *
 *  EDGE CASES   same bucket paired with itself (c·(c−1)/2); answer up to ~5·10^9 -> long.
 * ============================================================================
 */

import java.util.*;

public class X03_PairsDivisibleByK {

    static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }
    static long brute(int[] a, int k) { long c = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if ((long) a[i] * a[j] % k == 0) c++; return c; }

    static long countPairs(int[] nums, int k) {
        Map<Long, Long> cnt = new HashMap<>();
        for (int x : nums) cnt.merge(gcd(x, k), 1L, Long::sum);
        List<Long> ds = new ArrayList<>(cnt.keySet()); long total = 0;
        for (int i = 0; i < ds.size(); i++) for (int j = i; j < ds.size(); j++) {
            long a = ds.get(i), b = ds.get(j);
            if (a * b % k != 0) continue;
            total += i == j ? cnt.get(a) * (cnt.get(a) - 1) / 2 : cnt.get(a) * cnt.get(b);
        }
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 7L, countPairs(new int[]{1, 2, 3, 4, 5}, 2));
        check("example 2", 0L, countPairs(new int[]{1, 2, 3, 4}, 5));
        Random r = new Random(677);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(15), 1, 40); int k = 1 + r.nextInt(30); same("random", brute(a, k), countPairs(a, k)); }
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
