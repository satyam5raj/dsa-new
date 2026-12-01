/*
 * ============================================================================
 *  MEDIUM 03 : LONGEST CONSECUTIVE SEQUENCE                   LeetCode #128
 *  https://leetcode.com/problems/longest-consecutive-sequence/
 *  Stage 1 · Pattern 01 · Time and Space Complexity
 *  Run:  java M03_LongestConsecutiveSequence.java
 * ============================================================================
 *
 *  PROBLEM
 *    Unsorted nums. Return the length of the longest run of consecutive
 *    VALUES (positions don't matter). Required: O(n).
 *      [100, 4, 200, 1, 3, 2] -> 4      (1, 2, 3, 4)
 *
 *  HOW TO THINK ABOUT IT
 *    Picture the values on a number line:
 *
 *        1  2  3  4  ...  100  ...  200
 *        ●──●──●──●        ●          ●
 *        └ run of 4 ┘
 *
 *    Only start counting at the LEFT END of a run, i.e. a value x where x-1 is
 *    missing. Then walk right while x+1 exists. A value in the middle of a run
 *    (like 2, whose 1 exists) is skipped, so no run is counted twice.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for every x, look for x+1, x+2, ... with a linear scan each time.
 *    2. Sorting makes runs contiguous -> O(n log n). Point out the O(n) demand.
 *    3. HashSet for O(1) lookups + "start only where x-1 is absent" -> O(n).
 *    4. Explain WHY it's O(n) despite the nested while loop (amortized).
 *
 *  APPROACH 1 · BRUTE FORCE — linear search per step     Time O(n^3) worst  Space O(1)
 *  APPROACH 2 · SORT, COUNT RUNS                         Time O(n log n)    Space O(1)*
 *       skip equal neighbours; reset the run when the gap is > 1
 *  APPROACH 3 · HASHSET + RUN STARTS (best)              Time O(n)          Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The set turns each "does x+1 exist?" from O(n) into O(1). The "only start
 *    at a run's left end" rule is what makes it O(n) overall: every value is
 *    visited by at most one inner walk, so the inner loop runs <= n times IN
 *    TOTAL. Without the rule it would be O(n^2) even with the set.
 *
 *  DRY RUN   set = {100, 4, 200, 1, 3, 2}
 *    100: 99 absent -> start, 101 absent -> len 1
 *    4:   3 present -> skip
 *    200: 199 absent -> len 1
 *    1:   0 absent -> start, 2 ✓ 3 ✓ 4 ✓ 5 ✗ -> len 4   ← best
 *    3, 2: left neighbour present -> skip
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each number I keep searching for the next value with a
 *            linear scan: up to O(n^3)."
 *    Sort:  "Sorting lines the runs up; one pass counts them, skipping
 *            duplicates: O(n log n). But they asked for O(n)."
 *    Set:   "I put everything in a HashSet. A number starts a run only if
 *            num-1 is missing; from there I count up. Each number is part of
 *            exactly one walk, so total work is O(n), with O(n) space."
 *
 *  EDGE CASES   empty -> 0; duplicates [1,2,0,1] -> 3; negatives; single element.
 * ============================================================================
 */

import java.util.*;

public class M03_LongestConsecutiveSequence {

    // APPROACH 1: brute — linear search for every next value
    static int longestBrute(int[] nums) {
        int best = 0;
        for (int x : nums) {
            int len = 1;
            while (contains(nums, x + len)) len++;
            best = Math.max(best, len);
        }
        return best;
    }
    private static boolean contains(int[] a, int v) { for (int x : a) if (x == v) return true; return false; }

    // APPROACH 2: sort + count runs — O(n log n)
    static int longestSort(int[] nums) {
        if (nums.length == 0) return 0;
        int[] a = nums.clone();
        Arrays.sort(a);
        int best = 1, len = 1;
        for (int i = 1; i < a.length; i++) {
            if (a[i] == a[i - 1]) continue;                 // duplicate: run unchanged
            len = (a[i] == a[i - 1] + 1) ? len + 1 : 1;
            best = Math.max(best, len);
        }
        return best;
    }

    // APPROACH 3: HashSet + only start at run beginnings — O(n)
    static int longestConsecutive(int[] nums) {
        Set<Integer> set = new HashSet<>();
        for (int x : nums) set.add(x);
        int best = 0;
        for (int x : set) {                                 // iterate the SET: duplicates once
            if (set.contains(x - 1)) continue;              // not the left end of a run
            int len = 1;
            while (set.contains(x + len)) len++;
            best = Math.max(best, len);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[100,4,200,1,3,2]", 4, longestConsecutive(new int[]{100, 4, 200, 1, 3, 2}));
        check("[0,3,7,2,5,8,4,6,0,1]", 9, longestConsecutive(new int[]{0, 3, 7, 2, 5, 8, 4, 6, 0, 1}));
        check("[1,2,0,1] duplicates", 3, longestConsecutive(new int[]{1, 2, 0, 1}));
        check("[] empty", 0, longestConsecutive(new int[]{}));
        check("sort version", 4, longestSort(new int[]{100, 4, 200, 1, 3, 2}));
        Random r = new Random(5);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, r.nextInt(12), -6, 6);
            int want = longestBrute(a);
            same("set " + Arrays.toString(a), want, longestConsecutive(a));
            same("sort " + Arrays.toString(a), want, longestSort(a));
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
