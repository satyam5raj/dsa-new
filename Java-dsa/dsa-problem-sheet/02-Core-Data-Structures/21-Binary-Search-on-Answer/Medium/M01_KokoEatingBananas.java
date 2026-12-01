/*
 * ============================================================================
 *  MEDIUM 01 : KOKO EATING BANANAS                            LeetCode #875
 *  https://leetcode.com/problems/koko-eating-bananas/
 *  Stage 2 · Pattern 21 · Binary Search on Answer
 *  Run:  java M01_KokoEatingBananas.java
 * ============================================================================
 *
 *  PROBLEM
 *    Koko eats at speed k bananas/hour, one pile at a time (a pile smaller than k
 *    still takes a whole hour). Minimum k to finish all piles within h hours.
 *      piles [3,6,7,11], h = 8 -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    hours(k) = Σ ceil(pile / k). Faster k never takes more hours -> monotone.
 *
 *      k      1   2   3   4   5 ...
 *      hours 27  15  10   8   8       h = 8 -> first k with hours <= 8 is 4
 *
 *    Answer range: [1, max(piles)] (at max speed each pile takes one hour, and
 *    h >= number of piles is guaranteed).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: k = 1, 2, 3 ... until hours(k) <= h -> O(max · n).
 *    2. Binary search k -> O(n log max). Use long for the hour sum.
 *
 *  APPROACH 1 · BRUTE FORCE — try every speed             Time O(max · n)     Space O(1)
 *  APPROACH 2 · BINARY SEARCH ON SPEED (best)             Time O(n log max)   Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    max(piles) can be 10^9: binary search needs ~30 checks.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Try speeds from 1 upward, simulating the hours each time."
 *    Binary: "Hours needed decrease as speed increases, so I binary search the smallest speed
 *             between 1 and the biggest pile whose total hours, Σ ceil(p/k), is <= h. Each
 *             check is O(n): O(n log max). The sum can exceed int, so I use long."
 *
 *  EDGE CASES   h == piles.length (answer = max pile); one pile; huge piles.
 * ============================================================================
 */

import java.util.*;

public class M01_KokoEatingBananas {

    static long hours(int[] piles, int k) { long h = 0; for (int p : piles) h += (p + (long) k - 1) / k; return h; }

    static int minEatingSpeedBrute(int[] piles, int h) {
        for (int k = 1; ; k++) if (hours(piles, k) <= h) return k;
    }

    static int minEatingSpeed(int[] piles, int h) {
        int lo = 1, hi = Arrays.stream(piles).max().getAsInt();
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (hours(piles, mid) <= h) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        check("[3,6,7,11] h=8", 4, minEatingSpeed(new int[]{3, 6, 7, 11}, 8));
        check("[30,11,23,4,20] h=5", 30, minEatingSpeed(new int[]{30, 11, 23, 4, 20}, 5));
        check("[30,11,23,4,20] h=6", 23, minEatingSpeed(new int[]{30, 11, 23, 4, 20}, 6));
        check("huge pile", 1000000000, minEatingSpeed(new int[]{1000000000}, 1));
        Random r = new Random(3);
        for (int t = 0; t < 500; t++) {
            int[] p = randArray(r, 1 + r.nextInt(6), 1, 30);
            int h = p.length + r.nextInt(40);
            same(Arrays.toString(p) + " h=" + h, minEatingSpeedBrute(p, h), minEatingSpeed(p, h));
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
