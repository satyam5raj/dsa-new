/*
 * ============================================================================
 *  EASY 02 : FIND SUBSEQUENCE OF LENGTH K WITH THE LARGEST SUM   LeetCode #2099
 *  https://leetcode.com/problems/find-subsequence-of-length-k-with-the-largest-sum/
 *  Stage 3 · Pattern 26 · Quick Select
 *  Run:  java E02_LargestSumSubsequenceK.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return any subsequence of length k with the largest sum (elements keep their
 *    original ORDER).   [2,1,3,3], k=2 -> [3,3]      [-1,-2,3,4], k=3 -> [-1,3,4]
 *
 *  HOW TO THINK ABOUT IT
 *    The largest sum uses the k largest values. Two sub-problems:
 *      1. WHICH elements: the k largest (selection).
 *      2. In what ORDER: original index order.
 *    Careful with duplicates of the k-th largest value: take exactly as many copies
 *    as needed.
 *
 *      [-1 -2 3 4], k=3: the 3rd largest is -1 -> keep values > -1 (3, 4) and one -1
 *      scan in order: -1 ✓, -2 ✗, 3 ✓, 4 ✓  -> [-1, 3, 4]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: sort (value, index) pairs by value desc, take k, sort by index -> O(n log n).
 *    2. Min-heap of size k over (value, index), then sort the k by index -> O(n log k).
 *    3. Quickselect the k-th largest value (threshold), count how many copies of it are
 *       needed, then one ordered scan -> O(n) expected.
 *
 *  APPROACH 1 · BRUTE FORCE — sort pairs twice            Time O(n log n)  Space O(n)
 *  APPROACH 2 · MIN-HEAP OF SIZE k                        Time O(n log k)  Space O(k)
 *  APPROACH 3 · QUICKSELECT THRESHOLD + SCAN (best)       Time O(n) expected  Space O(n) copy
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Only the k-th largest value matters to decide membership; everything else is a
 *    comparison with that threshold during one scan.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort: "Sort indexes by value, keep the top k, then sort those indexes to restore order."
 *    Heap: "A min-heap of size k keeps the k largest; then order them by index."
 *    Select:"Quickselect the k-th largest value t. Elements > t are all in; I need
 *            k − (count > t) copies of t. Then one left-to-right scan builds the answer."
 *
 *  EDGE CASES   duplicates equal to the threshold; k = n; negatives.
 * ============================================================================
 */

import java.util.*;

public class E02_LargestSumSubsequenceK {

    static int[] maxSubsequenceSort(int[] a, int k) {
        Integer[] idx = new Integer[a.length];
        for (int i = 0; i < a.length; i++) idx[i] = i;
        Arrays.sort(idx, (x, y) -> a[y] - a[x]);
        Integer[] top = Arrays.copyOf(idx, k);
        Arrays.sort(top);
        int[] out = new int[k];
        for (int i = 0; i < k; i++) out[i] = a[top[i]];
        return out;
    }

    static int[] maxSubsequenceHeap(int[] a, int k) {
        PriorityQueue<Integer> pq = new PriorityQueue<>((x, y) -> a[x] != a[y] ? a[x] - a[y] : y - x);   // indexes, min value on top
        for (int i = 0; i < a.length; i++) { pq.offer(i); if (pq.size() > k) pq.poll(); }
        int[] top = pq.stream().mapToInt(Integer::intValue).sorted().toArray();
        int[] out = new int[k];
        for (int i = 0; i < k; i++) out[i] = a[top[i]];
        return out;
    }

    static final Random RND = new Random(2);
    static int kthLargest(int[] arr, int k) {               // quickselect on a copy
        int[] a = arr.clone();
        int target = a.length - k, lo = 0, hi = a.length - 1;
        while (true) {
            int pivot = a[lo + RND.nextInt(hi - lo + 1)], lt = lo, i = lo, gt = hi;
            while (i <= gt) {
                if (a[i] < pivot) { int t = a[lt]; a[lt++] = a[i]; a[i++] = t; }
                else if (a[i] > pivot) { int t = a[gt]; a[gt--] = a[i]; a[i] = t; }
                else i++;
            }
            if (target < lt) hi = lt - 1; else if (target > gt) lo = gt + 1; else return pivot;
        }
    }

    static int[] maxSubsequence(int[] a, int k) {
        int t = kthLargest(a, k), greater = 0;
        for (int x : a) if (x > t) greater++;
        int needEqual = k - greater;                       // copies of the threshold to take
        int[] out = new int[k];
        int w = 0;
        for (int x : a)
            if (x > t || (x == t && needEqual-- > 0)) out[w++] = x;
        return out;
    }

    public static void main(String[] args) {
        check("[2,1,3,3] k=2", new int[]{3, 3}, maxSubsequence(new int[]{2, 1, 3, 3}, 2));
        check("[-1,-2,3,4] k=3", new int[]{-1, 3, 4}, maxSubsequence(new int[]{-1, -2, 3, 4}, 3));
        check("[3,4,3,3] k=2 sum", 7, Arrays.stream(maxSubsequence(new int[]{3, 4, 3, 3}, 2)).sum());
        Random r = new Random(3);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -5, 5);
            int k = 1 + r.nextInt(a.length);
            int want = Arrays.stream(maxSubsequenceSort(a, k)).sum();   // several answers may exist
            int[] h = maxSubsequenceHeap(a, k), q = maxSubsequence(a, k);
            same("heap sum", want, Arrays.stream(h).sum());
            same("select sum " + Arrays.toString(a) + " k=" + k, want, Arrays.stream(q).sum());
            same("select is a subsequence", true, isSubsequence(q, a));
        }
        summary();
    }
    static boolean isSubsequence(int[] s, int[] a) { int i = 0; for (int x : a) if (i < s.length && s[i] == x) i++; return i == s.length; }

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
