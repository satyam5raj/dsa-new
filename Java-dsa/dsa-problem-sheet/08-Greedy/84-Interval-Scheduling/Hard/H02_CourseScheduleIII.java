/*
 * ============================================================================
 *  HARD 02 : COURSE SCHEDULE III                              LeetCode #630
 *  https://leetcode.com/problems/course-schedule-iii/
 *  Stage 8 · Pattern 84 · Interval Scheduling
 *  Run:  java H02_CourseScheduleIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    courses[i] = [duration, lastDay]: must be taken continuously and finished by lastDay, one at a
 *    time, starting at day 1. Maximum number of courses.
 *      [[100,200],[200,1300],[1000,1250],[2000,3200]] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    For any FIXED set of courses, taking them in order of deadline (earliest deadline first) is
 *    optimal. So process courses by lastDay, keeping a schedule:
 *        add the course (time += duration, push duration into a MAX-heap);
 *        if time > lastDay: drop the LONGEST course taken so far (pop the heap max).
 *    Dropping the longest keeps the count the same as before this course but frees the most time.
 *
 *        sorted by deadline: [100,200] [1000,1250] [200,1300] [2000,3200]
 *        time 100 ✓, 1100 ✓, 1300 ✓, 3300 > 3200 -> drop 2000 -> 3 courses
 *
 *  APPROACH 1 · ALL SUBSETS + EDF CHECK (tiny)           Time O(2^n · n log n)
 *  APPROACH 2 · DP OVER (course, time) IN DEADLINE ORDER Time O(n · maxDay)
 *  APPROACH 3 · DEADLINE ORDER + MAX-HEAP (best)         Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Sort by deadline. Greedily take each course; if the total time breaks this deadline, remove the
 *     longest course in the heap. The count never decreases and the time used is as small as possible
 *     for that count."
 *
 *  EDGE CASES   duration > lastDay (can never be taken); ties in deadline.
 * ============================================================================
 */

import java.util.*;

public class H02_CourseScheduleIII {

    static int brute(int[][] c) {
        int n = c.length, best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            List<int[]> l = new ArrayList<>(); for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) l.add(c[i]);
            l.sort((a, b) -> a[1] - b[1]);
            int time = 0; boolean ok = true; for (int[] x : l) { time += x[0]; if (time > x[1]) { ok = false; break; } }
            if (ok) best = Math.max(best, l.size());
        }
        return best;
    }

    static int viaDP(int[][] courses) {
        int[][] c = courses.clone(); Arrays.sort(c, (a, b) -> a[1] - b[1]);
        int maxDay = 0; for (int[] x : c) maxDay = Math.max(maxDay, x[1]);
        int[] dp = new int[maxDay + 1];                               // dp[t] = most courses finishing exactly by time t
        Arrays.fill(dp, -1); dp[0] = 0;
        for (int[] x : c) for (int t = x[1]; t >= x[0]; t--) if (dp[t - x[0]] >= 0) dp[t] = Math.max(dp[t], dp[t - x[0]] + 1);
        int best = 0; for (int v : dp) best = Math.max(best, v); return best;
    }

    static int scheduleCourse(int[][] courses) {
        int[][] c = courses.clone(); Arrays.sort(c, (a, b) -> a[1] - b[1]);
        PriorityQueue<Integer> taken = new PriorityQueue<>(Collections.reverseOrder());
        int time = 0;
        for (int[] x : c) {
            time += x[0]; taken.offer(x[0]);
            if (time > x[1]) time -= taken.poll();                    // drop the longest course
        }
        return taken.size();
    }

    public static void main(String[] args) {
        check("example 1", 3, scheduleCourse(new int[][]{{100, 200}, {200, 1300}, {1000, 1250}, {2000, 3200}}));
        check("example 2", 1, scheduleCourse(new int[][]{{1, 2}}));
        check("example 3", 0, scheduleCourse(new int[][]{{3, 2}, {4, 3}}));
        Random r = new Random(380);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(9); int[][] c = new int[n][];
            for (int i = 0; i < n; i++) c[i] = new int[]{1 + r.nextInt(6), 1 + r.nextInt(20)};
            int want = brute(c);
            same("dp", want, viaDP(c));
            same("heap", want, scheduleCourse(c));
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
