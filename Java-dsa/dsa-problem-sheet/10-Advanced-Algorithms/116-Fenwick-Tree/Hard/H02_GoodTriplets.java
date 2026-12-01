/*
 * ============================================================================
 *  HARD 02 : COUNT GOOD TRIPLETS IN AN ARRAY                  LeetCode #2179
 *  https://leetcode.com/problems/count-good-triplets-in-an-array/
 *  Stage 10 · Pattern 116 · Fenwick Tree
 *  Run:  java H02_GoodTriplets.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums1, nums2 are permutations of 0..n−1 (n <= 10^5). Count value triples (x, y, z) that appear in the
 *    same increasing positional order in BOTH arrays.
 *      [2,0,1,3],[0,1,2,3] -> 1 ((0,1,3))        [4,0,1,3,2],[4,1,0,2,3] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Map each value to its position in nums2: walking nums1 in order, the sequence pos2[nums1[i]] must be
 *    increasing for a good triplet. So: count increasing triplets in the array A[i] = pos2[nums1[i]].
 *    Fix the MIDDLE j: left[j] = #i < j with A[i] < A[j] (Fenwick, left to right);
 *    right[j] = #k > j with A[k] > A[j] = (n − 1 − A[j]) − (A[j] − left[j])  (values above A[j] not on the left).
 *    Sum left[j] · right[j].
 *
 *  APPROACH 1 · ALL TRIPLES                              Time O(n^3)
 *  APPROACH 2 · MAP TO ONE ARRAY + FENWICK MIDDLE COUNT (best)   Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Relabel by positions in the second array; then I need increasing triplets in one permutation. For each
 *     middle element, a Fenwick tree tells me how many smaller values came before it, and since it's a
 *     permutation I can derive how many larger values come after."
 *
 *  EDGE CASES   n < 3 -> 0; result up to ~1.6·10^14 -> long.
 * ============================================================================
 */

import java.util.*;

public class H02_GoodTriplets {

    static long brute(int[] a, int[] b) {
        int n = a.length; int[] p1 = new int[n], p2 = new int[n]; for (int i = 0; i < n; i++) { p1[a[i]] = i; p2[b[i]] = i; }
        long c = 0;
        for (int x = 0; x < n; x++) for (int y = 0; y < n; y++) for (int z = 0; z < n; z++)
            if (p1[x] < p1[y] && p1[y] < p1[z] && p2[x] < p2[y] && p2[y] < p2[z]) c++;
        return c;
    }

    static long goodTriplets(int[] nums1, int[] nums2) {
        int n = nums1.length; int[] pos2 = new int[n]; for (int i = 0; i < n; i++) pos2[nums2[i]] = i;
        int[] bit = new int[n + 1]; long total = 0;
        for (int j = 0; j < n; j++) {
            int v = pos2[nums1[j]], left = 0;
            for (int k = v; k > 0; k -= k & -k) left += bit[k];              // values < v seen (1-indexed v+1, query v)
            long right = (long) (n - 1 - v) - (j - left);                      // larger values not yet seen
            total += left * right;
            for (int k = v + 1; k <= n; k += k & -k) bit[k]++;
        }
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 1L, goodTriplets(new int[]{2, 0, 1, 3}, new int[]{0, 1, 2, 3}));
        check("example 2", 4L, goodTriplets(new int[]{4, 0, 1, 3, 2}, new int[]{4, 1, 0, 2, 3}));
        Random r = new Random(614);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(9); List<Integer> l1 = new ArrayList<>(), l2 = new ArrayList<>(); for (int i = 0; i < n; i++) { l1.add(i); l2.add(i); } Collections.shuffle(l1, r); Collections.shuffle(l2, r);
            int[] a = l1.stream().mapToInt(Integer::intValue).toArray(), b = l2.stream().mapToInt(Integer::intValue).toArray();
            same("random", brute(a, b), goodTriplets(a, b));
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
