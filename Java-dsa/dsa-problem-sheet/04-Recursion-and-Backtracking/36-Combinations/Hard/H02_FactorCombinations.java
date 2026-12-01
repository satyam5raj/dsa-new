/*
 * ============================================================================
 *  HARD 02 : FACTOR COMBINATIONS                              LeetCode #254 (Premium)
 *  https://leetcode.com/problems/factor-combinations/
 *  Stage 4 · Pattern 36 · Combinations
 *  Run:  java H02_FactorCombinations.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return all ways to write n as a product of factors in [2, n-1] (any order of
 *    the list; each combination once).
 *      n=12 -> [[2,6],[3,4],[2,2,3]]      n=37 -> []      n=32 -> 6 combinations
 *
 *  HOW TO THINK ABOUT IT
 *    Generate factors in NON-DECREASING order (that makes each combination unique,
 *    like a start index). From remaining value m and smallest allowed factor f:
 *      for i from f while i * i <= m:          (i is the smaller of i and m/i)
 *         if m % i == 0: record path + [i, m/i]; recurse on m/i with smallest factor i
 *
 *      12: i=2 -> [2,6]; recurse 6 from 2: i=2 -> [2,2,3]; (i=3: 3*3 > 6 stop)
 *          i=3 -> [3,4]; recurse 4 from 3: 3*3 > 4 stop
 *          i=4: 4*4 > 12 stop
 *
 *    Why i·i <= m: if both remaining factors are >= i, then m >= i·i. Larger i would
 *    pair with a factor smaller than i, already found earlier.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try every factor 2..m-1 at each step (with non-decreasing order) -> lots of
 *       useless divisibility checks up to m.
 *    2. Same recursion, only up to sqrt(m), recording [i, m/i] directly.
 *
 *  APPROACH 1 · BRUTE FORCE — factors up to m             Time O(m) per level
 *  APPROACH 2 · NON-DECREASING FACTORS UP TO sqrt (best)  Time O(sqrt m) per level
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Every factor above sqrt(m) is paired with one below it, so scanning up to the
 *    square root finds everything with far fewer checks.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Pick factors in non-decreasing order, trying every divisor up to the remaining value."
 *    Best:  "Keep factors non-decreasing to avoid duplicate orderings. For the remaining value
 *            m, try i from the last factor while i·i <= m; each divisor gives the answer
 *            path+[i, m/i] and a recursive call on m/i with minimum factor i."
 *
 *  EDGE CASES   prime n -> []; n = 1 -> []; perfect powers like 32.
 * ============================================================================
 */

import java.util.*;

public class H02_FactorCombinations {

    static List<List<Integer>> getFactorsBrute(int n) {
        List<List<Integer>> res = new ArrayList<>();
        brute(n, 2, new ArrayList<>(), res, n);
        return canon(res);
    }
    private static void brute(int m, int start, List<Integer> path, List<List<Integer>> res, int n) {
        if (m == 1) { if (path.size() >= 2) res.add(new ArrayList<>(path)); return; }
        for (int f = start; f <= m; f++) {
            if (m % f != 0 || f == n) continue;                // factors must be < n
            path.add(f);
            brute(m / f, f, path, res, n);
            path.remove(path.size() - 1);
        }
    }

    static List<List<Integer>> getFactors(int n) {
        List<List<Integer>> res = new ArrayList<>();
        dfs(n, 2, new ArrayList<>(), res);
        return canon(res);
    }
    private static void dfs(int m, int start, List<Integer> path, List<List<Integer>> res) {
        for (int i = start; (long) i * i <= m; i++) {
            if (m % i != 0) continue;
            List<Integer> combo = new ArrayList<>(path);
            combo.add(i); combo.add(m / i);
            res.add(combo);                                    // stop splitting here
            path.add(i);
            dfs(m / i, i, path, res);                          // or keep splitting m / i
            path.remove(path.size() - 1);
        }
    }

    static List<List<Integer>> canon(List<List<Integer>> x) { List<List<Integer>> c = new ArrayList<>(x); c.sort(Comparator.comparing(Object::toString)); return c; }

    public static void main(String[] args) {
        check("12", canon(List.of(List.of(2, 6), List.of(3, 4), List.of(2, 2, 3))), getFactors(12));
        check("37 prime", List.of(), getFactors(37));
        check("1", List.of(), getFactors(1));
        check("32 count", 6, getFactors(32).size());
        for (int n = 1; n <= 400; n++) same("n=" + n, getFactorsBrute(n), getFactors(n));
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
