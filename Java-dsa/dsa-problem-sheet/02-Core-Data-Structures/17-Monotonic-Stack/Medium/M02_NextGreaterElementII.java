/*
 * ============================================================================
 *  MEDIUM 02 : NEXT GREATER ELEMENT II                        LeetCode #503
 *  https://leetcode.com/problems/next-greater-element-ii/
 *  Stage 2 · Pattern 17 · Monotonic Stack
 *  Run:  java M02_NextGreaterElementII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Circular array: after the last element comes the first. For each element find
 *    the next greater value (searching circularly), or -1.
 *      [1,2,1] -> [2,-1,2]      [1,2,3,4,3] -> [2,3,4,-1,4]
 *
 *  HOW TO THINK ABOUT IT
 *    Pretend the array is written twice: [1,2,1,1,2,1]. Running the normal
 *    monotonic stack over 2n positions (index i % n) lets elements near the end
 *    "see" the beginning. Only push during the first pass; the second pass only
 *    resolves waiting elements.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each i check (i+1) % n, (i+2) % n, ... n-1 steps -> O(n^2).
 *    2. Monotonic stack over 2n virtual positions -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — circular scan               Time O(n^2)  Space O(1)
 *  APPROACH 2 · STACK OVER TWO PASSES (best)              Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Two passes are enough: any next greater element is within n steps, so after
 *    walking 2n positions every answer that exists has been found.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each index walk around the circle up to n−1 steps: O(n^2)."
 *    Stack: "I iterate i from 0 to 2n−1 using nums[i % n]. A bigger value pops waiting
 *            indexes and becomes their answer. I only push indexes in the first lap.
 *            Each index is pushed and popped once: O(n)."
 *
 *  EDGE CASES   all equal -> all -1; the maximum element -> -1.
 * ============================================================================
 */

import java.util.*;

public class M02_NextGreaterElementII {

    static int[] nextGreaterBrute(int[] a) {
        int n = a.length;
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            out[i] = -1;
            for (int k = 1; k < n; k++) if (a[(i + k) % n] > a[i]) { out[i] = a[(i + k) % n]; break; }
        }
        return out;
    }

    static int[] nextGreaterElements(int[] a) {
        int n = a.length;
        int[] out = new int[n];
        Arrays.fill(out, -1);
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < 2 * n; i++) {
            int x = a[i % n];
            while (!st.isEmpty() && x > a[st.peek()]) out[st.pop()] = x;
            if (i < n) st.push(i);                         // push only in the first lap
        }
        return out;
    }

    public static void main(String[] args) {
        check("[1,2,1]", new int[]{2, -1, 2}, nextGreaterElements(new int[]{1, 2, 1}));
        check("[1,2,3,4,3]", new int[]{2, 3, 4, -1, 4}, nextGreaterElements(new int[]{1, 2, 3, 4, 3}));
        check("[5,5]", new int[]{-1, -1}, nextGreaterElements(new int[]{5, 5}));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 0, 5);
            same(Arrays.toString(a), nextGreaterBrute(a), nextGreaterElements(a));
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
