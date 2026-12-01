/*
 * ============================================================================
 *  HARD 02 : SMALLEST RANGE COVERING ELEMENTS FROM K LISTS    LeetCode #632
 *  https://leetcode.com/problems/smallest-range-covering-elements-from-k-lists/
 *  Stage 3 · Pattern 31 · K-way Merge
 *  Run:  java H02_SmallestRangeKLists.java
 * ============================================================================
 *
 *  PROBLEM
 *    k sorted lists. Find the smallest range [a, b] that includes at least one number
 *    from EACH list. Smaller means b - a smaller, then a smaller.
 *      [[4,10,15,24,26],[0,9,12,20],[5,18,22,30]] -> [20,24]
 *
 *  HOW TO THINK ABOUT IT
 *    Hold exactly one pointer per list. The current range is [min of pointed values,
 *    max of pointed values]. To possibly shrink it, the only useful move is to advance
 *    the list holding the MINIMUM (advancing anything else only grows the max).
 *    Min-heap gives the minimum; track the max separately as values are pushed.
 *
 *      pointers 4, 0, 5      range [0, 5]   -> advance list 2 (0 -> 9)
 *      pointers 4, 9, 5      range [4, 9]   -> advance list 1 (4 -> 10)
 *      pointers 10, 9, 5     range [5, 10]  -> advance list 3 ...
 *      ... best found: [20, 24]
 *    Stop when the list holding the minimum is exhausted (no more full coverage).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every pair (a from some list, b >= a) as the range, check coverage
 *       -> huge. Slightly better: for each candidate start a, find the smallest end.
 *    2. Merge all values tagged with their list, then a sliding window over the merged
 *       array that covers all k lists -> O(N log N).
 *    3. K-way merge with a heap of current heads + running max -> O(N log k).
 *
 *  APPROACH 1 · BRUTE FORCE — every start, best end for it        Time O(N · k · log n)
 *  APPROACH 2 · MERGE + SLIDING WINDOW COVERING ALL LISTS         Time O(N log N)  Space O(N)
 *  APPROACH 3 · HEAP OF HEADS + RUNNING MAX (best)                Time O(N log k)  Space O(k)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The heap walks the values in sorted order exactly like a k-way merge, keeping a
 *    "window" of exactly one element per list at all times.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "For each candidate left end, binary search each list for the first value >= it;
 *             the right end is the max of those. Try every value as the left end."
 *    Window: "Merge everything into one sorted array tagged by list id; then the minimum window
 *             containing all k ids (like minimum window substring) is the answer."
 *    Heap:   "One pointer per list in a min-heap, plus the current max. The range is
 *             [heap min, max]. Advance the list with the min, update max, repeat until that
 *             list runs out. O(N log k)."
 *
 *  EDGE CASES   one list (range of one element); identical values across lists.
 * ============================================================================
 */

import java.util.*;

public class H02_SmallestRangeKLists {

    static boolean better(int a, int b, int[] best) { return best == null || b - a < best[1] - best[0] || (b - a == best[1] - best[0] && a < best[0]); }

    static int[] smallestRangeBrute(List<List<Integer>> lists) {
        int[] best = null;
        for (List<Integer> src : lists)
            for (int a : src) {
                int b = Integer.MIN_VALUE;
                boolean ok = true;
                for (List<Integer> l : lists) {
                    int idx = Collections.binarySearch(l, a);
                    if (idx < 0) idx = -idx - 1;
                    else while (idx > 0 && l.get(idx - 1) == a) idx--;
                    if (idx == l.size()) { ok = false; break; }
                    b = Math.max(b, l.get(idx));
                }
                if (ok && better(a, b, best)) best = new int[]{a, b};
            }
        return best;
    }

    static int[] smallestRangeWindow(List<List<Integer>> lists) {
        List<int[]> all = new ArrayList<>();                    // {value, list}
        for (int i = 0; i < lists.size(); i++) for (int v : lists.get(i)) all.add(new int[]{v, i});
        all.sort(Comparator.comparingInt(x -> x[0]));
        int k = lists.size(), covered = 0;
        int[] cnt = new int[k], best = null;
        for (int L = 0, R = 0; R < all.size(); R++) {
            if (cnt[all.get(R)[1]]++ == 0) covered++;
            while (covered == k) {
                if (better(all.get(L)[0], all.get(R)[0], best)) best = new int[]{all.get(L)[0], all.get(R)[0]};
                if (--cnt[all.get(L++)[1]] == 0) covered--;
            }
        }
        return best;
    }

    static int[] smallestRange(List<List<Integer>> lists) {
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(x -> x[0]));   // {value, list, index}
        int max = Integer.MIN_VALUE;
        for (int i = 0; i < lists.size(); i++) { int v = lists.get(i).get(0); pq.offer(new int[]{v, i, 0}); max = Math.max(max, v); }
        int[] best = null;
        while (true) {
            int[] top = pq.poll();                                // current minimum
            if (better(top[0], max, best)) best = new int[]{top[0], max};
            List<Integer> l = lists.get(top[1]);
            if (top[2] + 1 == l.size()) return best;              // this list is exhausted
            int next = l.get(top[2] + 1);
            pq.offer(new int[]{next, top[1], top[2] + 1});
            max = Math.max(max, next);
        }
    }

    public static void main(String[] args) {
        List<List<Integer>> ex = List.of(List.of(4, 10, 15, 24, 26), List.of(0, 9, 12, 20), List.of(5, 18, 22, 30));
        check("example 1", new int[]{20, 24}, smallestRange(ex));
        check("example 2", new int[]{1, 1}, smallestRange(List.of(List.of(1, 2, 3), List.of(1, 2, 3), List.of(1, 2, 3))));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            List<List<Integer>> ls = new ArrayList<>();
            for (int i = 1 + r.nextInt(4); i > 0; i--) {
                int[] a = randArray(r, 1 + r.nextInt(5), -10, 10);
                Arrays.sort(a);
                ls.add(Arrays.stream(a).boxed().toList());
            }
            int[] want = smallestRangeBrute(ls);
            same("window", want, smallestRangeWindow(ls));
            same("heap #" + t, want, smallestRange(ls));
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
