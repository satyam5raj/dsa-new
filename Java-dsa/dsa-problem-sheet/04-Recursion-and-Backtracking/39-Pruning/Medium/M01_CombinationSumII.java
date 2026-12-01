/*
 * ============================================================================
 *  MEDIUM 01 : COMBINATION SUM II  (revisited as pruning)     LeetCode #40
 *  https://leetcode.com/problems/combination-sum-ii/
 *  Stage 4 · Pattern 39 · Pruning
 *  Run:  java M01_CombinationSumII.java
 *  Full write-up:
 *    04-Recursion-and-Backtracking/37-Combination-Sum/Medium/M01_CombinationSumII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each candidate used at most once; return unique combinations summing to target.
 *      [10,1,2,7,6,1,5], 8 -> [[1,1,6],[1,2,5],[1,7],[2,6]]
 *
 *  WHY IT'S A PRUNING PROBLEM
 *    Two prunes, both enabled by SORTING:
 *      1. BREAK: candidates[i] > remaining -> every later candidate is too big as well.
 *      2. DUPLICATE SKIP: at the same depth, if candidates[i] == candidates[i-1] (and
 *         i > start), choosing it would rebuild exactly the subtree we just explored.
 *
 *      sorted [1,1,2,5,6,7,10], depth 0:
 *        pick first 1 -> explore
 *        pick second 1 at depth 0 -> same subtree as the first ✂
 *        pick 10 > 8 -> break ✂
 *
 *  APPROACH 1 · ALL SUBSETS + SET DEDUPE                  Time O(n · 2^n), duplicates generated then removed
 *  APPROACH 2 · SORT + BREAK + SKIP DUPLICATES (best)     only distinct, feasible branches
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Plain:  "Every subset; keep those summing to target; a set of sorted lists removes duplicates."
 *    Pruned: "Sort. In the loop at each depth, skip a value equal to the previous one at this
 *             depth, and break once a value exceeds the remaining target."
 * ============================================================================
 */

import java.util.*;

public class M01_CombinationSumII {

    static long nodes;

    static List<List<Integer>> plain(int[] c, int target) {
        Set<List<Integer>> set = new TreeSet<>(Comparator.comparing(Object::toString));
        int[] s = c.clone(); Arrays.sort(s);
        subsets(s, 0, target, new ArrayList<>(), set);
        return new ArrayList<>(set);
    }
    private static void subsets(int[] s, int i, int left, List<Integer> path, Set<List<Integer>> set) {
        nodes++;
        if (i == s.length) { if (left == 0) set.add(new ArrayList<>(path)); return; }
        path.add(s[i]); subsets(s, i + 1, left - s[i], path, set); path.remove(path.size() - 1);
        subsets(s, i + 1, left, path, set);
    }

    static List<List<Integer>> combinationSum2(int[] candidates, int target) {
        int[] s = candidates.clone(); Arrays.sort(s);
        List<List<Integer>> res = new ArrayList<>();
        dfs(s, 0, target, new ArrayList<>(), res);
        res.sort(Comparator.comparing(Object::toString));
        return res;
    }
    private static void dfs(int[] s, int start, int left, List<Integer> path, List<List<Integer>> res) {
        nodes++;
        if (left == 0) { res.add(new ArrayList<>(path)); return; }
        for (int i = start; i < s.length; i++) {
            if (i > start && s[i] == s[i - 1]) continue;     // ✂ same value, same depth
            if (s[i] > left) break;                          // ✂ sorted
            path.add(s[i]); dfs(s, i + 1, left - s[i], path, res); path.remove(path.size() - 1);
        }
    }

    public static void main(String[] args) {
        check("example 1", plain(new int[]{10, 1, 2, 7, 6, 1, 5}, 8), combinationSum2(new int[]{10, 1, 2, 7, 6, 1, 5}, 8));
        check("example 1 count", 4, combinationSum2(new int[]{10, 1, 2, 7, 6, 1, 5}, 8).size());
        check("example 2", List.of(List.of(1, 2, 2), List.of(5)), combinationSum2(new int[]{2, 5, 2, 1, 2}, 5));
        Random r = new Random(10);
        long a = 0, b = 0;
        for (int t = 0; t < 300; t++) {
            int[] c = randArray(r, 1 + r.nextInt(14), 1, 6);
            int target = 1 + r.nextInt(15);
            nodes = 0; List<List<Integer>> want = plain(c, target); a += nodes;
            nodes = 0; List<List<Integer>> got = combinationSum2(c, target); b += nodes;
            same(Arrays.toString(c) + " " + target, want, got);
        }
        System.out.println("  nodes: plain=" + a + "  pruned=" + b);
        check("pruning visits fewer nodes", true, b * 10 < a);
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
