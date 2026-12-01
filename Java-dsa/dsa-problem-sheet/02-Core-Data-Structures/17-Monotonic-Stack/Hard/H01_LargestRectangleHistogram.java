/*
 * ============================================================================
 *  HARD 01 : LARGEST RECTANGLE IN HISTOGRAM                   LeetCode #84
 *  https://leetcode.com/problems/largest-rectangle-in-histogram/
 *  Stage 2 · Pattern 17 · Monotonic Stack
 *  Run:  java H01_LargestRectangleHistogram.java
 * ============================================================================
 *
 *  PROBLEM
 *    Bars of width 1. Return the area of the largest rectangle inside the histogram.
 *      [2,1,5,6,2,3] -> 10   (bars 5 and 6, height 5, width 2)
 *
 *  HOW TO THINK ABOUT IT
 *    The best rectangle has the height of SOME bar i and extends left and right
 *    until a shorter bar blocks it:
 *
 *        6 │       █
 *        5 │     █ █
 *        4 │     █ █
 *        3 │     █ █   █
 *        2 │ █   █ █ █ █
 *        1 │ █ █ █ █ █ █
 *            0 1 2 3 4 5      bar 2 (h=5): nearest shorter left = 1, right = 4
 *                             width = 4 - 1 - 1 = 2  -> area 10
 *
 *    "Nearest shorter on each side" = monotonic increasing stack. One-pass form:
 *    when bar i pops bar j (h[i] < h[j]), j's right limit is i and its left limit
 *    is the new top of the stack.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every pair (i, j) with the running minimum -> O(n^2).
 *    2. For each bar, find prevSmaller and nextSmaller with two stack passes -> O(n).
 *    3. One pass: pop and compute when a shorter bar arrives; use a sentinel height 0
 *       at the end to flush the stack.
 *
 *  APPROACH 1 · BRUTE FORCE — all ranges with running min    Time O(n^2)  Space O(1)
 *  APPROACH 2 · PREV / NEXT SMALLER ARRAYS                   Time O(n)    Space O(n)
 *  APPROACH 3 · ONE-PASS STACK WITH SENTINEL (best)          Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each bar's widest rectangle is fully determined by its two nearest shorter
 *    bars, and the stack finds all of them with n pushes and n pops.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For every left edge, extend right keeping the minimum height: O(n^2)."
 *    Arrays:"For each bar the rectangle of its height spans between the nearest shorter bars
 *            on each side; two monotonic-stack passes compute those, then area = h·(R−L−1)."
 *    One:   "Keep indexes with increasing heights. When a shorter bar comes, pop: the popped
 *            bar's right boundary is i, its left boundary is the new top, so its area is
 *            h × (i − top − 1). A final height-0 bar pops everything. O(n)."
 *
 *  EDGE CASES   one bar; all equal; increasing (handled by the sentinel); zeros.
 * ============================================================================
 */

import java.util.*;

public class H01_LargestRectangleHistogram {

    static int largestBrute(int[] h) {
        int best = 0;
        for (int i = 0; i < h.length; i++) {
            int min = Integer.MAX_VALUE;
            for (int j = i; j < h.length; j++) { min = Math.min(min, h[j]); best = Math.max(best, min * (j - i + 1)); }
        }
        return best;
    }

    static int largestTwoPass(int[] h) {
        int n = h.length;
        int[] left = new int[n], right = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {                                // nearest strictly smaller on the left
            while (!st.isEmpty() && h[st.peek()] >= h[i]) st.pop();
            left[i] = st.isEmpty() ? -1 : st.peek();
            st.push(i);
        }
        st.clear();
        for (int i = n - 1; i >= 0; i--) {                           // nearest strictly smaller on the right
            while (!st.isEmpty() && h[st.peek()] >= h[i]) st.pop();
            right[i] = st.isEmpty() ? n : st.peek();
            st.push(i);
        }
        int best = 0;
        for (int i = 0; i < n; i++) best = Math.max(best, h[i] * (right[i] - left[i] - 1));
        return best;
    }

    static int largestRectangleArea(int[] h) {
        int n = h.length, best = 0;
        int[] st = new int[n + 1];
        int top = 0;
        for (int i = 0; i <= n; i++) {
            int cur = i == n ? 0 : h[i];                             // sentinel 0 flushes the stack
            while (top > 0 && h[st[top - 1]] >= cur) {
                int height = h[st[--top]];
                int left = top == 0 ? -1 : st[top - 1];
                best = Math.max(best, height * (i - left - 1));
            }
            st[top++] = i;
        }
        return best;
    }

    public static void main(String[] args) {
        check("[2,1,5,6,2,3]", 10, largestRectangleArea(new int[]{2, 1, 5, 6, 2, 3}));
        check("[2,4]", 4, largestRectangleArea(new int[]{2, 4}));
        check("[1,2,3,4,5]", 9, largestRectangleArea(new int[]{1, 2, 3, 4, 5}));
        Random r = new Random(8);
        for (int t = 0; t < 600; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 8);
            int want = largestBrute(a);
            same("two pass", want, largestTwoPass(a));
            same("one pass " + Arrays.toString(a), want, largestRectangleArea(a));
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
