/*
 * ============================================================================
 *  EASY 02 : FIND SUBSEQUENCE OF LENGTH K WITH THE LARGEST SUM  (revisited)  #2099
 *  https://leetcode.com/problems/find-subsequence-of-length-k-with-the-largest-sum/
 *  Stage 6 · Pattern 53 · Top K Elements
 *  Run:  java E02_LargestSumSubsequenceK.java
 *  Full write-up (sort, quickselect):
 *    03-Sorting-and-Searching/26-Quick-Select/Easy/E02_LargestSumSubsequenceK.java
 * ============================================================================
 *
 *  WHY IT'S A TOP-K PROBLEM
 *    The largest sum of k elements = the k LARGEST values. They must come back in their
 *    original ORDER, so keep (value, index) pairs: a min heap of size k on value, then sort
 *    the k survivors by index.
 *      [2,1,3,3], k 2 -> keep (3,2),(3,3) -> by index -> [3,3]
 *
 *  APPROACH 1 · SORT PAIRS BY VALUE, TAKE k, SORT BY INDEX   Time O(n log n)
 *  APPROACH 2 · SIZE-k MIN HEAP OF (value, index)            Time O(n log k + k log k)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "A min-heap of size k keeps the k largest values with their indices; then I sort those k by
 *     index to restore the original order."
 * ============================================================================
 */

import java.util.*;

public class E02_LargestSumSubsequenceK {

    static int[] viaSort(int[] nums, int k) {
        Integer[] idx = new Integer[nums.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> nums[b] - nums[a]);
        Integer[] top = Arrays.copyOf(idx, k);
        Arrays.sort(top);
        int[] res = new int[k];
        for (int i = 0; i < k; i++) res[i] = nums[top[i]];
        return res;
    }

    static int[] maxSubsequence(int[] nums, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        for (int i = 0; i < nums.length; i++) { pq.offer(new int[]{nums[i], i}); if (pq.size() > k) pq.poll(); }
        List<int[]> keep = new ArrayList<>(pq);
        keep.sort((a, b) -> a[1] - b[1]);
        int[] res = new int[k];
        for (int i = 0; i < k; i++) res[i] = keep.get(i)[0];
        return res;
    }

    static long sum(int[] a) { long s = 0; for (int x : a) s += x; return s; }

    public static void main(String[] args) {
        check("example 1", new int[]{3, 3}, maxSubsequence(new int[]{2, 1, 3, 3}, 2));
        check("example 2", new int[]{-1, 3, 4}, maxSubsequence(new int[]{-1, -2, 3, 4}, 3));
        Random r = new Random(149);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(20), -10, 10);
            int k = 1 + r.nextInt(a.length);
            int[] got = maxSubsequence(a, k);
            same("same sum", sum(viaSort(a, k)), sum(got));
            int j = 0; for (int x : a) if (j < k && x == got[j]) j++;
            same("is a subsequence", k, j);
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
