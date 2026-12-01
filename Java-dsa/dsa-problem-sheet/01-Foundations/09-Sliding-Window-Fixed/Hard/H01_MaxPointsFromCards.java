/*
 * ============================================================================
 *  HARD 01 : MAXIMUM POINTS YOU CAN OBTAIN FROM CARDS         LeetCode #1423
 *  https://leetcode.com/problems/maximum-points-you-can-obtain-from-cards/
 *  Stage 1 · Pattern 09 · Sliding Window — Fixed Size
 *  Run:  java H01_MaxPointsFromCards.java
 * ============================================================================
 *
 *  PROBLEM
 *    Cards in a row. Take exactly k cards, each time from the LEFT end or the
 *    RIGHT end. Maximise the total.
 *      [1,2,3,4,5,6,1], k = 3 -> 12   (take the 3 rightmost cards: 1 + 6 + 5)
 *
 *  HOW TO THINK ABOUT IT
 *    It looks like a choice/recursion problem, but whatever order you pick in,
 *    you end up with some i cards from the left and k-i from the right. The cards
 *    you DON'T take are a CONTIGUOUS block of n-k in the middle:
 *
 *       [ 1  2  3  4 | 5  6  1 ]       taken: right 3   (i = 0)
 *       [ 1 | 2  3  4  5 | 6  1 ]      taken: left 1, right 2
 *         taken   left-out    taken
 *
 *    So: maximise taken  <=>  minimise the sum of a window of size n-k.
 *    Fixed-size sliding window!
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: recursion "take left or right" -> O(2^k).
 *    2. Observe only the split i matters -> try all k+1 splits, sum each -> O(k^2).
 *    3. Rolling split: start with all k from the left, then move one card at a time
 *       from the left part to the right part -> O(k).
 *    4. Equivalent: min window of size n-k -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — recursion on both ends       Time O(2^k)   Space O(k)
 *  APPROACH 2 · TRY EVERY SPLIT, SUM EACH                  Time O(k^2)   Space O(1)
 *  APPROACH 3 · MIN WINDOW OF SIZE n-k                     Time O(n)     Space O(1)
 *  APPROACH 4 · ROLLING SPLIT (best when k << n)           Time O(k)     Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The order of picks is irrelevant, so 2^k paths collapse to k+1 splits, and
 *    consecutive splits differ by one card in and one card out.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Recursively take the left or the right card: O(2^k)."
 *    Split: "Any sequence of picks equals i cards from the left plus k−i from the right,
 *            so I try all k+1 splits: O(k^2) if I re-sum each."
 *    Window:"Equivalently the remaining n−k cards form a contiguous window; total minus
 *            the minimum window sum is the answer: O(n)."
 *    Roll:  "Or start with the first k cards and repeatedly swap the last left card for
 *            the next right card, tracking the max: O(k), O(1)."
 *
 *  EDGE CASES   k == n (take everything); k == 1.
 * ============================================================================
 */

import java.util.*;

public class H01_MaxPointsFromCards {

    static int maxScoreBrute(int[] c, int k) { return rec(c, 0, c.length - 1, k); }
    private static int rec(int[] c, int L, int R, int k) {
        if (k == 0) return 0;
        return Math.max(c[L] + rec(c, L + 1, R, k - 1), c[R] + rec(c, L, R - 1, k - 1));
    }

    static int maxScoreSplits(int[] c, int k) {
        int n = c.length, best = 0;
        for (int i = 0; i <= k; i++) {                     // i from the left, k-i from the right
            int s = 0;
            for (int j = 0; j < i; j++) s += c[j];
            for (int j = 0; j < k - i; j++) s += c[n - 1 - j];
            best = Math.max(best, s);
        }
        return best;
    }

    static int maxScoreWindow(int[] c, int k) {
        int n = c.length, w = n - k, total = 0;
        for (int x : c) total += x;
        if (w == 0) return total;
        int sum = 0;
        for (int i = 0; i < w; i++) sum += c[i];
        int minWin = sum;
        for (int r = w; r < n; r++) { sum += c[r] - c[r - w]; minWin = Math.min(minWin, sum); }
        return total - minWin;
    }

    static int maxScore(int[] c, int k) {
        int n = c.length, sum = 0;
        for (int i = 0; i < k; i++) sum += c[i];          // all k from the left
        int best = sum;
        for (int i = 1; i <= k; i++) {
            sum += c[n - i] - c[k - i];                    // give back one left card, take one right card
            best = Math.max(best, sum);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[1,2,3,4,5,6,1] k=3", 12, maxScore(new int[]{1, 2, 3, 4, 5, 6, 1}, 3));
        check("[2,2,2] k=2", 4, maxScore(new int[]{2, 2, 2}, 2));
        check("[9,7,7,9,7,7,9] k=7 (all)", 55, maxScore(new int[]{9, 7, 7, 9, 7, 7, 9}, 7));
        check("[1,1000,1] k=1", 1, maxScore(new int[]{1, 1000, 1}, 1));
        Random r = new Random(7);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(9), 1, 9);
            int k = 1 + r.nextInt(a.length);
            int want = maxScoreBrute(a, k);
            same("splits", want, maxScoreSplits(a, k));
            same("window", want, maxScoreWindow(a, k));
            same("rolling", want, maxScore(a, k));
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
