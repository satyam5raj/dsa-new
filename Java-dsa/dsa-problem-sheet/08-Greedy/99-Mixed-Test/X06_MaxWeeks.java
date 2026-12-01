/*
 * ============================================================================
 *  MIXED 06 : MAXIMUM NUMBER OF WEEKS FOR WHICH YOU CAN WORK  LeetCode #1953
 *  https://leetcode.com/problems/maximum-number-of-weeks-for-which-you-can-work/
 *  Stage 8 · Mixed Test   ->  PATTERN: greedy math (largest vs the rest)
 *  Run:  java X06_MaxWeeks.java
 * ============================================================================
 *
 *  PROBLEM
 *    milestones[i] = weeks of work for project i. Each week finish one milestone of some project, never
 *    the same project two weeks in a row. Stop when impossible. Max weeks.
 *      [1,2,3] -> 6        [5,2,1] -> 7
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Same shape as Reorganize String / Task Scheduler: only the BIGGEST project can get stuck. Let
 *    m = max, rest = sum − m. If m <= rest + 1, everything can be interleaved: answer = sum. Otherwise
 *    alternate big, other, big, other, ..., big: answer = 2·rest + 1.
 *
 *  APPROACH 1 · DFS OVER WHICH PROJECT TO WORK EACH WEEK   exponential
 *  APPROACH 2 · HEAP SIMULATION (most remaining, not last)  Time O(sum · log n)
 *  APPROACH 3 · FORMULA (pattern)                           Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Only one project can be left over — the largest — and it needs a different week between each of its
 *     milestones. If the others provide at least m − 1 separators, I can do everything; otherwise I can
 *     use each other milestone as a separator once: 2·rest + 1."
 *
 *  EDGE CASES   single project -> 1; sums up to 10^14 -> long.
 * ============================================================================
 */

import java.util.*;

public class X06_MaxWeeks {

    static long dfs(int[] m, int last) {
        long best = 0;
        for (int i = 0; i < m.length; i++) if (i != last && m[i] > 0) { m[i]--; best = Math.max(best, 1 + dfs(m, i)); m[i]++; }
        return best;
    }

    static long heapSim(int[] ms) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> b[1] - a[1]);
        for (int i = 0; i < ms.length; i++) if (ms[i] > 0) pq.offer(new int[]{i, ms[i]});
        long weeks = 0; int[] held = null;
        while (!pq.isEmpty()) {
            int[] cur = pq.poll(); weeks++;
            if (held != null) pq.offer(held);
            held = --cur[1] > 0 ? cur : null;                    // can't be used next week
        }
        return weeks;
    }

    static long numberOfWeeks(int[] milestones) {
        long sum = 0, max = 0;
        for (int m : milestones) { sum += m; max = Math.max(max, m); }
        long rest = sum - max;
        return max <= rest + 1 ? sum : 2 * rest + 1;
    }

    public static void main(String[] args) {
        check("example 1", 6L, numberOfWeeks(new int[]{1, 2, 3}));
        check("example 2", 7L, numberOfWeeks(new int[]{5, 2, 1}));
        Random r = new Random(418);
        for (int t = 0; t < 300; t++) {
            int[] m = randArray(r, 1 + r.nextInt(3), 1, 4);
            long want = dfs(m.clone(), -1);
            same("heap", want, heapSim(m));
            same("formula", want, numberOfWeeks(m));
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
