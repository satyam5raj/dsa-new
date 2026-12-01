/*
 * ============================================================================
 *  HARD 02 : NUMBER OF SQUAREFUL ARRAYS                       LeetCode #996
 *  https://leetcode.com/problems/number-of-squareful-arrays/
 *  Stage 4 · Pattern 35 · Permutations
 *  Run:  java H02_SquarefulArrays.java
 * ============================================================================
 *
 *  PROBLEM
 *    An array is squareful if every pair of ADJACENT elements sums to a perfect
 *    square. Count the DISTINCT permutations of nums that are squareful. n <= 12.
 *      [1,17,8] -> 2   ([1,8,17], [17,8,1])      [2,2,2] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Two constraints at once: (1) unique permutations (duplicates!) and (2) adjacency.
 *    Backtracking: sort; place values one at a time; the next value must form a
 *    square with the previous one (prune immediately); skip duplicate copies with the
 *    LC 47 rule.
 *
 *    Graph view: nodes = indexes, edges = pairs summing to a square. A squareful
 *    permutation is a Hamiltonian path. Bitmask DP counts paths:
 *        dp[mask][last] = number of paths using exactly `mask`, ending at `last`
 *    That counts identical values as different, so divide by count(v)! for each value.
 *
 *      [1,17,8]: edges 1-8 (9), 8-17 (25)   paths 1-8-17 and 17-8-1 -> 2
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all permutations into a Set, check adjacency -> O(n · n!).
 *    2. Backtracking with adjacency pruning + duplicate skipping.
 *    3. Bitmask DP over Hamiltonian paths, then divide by multiplicities -> O(n^2 · 2^n).
 *
 *  APPROACH 1 · BRUTE FORCE — all permutations + Set      Time O(n · n!)
 *  APPROACH 2 · PRUNED BACKTRACKING (best to explain)     Time ≪ n! in practice  Space O(n)
 *  APPROACH 3 · BITMASK DP + DIVIDE BY MULTIPLICITIES     Time O(n^2 · 2^n)      Space O(n · 2^n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Most adjacent pairs are NOT squares, so pruning removes almost every branch; the
 *    DP guarantees an exponential (not factorial) bound.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Generate every permutation, keep unique squareful ones."
 *    Back:  "Sort for duplicate skipping. Extend the path only with an unused value whose sum
 *            with the last value is a perfect square, skipping a value equal to an unused
 *            previous copy. Count complete paths."
 *    DP:    "Treat it as counting Hamiltonian paths in the 'sums to a square' graph with
 *            dp[mask][last], then divide by the factorial of each value's count because equal
 *            values are interchangeable."
 *
 *  EDGE CASES   all equal values; single element (counts as 1); no valid arrangement -> 0.
 * ============================================================================
 */

import java.util.*;

public class H02_SquarefulArrays {

    static boolean square(int x) { int r = (int) Math.round(Math.sqrt(x)); return r * r == x; }

    static int squarefulBrute(int[] nums) {
        Set<List<Integer>> set = new HashSet<>();
        perm(nums.clone(), 0, set);
        int c = 0;
        for (List<Integer> p : set) {
            boolean ok = true;
            for (int i = 1; i < p.size() && ok; i++) ok = square(p.get(i) + p.get(i - 1));
            if (ok) c++;
        }
        return c;
    }
    private static void perm(int[] a, int i, Set<List<Integer>> out) {
        if (i == a.length) { List<Integer> p = new ArrayList<>(); for (int x : a) p.add(x); out.add(p); return; }
        for (int j = i; j < a.length; j++) { swap(a, i, j); perm(a, i + 1, out); swap(a, i, j); }
    }
    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    static int numSquarefulPerms(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        return dfs(a, new boolean[a.length], -1, 0);
    }
    private static int dfs(int[] a, boolean[] used, int last, int placed) {
        if (placed == a.length) return 1;
        int c = 0;
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            if (i > 0 && a[i] == a[i - 1] && !used[i - 1]) continue;       // duplicate copy
            if (last >= 0 && !square(last + a[i])) continue;               // adjacency pruning
            used[i] = true;
            c += dfs(a, used, a[i], placed + 1);
            used[i] = false;
        }
        return c;
    }

    static long numSquarefulDP(int[] a) {
        int n = a.length;
        long[][] dp = new long[1 << n][n];
        for (int i = 0; i < n; i++) dp[1 << i][i] = 1;
        for (int mask = 1; mask < (1 << n); mask++)
            for (int last = 0; last < n; last++) {
                if (dp[mask][last] == 0) continue;
                for (int nx = 0; nx < n; nx++)
                    if ((mask >> nx & 1) == 0 && square(a[last] + a[nx])) dp[mask | 1 << nx][nx] += dp[mask][last];
            }
        long total = 0;
        for (int last = 0; last < n; last++) total += dp[(1 << n) - 1][last];
        Map<Integer, Integer> cnt = new HashMap<>();
        for (int x : a) cnt.merge(x, 1, Integer::sum);
        for (int c : cnt.values()) for (int k = 2; k <= c; k++) total /= k;   // equal values are interchangeable
        return total;
    }

    public static void main(String[] args) {
        check("[1,17,8]", 2, numSquarefulPerms(new int[]{1, 17, 8}));
        check("[2,2,2]", 1, numSquarefulPerms(new int[]{2, 2, 2}));
        check("dp [1,17,8]", 2L, numSquarefulDP(new int[]{1, 17, 8}));
        Random r = new Random(5);
        int[] pool = {0, 1, 3, 8, 6, 2, 7, 9, 16, 17};
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(6);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = pool[r.nextInt(pool.length)];
            int want = squarefulBrute(a);
            same("backtracking " + Arrays.toString(a), want, numSquarefulPerms(a));
            same("dp", (long) want, numSquarefulDP(a));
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
