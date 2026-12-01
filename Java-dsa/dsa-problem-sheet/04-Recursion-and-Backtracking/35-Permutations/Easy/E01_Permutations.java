/*
 * ============================================================================
 *  EASY 01 : PERMUTATIONS                                     LeetCode #46
 *  https://leetcode.com/problems/permutations/
 *  Stage 4 · Pattern 35 · Permutations
 *  Run:  java E01_Permutations.java
 * ============================================================================
 *
 *  PROBLEM
 *    Distinct integers. Return all n! permutations.
 *      [1,2,3] -> [[1,2,3],[1,3,2],[2,1,3],[2,3,1],[3,1,2],[3,2,1]]
 *
 *  HOW TO THINK ABOUT IT
 *    Fill position 0, then 1, then 2; at each position choose any element not used yet.
 *
 *      path []      choose 1 -> [1]   choose 2 -> [1,2]  choose 3 -> [1,2,3] ✓
 *                                     backtrack -> [1]   choose 3 -> [1,3] -> [1,3,2] ✓ ...
 *
 *    Swap version: positions 0..i-1 are fixed; for position i, swap each element of
 *    nums[i..n-1] into slot i, recurse, swap back. No used[] array, no path list.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: generate all n^n sequences of indexes, keep those with no repeats.
 *    2. Backtracking with used[] -> O(n · n!).
 *    3. Swap-based backtracking -> same time, O(1) extra besides recursion.
 *
 *  APPROACH 1 · BRUTE FORCE — all n^n sequences, filter    Time O(n · n^n)
 *  APPROACH 2 · BACKTRACKING WITH used[] (best to explain) Time O(n · n!)  Space O(n)
 *  APPROACH 3 · SWAP-BASED BACKTRACKING                    Time O(n · n!)  Space O(n) stack
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    n^n vs n!: for n = 6 that's 46656 vs 720. Backtracking never builds a sequence that
 *    repeats an element.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Every sequence of n picks with repetition, filtered — wasteful."
 *    used[]:"Build the permutation position by position from unused elements, undoing each
 *            choice after the recursive call. n! leaves × O(n) to copy each."
 *    Swap:  "Swap each candidate into the current position, recurse on the rest, swap back."
 *
 *  EDGE CASES   n = 1; copy the path when recording it.
 * ============================================================================
 */

import java.util.*;

public class E01_Permutations {

    static List<List<Integer>> permuteBrute(int[] nums) {
        int n = nums.length;
        List<List<Integer>> res = new ArrayList<>();
        int total = (int) Math.pow(n, n);
        for (int code = 0; code < total; code++) {
            int c = code;
            List<Integer> idx = new ArrayList<>();
            for (int i = 0; i < n; i++) { idx.add(c % n); c /= n; }
            if (new HashSet<>(idx).size() < n) continue;           // repeated index
            List<Integer> p = new ArrayList<>();
            for (int i : idx) p.add(nums[i]);
            res.add(p);
        }
        return canon(res);
    }

    static List<List<Integer>> permute(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        dfs(nums, new ArrayList<>(), new boolean[nums.length], res);
        return canon(res);
    }
    private static void dfs(int[] a, List<Integer> path, boolean[] used, List<List<Integer>> res) {
        if (path.size() == a.length) { res.add(new ArrayList<>(path)); return; }
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            used[i] = true; path.add(a[i]);
            dfs(a, path, used, res);
            path.remove(path.size() - 1); used[i] = false;        // backtrack
        }
    }

    static List<List<Integer>> permuteSwap(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        swapDfs(nums.clone(), 0, res);
        return canon(res);
    }
    private static void swapDfs(int[] a, int i, List<List<Integer>> res) {
        if (i == a.length) { List<Integer> p = new ArrayList<>(); for (int x : a) p.add(x); res.add(p); return; }
        for (int j = i; j < a.length; j++) {
            swap(a, i, j);                                         // a[j] takes position i
            swapDfs(a, i + 1, res);
            swap(a, i, j);                                         // undo
        }
    }
    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    static List<List<Integer>> canon(List<List<Integer>> x) { List<List<Integer>> c = new ArrayList<>(x); c.sort(Comparator.comparing(Object::toString)); return c; }

    public static void main(String[] args) {
        check("[1,2,3] count", 6, permute(new int[]{1, 2, 3}).size());
        check("[0,1]", canon(List.of(List.of(0, 1), List.of(1, 0))), permute(new int[]{0, 1}));
        Random r = new Random(1);
        for (int t = 0; t < 100; t++) {
            int[] a = new TreeSet<>(Arrays.stream(randArray(r, 1 + r.nextInt(6), -9, 9)).boxed().toList()).stream().mapToInt(Integer::intValue).toArray();
            List<List<Integer>> want = permuteBrute(a);
            same("used[] " + Arrays.toString(a), want, permute(a));
            same("swap", want, permuteSwap(a));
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
