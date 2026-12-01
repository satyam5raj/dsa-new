/*
 * ============================================================================
 *  EASY 01 : COMBINATION SUM III  (revisited as pruning)      LeetCode #216
 *  https://leetcode.com/problems/combination-sum-iii/
 *  Stage 4 · Pattern 39 · Pruning
 *  Run:  java E01_CombinationSumIII.java
 *  Full write-up:
 *    04-Recursion-and-Backtracking/36-Combinations/Medium/M02_CombinationSumIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    All sets of k distinct digits 1..9 summing to n.   k=3, n=9 -> [[1,2,6],[1,3,5],[2,3,4]]
 *
 *  WHY IT'S A PRUNING PROBLEM
 *    With `need` slots left and the next digit d, the reachable sums are bounded:
 *        smallest possible = d + (d+1) + ... (need digits)
 *        largest  possible = 9 + 8 + ...      (need digits)
 *    If the remaining target is outside [smallest, largest] the branch is dead.
 *    And since digits increase, once d > remaining target we can BREAK.
 *
 *      k=3, n=9, picked [1]: need 2 from {2..9}, remaining 8:
 *        min = 2+3 = 5 ≤ 8 ≤ max = 9+8 = 17 -> explore
 *      picked [5]: need 2 from {6..9}, remaining 4: min = 6+7 = 13 > 4 -> ✂
 *
 *  APPROACH 1 · NO PRUNING (check at the leaf)            nodes ≈ C(9, k) and their prefixes
 *  APPROACH 2 · BREAK + MIN/MAX BOUNDS (best)             visits only branches that can succeed
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Plain:  "Choose k increasing digits; at the end check the sum."
 *    Pruned: "Digits are increasing, so I break as soon as a digit exceeds what's left, and I
 *             skip branches where even the smallest or largest completion can't hit the target."
 *    The node counters in main show the difference.
 * ============================================================================
 */

import java.util.*;

public class E01_CombinationSumIII {

    static long nodes;

    static List<List<Integer>> plain(int k, int n) { List<List<Integer>> res = new ArrayList<>(); plainDfs(k, n, 1, new ArrayList<>(), res); return res; }
    private static void plainDfs(int k, int n, int start, List<Integer> path, List<List<Integer>> res) {
        nodes++;
        if (path.size() == k) { if (n == 0) res.add(new ArrayList<>(path)); return; }
        for (int d = start; d <= 9; d++) { path.add(d); plainDfs(k, n - d, d + 1, path, res); path.remove(path.size() - 1); }
    }

    static List<List<Integer>> combinationSum3(int k, int n) { List<List<Integer>> res = new ArrayList<>(); dfs(k, n, 1, new ArrayList<>(), res); return res; }
    private static void dfs(int k, int n, int start, List<Integer> path, List<List<Integer>> res) {
        nodes++;
        int need = k - path.size();
        if (need == 0) { if (n == 0) res.add(new ArrayList<>(path)); return; }
        int min = need * (2 * start + need - 1) / 2;            // start + ... + (start+need-1)
        int max = need * (19 - need) / 2;                       // 9 + 8 + ... (need terms)
        if (n < min || n > max) return;                         // ✂ infeasible
        for (int d = start; d <= 9; d++) {
            if (d > n) break;                                   // ✂ sorted: later digits are bigger
            path.add(d); dfs(k, n - d, d + 1, path, res); path.remove(path.size() - 1);
        }
    }

    public static void main(String[] args) {
        check("k=3 n=9", List.of(List.of(1, 2, 6), List.of(1, 3, 5), List.of(2, 3, 4)), combinationSum3(3, 9));
        check("k=4 n=1", List.of(), combinationSum3(4, 1));
        long plainNodes = 0, prunedNodes = 0;
        for (int k = 1; k <= 9; k++)
            for (int n = 1; n <= 60; n++) {
                nodes = 0; List<List<Integer>> a = plain(k, n); plainNodes += nodes;
                nodes = 0; List<List<Integer>> b = combinationSum3(k, n); prunedNodes += nodes;
                same("k=" + k + " n=" + n, a, b);
            }
        System.out.println("  nodes visited over all (k, n): plain=" + plainNodes + "  pruned=" + prunedNodes);
        check("pruning visits fewer nodes", true, prunedNodes * 5 < plainNodes);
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
