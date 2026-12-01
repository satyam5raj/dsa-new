/*
 * ============================================================================
 *  MEDIUM 02 : PROCESS TASKS USING SERVERS                    LeetCode #1882
 *  https://leetcode.com/problems/process-tasks-using-servers/
 *  Stage 6 · Pattern 54 · Two Heaps
 *  Run:  java M02_ProcessTasksServers.java
 * ============================================================================
 *
 *  PROBLEM
 *    servers[i] = weight; tasks[j] = duration, task j arrives at second j. A free server
 *    with the SMALLEST weight (then smallest index) takes the next waiting task. If none
 *    is free, tasks wait (in order) until one frees up. Return the server for each task.
 *      servers [3,3,2], tasks [1,2,3,2,1,2] -> [2,2,0,2,1,2]
 *
 *  HOW TO THINK ABOUT IT
 *    Two pools of servers, each a heap ordered by what we need next:
 *      free = min heap by (weight, index)
 *      busy = min heap by (freeAt time, weight, index)
 *    For task j at time t = max(j, time when something is free):
 *      move every busy server with freeAt <= t into free;
 *      if free is empty, jump t to busy.peek().freeAt (and move all freed at that time);
 *      assign free.poll(), push it to busy with freeAt = t + tasks[j].
 *    Use long for times (up to 2·10^5 · 2·10^5).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Simulate second by second, scanning all servers each time -> O(T · n), T can be huge.
 *    2. Two heaps with time jumps -> O((n + m) log n).
 *
 *  APPROACH 1 · SCAN SERVERS PER TASK, TICK THE CLOCK    Time O(m · n + idle time)
 *  APPROACH 2 · FREE / BUSY HEAPS (best)                 Time O((n + m) log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "For each task, look at all servers for the best one free at the current time; if none,
 *           advance time to the earliest finish."
 *    Heaps:"Free servers in a heap by (weight, index), busy ones by (finish time, weight, index).
 *           Before each task, release finished servers; if none are free, jump the clock to the
 *           earliest finish. Then assign the best free server."
 *
 *  EDGE CASES   several servers finish at the same time (all must be released before choosing).
 * ============================================================================
 */

import java.util.*;

public class M02_ProcessTasksServers {

    static int[] viaScan(int[] servers, int[] tasks) {
        int n = servers.length;
        long[] freeAt = new long[n];
        int[] res = new int[tasks.length];
        long time = 0;
        for (int j = 0; j < tasks.length; j++) {
            time = Math.max(time, j);
            long earliest = Long.MAX_VALUE;
            for (long f : freeAt) earliest = Math.min(earliest, f);
            time = Math.max(time, earliest);
            int best = -1;
            for (int i = 0; i < n; i++)
                if (freeAt[i] <= time && (best == -1 || servers[i] < servers[best])) best = i;   // index order breaks ties
            res[j] = best;
            freeAt[best] = time + tasks[j];
        }
        return res;
    }

    static int[] assignTasks(int[] servers, int[] tasks) {
        PriorityQueue<int[]> free = new PriorityQueue<>((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);          // {weight, idx}
        PriorityQueue<long[]> busy = new PriorityQueue<>((a, b) -> a[0] != b[0] ? Long.compare(a[0], b[0])
                : a[1] != b[1] ? Long.compare(a[1], b[1]) : Long.compare(a[2], b[2]));                                     // {freeAt, weight, idx}
        for (int i = 0; i < servers.length; i++) free.offer(new int[]{servers[i], i});
        int[] res = new int[tasks.length];
        long time = 0;
        for (int j = 0; j < tasks.length; j++) {
            time = Math.max(time, j);
            if (free.isEmpty()) time = Math.max(time, busy.peek()[0]);   // jump to the next finish
            while (!busy.isEmpty() && busy.peek()[0] <= time) { long[] b = busy.poll(); free.offer(new int[]{(int) b[1], (int) b[2]}); }
            int[] s = free.poll();
            res[j] = s[1];
            busy.offer(new long[]{time + tasks[j], s[0], s[1]});
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{2, 2, 0, 2, 1, 2}, assignTasks(new int[]{3, 3, 2}, new int[]{1, 2, 3, 2, 1, 2}));
        check("example 2", new int[]{1, 4, 1, 4, 1, 3, 2}, assignTasks(new int[]{5, 1, 4, 3, 2}, new int[]{2, 1, 2, 4, 5, 2, 1}));
        Random r = new Random(159);
        for (int t = 0; t < 300; t++) {
            int[] s = randArray(r, 1 + r.nextInt(6), 1, 5), tk = randArray(r, 1 + r.nextInt(20), 1, 8);
            same("random", viaScan(s, tk), assignTasks(s, tk));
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
