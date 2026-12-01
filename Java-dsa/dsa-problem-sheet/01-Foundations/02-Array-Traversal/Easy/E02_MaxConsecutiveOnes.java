/*
 * ============================================================================
 *  EASY 02 : MAX CONSECUTIVE ONES                             LeetCode #485
 *  https://leetcode.com/problems/max-consecutive-ones/
 *  Stage 1 · Pattern 02 · Array Traversal
 *  Run:  java E02_MaxConsecutiveOnes.java
 * ============================================================================
 *
 *  PROBLEM
 *    Binary array. Return the length of the longest run of 1s.
 *      [1,1,0,1,1,1] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Walk once, keeping the length of the CURRENT streak. A 1 extends it, a 0
 *    resets it. Track the best streak seen.
 *
 *       nums     1  1  0  1  1  1
 *       streak   1  2  0  1  2  3
 *       best     1  2  2  2  2  3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: from every start, count 1s until a 0.
 *    2. Observe: a streak that starts at i contains the streak starting at i+1,
 *       so restarting from every index repeats work.
 *    3. One pass with a counter that resets on 0.
 *
 *  APPROACH 1 · BRUTE FORCE — count from every start      Time O(n^2)  Space O(1)
 *  APPROACH 2 · ONE PASS STREAK COUNTER (best)            Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The brute recounts overlapping runs. The counter remembers the current run
 *    and touches each element once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "From each index, count ones until a zero, take the max: O(n^2)."
 *    Pass:  "I carry the current streak: +1 on a one, reset to 0 on a zero,
 *            updating the best each step. O(n) time, O(1) space."
 *    Follow-up: "If I may flip up to k zeros, it becomes a sliding window
 *            (LC 1004, pattern 10)."
 *
 *  EDGE CASES   all zeros -> 0; all ones -> n; streak at the very end.
 * ============================================================================
 */

import java.util.*;

public class E02_MaxConsecutiveOnes {

    // APPROACH 1: count from every start — O(n^2)
    static int maxOnesBrute(int[] nums) {
        int best = 0;
        for (int i = 0; i < nums.length; i++) {
            int len = 0;
            for (int j = i; j < nums.length && nums[j] == 1; j++) len++;
            best = Math.max(best, len);
        }
        return best;
    }

    // APPROACH 2: one pass — O(n)
    static int findMaxConsecutiveOnes(int[] nums) {
        int streak = 0, best = 0;
        for (int x : nums) {
            streak = (x == 1) ? streak + 1 : 0;
            best = Math.max(best, streak);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[1,1,0,1,1,1]", 3, findMaxConsecutiveOnes(new int[]{1, 1, 0, 1, 1, 1}));
        check("[1,0,1,1,0,1]", 2, findMaxConsecutiveOnes(new int[]{1, 0, 1, 1, 0, 1}));
        check("[0,0] all zeros", 0, findMaxConsecutiveOnes(new int[]{0, 0}));
        check("[1,1,1] all ones", 3, findMaxConsecutiveOnes(new int[]{1, 1, 1}));
        Random r = new Random(2);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 1);
            same(Arrays.toString(a), maxOnesBrute(a), findMaxConsecutiveOnes(a));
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

    static void summary() {
        System.out.println("   " + passed + "/" + total + " checks passed");
        if (passed != total) System.exit(1);
    }
}
