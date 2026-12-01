/*
 * ============================================================================
 *  MIXED 02 : FREQUENCY OF THE MOST FREQUENT ELEMENT          LeetCode #1838
 *  https://leetcode.com/problems/frequency-of-the-most-frequent-element/
 *  Stage 1 · Mixed Test   ->  PATTERN: Sorting + Variable Sliding Window
 *  Run:  java X02_FrequencyOfMostFrequentElement.java
 * ============================================================================
 *
 *  PROBLEM
 *    One operation = increment any element by 1. With at most k operations,
 *    return the max possible frequency of a single value.
 *      [1,2,4], k=5 -> 3  (raise 1 and 2 to 4: 3 + 2 = 5 ops)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Only increments -> the target is one of the existing values, and you'd raise
 *    the elements just BELOW it. "Just below" = neighbours in sorted order ->
 *    sort, then a window ending at the target.
 *
 *  HOW TO THINK ABOUT IT
 *    Sorted window [L..R], target = a[R]. Cost to raise all to a[R]:
 *        a[R] * (R - L + 1) - sum(L..R)     <= k ?
 *    Cost only grows as the window grows -> monotone -> shrink L when too costly.
 *
 *      sorted [1 2 4]  k=5
 *      R=2 (4): cost = 4*3 - 7 = 5 <= 5 ✓ -> length 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each target value, greedily raise the closest smaller values
 *       (after sorting) one by one -> O(n^2).
 *    2. Sort + sliding window with a running sum -> O(n log n). Use long
 *       (a[R] * length can reach 10^10).
 *
 *  APPROACH 1 · BRUTE FORCE — each target, walk left      Time O(n^2)      Space O(1)
 *  APPROACH 2 · SORT + SLIDING WINDOW (best)              Time O(n log n)  Space O(1)*
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Sort; for each index as the target, walk left adding the cost to raise each
 *             element, until the budget runs out: O(n^2)."
 *    Window: "In the sorted array, keep a window ending at R. The cost to make it all equal
 *             to a[R] is a[R]·len − sum. While it exceeds k, drop a[L]. The largest window
 *             is the answer. O(n log n) for the sort, O(n) for the window."
 *
 *  EDGE CASES   k = 0 -> highest count of equal values; one element.
 * ============================================================================
 */

import java.util.*;

public class X02_FrequencyOfMostFrequentElement {

    static int maxFrequencyBrute(int[] nums, int k) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int best = 0;
        for (int R = 0; R < a.length; R++) {
            long cost = 0;
            int L = R;
            while (L - 1 >= 0 && cost + (a[R] - a[L - 1]) <= k) { cost += a[R] - a[L - 1]; L--; }
            best = Math.max(best, R - L + 1);
        }
        return best;
    }

    static int maxFrequency(int[] nums, int k) {
        int[] a = nums.clone();
        Arrays.sort(a);
        long sum = 0;
        int best = 0;
        for (int L = 0, R = 0; R < a.length; R++) {
            sum += a[R];
            while ((long) a[R] * (R - L + 1) - sum > k) sum -= a[L++];   // too expensive: shrink
            best = Math.max(best, R - L + 1);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[1,2,4] k=5", 3, maxFrequency(new int[]{1, 2, 4}, 5));
        check("[1,4,8,13] k=5", 2, maxFrequency(new int[]{1, 4, 8, 13}, 5));
        check("[3,9,6] k=2", 1, maxFrequency(new int[]{3, 9, 6}, 2));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 10);
            int k = r.nextInt(12);
            same(Arrays.toString(a) + " k=" + k, maxFrequencyBrute(a, k), maxFrequency(a, k));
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
