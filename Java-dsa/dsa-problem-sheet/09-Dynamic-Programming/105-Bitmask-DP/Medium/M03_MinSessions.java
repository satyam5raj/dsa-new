/*
 * ============================================================================
 *  MEDIUM 03 : MINIMUM NUMBER OF WORK SESSIONS TO FINISH THE TASKS   LeetCode #1986
 *  https://leetcode.com/problems/minimum-number-of-work-sessions-to-finish-the-tasks/
 *  Stage 9 · Pattern 105 · Bitmask DP
 *  Run:  java M03_MinSessions.java
 * ============================================================================
 *
 *  PROBLEM
 *    n <= 14 tasks with durations; a work session lasts at most sessionTime (>= every task). A task must be
 *    finished within one session. Minimum sessions. (Bin packing, small n.)
 *      [1,2,3], 3 -> 2      [3,1,3,1,1], 8 -> 2      [1,2,3,4,5], 15 -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    dp[mask] = best (sessions, time used in the LAST session) to finish exactly the tasks in mask,
 *    compared lexicographically (fewer sessions first, then less load). Add task i:
 *        fits:  (s, load + t_i)          else: (s + 1, t_i)
 *    Why the pair works: with the same set done, fewer sessions is better, and among equal session counts
 *    a lighter last session leaves the most room.
 *
 *  APPROACH 1 · BACKTRACKING: PUT EACH TASK IN AN EXISTING SESSION OR A NEW ONE   exponential (pruned)
 *  APPROACH 2 · dp[mask] = (sessions, lastLoad) (best)                          Time O(2^n · n)
 *  (Alternative: dp over submasks that fit in one session — O(3^n).)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "For a given set of finished tasks I want the fewest sessions and, tie-breaking, the emptiest current
 *     session. Adding a task either fits in the current session or opens a new one. 2^14 masks × 14 tasks."
 *
 *  EDGE CASES   everything fits in one session; each task alone needs a session.
 * ============================================================================
 */

import java.util.*;

public class M03_MinSessions {

    static int best;
    static int backtrack(int[] t, int cap) { best = t.length; Integer[] s = Arrays.stream(t).boxed().sorted(Collections.reverseOrder()).toArray(Integer[]::new); go(s, cap, 0, new ArrayList<>()); return best; }
    private static void go(Integer[] t, int cap, int i, List<Integer> loads) {
        if (loads.size() >= best) return;
        if (i == t.length) { best = loads.size(); return; }
        for (int k = 0; k < loads.size(); k++) if (loads.get(k) + t[i] <= cap) { loads.set(k, loads.get(k) + t[i]); go(t, cap, i + 1, loads); loads.set(k, loads.get(k) - t[i]); }
        loads.add(t[i]); go(t, cap, i + 1, loads); loads.remove(loads.size() - 1);
    }

    static int minSessions(int[] tasks, int sessionTime) {
        int n = tasks.length, full = (1 << n) - 1;
        int[] sessions = new int[1 << n], load = new int[1 << n];
        Arrays.fill(sessions, Integer.MAX_VALUE);
        sessions[0] = 1; load[0] = 0;                                   // one empty session open
        for (int mask = 0; mask < full; mask++) {
            if (sessions[mask] == Integer.MAX_VALUE) continue;
            for (int i = 0; i < n; i++) {
                if ((mask >> i & 1) == 1) continue;
                int nm = mask | 1 << i, s, l;
                if (load[mask] + tasks[i] <= sessionTime) { s = sessions[mask]; l = load[mask] + tasks[i]; }
                else { s = sessions[mask] + 1; l = tasks[i]; }
                if (s < sessions[nm] || (s == sessions[nm] && l < load[nm])) { sessions[nm] = s; load[nm] = l; }
            }
        }
        return sessions[full];
    }

    public static void main(String[] args) {
        check("example 1", 2, minSessions(new int[]{1, 2, 3}, 3));
        check("example 2", 2, minSessions(new int[]{3, 1, 3, 1, 1}, 8));
        check("example 3", 1, minSessions(new int[]{1, 2, 3, 4, 5}, 15));
        Random r = new Random(524);
        for (int t = 0; t < 300; t++) { int cap = 3 + r.nextInt(10); int[] a = randArray(r, 1 + r.nextInt(9), 1, cap); same("random", backtrack(a, cap), minSessions(a, cap)); }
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
