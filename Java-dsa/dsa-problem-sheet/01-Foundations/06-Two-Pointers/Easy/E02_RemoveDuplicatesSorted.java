/*
 * ============================================================================
 *  EASY 02 : REMOVE DUPLICATES FROM SORTED ARRAY              LeetCode #26
 *  https://leetcode.com/problems/remove-duplicates-from-sorted-array/
 *  Stage 1 · Pattern 06 · Two Pointers
 *  Run:  java E02_RemoveDuplicatesSorted.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted nums. Remove duplicates IN PLACE so each value appears once; return k,
 *    the number of unique values. nums[0..k-1] must hold them in order.
 *      [0,0,1,1,1,2,2,3,3,4] -> k = 5, nums starts with [0,1,2,3,4]
 *
 *  HOW TO THINK ABOUT IT
 *    Read pointer R scans everything; write pointer W is where the next NEW value
 *    goes. Because the array is sorted, "new" just means "different from the last
 *    value written".
 *
 *       [0 0 1 1 1 2 2 3 3 4]
 *        W R                 R=1: 0 == last(0) skip
 *          W   R             R=2: 1 new -> write at W=1
 *        → [0 1 2 3 4 | ...]   k = 5
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: collect distinct values in a TreeSet/LinkedHashSet, copy back.
 *       O(n) extra space, violates "in place".
 *    2. Read/write pointers: O(n), O(1).
 *    3. Generalise: "at most k copies" -> compare with nums[W-k] (LC 80).
 *
 *  APPROACH 1 · BRUTE FORCE — set copy                    Time O(n log n)  Space O(n)
 *  APPROACH 2 · READ/WRITE POINTERS (best)                Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Sorted order means duplicates are adjacent, so comparing with the last
 *    kept value is enough. No extra structure needed.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Put values into an ordered set and copy them back: O(n) extra space."
 *    Two:   "W points to the next write slot. R scans; when nums[R] differs from
 *            nums[W-1], I copy it to W and advance W. W is the answer. O(n), O(1)."
 *
 *  EDGE CASES   length 1; all equal; all distinct.
 * ============================================================================
 */

import java.util.*;

public class E02_RemoveDuplicatesSorted {

    // APPROACH 1: ordered set, copy back
    static int removeDuplicatesSet(int[] nums) {
        Set<Integer> s = new TreeSet<>();
        for (int x : nums) s.add(x);
        int k = 0;
        for (int x : s) nums[k++] = x;
        return k;
    }

    // APPROACH 2: read / write pointers
    static int removeDuplicates(int[] nums) {
        int W = 1;                                   // nums[0] is always kept
        for (int R = 1; R < nums.length; R++)
            if (nums[R] != nums[W - 1]) nums[W++] = nums[R];
        return W;
    }

    public static void main(String[] args) {
        int[] a = {1, 1, 2};
        check("[1,1,2] k", 2, removeDuplicates(a));
        check("[1,1,2] prefix", new int[]{1, 2}, Arrays.copyOf(a, 2));
        int[] b = {0, 0, 1, 1, 1, 2, 2, 3, 3, 4};
        int k = removeDuplicates(b);
        check("[0,0,1,1,1,2,2,3,3,4] prefix", new int[]{0, 1, 2, 3, 4}, Arrays.copyOf(b, k));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int[] x = randArray(r, 1 + r.nextInt(10), 0, 5);
            Arrays.sort(x);
            int[] x1 = x.clone(), x2 = x.clone();
            int k1 = removeDuplicatesSet(x1), k2 = removeDuplicates(x2);
            same("prefix " + Arrays.toString(x), Arrays.copyOf(x1, k1), Arrays.copyOf(x2, k2));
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
