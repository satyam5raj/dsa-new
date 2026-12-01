/*
 * ============================================================================
 *  MEDIUM 03 : NUMBER OF SUBARRAYS WITH GCD EQUAL TO K        LeetCode #2447
 *  https://leetcode.com/problems/number-of-subarrays-with-gcd-equal-to-k/
 *  Stage 10 · Pattern 110 · GCD, LCM and Number Theory
 *  Run:  java M03_SubarraysGcdK.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count subarrays whose GCD equals k. n <= 1000 on LC (the better method also handles 10^5).
 *      [9,3,1,2,6,3], k 3 -> 4        [4], k 7 -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    O(n^2): for each start, extend and update the gcd; stop early once gcd % k != 0 (it can only shrink
 *    to divisors, so it can never come back to k).
 *    Better: the gcds of all subarrays ENDING at i take only O(log V) distinct values (each new distinct
 *    value is a proper divisor, at least halving). Keep a list of (gcd, count) for subarrays ending at
 *    i−1; extend each by nums[i], merge equal gcds, add nums[i] alone.
 *
 *  APPROACH 1 · ALL SUBARRAYS, gcd FROM SCRATCH          Time O(n^3)
 *  APPROACH 2 · EXTEND EACH START WITH EARLY STOP        Time O(n^2 log V)
 *  APPROACH 3 · DISTINCT gcds ENDING AT i (best)         Time O(n log^2 V)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Extending a subarray can only keep or shrink its gcd to a divisor, so for a fixed end there are only
 *     logarithmically many different gcd values. I carry those groups with their counts from one end to the
 *     next and add up the counts whose gcd is k."
 *
 *  EDGE CASES   k larger than every element -> 0; elements equal to k.
 * ============================================================================
 */

import java.util.*;

public class M03_SubarraysGcdK {

    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }

    static int cubic(int[] a, int k) { int c = 0; for (int i = 0; i < a.length; i++) for (int j = i; j < a.length; j++) { int g = 0; for (int x = i; x <= j; x++) g = gcd(g, a[x]); if (g == k) c++; } return c; }

    static int quadratic(int[] a, int k) {
        int c = 0;
        for (int i = 0; i < a.length; i++) { int g = 0; for (int j = i; j < a.length; j++) { g = gcd(g, a[j]); if (g % k != 0) break; if (g == k) c++; } }
        return c;
    }

    static long subarrayGCD(int[] nums, int k) {
        List<int[]> groups = new ArrayList<>();                          // {gcd, how many subarrays ending here}
        long count = 0;
        for (int x : nums) {
            List<int[]> next = new ArrayList<>();
            for (int[] g : groups) addOrMerge(next, gcd(g[0], x), g[1]);
            addOrMerge(next, x, 1);
            for (int[] g : next) if (g[0] == k) count += g[1];
            groups = next;
        }
        return count;
    }
    private static void addOrMerge(List<int[]> l, int g, int cnt) { if (!l.isEmpty() && l.get(l.size() - 1)[0] == g) l.get(l.size() - 1)[1] += cnt; else l.add(new int[]{g, cnt}); }

    public static void main(String[] args) {
        check("example 1", 4L, subarrayGCD(new int[]{9, 3, 1, 2, 6, 3}, 3));
        check("example 2", 0L, subarrayGCD(new int[]{4}, 7));
        Random r = new Random(573);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 1, 24); int k = 1 + r.nextInt(6); int want = cubic(a, k); same("quadratic", want, quadratic(a, k)); same("groups", (long) want, subarrayGCD(a, k)); }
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
