/*
 * ============================================================================
 *  EASY 02 : INTERSECTION OF TWO ARRAYS                       LeetCode #349
 *  https://leetcode.com/problems/intersection-of-two-arrays/
 *  Stage 1 · Pattern 04 · Hash Map and Hash Set
 *  Run:  java E02_IntersectionOfTwoArrays.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the distinct values that appear in both arrays (any order).
 *      [1,2,2,1], [2,2] -> [2]        [4,9,5], [9,4,9,8,4] -> [9,4]
 *
 *  HOW TO THINK ABOUT IT
 *    Put one array in a set ("what exists over there?"), then walk the other
 *    and keep the values that are in the set. A second set removes repeats.
 *
 *      set(nums1) = {1, 2}
 *      nums2: 2 ∈ set ✓ -> result {2};  2 again -> already in result
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each x in nums1, scan nums2; dedupe the result.
 *    2. Sort both, walk with two pointers (good if already sorted or memory is tight).
 *    3. HashSet: O(n + m).
 *    Follow-up "one array is huge and on disk": put the SMALL one in the set
 *    and stream the big one.
 *
 *  APPROACH 1 · BRUTE FORCE — nested scan                 Time O(n·m)            Space O(min)
 *  APPROACH 2 · SORT + TWO POINTERS                       Time O(n log n + m log m) Space O(1)*
 *  APPROACH 3 · HASHSET (best)                            Time O(n + m)          Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The nested scan re-searches nums2 for every element. A set answers each
 *    "is it in nums2?" in O(1).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each value in the first array, scan the second: O(n·m)."
 *    Sort:  "Sort both and advance the pointer with the smaller value; on a match
 *            add it once and skip duplicates: O(n log n), little extra memory."
 *    Set:   "Store the first array in a HashSet, then collect values of the second
 *            that are in it into a result set: O(n + m) time."
 *
 *  EDGE CASES   no overlap -> []; heavy duplicates; one array empty.
 * ============================================================================
 */

import java.util.*;

public class E02_IntersectionOfTwoArrays {

    // APPROACH 1: nested scan
    static int[] intersectionBrute(int[] a, int[] b) {
        Set<Integer> res = new TreeSet<>();
        for (int x : a) for (int y : b) if (x == y) { res.add(x); break; }
        return res.stream().mapToInt(Integer::intValue).toArray();
    }

    // APPROACH 2: sort + two pointers
    static int[] intersectionSorted(int[] a, int[] b) {
        int[] x = a.clone(), y = b.clone();
        Arrays.sort(x); Arrays.sort(y);
        List<Integer> res = new ArrayList<>();
        int i = 0, j = 0;
        while (i < x.length && j < y.length) {
            if (x[i] < y[j]) i++;
            else if (x[i] > y[j]) j++;
            else {
                if (res.isEmpty() || res.get(res.size() - 1) != x[i]) res.add(x[i]);   // add once
                i++; j++;
            }
        }
        return res.stream().mapToInt(Integer::intValue).toArray();
    }

    // APPROACH 3: HashSet
    static int[] intersection(int[] a, int[] b) {
        Set<Integer> inA = new HashSet<>();
        for (int x : a) inA.add(x);
        Set<Integer> res = new HashSet<>();
        for (int y : b) if (inA.contains(y)) res.add(y);
        return res.stream().mapToInt(Integer::intValue).toArray();
    }

    static int[] sorted(int[] a) { int[] c = a.clone(); Arrays.sort(c); return c; }

    public static void main(String[] args) {
        check("[1,2,2,1] & [2,2]", new int[]{2}, sorted(intersection(new int[]{1, 2, 2, 1}, new int[]{2, 2})));
        check("[4,9,5] & [9,4,9,8,4]", new int[]{4, 9}, sorted(intersection(new int[]{4, 9, 5}, new int[]{9, 4, 9, 8, 4})));
        check("no overlap", new int[]{}, intersection(new int[]{1}, new int[]{2}));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, r.nextInt(8), 0, 9), b = randArray(r, r.nextInt(8), 0, 9);
            int[] want = intersectionBrute(a, b);
            same("sorted " + Arrays.toString(a) + Arrays.toString(b), want, intersectionSorted(a, b));
            same("set " + Arrays.toString(a) + Arrays.toString(b), want, sorted(intersection(a, b)));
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
