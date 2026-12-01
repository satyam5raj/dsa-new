/*
 * ============================================================================
 *  MIXED 03 : MINIMUM OPERATIONS TO REDUCE X TO ZERO          LeetCode #1658
 *  https://leetcode.com/problems/minimum-operations-to-reduce-x-to-zero/
 *  Stage 1 · Mixed Test   ->  PATTERN: Variable Sliding Window (on the complement)
 *  Run:  java X03_MinOperationsReduceXToZero.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each operation removes the leftmost OR rightmost element and subtracts it
 *    from x. Return the minimum operations to make x exactly 0, or -1.
 *    nums[i] >= 1.
 *      [1,1,4,2,3], x=5 -> 2   (remove 3 and 2 from the right)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Take from both ends" = what's LEFT is a contiguous middle block (same trick
 *    as LC 1423). Minimise removed elements = maximise the kept middle, whose sum
 *    must be total - x. Positive numbers -> variable sliding window.
 *
 *  HOW TO THINK ABOUT IT
 *      [ 1  1  4 | 2  3 ]       total 11, x 5 -> keep a middle summing to 6
 *        keep 1+1+4 = 6 (length 3) -> removed 5 - 3 = 2
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try every (left count, right count) split -> O(n^2) with prefix sums.
 *    2. Prefix sums + HashMap of suffix sums -> O(n) time, O(n) space.
 *    3. Complement: longest subarray with sum = total - x via sliding window -> O(n), O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — every left/right split        Time O(n^2)  Space O(1)
 *  APPROACH 2 · PREFIX SUM + MAP OF SUFFIX SUMS              Time O(n)    Space O(n)
 *  APPROACH 3 · LONGEST MIDDLE WINDOW WITH SUM total-x (best) Time O(n)   Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Try taking i elements from the left and j from the right: O(n^2)."
 *    Map:    "For each left prefix sum, look up whether the needed suffix sum exists in a map."
 *    Window: "Whatever I remove, the rest is a contiguous middle whose sum is total − x.
 *             Since values are positive, I find the longest such window with two pointers;
 *             the answer is n minus its length."
 *
 *  EDGE CASES   x > total -> -1; x == total -> n; target 0 -> empty middle.
 * ============================================================================
 */

import java.util.*;

public class X03_MinOperationsReduceXToZero {

    static int minOperationsBrute(int[] a, int x) {
        int n = a.length, best = Integer.MAX_VALUE;
        long left = 0;
        for (int i = 0; i <= n; i++) {                      // i from the left
            if (i > 0) left += a[i - 1];
            long right = 0;
            for (int j = 0; i + j <= n; j++) {              // j from the right
                if (j > 0) right += a[n - j];
                if (left + right == x) best = Math.min(best, i + j);
            }
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    static int minOperationsMap(int[] a, int x) {
        int n = a.length;
        Map<Long, Integer> suffixLen = new HashMap<>();     // suffix sum -> its length
        long s = 0;
        suffixLen.put(0L, 0);
        for (int j = 1; j <= n; j++) { s += a[n - j]; suffixLen.putIfAbsent(s, j); }
        int best = Integer.MAX_VALUE;
        long left = 0;
        for (int i = 0; i <= n; i++) {
            if (i > 0) left += a[i - 1];
            Integer j = suffixLen.get(x - left);
            if (j != null && i + j <= n) best = Math.min(best, i + j);
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    static int minOperations(int[] a, int x) {
        long total = 0;
        for (int v : a) total += v;
        long target = total - x;
        if (target < 0) return -1;
        int longest = -1;
        long sum = 0;
        for (int L = 0, R = 0; R < a.length; R++) {
            sum += a[R];
            while (sum > target && L <= R) sum -= a[L++];
            if (sum == target) longest = Math.max(longest, R - L + 1);
        }
        if (target == 0) longest = Math.max(longest, 0);   // keep nothing
        return longest < 0 ? -1 : a.length - longest;
    }

    public static void main(String[] args) {
        check("[1,1,4,2,3] x=5", 2, minOperations(new int[]{1, 1, 4, 2, 3}, 5));
        check("[5,6,7,8,9] x=4", -1, minOperations(new int[]{5, 6, 7, 8, 9}, 4));
        check("[3,2,20,1,1,3] x=10", 5, minOperations(new int[]{3, 2, 20, 1, 1, 3}, 10));
        check("x == total", 3, minOperations(new int[]{1, 2, 3}, 6));
        Random r = new Random(3);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(8), 1, 5);
            int x = 1 + r.nextInt(20);
            int want = minOperationsBrute(a, x);
            same("map", want, minOperationsMap(a, x));
            same("window " + Arrays.toString(a) + " x=" + x, want, minOperations(a, x));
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
