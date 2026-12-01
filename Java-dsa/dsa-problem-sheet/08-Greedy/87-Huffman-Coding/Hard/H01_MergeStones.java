/*
 * ============================================================================
 *  HARD 01 : MINIMUM COST TO MERGE STONES                     LeetCode #1000
 *  https://leetcode.com/problems/minimum-cost-to-merge-stones/
 *  Stage 8 · Pattern 87 · Huffman Coding  (the case where the greedy FAILS)
 *  Run:  java H01_MergeStones.java
 * ============================================================================
 *
 *  PROBLEM
 *    n piles in a row. A move merges exactly k CONSECUTIVE piles into one, costing their total. Minimum
 *    cost to end with one pile, or -1 if impossible. n <= 30, 2 <= k <= 30.
 *      [3,2,4,1], k 2 -> 20      [3,2,4,1], k 3 -> -1      [3,5,1,2,6], k 3 -> 25
 *
 *  HOW TO THINK ABOUT IT
 *    Looks like Huffman, but the two (k) smallest may not be adjacent, and merging a cheap window now can
 *    force expensive merges later — "merge the cheapest window" is WRONG (main() finds a counterexample).
 *    Feasibility: each move removes k−1 piles, so need (n − 1) % (k − 1) == 0.
 *    Interval DP:
 *      dp[i][j] = min cost to merge stones[i..j] into as FEW piles as possible
 *                 (that's ((j−i) % (k−1)) + 1 piles).
 *      dp[i][j] = min over m = i, i+(k−1), i+2(k−1), ... < j of dp[i][m] + dp[m+1][j]
 *                 (left part becomes exactly 1 pile, right part the rest)
 *      if (j − i) % (k − 1) == 0: those piles are exactly k -> merge them: dp[i][j] += sum(i..j)
 *
 *  APPROACH 1 · TRY EVERY SEQUENCE OF MOVES              exponential
 *  APPROACH 2 · GREEDY CHEAPEST WINDOW                   O(n^2) — WRONG (shown)
 *  APPROACH 3 · INTERVAL DP (correct)                    Time O(n^3 / k)  Space O(n^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Unlike Huffman, merges must be adjacent and exactly k at a time, so the exchange argument breaks.
 *     I use interval DP: the last merge of [i..j] combines k piles; I split [i..j] into a left block
 *     that becomes one pile and a right block that becomes the remaining piles. Every stone's weight is
 *     added each time its range collapses to one pile."
 *
 *  EDGE CASES   n == 1 -> 0; (n−1) % (k−1) != 0 -> -1.
 * ============================================================================
 */

import java.util.*;

public class H01_MergeStones {

    static int brute(List<Integer> p, int k) {
        if (p.size() == 1) return 0;
        if (p.size() < k) return -1;
        int best = -1;
        for (int i = 0; i + k <= p.size(); i++) {
            int s = 0; for (int j = i; j < i + k; j++) s += p.get(j);
            List<Integer> q = new ArrayList<>(p.subList(0, i)); q.add(s); q.addAll(p.subList(i + k, p.size()));
            int sub = brute(q, k);
            if (sub >= 0 && (best < 0 || s + sub < best)) best = s + sub;
        }
        return best;
    }

    static int greedy(int[] stones, int k) {
        List<Integer> p = new ArrayList<>(); for (int x : stones) p.add(x);
        if ((p.size() - 1) % (k - 1) != 0) return -1;
        int cost = 0;
        while (p.size() > 1) {
            int bi = 0, bs = Integer.MAX_VALUE;
            for (int i = 0; i + k <= p.size(); i++) { int s = 0; for (int j = i; j < i + k; j++) s += p.get(j); if (s < bs) { bs = s; bi = i; } }
            for (int j = 0; j < k; j++) p.remove(bi);
            p.add(bi, bs); cost += bs;
        }
        return cost;
    }

    static int mergeStones(int[] stones, int k) {
        int n = stones.length;
        if ((n - 1) % (k - 1) != 0) return -1;
        int[] pre = new int[n + 1];
        for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + stones[i];
        int[][] dp = new int[n][n];
        for (int len = 2; len <= n; len++)
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                dp[i][j] = Integer.MAX_VALUE;
                for (int m = i; m < j; m += k - 1) dp[i][j] = Math.min(dp[i][j], dp[i][m] + dp[m + 1][j]);
                if ((j - i) % (k - 1) == 0) dp[i][j] += pre[j + 1] - pre[i];
            }
        return dp[0][n - 1];
    }

    public static void main(String[] args) {
        check("example 1", 20, mergeStones(new int[]{3, 2, 4, 1}, 2));
        check("example 2", -1, mergeStones(new int[]{3, 2, 4, 1}, 3));
        check("example 3", 25, mergeStones(new int[]{3, 5, 1, 2, 6}, 3));
        Random r = new Random(395);
        boolean greedyFailed = false;
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(7), k = 2 + r.nextInt(2);
            int[] a = randArray(r, n, 1, 10);
            List<Integer> l = new ArrayList<>(); for (int x : a) l.add(x);
            int want = brute(l, k);
            same("dp", want, mergeStones(a, k));
            if (greedy(a, k) != want) greedyFailed = true;
        }
        check("greedy cheapest-window fails on some input", true, greedyFailed);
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
