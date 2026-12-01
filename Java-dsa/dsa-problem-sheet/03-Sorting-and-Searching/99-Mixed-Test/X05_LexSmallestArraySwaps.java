/*
 * ============================================================================
 *  MIXED 05 : MAKE LEXICOGRAPHICALLY SMALLEST ARRAY BY SWAPPING ELEMENTS   LC #2948
 *  https://leetcode.com/problems/make-lexicographically-smallest-array-by-swapping-elements/
 *  Stage 3 · Mixed Test   ->  PATTERN: Sorting + grouping (components by value gaps)
 *  Run:  java X05_LexSmallestArraySwaps.java
 * ============================================================================
 *
 *  PROBLEM
 *    You may swap nums[i] and nums[j] any number of times if |nums[i] - nums[j]| <= limit.
 *    Return the lexicographically smallest array obtainable.
 *      [1,5,3,9,8], limit 2 -> [1,3,5,8,9]       [1,7,6,18,2,1], limit 3 -> [1,6,7,18,1,2]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Can swap when values are close" -> values that are reachable through chains of
 *    close values form a GROUP, and inside a group any arrangement is possible. In
 *    SORTED order, a group is a run where consecutive gaps are <= limit.
 *
 *  HOW TO THINK ABOUT IT
 *      [1,7,6,18,2,1], limit 3
 *      sorted values: 1 1 2 | 6 7 | 18          (gap 2→6 is 4 > 3: new group)
 *      group {1,1,2} sits at indexes {0,4,5} -> write 1,1,2 there in index order
 *      group {6,7}   sits at indexes {1,2}   -> 6,7
 *      group {18}    at index 3              -> [1,6,7,18,1,2]
 *
 *  APPROACH 1 · BRUTE FORCE — BFS over reachable arrays (tiny n)   Time exponential
 *  APPROACH 2 · SORT, GROUP RUNS, ASSIGN SORTED VALUES (best)      Time O(n log n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS:   "Explore every array reachable by allowed swaps and keep the smallest: exponential."
 *    Group: "Sort indexes by value. Consecutive values within limit belong to the same group
 *            (swaps chain through intermediate values). Within a group the values can go to any
 *            of the group's positions, so I place the group's values in ascending order into its
 *            positions sorted ascending. O(n log n)."
 *
 *  EDGE CASES   limit large (one group = fully sorted); limit 0 (only equal values swap).
 * ============================================================================
 */

import java.util.*;

public class X05_LexSmallestArraySwaps {

    static int[] lexBFS(int[] nums, int limit) {
        String best = null;
        int[] bestArr = nums;
        Set<String> seen = new HashSet<>();
        Deque<int[]> q = new ArrayDeque<>();
        q.add(nums.clone());
        seen.add(Arrays.toString(nums));
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            if (bestArr == nums || compare(cur, bestArr) < 0) bestArr = cur;
            for (int i = 0; i < cur.length; i++)
                for (int j = i + 1; j < cur.length; j++)
                    if (Math.abs(cur[i] - cur[j]) <= limit) {
                        int[] nx = cur.clone();
                        int t = nx[i]; nx[i] = nx[j]; nx[j] = t;
                        if (seen.add(Arrays.toString(nx))) q.add(nx);
                    }
        }
        return bestArr;
    }
    static int compare(int[] a, int[] b) { for (int i = 0; i < a.length; i++) if (a[i] != b[i]) return Integer.compare(a[i], b[i]); return 0; }

    static int[] lexicographicallySmallestArray(int[] nums, int limit) {
        int n = nums.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, Comparator.comparingInt(i -> nums[i]));
        int[] out = new int[n];
        for (int s = 0; s < n; ) {
            int e = s + 1;
            while (e < n && nums[idx[e]] - nums[idx[e - 1]] <= limit) e++;   // group = idx[s..e)
            Integer[] positions = Arrays.copyOfRange(idx, s, e);
            Arrays.sort(positions);                                           // group's slots in index order
            for (int k = 0; k < positions.length; k++) out[positions[k]] = nums[idx[s + k]];   // smallest value -> earliest slot
            s = e;
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{1, 3, 5, 8, 9}, lexicographicallySmallestArray(new int[]{1, 5, 3, 9, 8}, 2));
        check("example 2", new int[]{1, 6, 7, 18, 1, 2}, lexicographicallySmallestArray(new int[]{1, 7, 6, 18, 2, 1}, 3));
        check("example 3", new int[]{1, 7, 28, 19, 10}, lexicographicallySmallestArray(new int[]{1, 7, 28, 19, 10}, 3));
        Random r = new Random(5);
        for (int t = 0; t < 200; t++) {
            int[] a = randArray(r, 1 + r.nextInt(6), 1, 12);
            int limit = r.nextInt(4);
            same(Arrays.toString(a) + " limit=" + limit, lexBFS(a, limit), lexicographicallySmallestArray(a, limit));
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
