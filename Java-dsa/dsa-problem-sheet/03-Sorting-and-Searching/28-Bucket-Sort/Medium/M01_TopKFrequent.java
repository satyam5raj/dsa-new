/*
 * ============================================================================
 *  MEDIUM 01 : TOP K FREQUENT ELEMENTS  (bucket view)         LeetCode #347
 *  https://leetcode.com/problems/top-k-frequent-elements/
 *  Stage 3 · Pattern 28 · Bucket Sort
 *  Run:  java M01_TopKFrequent.java
 *  Full write-up (sort, heap, quickselect, buckets): 26-Quick-Select/Medium/M03_TopKFrequent.java
 * ============================================================================
 *
 *  WHY BUCKETS GIVE O(n)
 *    A frequency is an integer between 1 and n. So the "sort by frequency" step can
 *    put each distinct value into bucket[frequency] and then scan buckets from n
 *    down until k values are collected — no comparisons at all.
 *
 *      [1,1,1,2,2,3], k=2     bucket[3]=[1], bucket[2]=[2], bucket[1]=[3]  -> [1, 2]
 *
 *  APPROACH 1 · BRUTE FORCE — count + sort by count       Time O(n + m log m)
 *  APPROACH 2 · COUNT + FREQUENCY BUCKETS (best)          Time O(n)   Space O(n)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Counts are bounded by n, so bucket sort applies: an array of n+1 lists indexed by
 *     frequency, then walk from the highest frequency until I have k values. O(n) even in
 *     the worst case, unlike quickselect's expected bound."
 * ============================================================================
 */

import java.util.*;

public class M01_TopKFrequent {

    static int[] topKSort(int[] a, int k) {
        Map<Integer, Integer> c = new HashMap<>();
        for (int x : a) c.merge(x, 1, Integer::sum);
        return c.keySet().stream().sorted((x, y) -> c.get(y) - c.get(x)).limit(k).mapToInt(Integer::intValue).toArray();
    }

    static int[] topKFrequent(int[] a, int k) {
        Map<Integer, Integer> c = new HashMap<>();
        for (int x : a) c.merge(x, 1, Integer::sum);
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
        Random r = new Random(2);
        int tested = 0;
        while (tested < 300) {
            int[] a = randArray(r, 1 + r.nextInt(15), 0, 6);
            Map<Integer, Integer> c = new HashMap<>();
            for (int x : a) c.merge(x, 1, Integer::sum);
            int k = 1 + r.nextInt(c.size());
            List<Integer> fs = new ArrayList<>(c.values());
            fs.sort(Collections.reverseOrder());
            if (k < fs.size() && fs.get(k - 1).equals(fs.get(k))) continue;   // unique answer only
            tested++;
            same(Arrays.toString(a) + " k=" + k, sorted(topKSort(a, k)), sorted(topKFrequent(a, k)));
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
