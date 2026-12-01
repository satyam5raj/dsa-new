/*
 * ============================================================================
 *  EASY 01 : LAST STONE WEIGHT  (revisited as greedy with heap)   LeetCode #1046
 *  https://leetcode.com/problems/last-stone-weight/
 *  Stage 8 · Pattern 89 · Greedy with Heap
 *  Run:  java E01_LastStoneWeight.java
 *  Full write-up (sort each round, max-heap, counting): 06-Heaps-and-Intervals/52-Min-Heap-and-Max-Heap/Easy/E01_LastStoneWeight.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Each step acts on the two CURRENT heaviest stones and may push back a new stone, so the best
 *    choice changes after every move. That's the defining shape of greedy-with-heap.
 *      [2,7,4,1,8,1] -> 1
 *
 *  APPROACH 1 · RE-SORT EVERY ROUND                      Time O(n^2 log n)
 *  APPROACH 2 · MAX-HEAP                                 Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Poll the two largest, push back the difference if non-zero, repeat; the heap keeps the current
 *     two largest available in O(log n)."
 * ============================================================================
 */

import java.util.*;

public class E01_LastStoneWeight {

    static int resort(int[] stones) {
        List<Integer> l = new ArrayList<>(); for (int s : stones) l.add(s);
        while (l.size() > 1) { Collections.sort(l); int y = l.remove(l.size() - 1), x = l.remove(l.size() - 1); if (y != x) l.add(y - x); }
        return l.isEmpty() ? 0 : l.get(0);
    }

    static int lastStoneWeight(int[] stones) {
        PriorityQueue<Integer> pq = new PriorityQueue<>(Collections.reverseOrder());
        for (int s : stones) pq.offer(s);
        while (pq.size() > 1) { int y = pq.poll(), x = pq.poll(); if (y != x) pq.offer(y - x); }
        return pq.isEmpty() ? 0 : pq.peek();
    }

    public static void main(String[] args) {
        check("example 1", 1, lastStoneWeight(new int[]{2, 7, 4, 1, 8, 1}));
        check("example 2", 1, lastStoneWeight(new int[]{1}));
        Random r = new Random(404);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 1, 30); same("random", resort(a), lastStoneWeight(a)); }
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
