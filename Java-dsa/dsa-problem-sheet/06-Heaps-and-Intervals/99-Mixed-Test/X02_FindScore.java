/*
 * ============================================================================
 *  MIXED 02 : FIND SCORE OF AN ARRAY AFTER MARKING ALL ELEMENTS   LeetCode #2593
 *  https://leetcode.com/problems/find-score-of-an-array-after-marking-all-elements/
 *  Stage 6 · Mixed Test   ->  PATTERN: Min heap of (value, index)
 *  Run:  java X02_FindScore.java
 * ============================================================================
 *
 *  PROBLEM
 *    Repeat until all marked: choose the smallest UNMARKED element (smallest index on ties),
 *    add it to the score, mark it and its two neighbours.
 *      [2,1,3,4,5,2] -> 7   (1 at idx 1, then 2 at idx 5, then 4 at idx 3)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Repeatedly the smallest remaining" -> heap of (value, index); skip marked entries
 *    lazily when they surface.
 *
 *  HOW TO THINK ABOUT IT
 *    The heap order (value, index) never changes; marking just makes entries invalid. So
 *    sorting indices by (value, index) once and walking them is equivalent.
 *
 *  APPROACH 1 · SCAN FOR THE SMALLEST UNMARKED EACH ROUND   Time O(n^2)
 *  APPROACH 2 · MIN HEAP + LAZY SKIP (pattern)              Time O(n log n)
 *  APPROACH 3 · SORT INDICES ONCE + WALK                    Time O(n log n), no heap
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "Each round find the smallest unmarked value by scanning."
 *    Heap: "All (value, index) pairs in a min-heap; pop, skip if marked, else score and mark it and
 *           its neighbours."
 *    Sort: "Since priorities never change, sort the pairs once and process them in order."
 *
 *  EDGE CASES   use long for the score; equal values (index breaks ties).
 * ============================================================================
 */

import java.util.*;

public class X02_FindScore {

    static long brute(int[] nums) {
        int n = nums.length; boolean[] marked = new boolean[n]; long score = 0;
        while (true) {
            int best = -1;
            for (int i = 0; i < n; i++) if (!marked[i] && (best == -1 || nums[i] < nums[best])) best = i;
            if (best == -1) return score;
            score += nums[best];
            for (int j = best - 1; j <= best + 1; j++) if (j >= 0 && j < n) marked[j] = true;
        }
    }

    static long findScore(int[] nums) {
        int n = nums.length;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);
        for (int i = 0; i < n; i++) pq.offer(new int[]{nums[i], i});
        boolean[] marked = new boolean[n];
        long score = 0;
        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int i = top[1];
            if (marked[i]) continue;                                   // lazily skipped
            score += top[0];
            marked[i] = true;
            if (i > 0) marked[i - 1] = true;
            if (i + 1 < n) marked[i + 1] = true;
        }
        return score;
    }

    static long viaSort(int[] nums) {
        int n = nums.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> nums[a] != nums[b] ? nums[a] - nums[b] : a - b);
        boolean[] marked = new boolean[n + 2];                         // shifted by 1 to avoid bounds checks
        long score = 0;
        for (int i : idx) if (!marked[i + 1]) { score += nums[i]; marked[i] = marked[i + 1] = marked[i + 2] = true; }
        return score;
    }

    public static void main(String[] args) {
        check("example 1", 7L, findScore(new int[]{2, 1, 3, 4, 5, 2}));
        check("example 2", 5L, findScore(new int[]{2, 3, 5, 1, 3, 2}));
        Random r = new Random(226);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(20), 1, 10);
            long want = brute(a);
            same("heap", want, findScore(a));
            same("sort", want, viaSort(a));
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
