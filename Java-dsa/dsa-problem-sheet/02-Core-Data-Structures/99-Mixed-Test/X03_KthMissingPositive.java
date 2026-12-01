/*
 * ============================================================================
 *  MIXED 03 : KTH MISSING POSITIVE NUMBER                     LeetCode #1539
 *  https://leetcode.com/problems/kth-missing-positive-number/
 *  Stage 2 · Mixed Test   ->  PATTERN: Binary Search (on a derived monotone value)
 *  Run:  java X03_KthMissingPositive.java
 * ============================================================================
 *
 *  PROBLEM
 *    arr is strictly increasing positive integers. Return the k-th positive integer
 *    that is missing from arr.
 *      [2,3,4,7,11], k=5 -> 9   (missing 1,5,6,8,9,...)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Sorted array + "k-th something". How many numbers are missing before arr[i]?
 *        missing(i) = arr[i] - (i + 1)
 *    It never decreases -> binary search for the first i with missing(i) >= k.
 *
 *  HOW TO THINK ABOUT IT
 *      arr       2  3  4  7  11
 *      missing   1  1  1  3   6         k = 5 -> first index with missing >= 5 is 4
 *      answer = k + (number of array elements before that index) = 5 + 4 = 9
 *
 *  APPROACH 1 · BRUTE FORCE — count up from 1             Time O(n + k)      Space O(1)
 *  APPROACH 2 · LINEAR SCAN OF ARRAY GAPS                 Time O(n)          Space O(1)
 *  APPROACH 3 · BINARY SEARCH ON missing(i) (best)        Time O(log n)      Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Walk 1, 2, 3 … skipping numbers in arr until I've skipped past k missing ones."
 *    Linear: "Each array element ≤ the current answer pushes the answer up by one: start with
 *             k and add 1 for each arr[i] <= answer."
 *    Binary: "missing(i) = arr[i] − i − 1 is non-decreasing. Find the first index lo with
 *             missing >= k; the answer is k + lo. O(log n)."
 *
 *  EDGE CASES   answer before arr[0]; answer after the last element.
 * ============================================================================
 */

import java.util.*;

public class X03_KthMissingPositive {

    static int kthBrute(int[] arr, int k) {
        Set<Integer> s = new HashSet<>();
        for (int x : arr) s.add(x);
        for (int v = 1; ; v++) if (!s.contains(v) && --k == 0) return v;
    }

    static int kthLinear(int[] arr, int k) {
        int ans = k;
        for (int x : arr) if (x <= ans) ans++; else break;
        return ans;
    }

    static int findKthPositive(int[] arr, int k) {
        int lo = 0, hi = arr.length;                         // first index with missing(i) >= k
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (arr[mid] - mid - 1 >= k) hi = mid; else lo = mid + 1;
        }
        return k + lo;
    }

    public static void main(String[] args) {
        check("[2,3,4,7,11] k=5", 9, findKthPositive(new int[]{2, 3, 4, 7, 11}, 5));
        check("[1,2,3,4] k=2", 6, findKthPositive(new int[]{1, 2, 3, 4}, 2));
        check("before the array", 1, findKthPositive(new int[]{5, 6}, 1));
        Random r = new Random(3);
        for (int t = 0; t < 500; t++) {
            int[] arr = new TreeSet<>(Arrays.stream(randArray(r, 1 + r.nextInt(8), 1, 20)).boxed().toList()).stream().mapToInt(Integer::intValue).toArray();
            int k = 1 + r.nextInt(15);
            int want = kthBrute(arr, k);
            same("linear", want, kthLinear(arr, k));
            same("binary " + Arrays.toString(arr) + " k=" + k, want, findKthPositive(arr, k));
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
