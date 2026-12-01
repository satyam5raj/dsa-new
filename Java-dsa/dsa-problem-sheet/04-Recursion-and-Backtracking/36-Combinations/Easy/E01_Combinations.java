/*
 * ============================================================================
 *  EASY 01 : COMBINATIONS                                     LeetCode #77
 *  https://leetcode.com/problems/combinations/
 *  Stage 4 · Pattern 36 · Combinations
 *  Run:  java E01_Combinations.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return all combinations of k numbers chosen from 1..n (any order).
 *      n=4, k=2 -> [[1,2],[1,3],[1,4],[2,3],[2,4],[3,4]]
 *
 *  HOW TO THINK ABOUT IT
 *    Pick numbers in INCREASING order so each set is produced once: after picking x,
 *    the next pick comes from x+1..n.
 *    Prune: with `need` numbers still to pick, the next pick can be at most n - need + 1
 *    (otherwise there aren't enough numbers after it).
 *
 *      n=4, k=3: first pick can only be 1 or 2 (picking 3 leaves just {4}, 1 number < 2 needed)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all 2^n subsets via bitmask, keep popcount == k.
 *    2. Backtracking with a start index.
 *    3. Add the counting bound to the loop.
 *
 *  APPROACH 1 · BRUTE FORCE — bitmask, filter size k      Time O(n · 2^n)
 *  APPROACH 2 · BACKTRACKING WITH START                   Time O(k · C(n,k)) + dead branches
 *  APPROACH 3 · BACKTRACKING + COUNTING PRUNING (best)    Time O(k · C(n,k))
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    n=20, k=2: 2^20 ≈ 10^6 masks vs C(20,2) = 190 combinations.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Go through all subsets and keep the ones with k elements."
 *    Start: "Choose each next number larger than the previous one, so every set appears once."
 *    Prune: "If I still need m numbers, I only try values up to n − m + 1; anything larger can't
 *            be completed."
 *
 *  EDGE CASES   k = n (one combination); k = 1.
 * ============================================================================
 */

import java.util.*;

public class E01_Combinations {

    static List<List<Integer>> combineBrute(int n, int k) {
        List<List<Integer>> res = new ArrayList<>();
        for (int mask = 0; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) != k) continue;
            List<Integer> c = new ArrayList<>();
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) c.add(i + 1);
            res.add(c);
        }
        return canon(res);
    }

    static long nodes;
    static List<List<Integer>> combineStart(int n, int k) {
        List<List<Integer>> res = new ArrayList<>();
        dfs(n, k, 1, new ArrayList<>(), res, false);
        return canon(res);
    }

    static List<List<Integer>> combine(int n, int k) {
        List<List<Integer>> res = new ArrayList<>();
        dfs(n, k, 1, new ArrayList<>(), res, true);
        return canon(res);
    }
    private static void dfs(int n, int k, int start, List<Integer> path, List<List<Integer>> res, boolean prune) {
        nodes++;
        if (path.size() == k) { res.add(new ArrayList<>(path)); return; }
        int last = prune ? n - (k - path.size()) + 1 : n;        // enough numbers must remain
        for (int i = start; i <= last; i++) {
            path.add(i);
            dfs(n, k, i + 1, path, res, prune);
            path.remove(path.size() - 1);
        }
    }

    static List<List<Integer>> canon(List<List<Integer>> x) { List<List<Integer>> c = new ArrayList<>(x); c.sort(Comparator.comparing(Object::toString)); return c; }

    public static void main(String[] args) {
        check("n=4 k=2", canon(List.of(List.of(1, 2), List.of(1, 3), List.of(1, 4), List.of(2, 3), List.of(2, 4), List.of(3, 4))), combine(4, 2));
        check("n=1 k=1", List.of(List.of(1)), combine(1, 1));
        nodes = 0; combineStart(20, 18); long a = nodes;
        nodes = 0; combine(20, 18); long b = nodes;
        check("pruning visits far fewer nodes (n=20,k=18)", true, b * 10 < a);
        for (int n = 1; n <= 10; n++)
            for (int k = 1; k <= n; k++) {
                List<List<Integer>> want = combineBrute(n, k);
                same("start n=" + n + " k=" + k, want, combineStart(n, k));
                same("pruned", want, combine(n, k));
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
