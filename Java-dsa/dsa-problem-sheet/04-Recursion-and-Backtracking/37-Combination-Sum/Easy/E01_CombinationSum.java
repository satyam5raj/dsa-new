/*
 * ============================================================================
 *  EASY 01 : COMBINATION SUM                                  LeetCode #39
 *  https://leetcode.com/problems/combination-sum/
 *  Stage 4 · Pattern 37 · Combination Sum
 *  Run:  java E01_CombinationSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Distinct positive candidates; each may be used UNLIMITED times. Return all unique
 *    combinations summing to target.
 *      [2,3,6,7], 7 -> [[2,2,3],[7]]       [2,3,5], 8 -> [[2,2,2,2],[2,3,3],[3,5]]
 *
 *  HOW TO THINK ABOUT IT
 *    Tree of choices with a remaining target. To keep [2,2,3] and [3,2,2] from both
 *    appearing, choose candidates in NON-DECREASING index order (start index). Reuse
 *    means "recurse from the same index".
 *
 *      rem 7 ── 2 ─ rem 5 ── 2 ─ rem 3 ── 2 ─ rem 1 (2 > 1: break)
 *                │          └ 3 ─ rem 0 ✓ [2,2,3]
 *                └ 3 ─ rem 2 (3 > 2: break)
 *            ── 7 ─ rem 0 ✓ [7]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: at each step try EVERY candidate (any order), collect sorted results in a
 *       Set to remove permutations -> explores many duplicate orderings.
 *    2. Start index + sort + break when candidate > remaining.
 *
 *  APPROACH 1 · BRUTE FORCE — every order, dedupe with a Set   Time exponential (many duplicates)
 *  APPROACH 2 · START INDEX + SORT + BREAK (best)              Time O(output · depth) roughly
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each combination is generated exactly once (no Set), and the break stops the loop
 *    at the first too-large candidate.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try any candidate at every step and dedupe sorted results."
 *    Best:  "Sort candidates. dfs(start, remaining): for i from start, if c[i] > remaining
 *            break; otherwise add it and recurse with the same i (reuse allowed). Record when
 *            remaining hits 0."
 *
 *  EDGE CASES   target smaller than all candidates -> []; a single candidate dividing target.
 * ============================================================================
 */

import java.util.*;

public class E01_CombinationSum {

    static List<List<Integer>> combinationSumBrute(int[] c, int target) {
        Set<List<Integer>> set = new HashSet<>();
        any(c, target, new ArrayList<>(), set);
        return canon(new ArrayList<>(set));
    }
    private static void any(int[] c, int rem, List<Integer> path, Set<List<Integer>> set) {
        if (rem == 0) { List<Integer> s = new ArrayList<>(path); Collections.sort(s); set.add(s); return; }
        for (int x : c) if (x <= rem) { path.add(x); any(c, rem - x, path, set); path.remove(path.size() - 1); }
    }

    static List<List<Integer>> combinationSum(int[] candidates, int target) {
        int[] c = candidates.clone();
        Arrays.sort(c);
        List<List<Integer>> res = new ArrayList<>();
        dfs(c, 0, target, new ArrayList<>(), res);
        return canon(res);
    }
    private static void dfs(int[] c, int start, int rem, List<Integer> path, List<List<Integer>> res) {
        if (rem == 0) { res.add(new ArrayList<>(path)); return; }
        for (int i = start; i < c.length; i++) {
            if (c[i] > rem) break;                         // sorted: the rest are bigger too
            path.add(c[i]);
            dfs(c, i, rem - c[i], path, res);              // same i: reuse allowed
            path.remove(path.size() - 1);
        }
    }

    static List<List<Integer>> canon(List<List<Integer>> x) { List<List<Integer>> c = new ArrayList<>(x); c.sort(Comparator.comparing(Object::toString)); return c; }

    public static void main(String[] args) {
        check("[2,3,6,7] t=7", canon(List.of(List.of(2, 2, 3), List.of(7))), combinationSum(new int[]{2, 3, 6, 7}, 7));
        check("[2,3,5] t=8", canon(List.of(List.of(2, 2, 2, 2), List.of(2, 3, 3), List.of(3, 5))), combinationSum(new int[]{2, 3, 5}, 8));
        check("[2] t=1", List.of(), combinationSum(new int[]{2}, 1));
        Random r = new Random(1);
        for (int t = 0; t < 200; t++) {
            int[] c = new TreeSet<>(Arrays.stream(randArray(r, 1 + r.nextInt(4), 2, 9)).boxed().toList()).stream().mapToInt(Integer::intValue).toArray();
            int target = 1 + r.nextInt(16);
            same(Arrays.toString(c) + " t=" + target, combinationSumBrute(c, target), combinationSum(c, target));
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
