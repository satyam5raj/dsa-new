/*
 * ============================================================================
 *  MEDIUM 01 : TOP K FREQUENT ELEMENTS  (revisited as a heap)    LeetCode #347
 *  https://leetcode.com/problems/top-k-frequent-elements/
 *  Stage 6 · Pattern 53 · Top K Elements
 *  Run:  java M01_TopKFrequent.java
 *  Full write-up (sort, heap, bucket sort, quickselect):
 *    03-Sorting-and-Searching/26-Quick-Select/Medium/M03_TopKFrequent.java
 * ============================================================================
 *
 *  WHY IT'S A TOP-K PROBLEM
 *    Count with a HashMap, then "k largest counts" = min heap of size k keyed by count.
 *    O(n + u log k) for u distinct values. Bucket sort by count gives O(n) (full write-up).
 *
 *  APPROACH 1 · COUNT + SORT ENTRIES                     Time O(n + u log u)
 *  APPROACH 2 · COUNT + SIZE-k MIN HEAP                  Time O(n + u log k)  Space O(u + k)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Count frequencies, then push each distinct value into a min-heap ordered by count, popping
 *     whenever it holds more than k. The heap ends with the k most frequent."
 * ============================================================================
 */

import java.util.*;

public class M01_TopKFrequent {

    static Set<Integer> viaSort(int[] nums, int k) {
        Map<Integer, Integer> c = new HashMap<>();
        for (int x : nums) c.merge(x, 1, Integer::sum);
        List<Integer> keys = new ArrayList<>(c.keySet());
        keys.sort((a, b) -> c.get(b) - c.get(a));
        return new HashSet<>(keys.subList(0, k));
    }

    static int[] topKFrequent(int[] nums, int k) {
        Map<Integer, Integer> c = new HashMap<>();
        for (int x : nums) c.merge(x, 1, Integer::sum);
        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> c.get(a) - c.get(b));
        for (int key : c.keySet()) { pq.offer(key); if (pq.size() > k) pq.poll(); }
        int[] res = new int[k];
        for (int i = k - 1; i >= 0; i--) res[i] = pq.poll();
        return res;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{1, 2}, topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2));
        check("example 2", new int[]{1}, topKFrequent(new int[]{1}, 1));
        Random r = new Random(150);
        for (int t = 0; t < 300; t++) {
            // build counts with a unique top-k so the answer is well defined
            List<Integer> a = new ArrayList<>();
            int u = 1 + r.nextInt(8);
            for (int v = 0; v < u; v++) for (int c = 0; c <= v; c++) a.add(v * 7 - 20);   // value v appears v+1 times
            Collections.shuffle(a, r);
            int[] nums = a.stream().mapToInt(Integer::intValue).toArray();
            int k = 1 + r.nextInt(u);
            Set<Integer> got = new HashSet<>(); for (int x : topKFrequent(nums, k)) got.add(x);
            same("random", viaSort(nums, k), got);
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
