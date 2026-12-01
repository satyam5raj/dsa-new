/*
 * ============================================================================
 *  MEDIUM 01 : COURSE SCHEDULE  (revisited as topological sort)   LeetCode #207
 *  https://leetcode.com/problems/course-schedule/
 *  Stage 7 · Pattern 71 · Topological Sort
 *  Run:  java M01_CourseSchedule.java
 *  Full write-up (brute, 3-colour DFS, Kahn): 07-Graphs/68-Cycle-Detection/Medium/M01_CourseSchedule.java
 * ============================================================================
 *
 *  WHY IT'S A TOPOLOGICAL SORT PROBLEM
 *    "Can you finish all courses?" = "does a topological order exist?". Kahn answers it as a
 *    by-product: count processed nodes. Shown here with an ARRAY-based queue and adjacency in
 *    CSR form (offset arrays) — the fastest Java layout for 10^5-scale inputs.
 *
 *  APPROACH 1 · KAHN WITH LISTS                          Time O(V + E)
 *  APPROACH 2 · KAHN WITH CSR ARRAYS                     Time O(V + E), cache-friendly
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "If Kahn's algorithm manages to process every course, a valid order exists; any course left
 *     with prerequisites is stuck behind a cycle."
 * ============================================================================
 */

import java.util.*;

public class M01_CourseSchedule {

    static boolean kahnLists(int n, int[][] pre) {
        List<List<Integer>> g = new ArrayList<>(); for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        int[] in = new int[n];
        for (int[] p : pre) { g.get(p[1]).add(p[0]); in[p[0]]++; }
        Deque<Integer> q = new ArrayDeque<>(); for (int i = 0; i < n; i++) if (in[i] == 0) q.add(i);
        int done = 0;
        while (!q.isEmpty()) { int u = q.poll(); done++; for (int v : g.get(u)) if (--in[v] == 0) q.add(v); }
        return done == n;
    }

    static boolean canFinish(int numCourses, int[][] prerequisites) {
        int n = numCourses, m = prerequisites.length;
        int[] start = new int[n + 1], to = new int[m], in = new int[n];
        for (int[] p : prerequisites) { start[p[1] + 1]++; in[p[0]]++; }
        for (int i = 0; i < n; i++) start[i + 1] += start[i];
        int[] fill = start.clone();
        for (int[] p : prerequisites) to[fill[p[1]]++] = p[0];        // edge b -> a
        int[] queue = new int[n]; int head = 0, tail = 0;
        for (int i = 0; i < n; i++) if (in[i] == 0) queue[tail++] = i;
        while (head < tail) { int u = queue[head++]; for (int k = start[u]; k < start[u + 1]; k++) if (--in[to[k]] == 0) queue[tail++] = to[k]; }
        return tail == n;
    }

    public static void main(String[] args) {
        check("example 1", true, canFinish(2, new int[][]{{1, 0}}));
        check("example 2", false, canFinish(2, new int[][]{{1, 0}, {0, 1}}));
        Random r = new Random(292);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10), m = r.nextInt(2 * n);
            int[][] pre = new int[m][];
            for (int i = 0; i < m; i++) pre[i] = new int[]{r.nextInt(n), r.nextInt(n)};
            same("random", kahnLists(n, pre), canFinish(n, pre));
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
