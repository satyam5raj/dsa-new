/*
 * ============================================================================
 *  MEDIUM 02 : FIND K PAIRS WITH SMALLEST SUMS                LeetCode #373
 *  https://leetcode.com/problems/find-k-pairs-with-smallest-sums/
 *  Stage 3 · Pattern 31 · K-way Merge
 *  Run:  java M02_KPairsSmallestSums.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums1, nums2 sorted ascending. Return the k pairs (u, v) with the smallest sums.
 *      [1,7,11], [2,4,6], k=3 -> [[1,2],[1,4],[1,6]]
 *
 *  HOW TO THINK ABOUT IT
 *    Picture the sums as a grid: row i = nums1[i] + every nums2[j]. Each ROW is
 *    sorted (nums2 is sorted), so it's a k-way merge of sorted rows:
 *
 *               2   4   6
 *          1 [  3   5   7 ]     heap starts with the first column: (1,2) (7,2) (11,2)
 *          7 [  9  11  13 ]     pop (1,2) -> push its right neighbour (1,4)
 *         11 [ 13  15  17 ]     pop (1,4) -> push (1,6)  pop (1,6) -> done (k = 3)
 *
 *    Only the first min(k, n1) rows can ever matter, and we stop after k pops.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all n1·n2 pairs, sort by sum, take k -> O(n1·n2 log(n1·n2)).
 *    2. Max-heap of size k over all pairs -> O(n1·n2 log k): still touches every pair.
 *    3. K-way merge: min-heap seeded with (i, 0) for i < k; pop, push (i, j+1)
 *       -> O(k log k).
 *
 *  APPROACH 1 · BRUTE FORCE — all pairs + sort            Time O(n1·n2 log(n1·n2))
 *  APPROACH 2 · MAX-HEAP OF SIZE k OVER ALL PAIRS         Time O(n1·n2 log k)
 *  APPROACH 3 · K-WAY MERGE OF ROWS (best)                Time O(k log k)  Space O(k)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The next smallest pair is always the head of some row, so only k + (number of
 *    rows) candidates ever enter the heap, independent of n1·n2.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Generate every pair and sort: n1·n2 pairs, up to 10^10."
 *    Merge: "Each nums1[i] defines a sorted row of sums with nums2. I put the first element
 *            of the first k rows in a min-heap; each pop outputs a pair and pushes the next
 *            element of that row. After k pops I'm done: O(k log k)."
 *
 *  EDGE CASES   k larger than n1·n2; duplicates; negatives.
 * ============================================================================
 */

import java.util.*;

public class M02_KPairsSmallestSums {

    static List<List<Integer>> kSmallestBrute(int[] a, int[] b, int k) {
        List<int[]> all = new ArrayList<>();
        for (int x : a) for (int y : b) all.add(new int[]{x, y});
        all.sort(Comparator.comparingInt(p -> p[0] + p[1]));
        List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i < Math.min(k, all.size()); i++) out.add(List.of(all.get(i)[0], all.get(i)[1]));
        return out;
    }

    static List<List<Integer>> kSmallestPairs(int[] a, int[] b, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(p -> a[p[0]] + b[p[1]]));   // {i, j}
        for (int i = 0; i < Math.min(k, a.length); i++) pq.offer(new int[]{i, 0});
        List<List<Integer>> out = new ArrayList<>();
        while (!pq.isEmpty() && out.size() < k) {
            int[] p = pq.poll();
            out.add(List.of(a[p[0]], b[p[1]]));
            if (p[1] + 1 < b.length) pq.offer(new int[]{p[0], p[1] + 1});   // next in the same row
        }
        return out;
    }

    static List<Integer> sums(List<List<Integer>> pairs) { List<Integer> s = new ArrayList<>(); for (List<Integer> p : pairs) s.add(p.get(0) + p.get(1)); return s; }

    public static void main(String[] args) {
        check("example 1", List.of(List.of(1, 2), List.of(1, 4), List.of(1, 6)), kSmallestPairs(new int[]{1, 7, 11}, new int[]{2, 4, 6}, 3));
        check("example 2 sums", List.of(2, 2), sums(kSmallestPairs(new int[]{1, 1, 2}, new int[]{1, 2, 3}, 2)));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(6), -5, 5), b = randArray(r, 1 + r.nextInt(6), -5, 5);
            Arrays.sort(a); Arrays.sort(b);
            int k = 1 + r.nextInt(a.length * b.length + 2);
            same("sums " + Arrays.toString(a) + Arrays.toString(b) + " k=" + k, sums(kSmallestBrute(a, b, k)), sums(kSmallestPairs(a, b, k)));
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
