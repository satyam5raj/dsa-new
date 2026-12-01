/*
 * ============================================================================
 *  HARD 01 : K-TH SMALLEST PRIME FRACTION                     LeetCode #786
 *  https://leetcode.com/problems/k-th-smallest-prime-fraction/
 *  Stage 6 · Pattern 55 · K-way Merge (heap)
 *  Run:  java H01_KthSmallestPrimeFraction.java
 * ============================================================================
 *
 *  PROBLEM
 *    arr sorted, starts with 1, others prime. Among fractions arr[i]/arr[j] (i < j), return
 *    the k-th smallest as [arr[i], arr[j]].
 *      [1,2,3,5], k 3 -> [2,5]   (1/5, 1/3, 2/5, 1/2, 3/5, 2/3)
 *
 *  HOW TO THINK ABOUT IT
 *    For a fixed DENOMINATOR arr[j], fractions arr[0]/arr[j] < arr[1]/arr[j] < ... are sorted
 *    -> n sorted lists. Heap of heads (0, j) for every j; pop k times; popping (i, j) pushes
 *    (i+1, j) if i+1 < j. O(k log n). Compare a/b < c/d as a·d < c·b (no doubles).
 *
 *    Binary search on the VALUE x in (0, 1): count fractions <= x with two pointers (for each
 *    numerator i, the first j with arr[i]/arr[j] <= x only moves right as i grows), tracking
 *    the largest fraction <= x. When count == k, that largest fraction is the answer.
 *    O(n log W).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Generate all n²/2 fractions, sort -> O(n² log n).
 *    2. Heap over n sorted lists -> O(k log n).
 *    3. Binary search on value + two-pointer counting -> O(n log W).
 *
 *  APPROACH 1 · ALL FRACTIONS + SORT                     Time O(n² log n)  Space O(n²)
 *  APPROACH 2 · HEAP OF PER-DENOMINATOR HEADS            Time O(k log n)   Space O(n)
 *  APPROACH 3 · VALUE BINARY SEARCH + COUNT (best)       Time O(n log W)   Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort: "List every fraction, sort with cross-multiplication, index k − 1."
 *    Heap: "Each denominator gives a sorted list of fractions; merge them with a heap of heads and
 *           stop at the k-th pop."
 *    BS:   "Guess x; count fractions ≤ x with two pointers while remembering the largest one. Too few
 *           → raise x; too many → lower x; exactly k → that largest fraction is the answer."
 *
 *  EDGE CASES   k = 1 (1 / largest); k = total count (largest fraction).
 * ============================================================================
 */

import java.util.*;

public class H01_KthSmallestPrimeFraction {

    static int[] viaSort(int[] arr, int k) {
        List<int[]> f = new ArrayList<>();
        for (int i = 0; i < arr.length; i++) for (int j = i + 1; j < arr.length; j++) f.add(new int[]{arr[i], arr[j]});
        f.sort((a, b) -> Long.compare((long) a[0] * b[1], (long) b[0] * a[1]));
        return f.get(k - 1);
    }

    static int[] viaHeap(int[] arr, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Long.compare((long) arr[a[0]] * arr[b[1]], (long) arr[b[0]] * arr[a[1]]));
        for (int j = 1; j < arr.length; j++) pq.offer(new int[]{0, j});
        int[] top = null;
        for (int c = 0; c < k; c++) {
            top = pq.poll();
            if (top[0] + 1 < top[1]) pq.offer(new int[]{top[0] + 1, top[1]});
        }
        return new int[]{arr[top[0]], arr[top[1]]};
    }

    static int[] kthSmallestPrimeFraction(int[] arr, int k) {
        int n = arr.length;
        double lo = 0, hi = 1;
        while (true) {
            double mid = (lo + hi) / 2;
            int count = 0, p = 0, q = 1;                            // best fraction <= mid is p/q
            for (int i = 0, j = 1; i < n - 1; i++) {
                while (j < n && arr[i] > mid * arr[j]) j++;         // first j with arr[i]/arr[j] <= mid
                if (j == n) break;
                count += n - j;
                if ((long) arr[i] * q > (long) p * arr[j]) { p = arr[i]; q = arr[j]; }
            }
            if (count == k) return new int[]{p, q};
            if (count < k) lo = mid; else hi = mid;
        }
    }

    public static void main(String[] args) {
        check("example 1", new int[]{2, 5}, kthSmallestPrimeFraction(new int[]{1, 2, 3, 5}, 3));
        check("example 2", new int[]{1, 7}, kthSmallestPrimeFraction(new int[]{1, 7}, 1));
        int[] primes = {2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47};
        Random r = new Random(167);
        for (int t = 0; t < 300; t++) {
            TreeSet<Integer> s = new TreeSet<>(List.of(1));
            int m = 1 + r.nextInt(10);
            while (s.size() < m + 1) s.add(primes[r.nextInt(primes.length)]);
            int[] arr = s.stream().mapToInt(Integer::intValue).toArray();
            int total = arr.length * (arr.length - 1) / 2, k = 1 + r.nextInt(total);
            int[] want = viaSort(arr, k);
            same("heap", want, viaHeap(arr, k));
            same("binary search", want, kthSmallestPrimeFraction(arr, k));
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
