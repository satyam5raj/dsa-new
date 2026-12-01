/*
 * ============================================================================
 *  EASY 01 : MOVE ZEROES                                      LeetCode #283
 *  https://leetcode.com/problems/move-zeroes/
 *  Stage 3 · Pattern 25 · Quick Sort (Partitioning)
 *  Run:  java E01_MoveZeroes.java
 * ============================================================================
 *
 *  PROBLEM
 *    Move all 0s to the end IN PLACE, keeping the relative order of non-zeros.
 *      [0,1,0,3,12] -> [1,3,12,0,0]
 *
 *  HOW TO THINK ABOUT IT
 *    It's a partition: non-zero | zero, but it must be STABLE for the non-zeros.
 *    A write pointer W marks where the next non-zero goes; swapping a[R] into W
 *    keeps order because W never passes R:
 *
 *      [0 1 0 3 12]
 *       W R            1 non-zero -> swap -> [1 0 0 3 12], W=1
 *         W   R        3 -> swap -> [1 3 0 0 12], W=2
 *           W    R     12 -> swap -> [1 3 12 0 0]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: copy non-zeros into a new array, pad zeros, copy back -> O(n) space.
 *    2. Write pointer: copy non-zeros forward, then fill the tail with zeros (2 passes).
 *    3. Swap partition: one pass, minimal writes when there are few zeros.
 *
 *  APPROACH 1 · BRUTE FORCE — new array                   Time O(n)  Space O(n)
 *  APPROACH 2 · COMPACT THEN ZERO-FILL                    Time O(n)  Space O(1)
 *  APPROACH 3 · STABLE SWAP PARTITION (best)              Time O(n)  Space O(1), one pass
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    No extra array; the swap version also avoids rewriting positions that were
 *    already correct.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Copy:   "Collect non-zeros in order into a new array, then zeros: O(n) extra."
 *    Fill:   "Write non-zeros forward with a write index, then set the rest to 0."
 *    Swap:   "One pass: whenever I see a non-zero, swap it with the write position and advance
 *             the write index. Non-zeros keep their order because the write index never
 *             overtakes the read index."
 *
 *  EDGE CASES   no zeros; all zeros; single element.
 * ============================================================================
 */

import java.util.*;

public class E01_MoveZeroes {

    static int[] moveZeroesCopy(int[] a) {
        int[] out = new int[a.length];
        int w = 0;
        for (int x : a) if (x != 0) out[w++] = x;
        return out;                                        // remaining slots are already 0
    }

    static void moveZeroesFill(int[] a) {
        int w = 0;
        for (int x : a) if (x != 0) a[w++] = x;
        while (w < a.length) a[w++] = 0;
    }

    static void moveZeroes(int[] a) {
        for (int R = 0, W = 0; R < a.length; R++)
            if (a[R] != 0) { int t = a[W]; a[W] = a[R]; a[R] = t; W++; }
    }

    public static void main(String[] args) {
        int[] a = {0, 1, 0, 3, 12};
        moveZeroes(a);
        check("[0,1,0,3,12]", new int[]{1, 3, 12, 0, 0}, a);
        int[] b = {0};
        moveZeroes(b);
        check("[0]", new int[]{0}, b);
        Random r = new Random(1);
        for (int t = 0; t < 400; t++) {
            int[] x = randArray(r, 1 + r.nextInt(10), 0, 3);
            int[] want = moveZeroesCopy(x), f = x.clone(), s = x.clone();
            moveZeroesFill(f); moveZeroes(s);
            same("fill", want, f);
            same("swap " + Arrays.toString(x), want, s);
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
