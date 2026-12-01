/*
 * ============================================================================
 *  MEDIUM 04 : MAGNETIC FORCE BETWEEN TWO BALLS               LeetCode #1552
 *  https://leetcode.com/problems/magnetic-force-between-two-balls/
 *  Stage 2 · Pattern 21 · Binary Search on Answer
 *  Run:  java M04_MagneticForce.java
 * ============================================================================
 *
 *  PROBLEM
 *    Place m balls into baskets at distinct positions to MAXIMISE the minimum
 *    distance between any two balls.
 *      position [1,2,3,4,7], m=3 -> 3   (balls at 1, 4, 7)
 *
 *  HOW TO THINK ABOUT IT
 *    "Maximise the minimum" -> binary search on the answer d:
 *    feasible(d) = can we place m balls with every gap >= d? Greedy: sort, put the
 *    first ball at the first basket, then each next ball at the first basket that
 *    is >= d away from the last ball. Larger d is harder -> monotone (YYYYNNN).
 *
 *      sorted 1 2 3 4 7, d = 3:  1 -> 4 -> 7   -> 3 balls ✓
 *                         d = 4:  1 -> 7        -> 2 balls ✗       answer 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try every combination of m baskets -> exponential.
 *    2. Brute on the answer: try d from large to small with the greedy check -> O(range · n).
 *    3. Binary search the LAST feasible d -> O(n log n + n log range).
 *    Justify the greedy: placing each ball as early as possible leaves the most room.
 *
 *  APPROACH 1 · BRUTE FORCE — all placements              Time O(C(n, m) · m)
 *  APPROACH 2 · BINARY SEARCH ON THE GAP (best)           Time O(n log n + n log range)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Instead of choosing positions, we choose the answer; checking an answer is a
 *    single greedy pass.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Try all ways to pick m baskets and take the best minimum gap: exponential."
 *    Binary: "Sort positions. For a candidate gap d, greedily drop balls left to right
 *             whenever the basket is at least d from the previous ball; if I place m, d is
 *             achievable. Achievability only gets harder as d grows, so I binary search the
 *             largest achievable d using the upper-mid form."
 *
 *  EDGE CASES   m = 2 (answer = max - min); m = n (minimum adjacent gap).
 * ============================================================================
 */

import java.util.*;

public class M04_MagneticForce {

    static boolean canPlace(int[] p, int m, int d) {
        int placed = 1, last = p[0];
        for (int i = 1; i < p.length && placed < m; i++)
            if (p[i] - last >= d) { placed++; last = p[i]; }
        return placed >= m;
    }

    static int maxDistanceBrute(int[] position, int m) {
        int[] p = position.clone();
        Arrays.sort(p);
        return choose(p, m, 0, -1, Integer.MAX_VALUE);
    }
    private static int choose(int[] p, int left, int from, int last, int minGap) {
        if (left == 0) return minGap;
        int best = -1;
        for (int i = from; i < p.length; i++)
            best = Math.max(best, choose(p, left - 1, i + 1, p[i], last < 0 ? minGap : Math.min(minGap, p[i] - last)));
        return best;
    }

    static int maxDistance(int[] position, int m) {
        int[] p = position.clone();
        Arrays.sort(p);
        int lo = 1, hi = p[p.length - 1] - p[0];
        while (lo < hi) {                                   // last d with canPlace = true
            int mid = lo + (hi - lo + 1) / 2;               // upper mid
            if (canPlace(p, m, mid)) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        check("[1,2,3,4,7] m=3", 3, maxDistance(new int[]{1, 2, 3, 4, 7}, 3));
        check("[5,4,3,2,1,1000000000] m=2", 999999999, maxDistance(new int[]{5, 4, 3, 2, 1, 1000000000}, 2));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            int n = 2 + r.nextInt(7);
            List<Integer> pos = new ArrayList<>();
            for (int v = 1; v <= 30; v++) pos.add(v);
            Collections.shuffle(pos, r);
            int[] p = pos.subList(0, n).stream().mapToInt(Integer::intValue).toArray();
            int m = 2 + r.nextInt(n - 1);
            same(Arrays.toString(p) + " m=" + m, maxDistanceBrute(p, m), maxDistance(p, m));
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
