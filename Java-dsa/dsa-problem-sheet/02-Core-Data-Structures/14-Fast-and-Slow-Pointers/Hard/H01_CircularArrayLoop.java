/*
 * ============================================================================
 *  HARD 01 : CIRCULAR ARRAY LOOP                              LeetCode #457
 *  https://leetcode.com/problems/circular-array-loop/
 *  Stage 2 · Pattern 14 · Fast and Slow Pointers
 *  Run:  java H01_CircularArrayLoop.java
 * ============================================================================
 *
 *  PROBLEM
 *    Circular array of non-zero ints; from index i move nums[i] steps (forward if
 *    positive, backward if negative, wrapping). Is there a cycle that
 *      - has length > 1, and
 *      - moves in ONE direction only (all positive or all negative)?
 *      [2,-1,1,2,2] -> true  (0→2→3→0)      [-1,-2,-3,-4,-5,6] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    next(i) = ((i + nums[i]) % n + n) % n is a functional graph: every index has
 *    exactly one outgoing edge, so from any start you eventually enter a cycle.
 *    Run Floyd from each start, but abandon the walk if the direction changes or a
 *    step is a self-loop (next(i) == i).
 *
 *    O(n) trick: after a failed search from i, every index on that path can't be
 *    part of a valid loop (it leads to the same dead end) -> mark them 0 so later
 *    starts skip them immediately.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Clarify: self-loops don't count; mixed directions don't count.
 *    2. Brute: from each i, walk with a visited set until repeat / invalid step
 *       -> O(n^2).
 *    3. Floyd from each i with direction checks -> O(n^2) worst.
 *    4. Mark dead paths with 0 -> each index is processed O(1) times -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — walk from each start with a set   Time O(n^2)  Space O(n)
 *  APPROACH 2 · FLOYD FROM EACH START + MARK DEAD PATHS (best)  Time O(n)    Space O(1)
 *       (marking modifies the input; copy first if that's not allowed)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Floyd removes the visited set; marking makes sure no index is re-explored,
 *    because a path that failed once fails for every start that joins it.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "From every index follow the jumps, tracking visited indexes for this walk;
 *            stop on a direction change or self-loop; a revisit is a valid loop. O(n²)."
 *    Floyd: "Each index has one outgoing jump, so it's a functional graph and Floyd finds
 *            cycles in O(1) space. I only advance while the direction matches the start's
 *            sign and the step isn't a self-loop. If no valid loop is found, I zero out
 *            the path so it's never walked again: O(n) total."
 *
 *  EDGE CASES   self-loops: in [1,2] index 1 jumps to (1+2) % 2 = 1, itself -> not a loop;
 *               mixed directions; a single element -> false.
 * ============================================================================
 */

import java.util.*;

public class H01_CircularArrayLoop {

    static int next(int[] a, int i) { int n = a.length; return ((i + a[i]) % n + n) % n; }

    static boolean circularArrayLoopBrute(int[] a) {
        int n = a.length;
        for (int s = 0; s < n; s++) {
            Set<Integer> seen = new HashSet<>();
            int i = s;
            boolean forward = a[s] > 0;
            while (true) {
                if ((a[i] > 0) != forward) break;         // direction changed
                int j = next(a, i);
                if (j == i) break;                         // self-loop
                if (!seen.add(i)) return true;             // came back to a visited index
                i = j;
            }
        }
        return false;
    }

    static boolean circularArrayLoop(int[] nums) {
        int[] a = nums.clone();                            // we mark dead paths with 0
        int n = a.length;
        for (int s = 0; s < n; s++) {
            if (a[s] == 0) continue;
            boolean forward = a[s] > 0;
            int slow = s, fast = s;
            while (true) {
                slow = step(a, slow, forward);
                fast = step(a, fast, forward);
                if (fast != -1) fast = step(a, fast, forward);
                if (slow == -1 || fast == -1) break;
                if (slow == fast) return true;
            }
            for (int i = s; a[i] != 0 && (a[i] > 0) == forward; ) {   // mark the dead path
                int j = next(a, i);
                a[i] = 0;
                i = j;
            }
        }
        return false;
    }
    /** One move from i if it keeps the direction and isn't a self-loop; -1 otherwise. */
    private static int step(int[] a, int i, boolean forward) {
        if (a[i] == 0 || (a[i] > 0) != forward) return -1;
        int j = next(a, i);
        if (j == i || a[j] == 0 || (a[j] > 0) != forward) return -1;
        return j;
    }

    public static void main(String[] args) {
        check("[2,-1,1,2,2]", true, circularArrayLoop(new int[]{2, -1, 1, 2, 2}));
        check("[-1,-2,-3,-4,-5,6]", false, circularArrayLoop(new int[]{-1, -2, -3, -4, -5, 6}));
        check("[1,-1,5,1,4]", true, circularArrayLoop(new int[]{1, -1, 5, 1, 4}));
        check("[-1,2] (mixed / self-loop)", false, circularArrayLoop(new int[]{-1, 2}));
        check("[1] single", false, circularArrayLoop(new int[]{1}));
        Random r = new Random(7);
        for (int t = 0; t < 800; t++) {
            int[] a = randArray(r, 1 + r.nextInt(8), -6, 6);
            for (int i = 0; i < a.length; i++) if (a[i] == 0) a[i] = 1;
            same(Arrays.toString(a), circularArrayLoopBrute(a), circularArrayLoop(a));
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
