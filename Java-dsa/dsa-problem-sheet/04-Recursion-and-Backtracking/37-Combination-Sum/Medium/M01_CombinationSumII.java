/*
 * ============================================================================
 *  MEDIUM 01 : COMBINATION SUM II                             LeetCode #40
 *  https://leetcode.com/problems/combination-sum-ii/
 *  Stage 4 · Pattern 37 · Combination Sum
 *  Run:  java M01_CombinationSumII.java
 * ============================================================================
 *
 *  PROBLEM
 *    candidates may contain DUPLICATES; each element used AT MOST once. Return all
 *    unique combinations summing to target.
 *      [10,1,2,7,6,1,5], 8 -> [[1,1,6],[1,2,5],[1,7],[2,6]]
 *
 *  HOW TO THINK ABOUT IT
 *    Combination Sum + Subsets II:
 *      - each element once         -> recurse with i + 1
 *      - duplicates in the input   -> sort, and at the same level skip c[i] == c[i-1]
 *      - sorted                    -> break when c[i] > remaining
 *
 *      sorted [1,1,2,5,6,7,10]
 *      level 0: try 1 (index 0) ... skip the second 1 at level 0 (it would repeat [1,...])
 *      but under [1] at level 1, the second 1 IS allowed -> [1,1,6]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all 2^n subsets, keep sum == target, dedupe sorted lists in a Set.
 *    2. Sort + skip duplicates per level + break.
 *
 *  APPROACH 1 · BRUTE FORCE — all subsets + Set           Time O(n · 2^n)
 *  APPROACH 2 · SORT + SKIP + BREAK (best)                Time O(2^n) worst, heavily pruned
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Duplicate combinations are never built and over-target branches are cut early.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Every subset, check the sum, dedupe with a set."
 *    Best:  "Sort. dfs(start, remaining): loop i from start; break if c[i] > remaining; skip
 *            c[i] if it equals c[i−1] and i > start (same value at the same level); otherwise
 *            take it and recurse from i+1."
 *
 *  EDGE CASES   all duplicates [1,1,1,1] target 2 -> [[1,1]]; no answer.
 * ============================================================================
 */

import java.util.*;

public class M01_CombinationSumII {

    static List<List<Integer>> combinationSum2Brute(int[] c, int target) {
        Set<List<Integer>> set = new HashSet<>();
        for (int mask = 0; mask < (1 << c.length); mask++) {
            List<Integer> s = new ArrayList<>();
            int sum = 0;
            for (int i = 0; i < c.length; i++) if ((mask >> i & 1) == 1) { s.add(c[i]); sum += c[i]; }
            if (sum == target) { Collections.sort(s); set.add(s); }
        }
        return canon(new ArrayList<>(set));
    }

    static List<List<Integer>> combinationSum2(int[] candidates, int target) {
        int[] c = candidates.clone();
        Arrays.sort(c);
        List<List<Integer>> res = new ArrayList<>();
        dfs(c, 0, target, new ArrayList<>(), res);
        return canon(res);
    }
    private static void dfs(int[] c, int start, int rem, List<Integer> path, List<List<Integer>> res) {
        if (rem == 0) { res.add(new ArrayList<>(path)); return; }
        for (int i = start; i < c.length; i++) {
            if (c[i] > rem) break;
            if (i > start && c[i] == c[i - 1]) continue;       // same value at the same level
            path.add(c[i]);
            dfs(c, i + 1, rem - c[i], path, res);              // each element once
            path.remove(path.size() - 1);
        }
    }

    static List<List<Integer>> canon(List<List<Integer>> x) { List<List<Integer>> c = new ArrayList<>(x); c.sort(Comparator.comparing(Object::toString)); return c; }

    public static void main(String[] args) {
        check("example 1", canon(List.of(List.of(1, 1, 6), List.of(1, 2, 5), List.of(1, 7), List.of(2, 6))), combinationSum2(new int[]{10, 1, 2, 7, 6, 1, 5}, 8));
        check("example 2", canon(List.of(List.of(1, 2, 2), List.of(5))), combinationSum2(new int[]{2, 5, 2, 1, 2}, 5));
        Random r = new Random(2);
        for (int t = 0; t < 300; t++) {
            int[] c = randArray(r, 1 + r.nextInt(10), 1, 6);
            int target = 1 + r.nextInt(15);
            same(Arrays.toString(c) + " t=" + target, combinationSum2Brute(c, target), combinationSum2(c, target));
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
