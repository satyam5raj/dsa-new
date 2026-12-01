/*
 * ============================================================================
 *  HARD 01 : REVERSE PAIRS  (revisited with a Fenwick tree)   LeetCode #493
 *  https://leetcode.com/problems/reverse-pairs/
 *  Stage 10 · Pattern 116 · Fenwick Tree
 *  Run:  java H01_ReversePairs.java
 *  Full write-up (brute, merge sort): 03-Sorting-and-Searching/24-Merge-Sort/Hard/H02_ReversePairs.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Count i < j with nums[i] > 2·nums[j]. Scan left to right with a Fenwick tree over COMPRESSED values of
 *    the elements seen so far; for nums[j], count seen values > 2·nums[j] = seen − (#seen <= 2·nums[j]).
 *    Compress the union of all nums[i] and all 2·nums[j] (as longs — 2·nums can overflow int).
 *      [1,3,2,3,1] -> 2      [2,4,3,5,1] -> 3
 *
 *  APPROACH 1 · ALL PAIRS                                Time O(n^2)
 *  APPROACH 2 · FENWICK OVER COMPRESSED VALUES           Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "The tree holds everything to the left of j. I need how many are bigger than 2·nums[j], which is the
 *     total seen minus a prefix count up to 2·nums[j]'s compressed rank."
 * ============================================================================
 */

import java.util.*;

public class H01_ReversePairs {

    static int brute(int[] a) { int c = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if ((long) a[i] > 2L * a[j]) c++; return c; }

    static int reversePairs(int[] nums) {
        int n = nums.length; long[] all = new long[2 * n];
        for (int i = 0; i < n; i++) { all[2 * i] = nums[i]; all[2 * i + 1] = 2L * nums[i]; }
        long[] keys = Arrays.stream(all).sorted().distinct().toArray();
        int m = keys.length; int[] bit = new int[m + 1]; int count = 0;
        for (int j = 0; j < n; j++) {
            int rTwice = Arrays.binarySearch(keys, 2L * nums[j]) + 1, notBigger = 0;
            for (int k = rTwice; k > 0; k -= k & -k) notBigger += bit[k];
            count += j - notBigger;
            for (int k = Arrays.binarySearch(keys, (long) nums[j]) + 1; k <= m; k += k & -k) bit[k]++;
        }
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 2, reversePairs(new int[]{1, 3, 2, 3, 1}));
        check("example 2", 3, reversePairs(new int[]{2, 4, 3, 5, 1}));
        check("overflow", 1, reversePairs(new int[]{Integer.MAX_VALUE, -1}));
        Random r = new Random(613);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(20), -50, 50); same("random", brute(a), reversePairs(a)); }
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
