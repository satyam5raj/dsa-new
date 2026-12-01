/*
 * ============================================================================
 *  MEDIUM 02 : CAN I WIN                                      LeetCode #464
 *  https://leetcode.com/problems/can-i-win/
 *  Stage 9 · Pattern 105 · Bitmask DP
 *  Run:  java M02_CanIWin.java
 * ============================================================================
 *
 *  PROBLEM
 *    Two players alternately take an unused integer from 1..maxChoosableInteger (<= 20), adding it to a
 *    running total. Whoever makes the total reach >= desiredTotal (<= 300) wins. Can the first player
 *    force a win (both play optimally)?
 *      10, 11 -> false      10, 0 -> true      10, 1 -> true
 *
 *  HOW TO THINK ABOUT IT
 *    Game state = which numbers are used (the running total is determined by them!) -> a bitmask.
 *        win(mask) = exists unused i: total(mask) + i >= desired  OR  !win(mask | bit(i))
 *    Memoise win over 2^20 masks. Quick exits: desired <= 0 -> true; sum of 1..max < desired -> false.
 *
 *  APPROACH 1 · PLAIN MINIMAX                            Time O(max!)  (tiny inputs only)
 *  APPROACH 2 · MEMO OVER THE USED-NUMBERS MASK (best)   Time O(2^max · max)  Space O(2^max)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The position is fully described by which numbers are gone — the total follows from them. A position
 *     is winning if some move either finishes the game or leaves the opponent in a losing position.
 *     I memoise over the 2^n masks."
 *
 *  EDGE CASES   desiredTotal 0 -> true; total of all numbers too small -> false.
 * ============================================================================
 */

import java.util.*;

public class M02_CanIWin {

    static boolean minimax(int max, int remaining, boolean[] used) {
        for (int i = 1; i <= max; i++) if (!used[i]) {
            if (i >= remaining) return true;
            used[i] = true; boolean oppWins = minimax(max, remaining - i, used); used[i] = false;
            if (!oppWins) return true;
        }
        return false;
    }
    static boolean brute(int max, int desired) { if (desired <= 0) return true; if (max * (max + 1) / 2 < desired) return false; return minimax(max, desired, new boolean[max + 1]); }

    static boolean canIWin(int maxChoosableInteger, int desiredTotal) {
        if (desiredTotal <= 0) return true;
        if (maxChoosableInteger * (maxChoosableInteger + 1) / 2 < desiredTotal) return false;
        return win(maxChoosableInteger, desiredTotal, 0, 0, new byte[1 << maxChoosableInteger]);
    }
    private static boolean win(int max, int desired, int mask, int total, byte[] memo) {
        if (memo[mask] != 0) return memo[mask] == 1;
        for (int i = 1; i <= max; i++) {
            int bit = 1 << (i - 1);
            if ((mask & bit) != 0) continue;
            if (total + i >= desired || !win(max, desired, mask | bit, total + i, memo)) { memo[mask] = 1; return true; }
        }
        memo[mask] = 2;
        return false;
    }

    public static void main(String[] args) {
        check("example 1", false, canIWin(10, 11));
        check("example 2", true, canIWin(10, 0));
        check("example 3", true, canIWin(10, 1));
        for (int max = 1; max <= 8; max++) for (int d = 0; d <= 40; d += 3) same("max " + max + " d " + d, brute(max, d), canIWin(max, d));
        check("20, 210: all 20 numbers needed, player 2 makes the last pick", false, canIWin(20, 210));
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
