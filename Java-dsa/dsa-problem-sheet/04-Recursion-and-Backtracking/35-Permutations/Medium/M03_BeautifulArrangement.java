/*
 * ============================================================================
 *  MEDIUM 03 : BEAUTIFUL ARRANGEMENT                          LeetCode #526
 *  https://leetcode.com/problems/beautiful-arrangement/
 *  Stage 4 · Pattern 35 · Permutations
 *  Run:  java M03_BeautifulArrangement.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count permutations perm of 1..n (1-indexed) where for every i, perm[i] % i == 0
 *    or i % perm[i] == 0. n <= 15.
 *      n=2 -> 2      n=1 -> 1      n=3 -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Generating all 15! = 1.3·10^12 permutations is impossible. Check the condition
 *    WHILE placing: position pos only accepts values v with v % pos == 0 or
 *    pos % v == 0. Most branches die immediately.
 *    Even better: fill positions from n DOWN to 1 — large positions have very few
 *    compatible values, so pruning happens near the root.
 *
 *    Counting only -> bitmask DP: dp[mask] = number of ways to fill positions
 *    1..popcount(mask) using exactly the values in mask.
 *
 *      n = 3: position 1 accepts anything; position 2 accepts 1, 2; position 3 accepts 1, 3
 *      valid: [1,2,3], [2,1,3], [3,2,1]  -> 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all permutations, check -> O(n · n!) (only n <= 9 or so).
 *    2. Backtracking with the check at each position (fill from the back) -> fast in practice.
 *    3. Bitmask DP over used values -> O(n · 2^n).
 *
 *  APPROACH 1 · BRUTE FORCE — all n! + check              Time O(n · n!)
 *  APPROACH 2 · BACKTRACKING WITH PRUNING                 Time ≪ n! in practice  Space O(n)
 *  APPROACH 3 · BITMASK DP (best guarantee)               Time O(n · 2^n)        Space O(2^n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Pruning kills invalid prefixes early; the DP notices that only WHICH values are
 *    used matters, not their order, collapsing n! states into 2^n.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every permutation and check every position."
 *    Back:  "Place values position by position, only trying values compatible with that
 *            position. Going from position n down prunes harder because big positions have few
 *            divisors/multiples."
 *    DP:    "dp[mask] counts ways to fill the first k = popcount(mask) positions with the
 *            values in mask; extend by putting a compatible unused value at position k+1."
 *
 *  EDGE CASES   n = 1.
 * ============================================================================
 */

import java.util.*;

public class M03_BeautifulArrangement {

    static int countBrute(int n) {
        int[] p = new int[n];
        for (int i = 0; i < n; i++) p[i] = i + 1;
        return permCount(p, 0);
    }
    private static int permCount(int[] p, int i) {
        if (i == p.length) {
            for (int k = 0; k < p.length; k++) if (p[k] % (k + 1) != 0 && (k + 1) % p[k] != 0) return 0;
            return 1;
        }
        int c = 0;
        for (int j = i; j < p.length; j++) { swap(p, i, j); c += permCount(p, i + 1); swap(p, i, j); }
        return c;
    }
    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    static int countArrangement(int n) { return dfs(n, n, new boolean[n + 1]); }
    private static int dfs(int n, int pos, boolean[] used) {
        if (pos == 0) return 1;                                   // every position filled
        int c = 0;
        for (int v = 1; v <= n; v++)
            if (!used[v] && (v % pos == 0 || pos % v == 0)) {     // prune right here
                used[v] = true;
                c += dfs(n, pos - 1, used);
                used[v] = false;
            }
        return c;
    }

    static int countDP(int n) {
        int[] dp = new int[1 << n];
        dp[0] = 1;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (dp[mask] == 0) continue;
            int pos = Integer.bitCount(mask) + 1;                 // next position to fill
            for (int v = 1; v <= n; v++) {
                int bit = 1 << (v - 1);
                if ((mask & bit) == 0 && (v % pos == 0 || pos % v == 0)) dp[mask | bit] += dp[mask];
            }
        }
        return dp[(1 << n) - 1];
    }

    public static void main(String[] args) {
        check("n=1", 1, countArrangement(1));
        check("n=2", 2, countArrangement(2));
        check("n=15", 24679, countArrangement(15));
        check("dp n=15", 24679, countDP(15));
        for (int n = 1; n <= 9; n++) {
            int want = countBrute(n);
            same("backtracking n=" + n, want, countArrangement(n));
            same("dp n=" + n, want, countDP(n));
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
