/*
 * ============================================================================
 *  MEDIUM 04 : MAX CONSECUTIVE ONES III                       LeetCode #1004
 *  https://leetcode.com/problems/max-consecutive-ones-iii/
 *  Stage 1 · Pattern 10 · Sliding Window — Variable Size
 *  Run:  java M04_MaxConsecutiveOnesIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Binary array; you may flip at most k zeros. Return the longest run of 1s.
 *      [1,1,1,0,0,0,1,1,1,1,0], k=2 -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    Rephrase: longest window containing at most k zeros.
 *
 *      index  0 1 2 3 4 5 6 7 8 9 10        k = 2
 *      value  1 1 1 0 0 0 1 1 1 1 0
 *      R=5: window [0..5] has 3 zeros > 2 -> L moves to 4 (past the zero at 3)
 *      R=9: window [4..9] = 0 0 1 1 1 1, zeros 2, length 6  <- best
 *      R=10: third zero again -> L moves to 5, window [5..10] length 6
 *
 *    "Never-shrinking" variant: instead of a while loop, move L by ONE step when
 *    the window is invalid. The window never gets smaller, so its final size
 *    (n - L) is the best size ever reached.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every start, extend while zeros <= k -> O(n^2).
 *    2. Window with a zero counter; shrink while zeros > k -> O(n).
 *    3. Mention the non-shrinking window (same O(n), one fewer loop).
 *    Follow-up (stream, k huge): keep a queue of the last k zero positions.
 *
 *  APPROACH 1 · BRUTE FORCE — extend from each start      Time O(n^2)  Space O(1)
 *  APPROACH 2 · SHRINKING WINDOW WITH ZERO COUNT          Time O(n)    Space O(1)
 *  APPROACH 3 · NON-SHRINKING WINDOW (best, shortest)     Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Too many zeros in [L, R] means too many in any longer window from L, so L
 *    moves forward for good.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "From each index extend until the (k+1)-th zero: O(n^2)."
 *    Window:"This is the longest window with at most k zeros. I count zeros as R grows
 *            and advance L while the count exceeds k. O(n)."
 *    Grow:  "Since I only need the maximum length, the window never has to shrink: when
 *            it's invalid I slide it by one. Its final size is the answer."
 *
 *  EDGE CASES   k = 0 (plain longest run); k >= number of zeros -> n.
 * ============================================================================
 */

import java.util.*;

public class M04_MaxConsecutiveOnesIII {

    static int longestOnesBrute(int[] a, int k) {
        int best = 0;
        for (int L = 0; L < a.length; L++) {
            int zeros = 0;
            for (int R = L; R < a.length; R++) {
                if (a[R] == 0 && ++zeros > k) break;
                best = Math.max(best, R - L + 1);
            }
        }
        return best;
    }

    static int longestOnesShrink(int[] a, int k) {
        int best = 0, zeros = 0;
        for (int L = 0, R = 0; R < a.length; R++) {
            if (a[R] == 0) zeros++;
            while (zeros > k) if (a[L++] == 0) zeros--;
            best = Math.max(best, R - L + 1);
        }
        return best;
    }

    static int longestOnes(int[] a, int k) {
        int L = 0;
        for (int R = 0; R < a.length; R++) {
            if (a[R] == 0) k--;                 // spend a flip
            if (k < 0 && a[L++] == 0) k++;      // invalid: slide by one (window size never shrinks)
        }
        return a.length - L;                    // final window size = best size seen
    }

    public static void main(String[] args) {
        check("example 1 k=2", 6, longestOnes(new int[]{1, 1, 1, 0, 0, 0, 1, 1, 1, 1, 0}, 2));
        check("example 2 k=3", 10, longestOnes(new int[]{0, 0, 1, 1, 0, 0, 1, 1, 1, 0, 1, 1, 0, 0, 0, 1, 1, 1, 1}, 3));
        check("k=0", 2, longestOnes(new int[]{1, 1, 0, 1}, 0));
        Random r = new Random(6);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 1);
            int k = r.nextInt(4);
            int want = longestOnesBrute(a, k);
            same("shrink", want, longestOnesShrink(a, k));
            same("grow " + Arrays.toString(a) + " k=" + k, want, longestOnes(a, k));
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
