/*
 * ============================================================================
 *  MEDIUM 01 : SORT COLORS  (deep dive)                       LeetCode #75
 *  https://leetcode.com/problems/sort-colors/
 *  Stage 3 · Pattern 29 · Dutch National Flag
 *  Run:  java M01_SortColors.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums contains 0 (red), 1 (white), 2 (blue). Sort it in place so equal colours
 *    are adjacent in the order 0, 1, 2 — without the library sort.
 *    Follow-up: one pass, O(1) extra space.
 *      [2,0,2,1,1,0] -> [0,0,1,1,2,2]       [2,0,1] -> [0,1,2]
 *
 *  HOW TO THINK ABOUT IT
 *    Maintain four regions with three pointers:
 *
 *      [ 0 0 | 1 1 | ? ? ? | 2 2 ]
 *             low   mid   high
 *
 *    DRY RUN  [2,0,2,1,1,0]
 *      low mid high  array            action
 *       0   0   5   [2 0 2 1 1 0]    a[mid]=2 -> swap(mid,high) -> [0 0 2 1 1 2], high=4
 *       0   0   4   [0 0 2 1 1 2]    a[mid]=0 -> swap(low,mid), low=1, mid=1
 *       1   1   4   [0 0 2 1 1 2]    a[mid]=0 -> swap, low=2, mid=2
 *       2   2   4   [0 0 2 1 1 2]    a[mid]=2 -> swap(mid,high) -> [0 0 1 1 2 2], high=3
 *       2   2   3                    a[mid]=1 -> mid=3
 *       2   3   3                    a[mid]=1 -> mid=4 > high -> stop
 *
 *    Why mid doesn't advance after swapping with high: the value that arrives from
 *    `high` is still unknown. Why it CAN advance after swapping with low: the value
 *    arriving from `low` is from [low, mid), which only contains 1s (or it's mid itself).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Arrays.sort -> O(n log n) (they'll say no).
 *    2. Counting: count 0s, 1s, 2s, overwrite -> O(n) but two passes.
 *    3. Dutch flag: one pass, state the invariant, dry-run a small case.
 *
 *  APPROACH 1 · BRUTE FORCE — sort                         Time O(n log n)  Space O(1)*
 *  APPROACH 2 · COUNT AND OVERWRITE (two passes)           Time O(n)        Space O(1)
 *  APPROACH 3 · DUTCH NATIONAL FLAG (best, one pass)       Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    One pass, and it moves elements rather than rewriting values, so it works even
 *    when the "colours" are keys of larger records (counting would lose the records).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "Library sort works but is O(n log n) and not what's asked."
 *    Count: "Count each colour, then rewrite the array: linear but two passes, and it only
 *            works because values carry no other data."
 *    Flag:  "low marks the end of 0s, high the start of 2s, mid scans the unknown middle. 0 →
 *            swap with low and advance both; 2 → swap with high and shrink high, re-checking
 *            mid; 1 → advance mid. When mid passes high everything is classified."
 *
 *  EDGE CASES   one element; already sorted; all the same colour; [2,0,1].
 * ============================================================================
 */

import java.util.*;

public class M01_SortColors {

    static void sortColorsSort(int[] a) { Arrays.sort(a); }

    static void sortColorsCount(int[] a) {
        int[] c = new int[3];
        for (int x : a) c[x]++;
        int w = 0;
        for (int v = 0; v < 3; v++) while (c[v]-- > 0) a[w++] = v;
    }

    static void sortColors(int[] a) {
        int low = 0, mid = 0, high = a.length - 1;
        while (mid <= high) {
            switch (a[mid]) {
                case 0 -> swap(a, low++, mid++);
                case 1 -> mid++;
                default -> swap(a, mid, high--);           // re-examine the value swapped in
            }
        }
    }
    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    public static void main(String[] args) {
        int[] a = {2, 0, 2, 1, 1, 0};
        sortColors(a);
        check("[2,0,2,1,1,0]", new int[]{0, 0, 1, 1, 2, 2}, a);
        int[] b = {2, 0, 1};
        sortColors(b);
        check("[2,0,1]", new int[]{0, 1, 2}, b);
        Random r = new Random(3);
        for (int t = 0; t < 500; t++) {
            int[] x = randArray(r, 1 + r.nextInt(15), 0, 2), s = x.clone(), c = x.clone(), f = x.clone();
            sortColorsSort(s); sortColorsCount(c); sortColors(f);
            same("count", s, c);
            same("flag " + Arrays.toString(x), s, f);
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
