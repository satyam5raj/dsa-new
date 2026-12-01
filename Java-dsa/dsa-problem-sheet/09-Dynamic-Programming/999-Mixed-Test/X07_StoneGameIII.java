/*
 * ============================================================================
 *  MIXED 07 : STONE GAME III                                  LeetCode #1406
 *  https://leetcode.com/problems/stone-game-iii/
 *  Stage 9 · Mixed Test   ->  PATTERN: game DP over suffixes (score difference)
 *  Run:  java X07_StoneGameIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Stones in a row with values (may be negative). Alice and Bob alternately take 1, 2 or 3 stones from the
 *    FRONT, adding their values to their score. Both play optimally. Return "Alice", "Bob" or "Tie".
 *    n <= 5·10^4.
 *      [1,2,3,7] -> "Bob"      [1,2,3,-9] -> "Alice"      [1,2,3,6] -> "Tie"
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Two-player optimal game on a shrinking suffix -> DP over the start index storing the score
 *    DIFFERENCE (current player minus the other):
 *        diff[i] = max over t = 1..3 of (sum(i .. i+t−1) − diff[i + t]),   diff[n] = 0
 *    The opponent faces the same game from i + t, so subtract their best difference.
 *
 *  APPROACH 1 · MINIMAX RECURSION                        Time O(3^n)
 *  APPROACH 2 · SUFFIX DP ON THE DIFFERENCE (pattern)    Time O(n)  Space O(n) (O(1) with 4 rolling values)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I track how far ahead the player to move can get from position i. Taking t stones gains their sum, then
 *     the opponent gets their best lead from i + t — so my lead is the sum minus theirs. Alice wins if
 *     diff[0] > 0."
 *
 *  EDGE CASES   negative values (sometimes taking more is forced to be bad); n < 3.
 * ============================================================================
 */

import java.util.*;

public class X07_StoneGameIII {

    static int minimax(int[] v, int i) {
        if (i >= v.length) return 0;
        int best = Integer.MIN_VALUE, sum = 0;
        for (int t = 1; t <= 3 && i + t <= v.length; t++) { sum += v[i + t - 1]; best = Math.max(best, sum - minimax(v, i + t)); }
        return best;
    }

    static String stoneGameIII(int[] stoneValue) {
        int n = stoneValue.length; int[] diff = new int[n + 1];
        for (int i = n - 1; i >= 0; i--) {
            diff[i] = Integer.MIN_VALUE; int sum = 0;
            for (int t = 1; t <= 3 && i + t <= n; t++) { sum += stoneValue[i + t - 1]; diff[i] = Math.max(diff[i], sum - diff[i + t]); }
        }
        return diff[0] > 0 ? "Alice" : diff[0] < 0 ? "Bob" : "Tie";
    }

    public static void main(String[] args) {
        check("example 1", "Bob", stoneGameIII(new int[]{1, 2, 3, 7}));
        check("example 2", "Alice", stoneGameIII(new int[]{1, 2, 3, -9}));
        check("example 3", "Tie", stoneGameIII(new int[]{1, 2, 3, 6}));
        Random r = new Random(553);
        for (int t = 0; t < 400; t++) { int[] v = randArray(r, 1 + r.nextInt(12), -10, 10); int d = minimax(v, 0); same("random", d > 0 ? "Alice" : d < 0 ? "Bob" : "Tie", stoneGameIII(v)); }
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
