/*
 * ============================================================================
 *  HARD 03 : FIND K-TH SMALLEST PAIR DISTANCE                 LeetCode #719
 *  https://leetcode.com/problems/find-k-th-smallest-pair-distance/
 *  Stage 2 · Pattern 21 · Binary Search on Answer
 *  Run:  java H03_KthSmallestPairDistance.java
 * ============================================================================
 *
 *  PROBLEM
 *    distance(i, j) = |nums[i] - nums[j]| for i < j. Return the k-th smallest
 *    distance among all n(n-1)/2 pairs.
 *      [1,3,1], k=1 -> 0      [1,6,1], k=3 -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Same trick as LC 668: binary search the distance D and COUNT pairs with
 *    distance <= D. After sorting, count with two pointers: for each right end r,
 *    move l forward while a[r] - a[l] > D; then r - l pairs end at r.
 *
 *      sorted [1 1 6], D = 0: (1,1) -> 1 pair       D = 4: still 1     D = 5: 3 pairs
 *      k = 3 -> smallest D with count >= 3 is 5
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: compute all distances, sort -> O(n^2 log n), O(n^2) memory.
 *    2. Counting sort on distances (values <= 10^6) -> O(n^2 + max).
 *    3. Sort + binary search D + two-pointer count -> O(n log n + n log max).
 *
 *  APPROACH 1 · BRUTE FORCE — all distances, sort          Time O(n^2 log n)  Space O(n^2)
 *  APPROACH 2 · BUCKET COUNT OF DISTANCES                  Time O(n^2 + max)  Space O(max)
 *  APPROACH 3 · BINARY SEARCH + TWO POINTERS (best)        Time O(n log n + n log max)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    n = 10^4 means 5·10^7 pairs: listing them is too much. Counting pairs <= D takes
 *    one linear sweep on the sorted array.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "List all n(n−1)/2 distances and sort them."
 *    Bucket:"Distances are bounded, so count them in buckets and walk until k."
 *    Binary:"After sorting, the number of pairs with distance <= D can be counted with a
 *            sliding window in O(n). That count grows with D, so I binary search the
 *            smallest D with count >= k, between 0 and max − min."
 *
 *  EDGE CASES   duplicates (distance 0); k = 1; k = n(n-1)/2.
 * ============================================================================
 */

import java.util.*;

public class H03_KthSmallestPairDistance {

    static int smallestBrute(int[] a, int k) {
        List<Integer> d = new ArrayList<>();
        for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) d.add(Math.abs(a[i] - a[j]));
        Collections.sort(d);
        return d.get(k - 1);
    }

    static int smallestBucket(int[] a, int k) {
        int max = Arrays.stream(a).max().getAsInt() - Arrays.stream(a).min().getAsInt();
        int[] cnt = new int[max + 1];
        for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) cnt[Math.abs(a[i] - a[j])]++;
        for (int d = 0; d <= max; d++) if ((k -= cnt[d]) <= 0) return d;
        return max;
    }

    static int smallestDistancePair(int[] nums, int k) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int lo = 0, hi = a[a.length - 1] - a[0];
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            long count = 0;
            for (int l = 0, r = 0; r < a.length; r++) {
                while (a[r] - a[l] > mid) l++;              // window [l, r] has all distances <= mid
                count += r - l;                             // pairs (l..r-1, r)
            }
            if (count >= k) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        check("[1,3,1] k=1", 0, smallestDistancePair(new int[]{1, 3, 1}, 1));
        check("[1,1,1] k=2", 0, smallestDistancePair(new int[]{1, 1, 1}, 2));
        check("[1,6,1] k=3", 5, smallestDistancePair(new int[]{1, 6, 1}, 3));
        Random r = new Random(10);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 2 + r.nextInt(9), 0, 20);
            int k = 1 + r.nextInt(a.length * (a.length - 1) / 2);
            int want = smallestBrute(a, k);
            same("bucket", want, smallestBucket(a, k));
            same("binary " + Arrays.toString(a) + " k=" + k, want, smallestDistancePair(a, k));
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
