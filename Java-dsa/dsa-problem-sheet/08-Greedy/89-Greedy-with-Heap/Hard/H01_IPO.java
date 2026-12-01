/*
 * ============================================================================
 *  HARD 01 : IPO  (revisited as greedy with heap)             LeetCode #502
 *  https://leetcode.com/problems/ipo/
 *  Stage 8 · Pattern 89 · Greedy with Heap
 *  Run:  java H01_IPO.java
 *  Full write-up (two heaps view): 06-Heaps-and-Intervals/54-Two-Heaps/Hard/H02_IPO.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Pick at most k projects; a project needs capital[i] <= current capital and adds profits[i]. The set
 *    of AFFORDABLE projects grows as capital grows — "candidates unlock over time". Sort by capital,
 *    stream newly affordable projects into a max-heap of profit, take the top each round.
 *      k 2, w 0, profits [1,2,3], capital [0,1,1] -> 4      k 3, w 0, [1,2,3], [0,1,2] -> 6
 *
 *  APPROACH 1 · EACH ROUND SCAN FOR THE BEST AFFORDABLE  Time O(k · n)
 *  APPROACH 2 · SORT BY CAPITAL + MAX-HEAP OF PROFIT     Time O((n + k) log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Profits are never negative, so the best move each round is the most profitable project I can
 *     afford. Affordable projects only grow, so a pointer over capital-sorted projects feeds a max-heap."
 * ============================================================================
 */

import java.util.*;

public class H01_IPO {

    static long scan(int k, int w, int[] p, int[] c) {
        boolean[] used = new boolean[p.length]; long cap = w;
        for (int r = 0; r < k; r++) { int b = -1; for (int i = 0; i < p.length; i++) if (!used[i] && c[i] <= cap && (b < 0 || p[i] > p[b])) b = i; if (b < 0) break; used[b] = true; cap += p[b]; }
        return cap;
    }

    static long findMaximizedCapital(int k, int w, int[] profits, int[] capital) {
        int n = profits.length; Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, Comparator.comparingInt(i -> capital[i]));
        PriorityQueue<Integer> best = new PriorityQueue<>(Collections.reverseOrder());
        long cap = w; int next = 0;
        for (int r = 0; r < k; r++) {
            while (next < n && capital[idx[next]] <= cap) best.offer(profits[idx[next++]]);
            if (best.isEmpty()) break;
            cap += best.poll();
        }
        return cap;
    }

    public static void main(String[] args) {
        check("example 1", 4L, findMaximizedCapital(2, 0, new int[]{1, 2, 3}, new int[]{0, 1, 1}));
        check("example 2", 6L, findMaximizedCapital(3, 0, new int[]{1, 2, 3}, new int[]{0, 1, 2}));
        Random r = new Random(410);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8); int[] p = randArray(r, n, 0, 10), c = randArray(r, n, 0, 15); int k = 1 + r.nextInt(n + 1), w = r.nextInt(5);
            same("random", scan(k, w, p, c), findMaximizedCapital(k, w, p, c));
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
