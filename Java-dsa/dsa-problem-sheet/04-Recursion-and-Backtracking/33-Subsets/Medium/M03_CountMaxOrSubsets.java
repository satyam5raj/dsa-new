/*
 * ============================================================================
 *  MEDIUM 03 : COUNT NUMBER OF MAXIMUM BITWISE-OR SUBSETS     LeetCode #2044
 *  https://leetcode.com/problems/count-number-of-maximum-bitwise-or-subsets/
 *  Stage 4 · Pattern 33 · Subsets
 *  Run:  java M03_CountMaxOrSubsets.java
 * ============================================================================
 *
 *  PROBLEM
 *    Find the maximum possible bitwise OR of a non-empty subset, and return how many
 *    non-empty subsets achieve it. n <= 16.
 *      [3,1] -> 2      [2,2,2] -> 7      [3,2,1,5] -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    The max OR is simply the OR of ALL elements (OR never loses bits). Then count
 *    subsets whose OR equals it.
 *      - enumerate subsets (bitmask or recursion with the running OR),
 *      - or DP over OR values: dp[v] = number of subsets (so far) with OR v; each new
 *        element x adds dp'[v | x] += dp[v]. The OR values are bounded (< 2^17 here).
 *
 *      [3,1], target 3: subsets {3} -> 3 ✓, {1} -> 1, {3,1} -> 3 ✓   -> 2
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Bitmask: for each mask compute the OR in O(n) -> O(n · 2^n).
 *    2. Backtracking with the running OR -> O(2^n) (no inner loop).
 *    3. DP over OR values -> O(n · V) where V = number of distinct OR values.
 *
 *  APPROACH 1 · BITMASK, RECOMPUTE OR                     Time O(n · 2^n)
 *  APPROACH 2 · BACKTRACKING WITH RUNNING OR (best)       Time O(2^n)  Space O(n)
 *  APPROACH 3 · DP OVER OR VALUES                         Time O(n · V)  Space O(V)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Carrying the OR down the recursion avoids recomputing it per subset; the DP
 *    groups subsets with the same OR value together.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Bitmask: "The best OR is the OR of everything. Check every mask's OR against it."
 *    Recur:   "dfs(i, orSoFar): take or skip nums[i]; at the end, count it if orSoFar equals the
 *              target. 2^n leaves, O(1) each."
 *    DP:      "Map from OR value to number of subsets producing it; each element creates new
 *              entries v | x. The answer is the count at the full OR."
 *
 *  EDGE CASES   all equal values (2^n - 1 subsets); a single element.
 * ============================================================================
 */

import java.util.*;

public class M03_CountMaxOrSubsets {

    static int countMask(int[] a) {
        int target = 0, n = a.length, cnt = 0;
        for (int x : a) target |= x;
        for (int mask = 1; mask < (1 << n); mask++) {
            int or = 0;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) or |= a[i];
            if (or == target) cnt++;
        }
        return cnt;
    }

    static int countMaxOrSubsets(int[] a) {
        int target = 0;
        for (int x : a) target |= x;
        return dfs(a, 0, 0, target);
    }
    private static int dfs(int[] a, int i, int or, int target) {
        if (i == a.length) return or == target ? 1 : 0;    // the empty subset has OR 0 < target (values >= 1)
        return dfs(a, i + 1, or | a[i], target) + dfs(a, i + 1, or, target);
    }

    static int countDP(int[] a) {
        Map<Integer, Integer> dp = new HashMap<>();         // OR value -> number of non-empty subsets
        for (int x : a) {
            Map<Integer, Integer> next = new HashMap<>(dp);  // subsets that skip x
            next.merge(x, 1, Integer::sum);                  // {x} alone
            for (var e : dp.entrySet()) next.merge(e.getKey() | x, e.getValue(), Integer::sum);   // add x
            dp = next;
        }
        int target = 0;
        for (int x : a) target |= x;
        return dp.getOrDefault(target, 0);
    }

    public static void main(String[] args) {
        check("[3,1]", 2, countMaxOrSubsets(new int[]{3, 1}));
        check("[2,2,2]", 7, countMaxOrSubsets(new int[]{2, 2, 2}));
        check("[3,2,1,5]", 6, countMaxOrSubsets(new int[]{3, 2, 1, 5}));
        Random r = new Random(5);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 1, 15);
            int want = countMask(a);
            same("backtracking " + Arrays.toString(a), want, countMaxOrSubsets(a));
            same("dp", want, countDP(a));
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
