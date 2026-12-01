/*
 * ============================================================================
 *  HARD 02 : LARGEST COMPONENT SIZE BY COMMON FACTOR          LeetCode #952
 *  https://leetcode.com/problems/largest-component-size-by-common-factor/
 *  Stage 7 · Pattern 72 · Union Find
 *  Run:  java H02_LargestComponentFactor.java
 * ============================================================================
 *
 *  PROBLEM
 *    Unique positive integers (n ≤ 2·10^4, values ≤ 10^5). Connect two numbers if they share a
 *    common factor > 1. Size of the largest connected component.
 *      [4,6,15,35] -> 4        [20,50,9,63] -> 2        [2,3,6,7,4,12,21,39] -> 8
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: gcd(a, b) > 1 for all pairs -> O(n^2 log V) = 4·10^8 -> too slow.
 *    Instead connect each number to its PRIME FACTORS (shared prime = shared factor > 1). Numbers
 *    with a common prime end up in the same set via that prime.
 *    Implementation: for each number, factorise (trial division to sqrt, or a smallest-prime-factor
 *    sieve) and union the number's index with firstOwner[prime] (or a DSU over values + primes).
 *
 *        4 = 2·2, 6 = 2·3, 15 = 3·5, 35 = 5·7  -> 4-6 via 2, 6-15 via 3, 15-35 via 5 -> one component
 *
 *  APPROACH 1 · GCD FOR ALL PAIRS + DSU                  Time O(n^2 log V)
 *  APPROACH 2 · UNION THROUGH PRIME FACTORS (best)       Time O(n √V) or O(V log log V + n log V) with a sieve
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Pairs: "Union every pair with gcd > 1; quadratic."
 *    Prime: "Two numbers share a factor iff they share a prime. For each number, union it with the
 *            first number seen for each of its prime factors. Then count set sizes."
 *
 *  EDGE CASES   1 has no prime factors (its own component); primes appearing once.
 * ============================================================================
 */

import java.util.*;

public class H02_LargestComponentFactor {

    static int[] parent, size;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static void union(int a, int b) { a = find(a); b = find(b); if (a == b) return; if (size[a] < size[b]) { int t = a; a = b; b = t; } parent[b] = a; size[a] += size[b]; }
    static void init(int n) { parent = new int[n]; size = new int[n]; for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; } }
    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }

    static int viaPairs(int[] nums) {
        int n = nums.length; init(n);
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (gcd(nums[i], nums[j]) > 1) union(i, j);
        int best = 0; for (int i = 0; i < n; i++) best = Math.max(best, size[find(i)]); return best;
    }

    static int largestComponentSize(int[] nums) {
        int n = nums.length, max = 0;
        for (int x : nums) max = Math.max(max, x);
        int[] spf = new int[max + 1];                                 // smallest prime factor sieve
        for (int i = 2; i <= max; i++) if (spf[i] == 0) for (long j = i; j <= max; j += i) if (spf[(int) j] == 0) spf[(int) j] = i;
        init(n);
        Map<Integer, Integer> firstOwner = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int x = nums[i];
            while (x > 1) {
                int p = spf[x];
                Integer o = firstOwner.putIfAbsent(p, i);
                if (o != null) union(i, o);
                while (x % p == 0) x /= p;
            }
        }
        int best = 0;
        for (int i = 0; i < n; i++) best = Math.max(best, size[find(i)]);
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 4, largestComponentSize(new int[]{4, 6, 15, 35}));
        check("example 2", 2, largestComponentSize(new int[]{20, 50, 9, 63}));
        check("example 3", 8, largestComponentSize(new int[]{2, 3, 6, 7, 4, 12, 21, 39}));
        Random r = new Random(306);
        for (int t = 0; t < 300; t++) {
            int[] a = r.ints(1 + r.nextInt(15), 1, 60).distinct().toArray();
            same("random", viaPairs(a), largestComponentSize(a));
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
