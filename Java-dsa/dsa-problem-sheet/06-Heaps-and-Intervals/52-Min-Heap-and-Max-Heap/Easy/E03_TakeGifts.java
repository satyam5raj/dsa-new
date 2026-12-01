/*
 * ============================================================================
 *  EASY 03 : TAKE GIFTS FROM THE RICHEST PILE                 LeetCode #2558
 *  https://leetcode.com/problems/take-gifts-from-the-richest-pile/
 *  Stage 6 · Pattern 52 · Min Heap and Max Heap
 *  Run:  java E03_TakeGifts.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each second take the pile with the MOST gifts and leave floor(sqrt(pile)) in it.
 *    After k seconds return the total remaining.
 *      gifts [25,64,9,4,100], k 4 -> 29
 *        100 -> 10, 64 -> 8, 25 -> 5, 10 -> 3 : [5,8,9,4,3] = 29
 *
 *  HOW TO THINK ABOUT IT
 *    "Largest pile, change it, put it back, k times" -> max heap. Sum with long (values up
 *    to 1e9, n up to 1e3).
 *
 *  APPROACH 1 · SCAN FOR THE MAX EACH SECOND             Time O(k · n)        Space O(1)
 *  APPROACH 2 · MAX HEAP (best)                          Time O(n + k log n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "Find the max index each second and replace it with its square root."
 *    Heap: "Heapify all piles in a max heap; k times poll, push floor(sqrt); finally sum the heap."
 *
 *  EDGE CASES   piles of 1 stay 1 (sqrt(1) = 1); k larger than useful.
 * ============================================================================
 */

import java.util.*;

public class E03_TakeGifts {

    static long viaScan(int[] gifts, int k) {
        int[] g = gifts.clone();
        while (k-- > 0) { int m = 0; for (int i = 1; i < g.length; i++) if (g[i] > g[m]) m = i; g[m] = (int) Math.sqrt(g[m]); }
        long s = 0; for (int x : g) s += x; return s;
    }

    static long pickGifts(int[] gifts, int k) {
        PriorityQueue<Integer> pq = new PriorityQueue<>(Collections.reverseOrder());
        for (int g : gifts) pq.offer(g);
        while (k-- > 0) pq.offer((int) Math.sqrt(pq.poll()));
        long s = 0; for (int x : pq) s += x; return s;
    }

    public static void main(String[] args) {
        check("example 1", 29L, pickGifts(new int[]{25, 64, 9, 4, 100}, 4));
        check("example 2", 4L, pickGifts(new int[]{1, 1, 1, 1}, 4));
        Random r = new Random(142);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(20), 1, 1_000_000_000); int k = 1 + r.nextInt(30); same("random", viaScan(a, k), pickGifts(a, k)); }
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
