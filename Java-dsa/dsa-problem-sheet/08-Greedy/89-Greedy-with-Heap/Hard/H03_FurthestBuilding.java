/*
 * ============================================================================
 *  HARD 03 : FURTHEST BUILDING YOU CAN REACH  (revisited as greedy with heap)   LeetCode #1642
 *  https://leetcode.com/problems/furthest-building-you-can-reach/
 *  Stage 8 · Pattern 89 · Greedy with Heap
 *  Run:  java H03_FurthestBuilding.java
 *  Full write-up (binary search, heap): 06-Heaps-and-Intervals/52-Min-Heap-and-Max-Heap/Hard/H02_FurthestBuilding.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Each upward climb needs bricks (= height difference) or one ladder. Ladders should cover the
 *    LARGEST climbs, but we don't know the future. So give every climb a ladder tentatively, keep those
 *    climbs in a MIN-heap, and when ladders run out, convert the smallest laddered climb into bricks.
 *    Fail the first time bricks go negative.
 *      [4,2,7,6,9,14,12], b 5, l 1 -> 4      [4,12,2,7,3,18,20,3,19], b 10, l 2 -> 7      [14,3,19,3], b 17, l 0 -> 3
 *
 *  APPROACH 1 · FOR EACH PREFIX: SORT ITS CLIMBS, LADDERS ON THE TOP l   Time O(n^2 log n)
 *  APPROACH 2 · MIN-HEAP OF LADDER CLIMBS                               Time O(n log l)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "At any point the best use is ladders on the l biggest climbs so far and bricks on the rest. A min-heap
 *     of size l holds the laddered climbs; when it overflows, the smallest one moves to bricks."
 * ============================================================================
 */

import java.util.*;

public class H03_FurthestBuilding {

    static int prefixCheck(int[] h, int bricks, int ladders) {
        int ans = 0;
        for (int i = 1; i < h.length; i++) {
            List<Integer> climbs = new ArrayList<>(); for (int j = 1; j <= i; j++) if (h[j] > h[j - 1]) climbs.add(h[j] - h[j - 1]);
            Collections.sort(climbs); long need = 0; for (int j = 0; j < climbs.size() - ladders; j++) need += climbs.get(j);
            if (need <= bricks) ans = i; else break;
        }
        return ans;
    }

    static int furthestBuilding(int[] heights, int bricks, int ladders) {
        PriorityQueue<Integer> laddered = new PriorityQueue<>();
        for (int i = 1; i < heights.length; i++) {
            int d = heights[i] - heights[i - 1];
            if (d <= 0) continue;
            laddered.offer(d);
            if (laddered.size() > ladders) bricks -= laddered.poll();
            if (bricks < 0) return i - 1;
        }
        return heights.length - 1;
    }

    public static void main(String[] args) {
        check("example 1", 4, furthestBuilding(new int[]{4, 2, 7, 6, 9, 14, 12}, 5, 1));
        check("example 2", 7, furthestBuilding(new int[]{4, 12, 2, 7, 3, 18, 20, 3, 19}, 10, 2));
        check("example 3", 3, furthestBuilding(new int[]{14, 3, 19, 3}, 17, 0));
        Random r = new Random(412);
        for (int t = 0; t < 300; t++) {
            int[] h = randArray(r, 1 + r.nextInt(12), 1, 20); int b = r.nextInt(20), l = r.nextInt(3);
            same("random", prefixCheck(h, b, l), furthestBuilding(h, b, l));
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
