/*
 * ============================================================================
 *  EASY 02 : BINARY WATCH                                     LeetCode #401
 *  https://leetcode.com/problems/binary-watch/
 *  Stage 4 · Pattern 38 · Backtracking with Constraints
 *  Run:  java E02_BinaryWatch.java
 * ============================================================================
 *
 *  PROBLEM
 *    4 LEDs show the hour (0-11), 6 LEDs show minutes (0-59). Given how many LEDs are
 *    on, return all possible times "h:mm".
 *      turnedOn = 1 -> ["0:01","0:02","0:04","0:08","0:16","0:32","1:00","2:00","4:00","8:00"]
 *
 *  HOW TO THINK ABOUT IT
 *    Backtracking view: choose which `turnedOn` of the 10 LEDs are lit (combinations),
 *    then apply the CONSTRAINTS hour <= 11 and minute <= 59, pruning as soon as the
 *    partial hour or minute overflows.
 *
 *    Flip the search: there are only 12 · 60 = 720 valid times. For each, count the
 *    lit bits: bitCount(h) + bitCount(m) == turnedOn. No invalid time is ever built.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Backtracking over LEDs with pruning on hour > 11 / minute > 59.
 *    2. Enumerate the 720 valid times and filter by popcount.
 *
 *  APPROACH 1 · BACKTRACKING OVER 10 LEDS                 Time O(C(10, k))  Space O(10)
 *  APPROACH 2 · ENUMERATE 720 TIMES + BITCOUNT (best)     Time O(720)       Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Searching the space of VALID answers (720) instead of LED combinations removes the
 *    constraint checks entirely and is trivially correct.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Back:  "Pick LEDs with a start index; adding an hour LED that makes the hour > 11 or a
 *            minute LED that makes minutes > 59 is pruned."
 *    Enum:  "Only 720 times exist: for each h, m check Integer.bitCount(h) + bitCount(m)."
 *
 *  EDGE CASES   turnedOn = 0 -> ["0:00"]; turnedOn >= 9 -> [].
 * ============================================================================
 */

import java.util.*;

public class E02_BinaryWatch {

    static final int[] LED = {8, 4, 2, 1, 32, 16, 8, 4, 2, 1};      // first 4 are hours, last 6 minutes

    static List<String> readBinaryWatchBacktrack(int turnedOn) {
        List<String> res = new ArrayList<>();
        dfs(turnedOn, 0, 0, 0, res);
        Collections.sort(res);
        return res;
    }
    private static void dfs(int left, int start, int h, int m, List<String> res) {
        if (h > 11 || m > 59) return;                                 // constraint: prune
        if (left == 0) { res.add(h + ":" + (m < 10 ? "0" : "") + m); return; }
        for (int i = start; i < 10; i++) {
            if (i < 4) dfs(left - 1, i + 1, h + LED[i], m, res);
            else dfs(left - 1, i + 1, h, m + LED[i], res);
        }
    }

    static List<String> readBinaryWatch(int turnedOn) {
        List<String> res = new ArrayList<>();
        for (int h = 0; h < 12; h++)
            for (int m = 0; m < 60; m++)
                if (Integer.bitCount(h) + Integer.bitCount(m) == turnedOn) res.add(h + ":" + (m < 10 ? "0" : "") + m);
        Collections.sort(res);
        return res;
    }

    public static void main(String[] args) {
        check("turnedOn=1 count", 10, readBinaryWatch(1).size());
        check("turnedOn=0", List.of("0:00"), readBinaryWatch(0));
        check("turnedOn=9", List.of(), readBinaryWatch(9));
        for (int k = 0; k <= 10; k++) same("k=" + k, readBinaryWatchBacktrack(k), readBinaryWatch(k));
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
