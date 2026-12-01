/*
 * ============================================================================
 *  MEDIUM 02 : TOP K FREQUENT WORDS  (revisited as a heap)       LeetCode #692
 *  https://leetcode.com/problems/top-k-frequent-words/
 *  Stage 6 · Pattern 53 · Top K Elements
 *  Run:  java M02_TopKFrequentWords.java
 *  Full write-up (sort, bucket sort + trie):
 *    03-Sorting-and-Searching/28-Bucket-Sort/Medium/M03_TopKFrequentWords.java
 * ============================================================================
 *
 *  WHY IT'S A TOP-K PROBLEM (and the trap)
 *    Order: higher count first; equal counts -> lexicographically SMALLER first.
 *    In a size-k MIN heap the root must be the WORST of the kept words:
 *        lower count is worse; for equal counts the LARGER word is worse.
 *    So the heap comparator is (count ascending, then word DESCENDING) — the reverse of the
 *    output order. Pop everything and reverse.
 *      ["i","love","leetcode","i","love","coding"], k 2 -> ["i","love"]
 *
 *  APPROACH 1 · COUNT + SORT WITH THE OUTPUT COMPARATOR  Time O(n log n)
 *  APPROACH 2 · COUNT + SIZE-k HEAP (reversed comparator) Time O(n log k)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Count words. The heap keeps the k best; its root has to be the worst of them — the lowest
 *     count, and among equal counts the alphabetically largest. Pop all k and reverse."
 * ============================================================================
 */

import java.util.*;

public class M02_TopKFrequentWords {

    static List<String> viaSort(String[] words, int k) {
        Map<String, Integer> c = new HashMap<>();
        for (String w : words) c.merge(w, 1, Integer::sum);
        List<String> keys = new ArrayList<>(c.keySet());
        keys.sort((a, b) -> c.get(a).equals(c.get(b)) ? a.compareTo(b) : c.get(b) - c.get(a));
        return keys.subList(0, k);
    }

    static List<String> topKFrequent(String[] words, int k) {
        Map<String, Integer> c = new HashMap<>();
        for (String w : words) c.merge(w, 1, Integer::sum);
        PriorityQueue<String> pq = new PriorityQueue<>((a, b) -> c.get(a).equals(c.get(b)) ? b.compareTo(a) : c.get(a) - c.get(b));
        for (String w : c.keySet()) { pq.offer(w); if (pq.size() > k) pq.poll(); }
        LinkedList<String> res = new LinkedList<>();
        while (!pq.isEmpty()) res.addFirst(pq.poll());
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of("i", "love"), topKFrequent(new String[]{"i", "love", "leetcode", "i", "love", "coding"}, 2));
        check("example 2", List.of("the", "is", "sunny", "day"),
              topKFrequent(new String[]{"the", "day", "is", "sunny", "the", "the", "the", "sunny", "is", "is"}, 4));
        Random r = new Random(151);
        for (int t = 0; t < 300; t++) {
            String[] w = new String[1 + r.nextInt(25)];
            for (int i = 0; i < w.length; i++) w[i] = randString(r, 1 + r.nextInt(2), "abc");
            int distinct = new HashSet<>(Arrays.asList(w)).size();
            int k = 1 + r.nextInt(distinct);
            same("random", viaSort(w, k), topKFrequent(w, k));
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
