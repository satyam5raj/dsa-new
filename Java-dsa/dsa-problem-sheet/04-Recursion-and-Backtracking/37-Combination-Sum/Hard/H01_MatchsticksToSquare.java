/*
 * ============================================================================
 *  HARD 01 : MATCHSTICKS TO SQUARE                            LeetCode #473
 *  https://leetcode.com/problems/matchsticks-to-square/
 *  Stage 4 · Pattern 37 · Combination Sum
 *  Run:  java H01_MatchsticksToSquare.java
 * ============================================================================
 *
 *  PROBLEM
 *    Use EVERY matchstick exactly once (no breaking) to form a square. n <= 15.
 *      [1,1,2,2,2] -> true      [3,3,3,3,4] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Sum must be divisible by 4; side = sum / 4. Then partition the sticks into 4
 *    groups each summing to side ("4 equal-sum subsets").
 *    Backtracking: place sticks one by one into one of 4 sides.
 *    Pruning that makes it fast:
 *      1. sort sticks DESCENDING — long sticks fail fast;
 *      2. a stick longer than side -> impossible immediately;
 *      3. skip a side whose current length equals an earlier side's length (same state);
 *      4. never put a stick into a side that would exceed `side`.
 *
 *      [2,2,2,1,1] side 2:  2->A, 2->B, 2->C, 1->D, 1->D  ✓
 *
 *    Bitmask DP alternative: dp[mask] = length of the current (partially filled) side
 *    after using the sticks in mask, or -1 if impossible. O(n · 2^n).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try all 4^n assignments of sticks to sides -> 4^15 ≈ 10^9.
 *    2. Sorted backtracking with the prunes above.
 *    3. Bitmask DP for a guaranteed O(n · 2^n).
 *
 *  APPROACH 1 · BRUTE FORCE — all 4^n assignments          Time O(4^n · n)
 *  APPROACH 2 · SORTED BACKTRACKING + PRUNING (best fit)   Time ≪ 4^n in practice  Space O(n)
 *  APPROACH 3 · BITMASK DP                                 Time O(n · 2^n)         Space O(2^n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Symmetric sides (equal lengths) are explored once instead of four times, and big
 *    sticks placed first expose dead ends near the root.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Assign each stick to one of four sides in all ways and check the sums."
 *    Back:  "Check divisibility, sort descending, then place each stick into a side that still
 *            has room, skipping sides with the same current length as one I already tried.
 *            Undo on the way back."
 *    DP:    "dp[mask] tells how full the current side is after using mask; adding a stick that
 *            fits extends it, filling a side resets to 0."
 *
 *  EDGE CASES   fewer than 4 sticks; sum not divisible by 4; one stick longer than a side.
 * ============================================================================
 */

import java.util.*;

public class H01_MatchsticksToSquare {

    static boolean brute(int[] m) {
        int n = m.length;
        if (n < 4) return false;
        int total = 1;
        for (int i = 0; i < n; i++) total *= 4;
        for (int code = 0; code < total; code++) {
            int[] sides = new int[4];
            int c = code;
            for (int i = 0; i < n; i++) { sides[c % 4] += m[i]; c /= 4; }
            if (sides[0] == sides[1] && sides[1] == sides[2] && sides[2] == sides[3]) return true;
        }
        return false;
    }

    static boolean makesquare(int[] matchsticks) {
        int sum = Arrays.stream(matchsticks).sum();
        if (matchsticks.length < 4 || sum % 4 != 0) return false;
        int side = sum / 4;
        Integer[] m = Arrays.stream(matchsticks).boxed().sorted(Collections.reverseOrder()).toArray(Integer[]::new);
        if (m[0] > side) return false;
        return place(m, 0, new int[4], side);
    }
    private static boolean place(Integer[] m, int i, int[] sides, int side) {
        if (i == m.length) return true;                    // all placed and nothing overflowed: all sides == side
        for (int s = 0; s < 4; s++) {
            if (sides[s] + m[i] > side) continue;
            boolean seen = false;                          // same length as an earlier side -> same subtree
            for (int p = 0; p < s; p++) if (sides[p] == sides[s]) { seen = true; break; }
            if (seen) continue;
            sides[s] += m[i];
            if (place(m, i + 1, sides, side)) return true;
            sides[s] -= m[i];
        }
        return false;
    }

    static boolean makesquareDP(int[] m) {
        int n = m.length, sum = Arrays.stream(m).sum();
        if (n < 4 || sum % 4 != 0) return false;
        int side = sum / 4;
        int[] dp = new int[1 << n];                        // fill of the current side, -1 = unreachable
        Arrays.fill(dp, -1);
        dp[0] = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (dp[mask] < 0) continue;
            for (int i = 0; i < n; i++) {
                if ((mask >> i & 1) == 1 || dp[mask] + m[i] > side) continue;
                dp[mask | 1 << i] = (dp[mask] + m[i]) % side;   // a full side resets to 0
            }
        }
        return dp[(1 << n) - 1] == 0;
    }

    public static void main(String[] args) {
        check("[1,1,2,2,2]", true, makesquare(new int[]{1, 1, 2, 2, 2}));
        check("[3,3,3,3,4]", false, makesquare(new int[]{3, 3, 3, 3, 4}));
        check("15 sticks", true, makesquare(new int[]{5, 5, 5, 5, 4, 4, 4, 4, 3, 3, 3, 3, 2, 2, 2}) == makesquareDP(new int[]{5, 5, 5, 5, 4, 4, 4, 4, 3, 3, 3, 3, 2, 2, 2}));
        Random r = new Random(4);
        for (int t = 0; t < 300; t++) {
            int[] m = randArray(r, 1 + r.nextInt(8), 1, 6);
            boolean want = brute(m);
            same("backtracking " + Arrays.toString(m), want, makesquare(m));
            same("dp", want, makesquareDP(m));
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
