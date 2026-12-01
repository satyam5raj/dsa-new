/*
 * ============================================================================
 *  MEDIUM 03 : TOP K FREQUENT WORDS                           LeetCode #692
 *  https://leetcode.com/problems/top-k-frequent-words/
 *  Stage 3 · Pattern 28 · Bucket Sort
 *  Run:  java M03_TopKFrequentWords.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the k most frequent words, sorted by frequency DESC, ties broken
 *    lexicographically ASC.
 *      ["i","love","leetcode","i","love","coding"], k=2 -> ["i","love"]
 *
 *  HOW TO THINK ABOUT IT
 *    Order key = (count desc, word asc). Unlike LC 347, the output ORDER matters.
 *    Bucket version: bucket[count] holds words with that count; walk counts from high
 *    to low, sorting each bucket alphabetically (buckets are small).
 *
 *      counts: i 2, love 2, leetcode 1, coding 1
 *      bucket[2] = [i, love] (sorted) -> take both -> k reached
 *
 *    Heap version: a MIN-heap of size k whose "smallest" is the WORST candidate:
 *    lower count first, and for equal counts the lexicographically LARGER word first.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Count, sort all distinct words by (count desc, word asc), take k -> O(m log m).
 *    2. Min-heap of size k with the inverted tie-break -> O(m log k), reverse at the end.
 *    3. Frequency buckets, sort inside each bucket -> O(n + Σ b log b), usually near O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — count + full sort           Time O(n + m log m)   Space O(m)
 *  APPROACH 2 · MIN-HEAP OF SIZE k                        Time O(n + m log k)   Space O(m)
 *  APPROACH 3 · FREQUENCY BUCKETS (best in practice)      Time O(n + Σ bucket sorts)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The heap never holds more than k words; buckets avoid comparing words with
 *    different counts at all.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:   "Count with a HashMap, sort keys by count desc then word asc, take k."
 *    Heap:   "Keep the k best in a min-heap ordered so the worst word is on top: smaller count,
 *             or same count and alphabetically later. Pop when size exceeds k; reverse the
 *             popped order. O(m log k)."
 *    Bucket: "Group words by count, then read from the highest count, sorting each group
 *             alphabetically, until k words are taken."
 *
 *  EDGE CASES   many ties; k equals the number of distinct words.
 * ============================================================================
 */

import java.util.*;

public class M03_TopKFrequentWords {

    static Map<String, Integer> counts(String[] w) { Map<String, Integer> c = new HashMap<>(); for (String s : w) c.merge(s, 1, Integer::sum); return c; }

    static List<String> topKSort(String[] words, int k) {
        Map<String, Integer> c = counts(words);
        List<String> keys = new ArrayList<>(c.keySet());
        keys.sort((a, b) -> !c.get(a).equals(c.get(b)) ? c.get(b) - c.get(a) : a.compareTo(b));
        return keys.subList(0, k);
    }

    static List<String> topKHeap(String[] words, int k) {
        Map<String, Integer> c = counts(words);
        PriorityQueue<String> pq = new PriorityQueue<>((a, b) -> !c.get(a).equals(c.get(b)) ? c.get(a) - c.get(b) : b.compareTo(a));
        for (String w : c.keySet()) { pq.offer(w); if (pq.size() > k) pq.poll(); }   // drop the worst
        LinkedList<String> out = new LinkedList<>();
        while (!pq.isEmpty()) out.addFirst(pq.poll());
        return out;
    }

    static List<String> topKFrequent(String[] words, int k) {
        Map<String, Integer> c = counts(words);
        List<List<String>> bucket = new ArrayList<>();
        for (int f = 0; f <= words.length; f++) bucket.add(new ArrayList<>());
        for (var e : c.entrySet()) bucket.get(e.getValue()).add(e.getKey());
        List<String> out = new ArrayList<>();
        for (int f = words.length; f >= 1 && out.size() < k; f--) {
            List<String> b = bucket.get(f);
            Collections.sort(b);                         // alphabetical inside the bucket
            for (String w : b) if (out.size() < k) out.add(w);
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", List.of("i", "love"), topKFrequent(new String[]{"i", "love", "leetcode", "i", "love", "coding"}, 2));
        check("example 2", List.of("the", "is", "sunny", "day"),
                topKFrequent(new String[]{"the", "day", "is", "sunny", "the", "the", "the", "sunny", "is", "is"}, 4));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            String[] w = new String[1 + r.nextInt(12)];
            for (int i = 0; i < w.length; i++) w[i] = randString(r, 1 + r.nextInt(2), "abc");
            int k = 1 + r.nextInt(counts(w).size());
            List<String> want = topKSort(w, k);
            same("heap", want, topKHeap(w, k));
            same("bucket " + Arrays.toString(w) + " k=" + k, want, topKFrequent(w, k));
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
