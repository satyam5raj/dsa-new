/*
 * ============================================================================
 *  MEDIUM 02 : HOUSE ROBBER                                   LeetCode #198
 *  https://leetcode.com/problems/house-robber/
 *  Stage 9 · Pattern 90 · Recursion to Memoization
 *  Run:  java M02_HouseRobber.java
 * ============================================================================
 *
 *  PROBLEM
 *    Houses in a row with money; you can't rob two ADJACENT houses. Max money.
 *      [1,2,3,1] -> 4        [2,7,9,3,1] -> 12
 *
 *  HOW TO THINK ABOUT IT
 *    At house i: SKIP it -> best(i+1); or TAKE it -> nums[i] + best(i+2).
 *        best(i) = max(best(i+1), nums[i] + best(i+2)),   best(i >= n) = 0
 *    Take/skip recursion is exponential; the state is just i -> n states.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Choice per house: take or skip. 2. Taking forces skipping the next one.
 *    3. Memo on i. 4. Only best(i+1) and best(i+2) are needed -> two variables.
 *
 *  APPROACH 1 · TAKE/SKIP RECURSION                      Time O(φ^n)
 *  APPROACH 2 · MEMO ON i                                Time O(n)  Space O(n)
 *  APPROACH 3 · TWO VARIABLES                            Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "At each house I either skip it or rob it and jump two ahead. The best from house i on depends only
 *     on i, so I memoize; then I notice it only looks two ahead and keep two numbers."
 *
 *  EDGE CASES   one house; all zeros.
 * ============================================================================
 */

import java.util.*;

public class M02_HouseRobber {

    static int plain(int[] a, int i) { return i >= a.length ? 0 : Math.max(plain(a, i + 1), a[i] + plain(a, i + 2)); }

    static int rob(int[] nums) { int[] m = new int[nums.length]; Arrays.fill(m, -1); return memo(nums, 0, m); }
    private static int memo(int[] a, int i, int[] m) {
        if (i >= a.length) return 0;
        if (m[i] >= 0) return m[i];
        return m[i] = Math.max(memo(a, i + 1, m), a[i] + memo(a, i + 2, m));
    }

    static int twoVars(int[] a) {
        int next1 = 0, next2 = 0;                        // best(i+1), best(i+2)
        for (int i = a.length - 1; i >= 0; i--) { int cur = Math.max(next1, a[i] + next2); next2 = next1; next1 = cur; }
        return next1;
    }

    public static void main(String[] args) {
        check("example 1", 4, rob(new int[]{1, 2, 3, 1}));
        check("example 2", 12, rob(new int[]{2, 7, 9, 3, 1}));
        Random r = new Random(422);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(16), 0, 50); int want = plain(a, 0); same("memo", want, rob(a)); same("two vars", want, twoVars(a)); }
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
