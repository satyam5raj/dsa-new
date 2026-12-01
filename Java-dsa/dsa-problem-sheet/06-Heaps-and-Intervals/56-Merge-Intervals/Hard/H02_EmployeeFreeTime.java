/*
 * ============================================================================
 *  HARD 02 : EMPLOYEE FREE TIME                               LeetCode #759 (premium)
 *  https://leetcode.com/problems/employee-free-time/
 *  Stage 6 · Pattern 56 · Merge Intervals
 *  Run:  java H02_EmployeeFreeTime.java
 * ============================================================================
 *
 *  PROBLEM
 *    schedule[i] = employee i's working intervals, sorted and non-overlapping. Return the
 *    finite intervals when EVERY employee is free (positive length), sorted.
 *      [[[1,2],[5,6]],[[1,3]],[[4,10]]] -> [[3,4]]
 *      [[[1,3],[6,7]],[[2,4]],[[2,5],[9,12]]] -> [[5,6],[7,9]]
 *
 *  HOW TO THINK ABOUT IT
 *    Free time for all = gaps in the UNION of all working intervals.
 *    1. Flatten, sort by start, merge, output gaps between consecutive merged blocks.
 *    2. Each employee's list is already sorted -> k-way merge with a heap of heads (no full
 *       sort): pop the earliest-starting interval; if its start > current end, that's a gap.
 *
 *        all sorted: [1,2] [1,3] [4,10] [5,6] -> union [1,3] [4,10] -> gap [3,4]
 *
 *  APPROACH 1 · FLATTEN + SORT + MERGE                   Time O(N log N)
 *  APPROACH 2 · HEAP K-WAY MERGE OF SCHEDULES (best)     Time O(N log k)  Space O(k)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort: "Put every interval in one list, sort by start, sweep keeping the furthest end; whenever
 *           the next start is beyond it, that gap is common free time."
 *    Heap: "Each employee's schedule is sorted, so I merge the k lists with a heap of heads,
 *           running the same sweep on the merged order."
 *
 *  EDGE CASES   touching intervals ([1,3],[3,5]) leave no gap; a single employee.
 * ============================================================================
 */

import java.util.*;

public class H02_EmployeeFreeTime {

    static List<List<Integer>> viaSort(int[][][] schedule) {
        List<int[]> all = new ArrayList<>();
        for (int[][] emp : schedule) all.addAll(Arrays.asList(emp));
        all.sort((a, b) -> a[0] - b[0]);
        List<List<Integer>> res = new ArrayList<>();
        int end = all.get(0)[1];
        for (int[] iv : all) {
            if (iv[0] > end) res.add(List.of(end, iv[0]));
            end = Math.max(end, iv[1]);
        }
        return res;
    }

    static List<List<Integer>> employeeFreeTime(int[][][] schedule) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> schedule[a[0]][a[1]][0] - schedule[b[0]][b[1]][0]);   // {employee, index}
        for (int e = 0; e < schedule.length; e++) if (schedule[e].length > 0) pq.offer(new int[]{e, 0});
        List<List<Integer>> res = new ArrayList<>();
        int end = Integer.MIN_VALUE;
        while (!pq.isEmpty()) {
            int[] h = pq.poll();
            int[] iv = schedule[h[0]][h[1]];
            if (end != Integer.MIN_VALUE && iv[0] > end) res.add(List.of(end, iv[0]));
            end = Math.max(end, iv[1]);
            if (h[1] + 1 < schedule[h[0]].length) pq.offer(new int[]{h[0], h[1] + 1});
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of(List.of(3, 4)), employeeFreeTime(new int[][][]{{{1, 2}, {5, 6}}, {{1, 3}}, {{4, 10}}}));
        check("example 2", List.of(List.of(5, 6), List.of(7, 9)), employeeFreeTime(new int[][][]{{{1, 3}, {6, 7}}, {{2, 4}}, {{2, 5}, {9, 12}}}));
        Random r = new Random(177);
        for (int t = 0; t < 300; t++) {
            int k = 1 + r.nextInt(4);
            int[][][] s = new int[k][][];
            for (int e = 0; e < k; e++) {
                List<int[]> l = new ArrayList<>(); int x = r.nextInt(5);
                for (int c = 1 + r.nextInt(4); c > 0; c--) { int a = x, b = a + 1 + r.nextInt(4); l.add(new int[]{a, b}); x = b + 1 + r.nextInt(4); }
                s[e] = l.toArray(new int[0][]);
            }
            same("random", viaSort(s), employeeFreeTime(s));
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
