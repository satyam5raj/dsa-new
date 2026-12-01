/*
 * ============================================================================
 *  MEDIUM 01 : KTH LARGEST ELEMENT IN AN ARRAY                LeetCode #215
 *  https://leetcode.com/problems/kth-largest-element-in-an-array/
 *  Stage 3 · Pattern 26 · Quick Select
 *  Run:  java M01_KthLargestElement.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the k-th largest element (in sorted order, not distinct). Can you do it
 *    without sorting?
 *      [3,2,1,5,6,4], k=2 -> 5       [3,2,3,1,2,4,5,5,6], k=4 -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    k-th largest = element at index n-k in ascending order.
 *    Quick select: partition around a random pivot; the pivot's final index tells
 *    which side holds index n-k; continue only there.
 *
 *      [3 2 1 5 6 4], target index 4
 *      pivot 3 -> [2 1 | 3 | 5 6 4]  pivot at 2 < 4 -> right part [5 6 4]
 *      pivot 5 -> [4 | 5 | 6]         pivot at 4 == 4 -> answer 5
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Sort -> O(n log n).
 *    2. Min-heap of size k: the top is the k-th largest -> O(n log k), great for streams.
 *    3. Quickselect with random pivot (3-way to survive duplicates) -> O(n) expected.
 *    (Counting sort over the value range is also O(n + range) here: values are bounded.)
 *
 *  APPROACH 1 · BRUTE FORCE — sort                        Time O(n log n)     Space O(1)*
 *  APPROACH 2 · MIN-HEAP OF SIZE k                        Time O(n log k)     Space O(k)
 *  APPROACH 3 · QUICKSELECT, RANDOM + 3-WAY (best)        Time O(n) expected  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Sorting orders all n elements; quickselect only resolves the one position we
 *    need and throws away the other side each round: n + n/2 + n/4 ... ≈ 2n.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "Sort and take index n − k."
 *    Heap:  "Keep a min-heap of the k largest seen; pop when it exceeds k. Its top is the
 *            answer: O(n log k), works on a stream."
 *    Select:"Partition around a random pivot into <, =, >. If n − k falls in the '=' band,
 *            that's the answer; otherwise continue in the side containing it. Expected O(n),
 *            O(1) space; 3-way partitioning keeps all-equal inputs fast."
 *
 *  EDGE CASES   k = 1 (max); k = n (min); many duplicates.
 * ============================================================================
 */

import java.util.*;

public class M01_KthLargestElement {

    static int kthSort(int[] nums, int k) { int[] a = nums.clone(); Arrays.sort(a); return a[a.length - k]; }

    static int kthHeap(int[] nums, int k) {
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int x : nums) { pq.offer(x); if (pq.size() > k) pq.poll(); }
        return pq.peek();
    }

    static final Random RND = new Random(4);

    static int findKthLargest(int[] nums, int k) {
        int[] a = nums.clone();
        int target = a.length - k, lo = 0, hi = a.length - 1;
        while (true) {
            int pivot = a[lo + RND.nextInt(hi - lo + 1)];
            int lt = lo, i = lo, gt = hi;                    // [lo,lt) <  [lt,gt] ==  (gt,hi] >
            while (i <= gt) {
                if (a[i] < pivot) swap(a, lt++, i++);
                else if (a[i] > pivot) swap(a, i, gt--);
                else i++;
            }
            if (target < lt) hi = lt - 1;
            else if (target > gt) lo = gt + 1;
            else return pivot;
        }
    }
    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    public static void main(String[] args) {
        check("[3,2,1,5,6,4] k=2", 5, findKthLargest(new int[]{3, 2, 1, 5, 6, 4}, 2));
        check("[3,2,3,1,2,4,5,5,6] k=4", 4, findKthLargest(new int[]{3, 2, 3, 1, 2, 4, 5, 5, 6}, 4));
        int[] same = new int[100000];
        Arrays.fill(same, 1);
        check("100,000 equal values", 1, findKthLargest(same, 50000));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(15), -10, 10);
            int k = 1 + r.nextInt(a.length);
            int want = kthSort(a, k);
            same("heap", want, kthHeap(a, k));
            same("select " + Arrays.toString(a) + " k=" + k, want, findKthLargest(a, k));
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
