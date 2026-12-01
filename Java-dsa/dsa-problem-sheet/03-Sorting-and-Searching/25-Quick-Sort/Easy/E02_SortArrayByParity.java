/*
 * ============================================================================
 *  EASY 02 : SORT ARRAY BY PARITY                             LeetCode #905
 *  https://leetcode.com/problems/sort-array-by-parity/
 *  Stage 3 · Pattern 25 · Quick Sort (Partitioning)
 *  Run:  java E02_SortArrayByParity.java
 * ============================================================================
 *
 *  PROBLEM
 *    Put all even numbers before all odd numbers (any order within each group).
 *      [3,1,2,4] -> e.g. [2,4,3,1]
 *
 *  HOW TO THINK ABOUT IT
 *    A two-group partition with "is even" as the predicate — exactly quicksort's
 *    partition step. Hoare style: L skips evens from the left, R skips odds from the
 *    right, swap the misplaced pair:
 *
 *      [3 1 2 4]
 *       L     R     3 is odd, 4 is even -> swap -> [4 1 2 3]
 *         L R       1 odd, 2 even -> swap -> [4 2 1 3]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: evens list + odds list, concatenate -> O(n) space.
 *    2. Lomuto: write pointer for evens -> O(n), O(1).
 *    3. Hoare: two ends, fewer swaps (each swap fixes TWO elements).
 *
 *  APPROACH 1 · BRUTE FORCE — two lists                   Time O(n)  Space O(n)
 *  APPROACH 2 · LOMUTO PARTITION                          Time O(n)  Space O(1)
 *  APPROACH 3 · HOARE TWO-ENDS PARTITION (best)           Time O(n)  Space O(1), fewer swaps
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    In-place partitioning removes the extra arrays; Hoare does about half the swaps
 *    of Lomuto on random data.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Lists:  "Collect evens, then odds: O(n) extra."
 *    Lomuto: "Write pointer: each even I see is swapped to the write position."
 *    Hoare:  "Pointers from both ends: move L right over evens and R left over odds, then swap
 *             the odd at L with the even at R. Each swap fixes two elements. O(n), O(1)."
 *
 *  EDGE CASES   all even; all odd; one element.
 * ============================================================================
 */

import java.util.*;

public class E02_SortArrayByParity {

    static boolean valid(int[] orig, int[] out) {
        int[] a = orig.clone(), b = out.clone();
        Arrays.sort(a); Arrays.sort(b);
        if (!Arrays.equals(a, b)) return false;
        boolean seenOdd = false;
        for (int x : out) { if (x % 2 != 0) seenOdd = true; else if (seenOdd) return false; }
        return true;
    }

    static int[] parityLists(int[] a) {
        List<Integer> ev = new ArrayList<>(), od = new ArrayList<>();
        for (int x : a) (x % 2 == 0 ? ev : od).add(x);
        ev.addAll(od);
        return ev.stream().mapToInt(Integer::intValue).toArray();
    }

    static int[] parityLomuto(int[] nums) {
        int[] a = nums.clone();
        for (int R = 0, W = 0; R < a.length; R++)
            if (a[R] % 2 == 0) { int t = a[W]; a[W] = a[R]; a[R] = t; W++; }
        return a;
    }

    static int[] sortArrayByParity(int[] nums) {
        int[] a = nums.clone();
        int L = 0, R = a.length - 1;
        while (L < R) {
            while (L < R && a[L] % 2 == 0) L++;
            while (L < R && a[R] % 2 == 1) R--;
            int t = a[L]; a[L] = a[R]; a[R] = t;
        }
        return a;
    }

    public static void main(String[] args) {
        int[] ex = {3, 1, 2, 4};
        check("[3,1,2,4] valid", true, valid(ex, sortArrayByParity(ex)));
        check("[0]", new int[]{0}, sortArrayByParity(new int[]{0}));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 0, 9);
            same("lists", true, valid(a, parityLists(a)));
            same("lomuto", true, valid(a, parityLomuto(a)));
            same("hoare " + Arrays.toString(a), true, valid(a, sortArrayByParity(a)));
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
