/*
 * ============================================================================
 *  HARD 01 : PANCAKE SORTING                                  LeetCode #969
 *  https://leetcode.com/problems/pancake-sorting/
 *  Stage 1 · Pattern 12 · Sorting Fundamentals
 *  Run:  java H01_PancakeSorting.java
 * ============================================================================
 *
 *  PROBLEM
 *    arr is a permutation of 1..n. The only operation is a "pancake flip":
 *    choose k and reverse arr[0..k-1]. Return a list of k's that sorts arr, using
 *    at most 10·n flips (any valid answer is accepted).
 *      [3,2,4,1] -> e.g. [4,2,4,3]
 *
 *  HOW TO THINK ABOUT IT
 *    Like selection sort, but you can only move things through the FRONT:
 *    to put the largest unsorted value m at position m-1:
 *      1. flip it to the front   (k = its index + 1)
 *      2. flip it to position m-1 (k = m)
 *
 *      [3 2 4 1]   max 4 at idx 2: flip 3 -> [4 2 3 1], flip 4 -> [1 3 2 4]
 *      [1 3 2 | 4] max 3 at idx 1: flip 2 -> [3 1 2],   flip 3 -> [2 1 3]
 *      [2 1 | 3 4] max 2 at idx 0: flip 1 (no-op, skip), flip 2 -> [1 2]
 *    At most 2 flips per value -> <= 2n flips.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute / optimal-count: BFS over permutations, each edge a flip, finds the
 *       MINIMUM number of flips. Exponential (n! states) — only for tiny n, and the
 *       problem doesn't ask for the minimum (that's NP-hard in general).
 *    2. Greedy "bring max to front, then to its place": O(n^2) time, <= 2n flips.
 *    3. Skip useless flips (max already in place, or already at the front).
 *
 *  APPROACH 1 · BFS FOR THE MINIMUM FLIPS                 Time O(n! · n^2)  Space O(n!)
 *  APPROACH 2 · PLACE THE MAX WITH 2 FLIPS (best)         Time O(n^2)       Flips <= 2n
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    We don't need the fewest flips, only <= 10n. Fixing one value per round
 *    with two flips is simple, guaranteed, and polynomial.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS:    "If they wanted the minimum, I'd BFS over permutations: factorial states."
 *    Greedy: "For size m from n down to 2, find where m is, flip it to the front, then flip
 *             the first m elements so it lands at position m−1. That's at most 2 flips per
 *             value, 2n total, O(n^2) time. I skip a flip when it would do nothing."
 *
 *  EDGE CASES   already sorted -> []; n = 1.
 * ============================================================================
 */

import java.util.*;

public class H01_PancakeSorting {

    static void flip(int[] a, int k) {
        for (int L = 0, R = k - 1; L < R; L++, R--) { int t = a[L]; a[L] = a[R]; a[R] = t; }
    }

    // APPROACH 1: BFS for the minimum number of flips (tiny n only)
    static List<Integer> pancakeSortBFS(int[] arr) {
        int n = arr.length;
        int[] goal = arr.clone();
        Arrays.sort(goal);
        Map<String, List<Integer>> path = new HashMap<>();
        Deque<int[]> q = new ArrayDeque<>();
        path.put(Arrays.toString(arr), new ArrayList<>());
        q.add(arr.clone());
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            List<Integer> p = path.get(Arrays.toString(cur));
            if (Arrays.equals(cur, goal)) return p;
            for (int k = 2; k <= n; k++) {
                int[] nx = cur.clone();
                flip(nx, k);
                String key = Arrays.toString(nx);
                if (!path.containsKey(key)) {
                    List<Integer> np = new ArrayList<>(p);
                    np.add(k);
                    path.put(key, np);
                    q.add(nx);
                }
            }
        }
        return List.of();
    }

    // APPROACH 2: place the max with at most two flips
    static List<Integer> pancakeSort(int[] arr) {
        int[] a = arr.clone();
        List<Integer> flips = new ArrayList<>();
        for (int m = a.length; m >= 2; m--) {
            int idx = 0;
            while (a[idx] != m) idx++;
            if (idx == m - 1) continue;                    // already in place
            if (idx > 0) { flip(a, idx + 1); flips.add(idx + 1); }   // bring m to the front
            flip(a, m); flips.add(m);                      // send it to position m-1
        }
        return flips;
    }

    static boolean sortsIt(int[] arr, List<Integer> flips) {
        int[] a = arr.clone();
        for (int k : flips) flip(a, k);
        for (int i = 0; i < a.length; i++) if (a[i] != i + 1) return false;
        return flips.size() <= 10 * arr.length;
    }

    public static void main(String[] args) {
        check("[3,2,4,1] sorted by greedy", true, sortsIt(new int[]{3, 2, 4, 1}, pancakeSort(new int[]{3, 2, 4, 1})));
        check("[1,2,3] needs no flips", List.of(), pancakeSort(new int[]{1, 2, 3}));
        check("BFS min flips for [3,2,4,1]", 3, pancakeSortBFS(new int[]{3, 2, 4, 1}).size());
        Random r = new Random(8);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(6);
            List<Integer> p = new ArrayList<>();
            for (int i = 1; i <= n; i++) p.add(i);
            Collections.shuffle(p, r);
            int[] a = p.stream().mapToInt(Integer::intValue).toArray();
            List<Integer> greedy = pancakeSort(a), bfs = pancakeSortBFS(a);
            same("greedy sorts " + Arrays.toString(a), true, sortsIt(a, greedy));
            same("bfs sorts", true, sortsIt(a, bfs));
            same("bfs is never longer", true, bfs.size() <= greedy.size());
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
