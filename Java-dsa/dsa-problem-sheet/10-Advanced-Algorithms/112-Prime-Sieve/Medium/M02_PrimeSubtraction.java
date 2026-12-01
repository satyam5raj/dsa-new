/*
 * ============================================================================
 *  MEDIUM 02 : PRIME SUBTRACTION OPERATION                    LeetCode #2601
 *  https://leetcode.com/problems/prime-subtraction-operation/
 *  Stage 10 · Pattern 112 · Prime Sieve
 *  Run:  java M02_PrimeSubtraction.java
 * ============================================================================
 *
 *  PROBLEM
 *    For each index at most once, you may subtract a prime p < nums[i] from nums[i]. Can the array become
 *    STRICTLY increasing? (n <= 1000, values <= 1000)
 *      [4,9,6,10] -> true ([1,2,6,10])      [6,8,11,12] -> true      [5,8,3] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Greedy left to right: make each element AS SMALL AS POSSIBLE while still > previous — that leaves the
 *    most room for later elements. So subtract the LARGEST prime p < nums[i] with nums[i] − p > prev
 *    (i.e. p < nums[i] − prev); if none, keep nums[i] (still must exceed prev). Sieve primes up to 1000.
 *
 *  APPROACH 1 · DFS OVER ALL CHOICES (no prime / each prime)   Time exponential
 *  APPROACH 2 · GREEDY SMALLEST VALID VALUE + SIEVE (best)     Time O(n · V) or O(n log V) with a sorted prime list
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Keeping each element as small as possible (but above the previous one) can only help the rest of the
 *     array, so for each element I subtract the biggest prime that keeps it above the previous value."
 *
 *  EDGE CASES   nums[i] <= prev with no subtraction possible -> false; 1 can't be reduced.
 * ============================================================================
 */

import java.util.*;

public class M02_PrimeSubtraction {

    static boolean[] PRIME = new boolean[1001];
    static { Arrays.fill(PRIME, 2, 1001, true); for (int p = 2; p * p <= 1000; p++) if (PRIME[p]) for (int q = p * p; q <= 1000; q += p) PRIME[q] = false; }

    static boolean dfs(int[] a, int i, int prev) {
        if (i == a.length) return true;
        if (a[i] > prev && dfs(a, i + 1, a[i])) return true;
        for (int p = 2; p < a[i]; p++) if (PRIME[p] && a[i] - p > prev && dfs(a, i + 1, a[i] - p)) return true;
        return false;
    }

    static boolean primeSubOperation(int[] nums) {
        int prev = 0;
        for (int x : nums) {
            int best = x;                                               // no subtraction
            for (int p = Math.min(x - 1, x - prev - 1); p >= 2; p--) if (PRIME[p]) { best = x - p; break; }   // largest p with x − p > prev
            if (best <= prev) return false;
            prev = best;
        }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", true, primeSubOperation(new int[]{4, 9, 6, 10}));
        check("example 2", true, primeSubOperation(new int[]{6, 8, 11, 12}));
        check("example 3", false, primeSubOperation(new int[]{5, 8, 3}));
        Random r = new Random(585);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(5), 1, 20); same("random", dfs(a, 0, 0), primeSubOperation(a)); }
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
