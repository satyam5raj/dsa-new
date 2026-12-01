/*
 * ============================================================================
 *  HARD 02 : MAX VALUE OF EQUATION                            LeetCode #1499
 *  https://leetcode.com/problems/max-value-of-equation/
 *  Stage 2 · Pattern 19 · Monotonic Queue
 *  Run:  java H02_MaxValueOfEquation.java
 * ============================================================================
 *
 *  PROBLEM
 *    points sorted by x (strictly increasing). Maximise yi + yj + |xi - xj| over
 *    pairs i < j with |xi - xj| <= k (at least one pair exists).
 *      [[1,3],[2,0],[5,10],[6,-10]], k=1 -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Since x is increasing and i < j:  yi + yj + xj - xi = (yj + xj) + (yi - xi).
 *    For each j, we want the max (yi - xi) among earlier points with xj - xi <= k:
 *    a sliding window maximum over (y - x), where the window is defined by x:
 *
 *      j=[2,0]:  window {[1,3]} best y-x = 2 -> 0+2 + 2 = 4
 *      j=[5,10]: [1,3],[2,0] too far (5-2 > 1) -> empty
 *      j=[6,-10]: window {[5,10]} y-x = 5 -> -10+6 + 5 = 1      answer 4
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all pairs with the distance check -> O(n^2).
 *    2. Rewrite the expression to separate i and j.
 *    3. Max-heap of (y-x, x), discarding tops too far left -> O(n log n).
 *    4. Monotonic deque of indexes with decreasing (y - x) -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — all pairs                   Time O(n^2)      Space O(1)
 *  APPROACH 2 · MAX-HEAP OF (y - x)                       Time O(n log n)  Space O(n)
 *  APPROACH 3 · MONOTONIC DEQUE (best)                    Time O(n)        Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    After the algebra, the problem is "max of a window", and a point with a smaller
 *    (y - x) that is also older can never be the best partner again.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Every pair within distance k: O(n^2)."
 *    Heap:  "For each j I need the best y−x among points within k to the left; a max-heap,
 *            popping tops that are too far, gives it in O(log n)."
 *    Deque: "Keep indexes with decreasing y−x. Pop the front while it's more than k away,
 *            use the front as the partner for j, then pop from the back while y−x is not
 *            better than j's, and push j. O(n)."
 *
 *  EDGE CASES   negative y values; only one valid pair; duplicates in (y - x).
 * ============================================================================
 */

import java.util.*;

public class H02_MaxValueOfEquation {

    static int maxBrute(int[][] p, int k) {
        int best = Integer.MIN_VALUE;
        for (int i = 0; i < p.length; i++)
            for (int j = i + 1; j < p.length && p[j][0] - p[i][0] <= k; j++)
                best = Math.max(best, p[i][1] + p[j][1] + p[j][0] - p[i][0]);
        return best;
    }

    static int maxHeap(int[][] p, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(b[0], a[0]));   // {y-x, x}
        int best = Integer.MIN_VALUE;
        for (int[] pt : p) {
            while (!pq.isEmpty() && pt[0] - pq.peek()[1] > k) pq.poll();
            if (!pq.isEmpty()) best = Math.max(best, pq.peek()[0] + pt[0] + pt[1]);
            pq.offer(new int[]{pt[1] - pt[0], pt[0]});
        }
        return best;
    }

    static int findMaxValueOfEquation(int[][] p, int k) {
        Deque<Integer> dq = new ArrayDeque<>();              // indexes, (y - x) decreasing
        int best = Integer.MIN_VALUE;
        for (int j = 0; j < p.length; j++) {
            while (!dq.isEmpty() && p[j][0] - p[dq.peekFirst()][0] > k) dq.pollFirst();   // too far left
            if (!dq.isEmpty()) {
                int i = dq.peekFirst();
                best = Math.max(best, p[i][1] - p[i][0] + p[j][1] + p[j][0]);
            }
            int v = p[j][1] - p[j][0];
            while (!dq.isEmpty() && p[dq.peekLast()][1] - p[dq.peekLast()][0] <= v) dq.pollLast();
            dq.offerLast(j);
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 4, findMaxValueOfEquation(new int[][]{{1, 3}, {2, 0}, {5, 10}, {6, -10}}, 1));
        check("example 2", 3, findMaxValueOfEquation(new int[][]{{0, 0}, {3, 0}, {9, 2}}, 3));
        Random r = new Random(6);
        for (int t = 0; t < 600; t++) {
            int n = 2 + r.nextInt(9), x = r.nextInt(3);
            int[][] p = new int[n][];
            for (int i = 0; i < n; i++) { p[i] = new int[]{x, r.nextInt(21) - 10}; x += 1 + r.nextInt(3); }
            int k = Math.max(p[1][0] - p[0][0], r.nextInt(6));      // ensures at least one valid pair
            int want = maxBrute(p, k);
            same("heap", want, maxHeap(p, k));
            same("deque #" + t, want, findMaxValueOfEquation(p, k));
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
