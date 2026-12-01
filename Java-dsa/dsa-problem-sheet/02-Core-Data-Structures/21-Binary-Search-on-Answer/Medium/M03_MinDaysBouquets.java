/*
 * ============================================================================
 *  MEDIUM 03 : MINIMUM NUMBER OF DAYS TO MAKE M BOUQUETS      LeetCode #1482
 *  https://leetcode.com/problems/minimum-number-of-days-to-make-m-bouquets/
 *  Stage 2 · Pattern 21 · Binary Search on Answer
 *  Run:  java M03_MinDaysBouquets.java
 * ============================================================================
 *
 *  PROBLEM
 *    Flower i blooms on day bloomDay[i]. A bouquet needs k ADJACENT bloomed flowers.
 *    Minimum day to make m bouquets, or -1 if impossible (m·k > n).
 *      bloomDay [1,10,3,10,2], m=3, k=1 -> 3
 *      bloomDay [7,7,7,7,12,7,7], m=2, k=3 -> 12
 *
 *  HOW TO THINK ABOUT IT
 *    feasible(day): scan flowers, count consecutive bloomed ones (bloomDay <= day);
 *    every k of them form a bouquet. Later days only bloom more flowers -> monotone.
 *
 *      day 7:  [7 7 7 | 7 x 7 7]  -> one run of 4 (1 bouquet) + run of 2 -> 1 < 2 ✗
 *      day 12: all bloom, run of 7 -> 2 bouquets ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Check impossibility first: m·k > n (use long!).
 *    2. Brute: try each distinct bloom day in increasing order -> O(n^2).
 *    3. Binary search the day in [min, max] -> O(n log max).
 *
 *  APPROACH 1 · BRUTE FORCE — try each distinct day       Time O(n · distinct)  Space O(n)
 *  APPROACH 2 · BINARY SEARCH ON THE DAY (best)           Time O(n log max)     Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Days up to 10^9 and n up to 10^5: about 30 feasibility scans.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "For each candidate day (sorted distinct bloom days) count bouquets greedily."
 *    Binary: "If it's impossible (m·k > n) return −1. Otherwise more days never hurt, so I
 *             binary search the earliest day where a greedy left-to-right count of k
 *             consecutive bloomed flowers yields at least m bouquets."
 *
 *  EDGE CASES   m·k overflow (10^6 · 10^5); k = 1; all bloom the same day.
 * ============================================================================
 */

import java.util.*;

public class M03_MinDaysBouquets {

    static int bouquets(int[] bloom, int day, int k) {
        int made = 0, run = 0;
        for (int b : bloom) {
            if (b <= day) { if (++run == k) { made++; run = 0; } }
            else run = 0;
        }
        return made;
    }

    static int minDaysBrute(int[] bloom, int m, int k) {
        if ((long) m * k > bloom.length) return -1;
        int[] days = Arrays.stream(bloom).distinct().sorted().toArray();
        for (int d : days) if (bouquets(bloom, d, k) >= m) return d;
        return -1;
    }

    static int minDays(int[] bloom, int m, int k) {
        if ((long) m * k > bloom.length) return -1;
        int lo = Arrays.stream(bloom).min().getAsInt(), hi = Arrays.stream(bloom).max().getAsInt();
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (bouquets(bloom, mid, k) >= m) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        check("example 1", 3, minDays(new int[]{1, 10, 3, 10, 2}, 3, 1));
        check("example 2 (impossible)", -1, minDays(new int[]{1, 10, 3, 10, 2}, 3, 2));
        check("example 3", 12, minDays(new int[]{7, 7, 7, 7, 12, 7, 7}, 2, 3));
        check("m*k overflow", -1, minDays(new int[]{1, 2}, 1000000, 100000));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            int[] b = randArray(r, 1 + r.nextInt(10), 1, 15);
            int m = 1 + r.nextInt(4), k = 1 + r.nextInt(3);
            same(Arrays.toString(b) + " m=" + m + " k=" + k, minDaysBrute(b, m, k), minDays(b, m, k));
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
