/*
 * ============================================================================
 *  HARD 01 : LARGEST COMPONENT SIZE BY COMMON FACTOR  (revisited with an SPF sieve)   LeetCode #952
 *  https://leetcode.com/problems/largest-component-size-by-common-factor/
 *  Stage 10 · Pattern 112 · Prime Sieve
 *  Run:  java H01_LargestComponentFactor.java
 *  Full write-up (pairwise gcd, trial-division factoring, DSU): 07-Graphs/72-Union-Find/Hard/H02_LargestComponentFactor.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Numbers are connected if they share a factor > 1; return the largest connected component. n <= 2·10^4,
 *    values <= 10^5. Union each number with its PRIME factors (primes act as hub nodes), then count. The
 *    sieve part: an SPF table factorises every value in O(log v) instead of O(sqrt v) trial division.
 *      [4,6,15,35] -> 4      [20,50,9,63] -> 2      [2,3,6,7,4,12,21,39] -> 8
 *
 *  APPROACH 1 · PAIRWISE gcd > 1 -> UNION                Time O(n^2 log V)
 *  APPROACH 2 · SPF SIEVE + DSU OVER VALUES AND PRIMES   Time O(V log log V + n log V · α)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Sharing any prime connects numbers, so I union every number with each of its prime factors. The
 *     smallest-prime-factor sieve gives those factors in logarithmic time per number."
 * ============================================================================
 */

import java.util.*;

public class H01_LargestComponentFactor {

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static void union(int a, int b) { parent[find(a)] = find(b); }
    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }

    static int pairwise(int[] a) {
        int n = a.length; parent = new int[n]; for (int i = 0; i < n; i++) parent[i] = i;
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (gcd(a[i], a[j]) > 1) union(i, j);
        Map<Integer, Integer> sz = new HashMap<>(); int best = 0; for (int i = 0; i < n; i++) best = Math.max(best, sz.merge(find(i), 1, Integer::sum)); return best;
    }

    static int largestComponentSize(int[] nums) {
        int max = 0; for (int x : nums) max = Math.max(max, x);
        int[] spf = new int[max + 1];
        for (int i = 2; i <= max; i++) if (spf[i] == 0) for (int j = i; j <= max; j += i) if (spf[j] == 0) spf[j] = i;
        parent = new int[max + 1]; for (int i = 0; i <= max; i++) parent[i] = i;     // node = value or prime
        for (int x : nums) { int y = x; while (y > 1) { int p = spf[y]; union(x, p); while (y % p == 0) y /= p; } }
        Map<Integer, Integer> sz = new HashMap<>(); int best = 0;
        for (int x : nums) best = Math.max(best, sz.merge(find(x), 1, Integer::sum));
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 4, largestComponentSize(new int[]{4, 6, 15, 35}));
        check("example 2", 2, largestComponentSize(new int[]{20, 50, 9, 63}));
        check("example 3", 8, largestComponentSize(new int[]{2, 3, 6, 7, 4, 12, 21, 39}));
        Random r = new Random(587);
        for (int t = 0; t < 300; t++) { int[] a = r.ints(1 + r.nextInt(12), 1, 60).distinct().toArray(); same("random", pairwise(a), largestComponentSize(a)); }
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
