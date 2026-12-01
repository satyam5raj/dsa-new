/*
 * ============================================================================
 *  HARD 02 : IPO                                              LeetCode #502
 *  https://leetcode.com/problems/ipo/
 *  Stage 6 · Pattern 54 · Two Heaps
 *  Run:  java H02_IPO.java
 * ============================================================================
 *
 *  PROBLEM
 *    Start with capital w. Do at most k distinct projects; project i needs capital[i] to
 *    start and adds profits[i] (capital is not consumed). Maximise final capital.
 *      k 2, w 0, profits [1,2,3], capital [0,1,1] -> 4   (do 0: w=1; then 2: w=4)
 *
 *  HOW TO THINK ABOUT IT
 *    Greedy: each round, among projects you can AFFORD, take the most profitable (profit only
 *    raises capital, which only unlocks more — never hurts).
 *    Two pools:
 *      locked   = projects sorted by capital (a pointer, or a min heap by capital)
 *      unlocked = MAX heap of profits of affordable projects
 *    Each round: move every project with capital <= w from locked to unlocked, then take
 *    the max profit. If unlocked is empty, stop.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Each round scan all projects for the best affordable unused one -> O(k · n).
 *    2. Sort by capital + max heap of profits -> O(n log n + k log n).
 *
 *  APPROACH 1 · SCAN EVERY ROUND                         Time O(k · n)
 *  APPROACH 2 · SORTED CAPITAL + MAX HEAP (best)         Time O((n + k) log n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Capital never decreases, so a project unlocked once stays unlocked: each project moves
 *    into the heap exactly once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "k rounds; each round pick the most profitable affordable project not yet done."
 *    Heap: "Sort projects by required capital. Each round, push the profits of everything now
 *           affordable into a max-heap, then take the top. Stop early if nothing is affordable."
 *
 *  EDGE CASES   nothing affordable initially -> w; k larger than n.
 * ============================================================================
 */

import java.util.*;

public class H02_IPO {

    static int viaScan(int k, int w, int[] profits, int[] capital) {
        boolean[] used = new boolean[profits.length];
        for (int round = 0; round < k; round++) {
            int best = -1;
            for (int i = 0; i < profits.length; i++) if (!used[i] && capital[i] <= w && (best == -1 || profits[i] > profits[best])) best = i;
            if (best == -1) break;
            used[best] = true; w += profits[best];
        }
        return w;
    }

    static int findMaximizedCapital(int k, int w, int[] profits, int[] capital) {
        int n = profits.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, Comparator.comparingInt(i -> capital[i]));
        PriorityQueue<Integer> unlocked = new PriorityQueue<>(Collections.reverseOrder());
        int p = 0;
        for (int round = 0; round < k; round++) {
            while (p < n && capital[idx[p]] <= w) unlocked.offer(profits[idx[p++]]);
            if (unlocked.isEmpty()) break;
            w += unlocked.poll();
        }
        return w;
    }

    public static void main(String[] args) {
        check("example 1", 4, findMaximizedCapital(2, 0, new int[]{1, 2, 3}, new int[]{0, 1, 1}));
        check("example 2", 6, findMaximizedCapital(3, 0, new int[]{1, 2, 3}, new int[]{0, 1, 2}));
        Random r = new Random(161);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(15);
            int[] p = randArray(r, n, 0, 20), c = randArray(r, n, 0, 30);
            int k = 1 + r.nextInt(n + 2), w = r.nextInt(10);
            same("random", viaScan(k, w, p, c), findMaximizedCapital(k, w, p, c));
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
