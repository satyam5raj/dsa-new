/*
 * ============================================================================
 *  HARD 02 : SUM OF SUBARRAY MINIMUMS                         LeetCode #907
 *  https://leetcode.com/problems/sum-of-subarray-minimums/
 *  Stage 2 · Pattern 17 · Monotonic Stack
 *  Run:  java H02_SumOfSubarrayMinimums.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sum of min(subarray) over all contiguous subarrays, mod 10^9 + 7.
 *      [3,1,2,4] -> 17     (3+1+2+4 + 1+1+2 + 1+1 + 1)
 *
 *  HOW TO THINK ABOUT IT
 *    Flip it: how many subarrays have arr[i] as their minimum? If the nearest
 *    smaller element on the left is at L and on the right at R, arr[i] is the
 *    minimum of every subarray starting in (L, i] and ending in [i, R):
 *
 *        contribution(i) = arr[i] × (i - L) × (R - i)
 *
 *      [3, 1, 2, 4]   for 1 (i=1): L = -1, R = 4 -> 1 × 2 × 3 = 6 subarrays
 *
 *    Ties: with equal values, use "strictly smaller" on one side and "smaller or
 *    equal" on the other, so each subarray is credited to exactly one minimum.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every subarray with a running minimum -> O(n^2).
 *    2. Contribution technique with prev-smaller / next-smaller-or-equal arrays -> O(n).
 *    3. One pass: when i pops j, j's right boundary is i and left is the new top.
 *
 *  APPROACH 1 · BRUTE FORCE — running minimum per start      Time O(n^2)  Space O(1)
 *  APPROACH 2 · CONTRIBUTION, TWO STACK PASSES               Time O(n)    Space O(n)
 *  APPROACH 3 · CONTRIBUTION, ONE PASS (best)                Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Instead of visiting n^2/2 subarrays, we count them per minimum in O(1) each,
 *    after finding each element's boundaries with a monotonic stack.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each start, extend and keep the running minimum: O(n^2)."
 *    Two:   "Each element is the minimum of (i − L)(R − i) subarrays, where L is the previous
 *            strictly smaller index and R the next smaller-or-equal index. Two stack passes
 *            give L and R, then I sum arr[i]·(i−L)·(R−i) mod 1e9+7."
 *    One:   "With an increasing stack and a sentinel 0 at the end, popping j at index i tells
 *            me R = i and L = the new top, so I add the contribution right there."
 *
 *  EDGE CASES   duplicates (tie-breaking!); long overflow (use long, mod at each add).
 * ============================================================================
 */

import java.util.*;

public class H02_SumOfSubarrayMinimums {

    static final long MOD = 1_000_000_007L;

    static int sumBrute(int[] a) {
        long s = 0;
        for (int i = 0; i < a.length; i++) {
            int min = Integer.MAX_VALUE;
            for (int j = i; j < a.length; j++) { min = Math.min(min, a[j]); s += min; }
        }
        return (int) (s % MOD);
    }

    static int sumTwoPass(int[] a) {
        int n = a.length;
        int[] L = new int[n], R = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {                       // previous STRICTLY smaller
            while (!st.isEmpty() && a[st.peek()] >= a[i]) st.pop();
            L[i] = st.isEmpty() ? -1 : st.peek();
            st.push(i);
        }
        st.clear();
        for (int i = n - 1; i >= 0; i--) {                  // next smaller OR EQUAL
            while (!st.isEmpty() && a[st.peek()] > a[i]) st.pop();
            R[i] = st.isEmpty() ? n : st.peek();
            st.push(i);
        }
        long s = 0;
        for (int i = 0; i < n; i++) s = (s + (long) a[i] * (i - L[i]) % MOD * (R[i] - i)) % MOD;
        return (int) s;
    }

    static int sumSubarrayMins(int[] a) {
        int n = a.length;
        int[] st = new int[n + 1];
        int top = 0;
        long s = 0;
        for (int i = 0; i <= n; i++) {
            int cur = i == n ? 0 : a[i];                    // values >= 1, so 0 flushes the stack
            while (top > 0 && a[st[top - 1]] >= cur) {      // >= : the later equal element owns ties
                int j = st[--top];
                int left = top == 0 ? -1 : st[top - 1];
                s = (s + (long) a[j] * (j - left) % MOD * (i - j)) % MOD;
            }
            st[top++] = i;
        }
        return (int) s;
    }

    public static void main(String[] args) {
        check("[3,1,2,4]", 17, sumSubarrayMins(new int[]{3, 1, 2, 4}));
        check("[11,81,94,43,3]", 444, sumSubarrayMins(new int[]{11, 81, 94, 43, 3}));
        check("[2,2,2] ties", 12, sumSubarrayMins(new int[]{2, 2, 2}));
        Random r = new Random(9);
        for (int t = 0; t < 600; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 1, 5);
            int want = sumBrute(a);
            same("two pass", want, sumTwoPass(a));
            same("one pass " + Arrays.toString(a), want, sumSubarrayMins(a));
        }
        int[] big = new int[30000];
        Arrays.fill(big, 30000);
        check("large input (mod)", sumBrute(big), sumSubarrayMins(big));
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
