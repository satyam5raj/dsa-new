/*
 * ============================================================================
 *  HARD 02 : COURSE SCHEDULE III  (revisited as greedy with heap)   LeetCode #630
 *  https://leetcode.com/problems/course-schedule-iii/
 *  Stage 8 · Pattern 89 · Greedy with Heap
 *  Run:  java H02_CourseScheduleIII.java
 *  Full write-up (subsets, DP, retroactive heap): 08-Greedy/84-Interval-Scheduling/Hard/H02_CourseScheduleIII.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    courses[i] = [duration, lastDay]; maximise the number taken. Process by deadline, tentatively take
 *    every course; if the total time passes the deadline, DROP the longest course taken so far (max-heap).
 *    The heap lets us UNDO the worst earlier choice — the "retroactive greedy" flavour of this pattern.
 *      [[100,200],[200,1300],[1000,1250],[2000,3200]] -> 3      [[1,2]] -> 1      [[3,2],[4,3]] -> 0
 *
 *  APPROACH 1 · ALL SUBSETS, CHECK IN DEADLINE ORDER     Time O(2^n · n log n)
 *  APPROACH 2 · DEADLINE SORT + MAX-HEAP OF DURATIONS    Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Courses taken should run in deadline order. I add each course; if I've overrun its deadline, I
 *     remove the longest course I've taken — same count, but the most time freed for the future."
 * ============================================================================
 */

import java.util.*;

public class H02_CourseScheduleIII {

    static int subsets(int[][] c) {
        int[][] s = c.clone(); Arrays.sort(s, (a, b) -> a[1] - b[1]); int n = s.length, best = 0;
        for (int m = 0; m < 1 << n; m++) { int time = 0, cnt = 0; boolean ok = true; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { time += s[i][0]; cnt++; if (time > s[i][1]) { ok = false; break; } } if (ok) best = Math.max(best, cnt); }
        return best;
    }

    static int scheduleCourse(int[][] courses) {
        int[][] c = courses.clone();
        Arrays.sort(c, (a, b) -> a[1] - b[1]);
        PriorityQueue<Integer> taken = new PriorityQueue<>(Collections.reverseOrder());
        int time = 0;
        for (int[] x : c) {
            taken.offer(x[0]); time += x[0];
            if (time > x[1]) time -= taken.poll();          // undo the longest choice
        }
        return taken.size();
    }

    public static void main(String[] args) {
        check("example 1", 3, scheduleCourse(new int[][]{{100, 200}, {200, 1300}, {1000, 1250}, {2000, 3200}}));
        check("example 2", 1, scheduleCourse(new int[][]{{1, 2}}));
        check("example 3", 0, scheduleCourse(new int[][]{{3, 2}, {4, 3}}));
        Random r = new Random(411);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(9); int[][] c = new int[n][]; for (int i = 0; i < n; i++) c[i] = new int[]{1 + r.nextInt(8), 1 + r.nextInt(20)};
            same("random", subsets(c), scheduleCourse(c));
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
