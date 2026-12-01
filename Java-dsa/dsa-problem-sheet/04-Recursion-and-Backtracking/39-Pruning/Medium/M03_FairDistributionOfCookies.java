/*
 * ============================================================================
 *  MEDIUM 03 : FAIR DISTRIBUTION OF COOKIES                   LeetCode #2305
 *  https://leetcode.com/problems/fair-distribution-of-cookies/
 *  Stage 4 · Pattern 39 · Pruning
 *  Run:  java M03_FairDistributionOfCookies.java
 * ============================================================================
 *
 *  PROBLEM
 *    Give every bag of cookies to one of k children (bags can't be split). The
 *    UNFAIRNESS is the largest total any child gets. Minimise it.  2 ≤ k ≤ n ≤ 8.
 *      cookies [8,15,10,20,8], k=2 -> 31   ([8,15,8] and [10,20])
 *      cookies [6,1,3,2,2,4,1,2], k=3 -> 7
 *
 *  HOW TO THINK ABOUT IT
 *    Assign bags one by one to a child, track each child's total, record the max at
 *    the end -> k^n leaves. Prunes:
 *      1. BRANCH-AND-BOUND: if a child's total already >= best found, this branch
 *         can't improve the answer ✂.
 *      2. SYMMETRY: children are identical; giving a bag to one empty child is the same
 *         as giving it to any other empty child — try only the first empty one.
 *         (More generally skip children whose current total equals one already tried.)
 *      3. Sort bags DESCENDING so the bound bites early.
 *      4. If the number of empty children equals the bags left, every remaining bag
 *         must go to an empty child (optional).
 *
 *      [20,15,10,8,8], k=2:
 *        20 -> child A only (B is "the same empty child") -> halves the tree
 *        best so far 31: any branch where a child reaches 31 is cut
 *
 *    Subset DP (better bound): dp[j][mask] = min unfairness giving the bags in `mask`
 *    to j children = min over submasks s of max(sum[s], dp[j-1][mask ^ s]).
 *    Time O(k · 3^n).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. k^n assignment with max at the leaf.
 *    2. Same search with branch-and-bound + symmetry.
 *    3. Mention the subset DP for a guaranteed O(k · 3^n).
 *
 *  APPROACH 1 · BRUTE FORCE — every assignment            Time O(k^n · k)
 *  APPROACH 2 · BACKTRACKING + BOUND + SYMMETRY (best)    worst O(k^n), tiny in practice
 *  APPROACH 3 · SUBSET DP                                 Time O(k · 3^n)  Space O(k · 2^n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The bound removes every assignment that's already worse than the best answer; the
 *    symmetry rule divides the tree by up to k!.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every child for every bag and take the smallest max total."
 *    B&B:   "Sort bags big to small. When placing a bag, skip a child whose total would reach the
 *            best answer so far, and skip children whose total equals one I've already tried for
 *            this bag (empty children are interchangeable)."
 *    DP:    "Precompute the sum of every subset; dp over children and masks, choosing which subset
 *            the next child gets."
 *
 *  EDGE CASES   k = n (each child one bag -> max bag); all equal bags.
 * ============================================================================
 */

import java.util.*;

public class M03_FairDistributionOfCookies {

    static int brute(int[] cookies, int k) { return bruteDfs(cookies, 0, new int[k]); }
    private static int bruteDfs(int[] c, int i, int[] kids) {
        if (i == c.length) { int m = 0; for (int x : kids) m = Math.max(m, x); return m; }
        int best = Integer.MAX_VALUE;
        for (int j = 0; j < kids.length; j++) { kids[j] += c[i]; best = Math.min(best, bruteDfs(c, i + 1, kids)); kids[j] -= c[i]; }
        return best;
    }

    static int best;
    static int distributeCookies(int[] cookies, int k) {
        int[] c = cookies.clone();
        Arrays.sort(c);
        for (int i = 0, j = c.length - 1; i < j; i++, j--) { int t = c[i]; c[i] = c[j]; c[j] = t; }   // descending
        best = Integer.MAX_VALUE;
        dfs(c, 0, new int[k], 0);
        return best;
    }
    private static void dfs(int[] c, int i, int[] kids, int curMax) {
        if (curMax >= best) return;                                   // ✂ branch-and-bound
        if (i == c.length) { best = curMax; return; }
        Set<Integer> tried = new HashSet<>();
        for (int j = 0; j < kids.length; j++) {
            if (!tried.add(kids[j])) continue;                         // ✂ symmetric child
            if (kids[j] + c[i] >= best) continue;                      // ✂ would not improve
            kids[j] += c[i];
            dfs(c, i + 1, kids, Math.max(curMax, kids[j]));
            kids[j] -= c[i];
        }
    }

    static int subsetDP(int[] cookies, int k) {
        int n = cookies.length, full = (1 << n) - 1;
        int[] sum = new int[1 << n];
        for (int m = 1; m <= full; m++) { int low = Integer.numberOfTrailingZeros(m); sum[m] = sum[m & (m - 1)] + cookies[low]; }
        int[] dp = sum.clone();                                        // one child gets everything in mask
        for (int j = 2; j <= k; j++) {
            int[] nd = new int[1 << n];
            for (int mask = 0; mask <= full; mask++) {
                int bestHere = dp[mask];                               // this child gets nothing
                for (int s = mask; s > 0; s = (s - 1) & mask)
                    bestHere = Math.min(bestHere, Math.max(sum[s], dp[mask ^ s]));
                nd[mask] = bestHere;
            }
            dp = nd;
        }
        return dp[full];
    }

    public static void main(String[] args) {
        check("example 1", 31, distributeCookies(new int[]{8, 15, 10, 20, 8}, 2));
        check("example 2", 7, distributeCookies(new int[]{6, 1, 3, 2, 2, 4, 1, 2}, 3));
        check("dp example 1", 31, subsetDP(new int[]{8, 15, 10, 20, 8}, 2));
        Random r = new Random(12);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(7), k = 2 + r.nextInt(n - 1);
            int[] c = randArray(r, n, 1, 30);
            int want = brute(c, k);
            same("b&b " + Arrays.toString(c) + " k=" + k, want, distributeCookies(c, k));
            same("dp", want, subsetDP(c, k));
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
