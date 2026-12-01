/*
 * ============================================================================
 *  MEDIUM 01 : TASK SCHEDULER                                 LeetCode #621
 *  https://leetcode.com/problems/task-scheduler/
 *  Stage 8 · Pattern 89 · Greedy with Heap
 *  Run:  java M01_TaskScheduler.java
 * ============================================================================
 *
 *  PROBLEM
 *    CPU tasks labelled A–Z, each takes one interval. Identical tasks must be at least n intervals apart
 *    (idle intervals allowed). Minimum number of intervals to finish all tasks.
 *      ["A","A","A","B","B","B"], 2 -> 8   (A B idle A B idle A B)
 *      ["A","C","A","B","D","B"], 1 -> 6
 *      ["A","A","A","B","B","B"], 3 -> 10
 *
 *  HOW TO THINK ABOUT IT
 *    Simulation: at every interval run the AVAILABLE task with the most copies left (it is the one most
 *    likely to force idles later). Max-heap of counts + a queue of (count, readyTime) cooling down.
 *    Counting view: the most frequent task (count f) forces f−1 full "frames" of length n+1, plus one
 *    final slot for every task that also has count f:
 *        answer = max(len(tasks), (f − 1)·(n + 1) + numberOfTasksWithCountF)
 *    If there are enough different tasks to fill every gap, there are no idles and the answer is len.
 *
 *  APPROACH 1 · EXHAUSTIVE STATE SEARCH (BFS)            exponential (tiny inputs only)
 *  APPROACH 2 · HEAP + COOLDOWN QUEUE SIMULATION         Time O(answer · log 26)
 *  APPROACH 3 · COUNTING FORMULA (best)                  Time O(len)  Space O(26)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Heap:    "Each interval, run the most-remaining task that's not cooling down; cooled tasks re-enter
 *              the heap when their timer expires."
 *    Formula: "The most frequent task creates f−1 blocks of size n+1. Tasks tied for the max add one each
 *              at the end. If other tasks overflow the gaps, there's no idle time and it's just len."
 *
 *  EDGE CASES   n = 0 -> len; one task type; many types with equal max.
 * ============================================================================
 */

import java.util.*;

public class M01_TaskScheduler {

    // Brute: BFS over (remaining counts, cooldown left per type) — every choice of task or idle each step.
    static int brute(char[] tasks, int n) {
        int[] cnt = new int[26]; for (char c : tasks) cnt[c - 'A']++;
        List<Integer> types = new ArrayList<>(); for (int i = 0; i < 26; i++) if (cnt[i] > 0) types.add(i);
        int m = types.size(); int[] start = new int[2 * m]; for (int i = 0; i < m; i++) start[i] = cnt[types.get(i)];
        Set<String> seen = new HashSet<>(); Deque<int[]> q = new ArrayDeque<>(List.of(start)); seen.add(Arrays.toString(start));
        for (int steps = 0; ; steps++)
            for (int sz = q.size(); sz > 0; sz--) {
                int[] s = q.poll(); boolean done = true; for (int i = 0; i < m; i++) if (s[i] > 0) done = false;
                if (done) return steps;
                for (int pick = -1; pick < m; pick++) {
                    if (pick >= 0 && (s[pick] == 0 || s[m + pick] > 0)) continue;
                    int[] t = s.clone(); for (int i = 0; i < m; i++) t[m + i] = Math.max(0, t[m + i] - 1);
                    if (pick >= 0) { t[pick]--; t[m + pick] = n; }
                    if (seen.add(Arrays.toString(t))) q.add(t);
                }
            }
    }

    static int simulate(char[] tasks, int n) {
        int[] cnt = new int[26]; for (char c : tasks) cnt[c - 'A']++;
        PriorityQueue<Integer> ready = new PriorityQueue<>(Collections.reverseOrder());
        for (int c : cnt) if (c > 0) ready.offer(c);
        Deque<int[]> cooling = new ArrayDeque<>();                           // {remaining, timeReady}
        int time = 0;
        while (!ready.isEmpty() || !cooling.isEmpty()) {
            time++;
            if (!ready.isEmpty()) { int c = ready.poll() - 1; if (c > 0) cooling.add(new int[]{c, time + n}); }
            if (!cooling.isEmpty() && cooling.peek()[1] == time) ready.offer(cooling.poll()[0]);
        }
        return time;
    }

    static int leastInterval(char[] tasks, int n) {
        int[] cnt = new int[26]; for (char c : tasks) cnt[c - 'A']++;
        int f = 0, tied = 0;
        for (int c : cnt) { if (c > f) { f = c; tied = 1; } else if (c == f) tied++; }
        return Math.max(tasks.length, (f - 1) * (n + 1) + tied);
    }

    public static void main(String[] args) {
        check("example 1", 8, leastInterval("AAABBB".toCharArray(), 2));
        check("example 2", 6, leastInterval("ACABDB".toCharArray(), 1));
        check("example 3", 10, leastInterval("AAABBB".toCharArray(), 3));
        check("example 1 heap", 8, simulate("AAABBB".toCharArray(), 2));
        Random r = new Random(406);
        for (int t = 0; t < 200; t++) {
            char[] a = randString(r, 1 + r.nextInt(7), "AABBCD").toCharArray(); int n = r.nextInt(4);
            int want = brute(a, n);
            same("heap", want, simulate(a, n));
            same("formula", want, leastInterval(a, n));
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
