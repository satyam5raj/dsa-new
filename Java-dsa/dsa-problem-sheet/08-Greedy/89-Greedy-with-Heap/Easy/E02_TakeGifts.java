/*
 * ============================================================================
 *  EASY 02 : TAKE GIFTS FROM THE RICHEST PILE  (revisited as greedy with heap)   LeetCode #2558
 *  https://leetcode.com/problems/take-gifts-from-the-richest-pile/
 *  Stage 8 · Pattern 89 · Greedy with Heap
 *  Run:  java E02_TakeGifts.java
 *  Full write-up: 06-Heaps-and-Intervals/52-Min-Heap-and-Max-Heap/Easy/E03_TakeGifts.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Every second, the richest pile is reduced to floor(sqrt(pile)) — the richest pile CHANGES after
 *    each move, so keep piles in a max-heap. Return the gifts left after k seconds.
 *      [25,64,9,4,100], k 4 -> 29        [1,1,1,1], k 4 -> 4
 *
 *  APPROACH 1 · SCAN FOR THE MAX k TIMES                 Time O(n · k)
 *  APPROACH 2 · MAX-HEAP                                 Time O(n + k log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Poll the max, push back its square root, k times; then sum what's left."
 * ============================================================================
 */

import java.util.*;

public class E02_TakeGifts {

    static long scan(int[] g, int k) {
        int[] a = g.clone();
        for (int s = 0; s < k; s++) { int m = 0; for (int i = 1; i < a.length; i++) if (a[i] > a[m]) m = i; a[m] = (int) Math.sqrt(a[m]); }
        long sum = 0; for (int x : a) sum += x; return sum;
    }

    static long pickGifts(int[] gifts, int k) {
        PriorityQueue<Integer> pq = new PriorityQueue<>(Collections.reverseOrder());
        for (int g : gifts) pq.offer(g);
        for (int s = 0; s < k; s++) pq.offer((int) Math.sqrt(pq.poll()));
        long sum = 0; for (int x : pq) sum += x; return sum;
    }

    public static void main(String[] args) {
        check("example 1", 29L, pickGifts(new int[]{25, 64, 9, 4, 100}, 4));
        check("example 2", 4L, pickGifts(new int[]{1, 1, 1, 1}, 4));
        Random r = new Random(405);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(10), 1, 1000); int k = 1 + r.nextInt(15); same("random", scan(a, k), pickGifts(a, k)); }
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
