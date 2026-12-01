/*
 * ============================================================================
 *  MEDIUM 02 : MATCHSTICKS TO SQUARE  (revisited as pruning)  LeetCode #473
 *  https://leetcode.com/problems/matchsticks-to-square/
 *  Stage 4 · Pattern 39 · Pruning
 *  Run:  java M02_MatchsticksToSquare.java
 *  Full write-up (incl. bitmask DP):
 *    04-Recursion-and-Backtracking/37-Combination-Sum/Hard/H01_MatchsticksToSquare.java
 * ============================================================================
 *
 *  PROBLEM
 *    Use every matchstick exactly once to form a square.   [1,1,2,2,2] -> true
 *
 *  WHY IT'S A PRUNING PROBLEM
 *    Plain search: put each stick on one of 4 sides -> 4^n. Prunes:
 *      1. Quick rejects: total % 4 != 0 or the longest stick > side.
 *      2. SORT DESCENDING: long sticks have few places to go, so overflows show up
 *         near the root instead of near the leaves.
 *      3. CAPACITY: skip a side if adding the stick exceeds the side length.
 *      4. SYMMETRY: if two sides currently have the SAME length, putting the stick on
 *         either gives identical subtrees — try only the first. (This also covers
 *         "only try one empty side".)
 *
 *      sticks [3,3,3,3,4,4,4,4] side 7:
 *        stick 4 -> sides (0,0,0,0): all equal -> try side 0 only (4 branches -> 1)
 *
 *  APPROACH 1 · PLAIN 4-WAY ASSIGNMENT (capacity only)    Time O(4^n)
 *  APPROACH 2 · SORT DESC + SYMMETRY + BOUNDS (best)      same worst case, orders of magnitude fewer nodes
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Plain:  "Each stick goes to a side that still has room; succeed when all are placed."
 *    Pruned: "Reject early on total and longest stick. Sort descending so big sticks fail fast,
 *             and never try two sides with the same current length for the same stick, since
 *             they're interchangeable."
 * ============================================================================
 */

import java.util.*;

public class M02_MatchsticksToSquare {

    static long nodes;

    static boolean plain(int[] m) {
        int sum = Arrays.stream(m).sum();
        if (m.length < 4 || sum % 4 != 0) return false;
        return plainDfs(m, 0, new int[4], sum / 4);
    }
    private static boolean plainDfs(int[] m, int i, int[] sides, int side) {
        nodes++;
        if (i == m.length) return true;
        for (int s = 0; s < 4; s++) {
            if (sides[s] + m[i] > side) continue;
            sides[s] += m[i];
            if (plainDfs(m, i + 1, sides, side)) { sides[s] -= m[i]; return true; }
            sides[s] -= m[i];
        }
        return false;
    }

    static boolean makesquare(int[] matchsticks) {
        int sum = Arrays.stream(matchsticks).sum();
        if (matchsticks.length < 4 || sum % 4 != 0) return false;
        int side = sum / 4;
        Integer[] m = Arrays.stream(matchsticks).boxed().sorted(Collections.reverseOrder()).toArray(Integer[]::new);
        if (m[0] > side) return false;                            // ✂ longest stick too long
        return dfs(m, 0, new int[4], side);
    }
    private static boolean dfs(Integer[] m, int i, int[] sides, int side) {
        nodes++;
        if (i == m.length) return true;
        for (int s = 0; s < 4; s++) {
            if (sides[s] + m[i] > side) continue;                 // ✂ capacity
            boolean seen = false;
            for (int p = 0; p < s; p++) if (sides[p] == sides[s]) { seen = true; break; }
            if (seen) continue;                                   // ✂ symmetric side already tried
            sides[s] += m[i];
            if (dfs(m, i + 1, sides, side)) return true;
            sides[s] -= m[i];
        }
        return false;
    }

    public static void main(String[] args) {
        check("[1,1,2,2,2]", true, makesquare(new int[]{1, 1, 2, 2, 2}));
        check("[3,3,3,3,4]", false, makesquare(new int[]{3, 3, 3, 3, 4}));
        Random r = new Random(11);
        long a = 0, b = 0;
        for (int t = 0; t < 300; t++) {
            int[] m = randArray(r, 1 + r.nextInt(12), 1, 8);
            nodes = 0; boolean want = plain(m); a += nodes;
            nodes = 0; boolean got = makesquare(m); b += nodes;
            same(Arrays.toString(m), want, got);
        }
        System.out.println("  nodes: plain=" + a + "  pruned=" + b);
        check("pruning visits fewer nodes", true, b < a);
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
