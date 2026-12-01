/*
 * ============================================================================
 *  HARD 03 : SMALLEST RANGE COVERING ELEMENTS FROM K LISTS  (revisited)   LeetCode #632
 *  https://leetcode.com/problems/smallest-range-covering-elements-from-k-lists/
 *  Stage 6 · Pattern 55 · K-way Merge (heap)
 *  Run:  java H03_SmallestRangeKLists.java
 *  Full write-up (merge + sliding window vs heap):
 *    03-Sorting-and-Searching/31-K-way-Merge/Hard/H02_SmallestRangeKLists.java
 * ============================================================================
 *
 *  WHY IT'S A K-WAY MERGE
 *    A range containing one element from each list = a choice of one "head" per list; the
 *    range is [min head, max head]. Heap of heads gives the min; track the max separately.
 *    To have any chance of a smaller range, the MIN must advance (moving any other head only
 *    raises the max) -> pop the min, push its successor, update max. Stop when a list runs out.
 *      [[4,10,15,24,26],[0,9,12,20],[5,18,22,30]] -> [20,24]
 *
 *  APPROACH 1 · MERGE ALL + SLIDING WINDOW (full write-up)   Time O(N log N)
 *  APPROACH 2 · HEAP OF HEADS + RUNNING MAX (pattern)        Time O(N log k)  Space O(k)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Start with every list's first element: the heap gives the minimum, I track the maximum. The
 *     only move that can shrink the range is advancing the list holding the minimum, so I pop it,
 *     push its next element, update the max, and record the best range until a list is exhausted."
 * ============================================================================
 */

import java.util.*;

public class H03_SmallestRangeKLists {

    static int[] brute(List<List<Integer>> lists) {
        List<int[]> all = new ArrayList<>();                         // {value, list}
        for (int i = 0; i < lists.size(); i++) for (int v : lists.get(i)) all.add(new int[]{v, i});
        int[] best = null;
        for (int[] a : all) for (int[] b : all) {
            if (a[0] > b[0]) continue;
            boolean ok = true;
            for (List<Integer> l : lists) { boolean has = false; for (int v : l) if (v >= a[0] && v <= b[0]) { has = true; break; } if (!has) { ok = false; break; } }
            if (ok && (best == null || b[0] - a[0] < best[1] - best[0] || (b[0] - a[0] == best[1] - best[0] && a[0] < best[0]))) best = new int[]{a[0], b[0]};
        }
        return best;
    }

    static int[] smallestRange(List<List<Integer>> nums) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);   // {value, list, index}
        int max = Integer.MIN_VALUE;
        for (int i = 0; i < nums.size(); i++) { int v = nums.get(i).get(0); pq.offer(new int[]{v, i, 0}); max = Math.max(max, v); }
        int[] best = {pq.peek()[0], max};
        while (true) {
            int[] top = pq.poll();
            if (max - top[0] < best[1] - best[0]) best = new int[]{top[0], max};
            List<Integer> l = nums.get(top[1]);
            if (top[2] + 1 == l.size()) return best;                // this list is exhausted
            int next = l.get(top[2] + 1);
            max = Math.max(max, next);
            pq.offer(new int[]{next, top[1], top[2] + 1});
        }
    }

    public static void main(String[] args) {
        check("example 1", new int[]{20, 24}, smallestRange(List.of(List.of(4, 10, 15, 24, 26), List.of(0, 9, 12, 20), List.of(5, 18, 22, 30))));
        check("example 2", new int[]{1, 1}, smallestRange(List.of(List.of(1, 2, 3), List.of(1, 2, 3), List.of(1, 2, 3))));
        Random r = new Random(169);
        for (int t = 0; t < 300; t++) {
            int k = 1 + r.nextInt(4);
            List<List<Integer>> lists = new ArrayList<>();
            for (int i = 0; i < k; i++) { int[] a = randArray(r, 1 + r.nextInt(5), -10, 10); Arrays.sort(a); List<Integer> l = new ArrayList<>(); for (int x : a) l.add(x); lists.add(l); }
            same("random", brute(lists), smallestRange(lists));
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
