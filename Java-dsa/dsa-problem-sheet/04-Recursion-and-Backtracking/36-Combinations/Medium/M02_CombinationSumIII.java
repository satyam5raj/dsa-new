/*
 * ============================================================================
 *  MEDIUM 02 : COMBINATION SUM III                            LeetCode #216
 *  https://leetcode.com/problems/combination-sum-iii/
 *  Stage 4 · Pattern 36 · Combinations
 *  Run:  java M02_CombinationSumIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Find all combinations of k DISTINCT numbers from 1..9 that add up to n.
 *      k=3, n=7 -> [[1,2,4]]      k=3, n=9 -> [[1,2,6],[1,3,5],[2,3,4]]
 *
 *  HOW TO THINK ABOUT IT
 *    Choose k of the digits 1..9 in increasing order (combinations), tracking the
 *    remaining sum. Because digits increase, once the next digit exceeds the remaining
 *    sum, every larger digit does too -> break.
 *
 *      k=3, n=9:  1 -> remaining 8: 2 -> remaining 6: 6 ✓ [1,2,6]
 *                                   3 -> remaining 5: 5 ✓ [1,3,5]
 *                 2 -> 3 -> 4 ✓ [2,3,4]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all 2^9 = 512 subsets of 1..9, keep size k and sum n.
 *    2. Backtracking with start index, break when the digit > remaining sum, stop at size k.
 *
 *  APPROACH 1 · BRUTE FORCE — 512 subsets                 Time O(9 · 2^9)
 *  APPROACH 2 · BACKTRACKING WITH SUM PRUNING (best)      Time O(C(9,k) · k) at most
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The search space is tiny either way, but the pruned version shows the general
 *    technique: cut the loop as soon as sorted candidates exceed the target.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check every subset of the nine digits."
 *    Back:  "Pick digits in increasing order with a remaining sum. If a digit is larger than
 *            what's left, larger ones are too, so break. Record when I have k digits and the
 *            remaining sum is exactly 0."
 *
 *  EDGE CASES   impossible (n > 45, or n too small for k) -> []; k = 1.
 * ============================================================================
 */

import java.util.*;

public class M02_CombinationSumIII {

    static List<List<Integer>> brute(int k, int n) {
        List<List<Integer>> res = new ArrayList<>();
        for (int mask = 0; mask < 512; mask++) {
            if (Integer.bitCount(mask) != k) continue;
            List<Integer> c = new ArrayList<>();
            int s = 0;
            for (int d = 1; d <= 9; d++) if ((mask >> (d - 1) & 1) == 1) { c.add(d); s += d; }
            if (s == n) res.add(c);
        }
        res.sort(Comparator.comparing(Object::toString));
        return res;
    }

    static List<List<Integer>> combinationSum3(int k, int n) {
        List<List<Integer>> res = new ArrayList<>();
        dfs(k, n, 1, new ArrayList<>(), res);
        res.sort(Comparator.comparing(Object::toString));
        return res;
    }
    private static void dfs(int k, int remaining, int start, List<Integer> path, List<List<Integer>> res) {
        if (path.size() == k) { if (remaining == 0) res.add(new ArrayList<>(path)); return; }
        for (int d = start; d <= 9; d++) {
            if (d > remaining) break;                    // bigger digits overshoot too
            path.add(d);
            dfs(k, remaining - d, d + 1, path, res);
            path.remove(path.size() - 1);
        }
    }

    public static void main(String[] args) {
        check("k=3 n=7", List.of(List.of(1, 2, 4)), combinationSum3(3, 7));
        check("k=3 n=9", List.of(List.of(1, 2, 6), List.of(1, 3, 5), List.of(2, 3, 4)), combinationSum3(3, 9));
        check("k=4 n=1", List.of(), combinationSum3(4, 1));
        for (int k = 1; k <= 9; k++) for (int n = 1; n <= 46; n++) same("k=" + k + " n=" + n, brute(k, n), combinationSum3(k, n));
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
