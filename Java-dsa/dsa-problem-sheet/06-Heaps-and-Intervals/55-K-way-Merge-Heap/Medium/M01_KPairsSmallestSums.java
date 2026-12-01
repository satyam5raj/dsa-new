/*
 * ============================================================================
 *  MEDIUM 01 : FIND K PAIRS WITH SMALLEST SUMS  (revisited)   LeetCode #373
 *  https://leetcode.com/problems/find-k-pairs-with-smallest-sums/
 *  Stage 6 · Pattern 55 · K-way Merge (heap)
 *  Run:  java M01_KPairsSmallestSums.java
 *  Full write-up: 03-Sorting-and-Searching/31-K-way-Merge/Medium/M02_KPairsSmallestSums.java
 * ============================================================================
 *
 *  WHY IT'S A K-WAY MERGE
 *    Row i = the sorted list nums1[i]+nums2[0], nums1[i]+nums2[1], ... — n1 sorted lists.
 *    Heap starts with the heads (i, 0) for the first min(k, n1) rows; popping (i, j) pushes
 *    its successor (i, j+1). k pops -> O(k log k), never building n1·n2 pairs.
 *      [1,7,11], [2,4,6], k 3 -> [[1,2],[1,4],[1,6]]
 *
 *  APPROACH 1 · ALL PAIRS + SORT                        Time O(n1 n2 log(n1 n2))
 *  APPROACH 2 · HEAP OF ROW HEADS (pattern)             Time O(k log k)  Space O(k)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Each nums1[i] defines a sorted row of sums. I seed the heap with the first column, then pop
 *     k times, each time pushing the next element of the popped row."
 * ============================================================================
 */

import java.util.*;

public class M01_KPairsSmallestSums {

    static List<Integer> sumsBrute(int[] a, int[] b, int k) {
        List<Integer> s = new ArrayList<>();
        for (int x : a) for (int y : b) s.add(x + y);
        Collections.sort(s);
        return s.subList(0, Math.min(k, s.size()));
    }

    static List<List<Integer>> kSmallestPairs(int[] nums1, int[] nums2, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> (nums1[x[0]] + nums2[x[1]]) - (nums1[y[0]] + nums2[y[1]]));
        for (int i = 0; i < Math.min(k, nums1.length); i++) pq.offer(new int[]{i, 0});
        List<List<Integer>> res = new ArrayList<>();
        while (res.size() < k && !pq.isEmpty()) {
            int[] p = pq.poll();
            res.add(List.of(nums1[p[0]], nums2[p[1]]));
            if (p[1] + 1 < nums2.length) pq.offer(new int[]{p[0], p[1] + 1});
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of(List.of(1, 2), List.of(1, 4), List.of(1, 6)), kSmallestPairs(new int[]{1, 7, 11}, new int[]{2, 4, 6}, 3));
        Random r = new Random(165);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(8), -10, 10), b = randArray(r, 1 + r.nextInt(8), -10, 10);
            Arrays.sort(a); Arrays.sort(b);
            int k = 1 + r.nextInt(a.length * b.length);
            List<Integer> got = new ArrayList<>();
            for (List<Integer> p : kSmallestPairs(a, b, k)) got.add(p.get(0) + p.get(1));
            same("sums", sumsBrute(a, b, k), got);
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
