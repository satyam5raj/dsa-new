/*
 * ============================================================================
 *  MEDIUM 04 : SINGLE-THREADED CPU                            LeetCode #1834
 *  https://leetcode.com/problems/single-threaded-cpu/
 *  Stage 8 · Pattern 89 · Greedy with Heap
 *  Run:  java M04_SingleThreadedCPU.java
 * ============================================================================
 *
 *  PROBLEM
 *    tasks[i] = [enqueueTime, processingTime]. A single CPU: when idle, it picks among AVAILABLE tasks
 *    the one with the shortest processing time (ties: smaller index), runs it to completion. If none are
 *    available it waits for the next one. Return the order of task indices.
 *      [[1,2],[2,4],[3,2],[4,1]] -> [0,2,3,1]
 *      [[7,10],[7,12],[7,5],[7,4],[7,2]] -> [4,3,2,0,1]
 *
 *  HOW TO THINK ABOUT IT
 *    Candidates appear over time -> sort task indices by enqueueTime and push them into a min-heap keyed
 *    by (processingTime, index) once time >= enqueueTime. If the heap is empty, jump time forward to the
 *    next enqueueTime. Use long for time (up to 10^5 · 10^9).
 *
 *  APPROACH 1 · RESCAN ALL UNFINISHED TASKS EACH STEP    Time O(n^2)
 *  APPROACH 2 · SORT BY ENQUEUE + MIN-HEAP (best)        Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Two orders matter: arrival order to know who's available, and (duration, index) to choose among the
 *     available. I sort by arrival and stream tasks into a min-heap as the clock passes them; when idle
 *     with an empty heap, I fast-forward the clock."
 *
 *  EDGE CASES   gaps where the CPU idles; identical tasks (index tie-break); overflow of time.
 * ============================================================================
 */

import java.util.*;

public class M04_SingleThreadedCPU {

    static int[] rescan(int[][] t) {
        int n = t.length; boolean[] done = new boolean[n]; int[] out = new int[n]; long time = 0;
        for (int k = 0; k < n; k++) {
            int pick = -1;
            for (int i = 0; i < n; i++) if (!done[i] && t[i][0] <= time && (pick < 0 || t[i][1] < t[pick][1])) pick = i;
            if (pick < 0) { long next = Long.MAX_VALUE; for (int i = 0; i < n; i++) if (!done[i]) next = Math.min(next, t[i][0]); time = next; k--; continue; }
            done[pick] = true; out[k] = pick; time += t[pick][1];
        }
        return out;
    }

    static int[] getOrder(int[][] tasks) {
        int n = tasks.length;
        Integer[] byArrival = new Integer[n];
        for (int i = 0; i < n; i++) byArrival[i] = i;
        Arrays.sort(byArrival, Comparator.comparingInt(i -> tasks[i][0]));
        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> tasks[a][1] != tasks[b][1] ? tasks[a][1] - tasks[b][1] : a - b);
        int[] order = new int[n];
        long time = 0; int next = 0, k = 0;
        while (k < n) {
            if (pq.isEmpty() && time < tasks[byArrival[next]][0]) time = tasks[byArrival[next]][0];   // idle: jump
            while (next < n && tasks[byArrival[next]][0] <= time) pq.offer(byArrival[next++]);
            int cur = pq.poll();
            order[k++] = cur;
            time += tasks[cur][1];
        }
        return order;
    }

    public static void main(String[] args) {
        check("example 1", "[0, 2, 3, 1]", Arrays.toString(getOrder(new int[][]{{1, 2}, {2, 4}, {3, 2}, {4, 1}})));
        check("example 2", "[4, 3, 2, 0, 1]", Arrays.toString(getOrder(new int[][]{{7, 10}, {7, 12}, {7, 5}, {7, 4}, {7, 2}})));
        Random r = new Random(409);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(10); int[][] a = new int[n][]; for (int i = 0; i < n; i++) a[i] = new int[]{1 + r.nextInt(15), 1 + r.nextInt(5)};
            same("random", Arrays.toString(rescan(a)), Arrays.toString(getOrder(a)));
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
