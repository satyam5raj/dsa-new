/*
 * ============================================================================
 *  EASY 01 : LAST STONE WEIGHT                                LeetCode #1046
 *  https://leetcode.com/problems/last-stone-weight/
 *  Stage 6 · Pattern 52 · Min Heap and Max Heap
 *  Run:  java E01_LastStoneWeight.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each turn smash the two HEAVIEST stones x <= y: if equal both vanish, else a stone
 *    of weight y - x remains. Return the last stone's weight (or 0).
 *      [2,7,4,1,8,1] -> 1     (8,7 -> 1; 4,2 -> 2; 2,1 -> 1; 1,1 -> 0; left 1)
 *
 *  HOW TO THINK ABOUT IT
 *    "Two heaviest, every turn, and a new stone is added" -> repeatedly need the max ->
 *    max heap.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Sort the list every turn and take the last two -> O(n · n log n).
 *    2. Max heap: poll twice, offer the difference -> O(n log n).
 *    (Bucket counting also works since weights ≤ 1000, but the heap is the expected answer.)
 *
 *  APPROACH 1 · RE-SORT EVERY TURN                      Time O(n^2 log n)  Space O(n)
 *  APPROACH 2 · MAX HEAP (best)                         Time O(n log n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The heap keeps order incrementally: each turn costs O(log n) instead of a full sort.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort: "Sort, smash the two largest, put the result back, repeat."
 *    Heap: "A max heap gives the two heaviest in O(log n); push y − x if it's non-zero; when at most
 *           one stone remains, return it or 0."
 *
 *  EDGE CASES   single stone; all equal (pairs cancel) -> 0 or one left.
 * ============================================================================
 */

import java.util.*;

public class E01_LastStoneWeight {

    static int viaSort(int[] stones) {
        List<Integer> l = new ArrayList<>();
        for (int s : stones) l.add(s);
        while (l.size() > 1) {
            Collections.sort(l);
            int y = l.remove(l.size() - 1), x = l.remove(l.size() - 1);
            if (y != x) l.add(y - x);
        }
        return l.isEmpty() ? 0 : l.get(0);
    }

    static int lastStoneWeight(int[] stones) {
        PriorityQueue<Integer> pq = new PriorityQueue<>(Collections.reverseOrder());
        for (int s : stones) pq.offer(s);
        while (pq.size() > 1) {
            int y = pq.poll(), x = pq.poll();
            if (y != x) pq.offer(y - x);
        }
        return pq.isEmpty() ? 0 : pq.peek();
    }

    public static void main(String[] args) {
        check("example 1", 1, lastStoneWeight(new int[]{2, 7, 4, 1, 8, 1}));
        check("example 2", 1, lastStoneWeight(new int[]{1}));
        check("cancel", 0, lastStoneWeight(new int[]{3, 3}));
        Random r = new Random(140);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(30), 1, 1000); same("random", viaSort(a), lastStoneWeight(a)); }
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
