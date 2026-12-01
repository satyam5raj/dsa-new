/*
 * ============================================================================
 *  MIXED 03 : HAND OF STRAIGHTS                               LeetCode #846  (= LC 1296)
 *  https://leetcode.com/problems/hand-of-straights/
 *  Stage 8 · Mixed Test   ->  PATTERN: greedy with a sorted map
 *  Run:  java X03_HandOfStraights.java
 * ============================================================================
 *
 *  PROBLEM
 *    Can the cards be split into groups of groupSize CONSECUTIVE values?
 *      [1,2,3,6,2,3,4,7,8], 3 -> true   ([1,2,3],[2,3,4],[6,7,8])       [1,2,3,4,5], 4 -> false
 *
 *  SIGNAL YOU SHOULD SPOT
 *    The SMALLEST remaining card has nothing below it, so it must START a group. That forced choice
 *    makes the greedy correct: repeatedly take the smallest value v with count c > 0 and remove c copies
 *    of each of v, v+1, ..., v+groupSize−1 (fail if any is short).
 *
 *  APPROACH 1 · BACKTRACKING: TRY ANY CARD AS A GROUP START   exponential
 *  APPROACH 2 · SORTED MAP (TreeMap), PEEL FROM THE SMALLEST (pattern)   Time O(n log n)
 *  APPROACH 3 · SORT DISTINCT KEYS + HASH COUNTS, PEEL c GROUPS AT ONCE  Time O(n log n), simpler constants
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The minimum card must be the lowest card of some group, so there's no choice to make. I walk values
 *     in sorted order; whatever count remains at v opens that many groups, which consume the same number
 *     of v+1 ... v+k−1."
 *
 *  EDGE CASES   n % groupSize != 0 -> false; groupSize 1 -> true.
 * ============================================================================
 */

import java.util.*;

public class X03_HandOfStraights {

    static boolean backtrack(Map<Integer, Integer> cnt, int k) {
        boolean empty = true;
        for (int v : new ArrayList<>(cnt.keySet())) {
            if (cnt.get(v) == 0) continue; empty = false;
            boolean ok = true; for (int j = 0; j < k; j++) if (cnt.getOrDefault(v + j, 0) == 0) ok = false;
            if (!ok) continue;
            for (int j = 0; j < k; j++) cnt.merge(v + j, -1, Integer::sum);
            boolean res = backtrack(cnt, k);
            for (int j = 0; j < k; j++) cnt.merge(v + j, 1, Integer::sum);
            if (res) return true;
        }
        return empty;
    }

    static boolean isNStraightHand(int[] hand, int groupSize) {
        if (hand.length % groupSize != 0) return false;
        TreeMap<Integer, Integer> cnt = new TreeMap<>();
        for (int x : hand) cnt.merge(x, 1, Integer::sum);
        while (!cnt.isEmpty()) {
            int v = cnt.firstKey();
            for (int j = 0; j < groupSize; j++) {
                Integer c = cnt.get(v + j);
                if (c == null) return false;
                if (c == 1) cnt.remove(v + j); else cnt.put(v + j, c - 1);
            }
        }
        return true;
    }

    static boolean peelAtOnce(int[] hand, int k) {
        if (hand.length % k != 0) return false;
        Map<Integer, Integer> cnt = new HashMap<>(); for (int x : hand) cnt.merge(x, 1, Integer::sum);
        int[] keys = cnt.keySet().stream().mapToInt(Integer::intValue).sorted().toArray();
        for (int v : keys) {
            int c = cnt.get(v); if (c == 0) continue;
            for (int j = 0; j < k; j++) { int have = cnt.getOrDefault(v + j, 0); if (have < c) return false; cnt.put(v + j, have - c); }
        }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", true, isNStraightHand(new int[]{1, 2, 3, 6, 2, 3, 4, 7, 8}, 3));
        check("example 2", false, isNStraightHand(new int[]{1, 2, 3, 4, 5}, 4));
        Random r = new Random(415);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(9), 1, 6); int k = 1 + r.nextInt(3);
            Map<Integer, Integer> cnt = new HashMap<>(); for (int x : a) cnt.merge(x, 1, Integer::sum);
            boolean want = a.length % k == 0 && backtrack(cnt, k);
            same("treemap", want, isNStraightHand(a, k));
            same("peel", want, peelAtOnce(a, k));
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
