/*
 * ============================================================================
 *  HARD 02 : FURTHEST BUILDING YOU CAN REACH                  LeetCode #1642
 *  https://leetcode.com/problems/furthest-building-you-can-reach/
 *  Stage 6 · Pattern 52 · Min Heap and Max Heap
 *  Run:  java H02_FurthestBuilding.java
 * ============================================================================
 *
 *  PROBLEM
 *    Move from building i to i+1. Going down/level is free. Going up by d needs either
 *    d bricks or one ladder. Return the furthest index reachable.
 *      heights [4,2,7,6,9,14,12], bricks 5, ladders 1 -> 4
 *      heights [4,12,2,7,3,18,20,3,19], bricks 10, ladders 2 -> 7
 *
 *  HOW TO THINK ABOUT IT
 *    Ladders are worth most on the BIGGEST climbs. Walking forward, give every climb a
 *    ladder tentatively, tracking climbs in a MIN heap. When ladders run out (heap size >
 *    ladders), the SMALLEST climb in the heap should have used bricks instead: pop it and
 *    pay bricks. If bricks go negative, you can't pass this point.
 *
 *      climbs: 5 (ladder), 3 -> heap {3,5} size 2 > 1 -> pop 3, bricks 5-3 = 2
 *              5 (9->14) -> heap {5,5} -> pop 5, bricks -3 < 0 -> stop at index 4
 *
 *    Binary search alternative: can we reach index m? Take the climbs up to m, sort, give
 *    ladders to the largest `ladders`, sum the rest <= bricks? Monotone in m.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Try every assignment of ladders (exponential) — just the idea.
 *    2. Binary search on the answer + sort the climbs -> O(n log^2 n).
 *    3. Min heap of ladder climbs -> O(n log L).
 *
 *  APPROACH 1 · ALL LADDER PLACEMENTS (tiny inputs)       exponential
 *  APPROACH 2 · BINARY SEARCH + SORT CLIMBS               Time O(n log^2 n)
 *  APPROACH 3 · MIN HEAP OF LADDER CLIMBS (best)          Time O(n log L)  Space O(L)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BS:   "Reaching m is possible iff after giving ladders to the largest climbs up to m, the
 *           remaining climbs sum to at most bricks. Feasibility only gets harder as m grows."
 *    Heap: "I keep the climbs that currently use ladders in a min-heap. When I have more climbs than
 *           ladders, the smallest one switches to bricks. When bricks go negative, the previous
 *           building is the answer."
 *
 *  EDGE CASES   no climbs -> last index; zero ladders; zero bricks.
 * ============================================================================
 */

import java.util.*;

public class H02_FurthestBuilding {

    static int brute(int[] h, int bricks, int ladders) { return go(h, 0, bricks, ladders); }   // try both options at every climb
    private static int go(int[] h, int i, int bricks, int ladders) {
        if (i == h.length - 1) return i;
        int d = h[i + 1] - h[i];
        if (d <= 0) return go(h, i + 1, bricks, ladders);
        int best = i;
        if (bricks >= d) best = Math.max(best, go(h, i + 1, bricks - d, ladders));
        if (ladders > 0) best = Math.max(best, go(h, i + 1, bricks, ladders - 1));
        return best;
    }

    static int viaBinarySearch(int[] h, int bricks, int ladders) {
        int lo = 0, hi = h.length - 1;
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            List<Integer> climbs = new ArrayList<>();
            for (int i = 0; i < mid; i++) if (h[i + 1] > h[i]) climbs.add(h[i + 1] - h[i]);
            Collections.sort(climbs);
            long need = 0;
            for (int i = 0; i < climbs.size() - ladders; i++) need += climbs.get(i);
            if (need <= bricks) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    static int furthestBuilding(int[] heights, int bricks, int ladders) {
        PriorityQueue<Integer> ladderClimbs = new PriorityQueue<>();
        for (int i = 0; i < heights.length - 1; i++) {
            int d = heights[i + 1] - heights[i];
            if (d <= 0) continue;
            ladderClimbs.offer(d);
            if (ladderClimbs.size() > ladders) {
                bricks -= ladderClimbs.poll();                     // smallest climb pays bricks instead
                if (bricks < 0) return i;
            }
        }
        return heights.length - 1;
    }

    public static void main(String[] args) {
        check("example 1", 4, furthestBuilding(new int[]{4, 2, 7, 6, 9, 14, 12}, 5, 1));
        check("example 2", 7, furthestBuilding(new int[]{4, 12, 2, 7, 3, 18, 20, 3, 19}, 10, 2));
        check("example 3", 3, furthestBuilding(new int[]{14, 3, 19, 3}, 17, 0));
        Random r = new Random(147);
        for (int t = 0; t < 300; t++) {
            int[] h = randArray(r, 1 + r.nextInt(12), 1, 20);
            int b = r.nextInt(20), l = r.nextInt(4);
            int want = brute(h, b, l);
            same("binary search", want, viaBinarySearch(h, b, l));
            same("heap", want, furthestBuilding(h, b, l));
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
