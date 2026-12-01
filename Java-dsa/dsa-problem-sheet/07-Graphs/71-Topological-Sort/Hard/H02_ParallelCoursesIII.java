/*
 * ============================================================================
 *  HARD 02 : PARALLEL COURSES III                             LeetCode #2050
 *  https://leetcode.com/problems/parallel-courses-iii/
 *  Stage 7 · Pattern 71 · Topological Sort
 *  Run:  java H02_ParallelCoursesIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    n courses (1..n), time[i] months each, DAG relations [prev, next]. Any number of courses run
 *    in parallel once their prerequisites are finished. Minimum months to finish all.
 *      n 3, [[1,3],[2,3]], time [3,2,5] -> 8
 *
 *  HOW TO THINK ABOUT IT
 *    Course v can start only after ALL its prerequisites finish:
 *        finish[v] = time[v] + max(finish[u] for u -> v)        (0 if none)
 *    Answer = max finish. It's the LONGEST weighted path in the DAG (critical path).
 *    Kahn computes it: when u is popped (its finish is final), relax start[v] = max(start[v],
 *    finish[u]) for each successor.
 *    Brute: recursive longest-path DFS without memo -> exponential on dense DAGs.
 *
 *  APPROACH 1 · RECURSION WITHOUT MEMO                   exponential worst
 *  APPROACH 2 · DFS + MEMO                               Time O(V + E)
 *  APPROACH 3 · KAHN WITH EARLIEST FINISH TIMES (best)   Time O(V + E), iterative
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Memo: "finish(v) = time[v] + max finish of its prerequisites, cached."
 *    Kahn: "Process courses in topological order; each course's start time is the latest finish among
 *           its prerequisites. The answer is the maximum finish time — the critical path."
 *
 *  EDGE CASES   no relations (answer = max time); long chains.
 * ============================================================================
 */

import java.util.*;

public class H02_ParallelCoursesIII {

    static List<List<Integer>> preds(int n, int[][] rel) { List<List<Integer>> p = new ArrayList<>(); for (int i = 0; i <= n; i++) p.add(new ArrayList<>()); for (int[] e : rel) p.get(e[1]).add(e[0]); return p; }

    static int plain(int n, int[][] rel, int[] time) { List<List<Integer>> p = preds(n, rel); int best = 0; for (int v = 1; v <= n; v++) best = Math.max(best, fin(p, v, time, null)); return best; }
    static int memo(int n, int[][] rel, int[] time) { List<List<Integer>> p = preds(n, rel); int[] m = new int[n + 1]; int best = 0; for (int v = 1; v <= n; v++) best = Math.max(best, fin(p, v, time, m)); return best; }
    private static int fin(List<List<Integer>> p, int v, int[] time, int[] m) {
        if (m != null && m[v] != 0) return m[v];
        int start = 0;
        for (int u : p.get(v)) start = Math.max(start, fin(p, u, time, m));
        int f = start + time[v - 1];
        if (m != null) m[v] = f;
        return f;
    }

    static int minimumTime(int n, int[][] relations, int[] time) {
        List<List<Integer>> next = new ArrayList<>(); for (int i = 0; i <= n; i++) next.add(new ArrayList<>());
        int[] in = new int[n + 1], start = new int[n + 1];
        for (int[] e : relations) { next.get(e[0]).add(e[1]); in[e[1]]++; }
        Deque<Integer> q = new ArrayDeque<>();
        for (int v = 1; v <= n; v++) if (in[v] == 0) q.add(v);
        int best = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            int finish = start[u] + time[u - 1];
            best = Math.max(best, finish);
            for (int v : next.get(u)) {
                start[v] = Math.max(start[v], finish);
                if (--in[v] == 0) q.add(v);
            }
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 8, minimumTime(3, new int[][]{{1, 3}, {2, 3}}, new int[]{3, 2, 5}));
        check("example 2", 12, minimumTime(5, new int[][]{{1, 5}, {2, 5}, {3, 5}, {3, 4}, {4, 5}}, new int[]{1, 2, 3, 4, 5}));
        Random r = new Random(297);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(9);
            int[] perm = new int[n]; for (int i = 0; i < n; i++) perm[i] = i + 1;
            for (int i = n - 1; i > 0; i--) { int j = r.nextInt(i + 1); int x = perm[i]; perm[i] = perm[j]; perm[j] = x; }
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(2 * n); k > 0; k--) { int a = r.nextInt(n), b = r.nextInt(n); if (a < b) s.add(List.of(perm[a], perm[b])); }
            int[][] rel = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            int[] time = randArray(r, n, 1, 10);
            int want = plain(n, rel, time);
            same("memo", want, memo(n, rel, time));
            same("kahn", want, minimumTime(n, rel, time));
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
