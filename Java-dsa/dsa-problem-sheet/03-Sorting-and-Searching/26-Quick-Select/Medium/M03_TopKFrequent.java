/*
 * ============================================================================
 *  MEDIUM 03 : TOP K FREQUENT ELEMENTS                        LeetCode #347
 *  https://leetcode.com/problems/top-k-frequent-elements/
 *  Stage 3 · Pattern 26 · Quick Select
 *  Run:  java M03_TopKFrequent.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the k most frequent elements (answer is unique; any order). Better
 *    than O(n log n).
 *      [1,1,1,2,2,3], k=2 -> [1,2]
 *
 *  HOW TO THINK ABOUT IT
 *    Step 1: count frequencies (HashMap). Step 2: select the k distinct values with
 *    the highest counts — a selection problem over m distinct values:
 *
 *      counts: 1→3, 2→2, 3→1      top 2 by count -> {1, 2}
 *
 *    Options for step 2: sort (m log m), min-heap of size k (m log k), quickselect
 *    on counts (m expected), or bucket sort by count (n) — counts are at most n.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Count, then sort distinct values by count -> O(n + m log m).
 *    2. Min-heap of size k keyed by count -> O(n + m log k).
 *    3. Quickselect on the count array -> O(n + m) expected.
 *    4. Bucket sort: bucket[count] = values; walk from high counts -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — count + sort                Time O(n + m log m)  Space O(m)
 *  APPROACH 2 · COUNT + MIN-HEAP OF SIZE k                Time O(n + m log k)  Space O(m)
 *  APPROACH 3 · COUNT + QUICKSELECT                       Time O(n + m) expected
 *  APPROACH 4 · COUNT + BUCKETS BY FREQUENCY (best worst-case)  Time O(n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    We never need the full ranking, only the boundary between the top k and the
 *    rest; frequencies are bounded by n, so buckets even avoid comparisons.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:   "Count, then sort the distinct values by count descending and take k."
 *    Heap:   "Keep a min-heap of size k by count; anything smaller than the top is dropped."
 *    Select: "Quickselect the distinct values by count so the k largest counts land at the end."
 *    Bucket: "bucket[c] lists values that occur c times; walk c from n down and collect k values."
 *
 *  EDGE CASES   k == number of distinct values; one element.
 * ============================================================================
 */

import java.util.*;

public class M03_TopKFrequent {

    static Map<Integer, Integer> counts(int[] a) { Map<Integer, Integer> c = new HashMap<>(); for (int x : a) c.merge(x, 1, Integer::sum); return c; }

    static int[] topKSort(int[] a, int k) {
        Map<Integer, Integer> c = counts(a);
        return c.keySet().stream().sorted((x, y) -> c.get(y) - c.get(x)).limit(k).mapToInt(Integer::intValue).toArray();
    }

    static int[] topKHeap(int[] a, int k) {
        Map<Integer, Integer> c = counts(a);
        PriorityQueue<Integer> pq = new PriorityQueue<>(Comparator.comparingInt(c::get));
        for (int v : c.keySet()) { pq.offer(v); if (pq.size() > k) pq.poll(); }
        return pq.stream().mapToInt(Integer::intValue).toArray();
    }

    static final Random RND = new Random(8);
    static int[] topKSelect(int[] a, int k) {
        Map<Integer, Integer> c = counts(a);
        int[] vals = c.keySet().stream().mapToInt(Integer::intValue).toArray();
        int m = vals.length, target = m - k, lo = 0, hi = m - 1;
        while (lo < hi) {                                    // ascending by count; top k end up in [m-k, m)
            int pivot = c.get(vals[lo + RND.nextInt(hi - lo + 1)]);
            int lt = lo, i = lo, gt = hi;
            while (i <= gt) {
                int ci = c.get(vals[i]);
                if (ci < pivot) swap(vals, lt++, i++);
                else if (ci > pivot) swap(vals, i, gt--);
                else i++;
            }
            if (target < lt) hi = lt - 1; else if (target > gt) lo = gt + 1; else break;
        }
        return Arrays.copyOfRange(vals, m - k, m);
    }
    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    static int[] topKFrequent(int[] a, int k) {
        Map<Integer, Integer> c = counts(a);
        List<List<Integer>> bucket = new ArrayList<>();
        for (int i = 0; i <= a.length; i++) bucket.add(new ArrayList<>());
        for (var e : c.entrySet()) bucket.get(e.getValue()).add(e.getKey());
        int[] out = new int[k];
        int w = 0;
        for (int f = a.length; f >= 1 && w < k; f--) for (int v : bucket.get(f)) if (w < k) out[w++] = v;
        return out;
    }

    static int[] sorted(int[] x) { int[] c = x.clone(); Arrays.sort(c); return c; }

    public static void main(String[] args) {
        check("[1,1,1,2,2,3] k=2", new int[]{1, 2}, sorted(topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2)));
        check("[1] k=1", new int[]{1}, topKFrequent(new int[]{1}, 1));
        Random r = new Random(9);
        int tested = 0;
        while (tested < 400) {
            int[] a = randArray(r, 1 + r.nextInt(15), 0, 6);
            Map<Integer, Integer> c = counts(a);
            int k = 1 + r.nextInt(c.size());
            List<Integer> fs = new ArrayList<>(c.values());
            fs.sort(Collections.reverseOrder());
            if (k < fs.size() && fs.get(k - 1).equals(fs.get(k))) continue;   // LC guarantees a unique answer
            tested++;
            int[] want = sorted(topKSort(a, k));
            same("heap", want, sorted(topKHeap(a, k)));
            same("select", want, sorted(topKSelect(a, k)));
            same("bucket " + Arrays.toString(a) + " k=" + k, want, sorted(topKFrequent(a, k)));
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
