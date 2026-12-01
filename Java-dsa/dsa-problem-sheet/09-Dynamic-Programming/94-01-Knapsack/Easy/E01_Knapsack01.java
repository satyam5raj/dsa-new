/*
 * ============================================================================
 *  EASY 01 : 0 - 1 KNAPSACK PROBLEM                           GeeksforGeeks
 *  https://www.geeksforgeeks.org/problems/0-1-knapsack-problem0945/1
 *  Stage 9 · Pattern 94 · 0/1 Knapsack
 *  Run:  java E01_Knapsack01.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    n items with weight wt[i] and value val[i], bag capacity W. Each item taken at most once.
 *    Maximum total value with total weight <= W.
 *      W 4, val [1,2,3], wt [4,5,1] -> 3        W 3, val [1,2,3], wt [4,5,6] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    For the last item: skip it, or take it (if it fits) and solve the rest with less capacity.
 *        dp[i][c] = max(dp[i−1][c], val[i−1] + dp[i−1][c − wt[i−1]])
 *    Only row i−1 is read -> one array, capacity loop DOWNWARD (so dp[c − w] is still the old row).
 *    Greedy by value/weight ratio is WRONG for 0/1 (works only for fractional knapsack).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute force: take/skip recursion. 2. State = (index, capacity left). 3. 2-D table.
 *    4. Compress to 1-D, explain why the loop goes downward.
 *
 *  APPROACH 1 · ALL SUBSETS                              Time O(2^n · n)
 *  APPROACH 2 · 2-D TABLE                                Time O(n·W)  Space O(n·W)
 *  APPROACH 3 · ONE ROW, CAPACITY DOWNWARD (best)        Time O(n·W)  Space O(W)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each item is either in or out, and the future only depends on capacity left: dp over (items seen,
 *     capacity). In one array I go from high capacity to low so I read last item's values, never this
 *     item's — that's what makes it 0/1."
 *
 *  EDGE CASES   nothing fits -> 0; items with weight 0 (allowed: handle via the downward loop to c >= 0).
 * ============================================================================
 */

import java.util.*;

public class E01_Knapsack01 {

    static int brute(int W, int[] val, int[] wt) {
        int n = val.length, best = 0;
        for (int m = 0; m < 1 << n; m++) { int w = 0, v = 0; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { w += wt[i]; v += val[i]; } if (w <= W) best = Math.max(best, v); }
        return best;
    }

    static int table(int W, int[] val, int[] wt) {
        int n = val.length; int[][] dp = new int[n + 1][W + 1];
        for (int i = 1; i <= n; i++) for (int c = 0; c <= W; c++) {
            dp[i][c] = dp[i - 1][c];
            if (wt[i - 1] <= c) dp[i][c] = Math.max(dp[i][c], val[i - 1] + dp[i - 1][c - wt[i - 1]]);
        }
        return dp[n][W];
    }

    static int knapSack(int W, int[] val, int[] wt) {
        int[] dp = new int[W + 1];
        for (int i = 0; i < val.length; i++)
            for (int c = W; c >= wt[i]; c--)
                dp[c] = Math.max(dp[c], dp[c - wt[i]] + val[i]);
        return dp[W];
    }

    public static void main(String[] args) {
        check("GFG example 1", 3, knapSack(4, new int[]{1, 2, 3}, new int[]{4, 5, 1}));
        check("GFG example 2", 0, knapSack(3, new int[]{1, 2, 3}, new int[]{4, 5, 6}));
        check("ratio greedy fails", 220, knapSack(50, new int[]{60, 100, 120}, new int[]{10, 20, 30}));
        Random r = new Random(445);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10); int[] v = randArray(r, n, 1, 30), w = randArray(r, n, 1, 12); int W = r.nextInt(30);
            int want = brute(W, v, w);
            same("table", want, table(W, v, w)); same("one row", want, knapSack(W, v, w));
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
