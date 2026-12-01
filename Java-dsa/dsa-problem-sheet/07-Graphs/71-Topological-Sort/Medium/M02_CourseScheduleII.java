/*
 * ============================================================================
 *  MEDIUM 02 : COURSE SCHEDULE II                             LeetCode #210
 *  https://leetcode.com/problems/course-schedule-ii/
 *  Stage 7 · Pattern 71 · Topological Sort
 *  Run:  java M02_CourseScheduleII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return ANY valid order to take all numCourses courses ([a, b] = b before a), or [] if
 *    impossible.
 *      4, [[1,0],[2,0],[3,1],[3,2]] -> [0,1,2,3] or [0,2,1,3]
 *
 *  HOW TO THINK ABOUT IT
 *    Output the topological order itself. Kahn's pop order is valid; DFS reverse post-order is
 *    valid. Brute: repeatedly scan for a course whose prerequisites are all taken.
 *
 *  APPROACH 1 · REPEATED SCANS FOR A READY COURSE        Time O(V · (V + E))
 *  APPROACH 2 · KAHN (pattern)                           Time O(V + E)
 *  APPROACH 3 · DFS REVERSE POST-ORDER                   Time O(V + E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "Each round take some course with all prerequisites done; if none, it's impossible."
 *    Kahn: "Queue courses with in-degree 0 and record them in pop order."
 *    DFS:  "Post-order DFS on prerequisite → course edges; reversed finish order is valid; a grey
 *           node signals a cycle."
 *
 *  EDGE CASES   no prerequisites (any permutation); cycles -> [].
 * ============================================================================
 */

import java.util.*;

public class M02_CourseScheduleII {

    static int[] scans(int n, int[][] pre) {
        boolean[] taken = new boolean[n]; int[] order = new int[n];
        for (int k = 0; k < n; k++) {
            int pick = -1;
            for (int c = 0; c < n && pick < 0; c++) {
                if (taken[c]) continue;
                boolean ready = true; for (int[] p : pre) if (p[0] == c && !taken[p[1]]) { ready = false; break; }
                if (ready) pick = c;
            }
            if (pick < 0) return new int[0];
            taken[pick] = true; order[k] = pick;
        }
        return order;
    }

    static int[] findOrder(int numCourses, int[][] prerequisites) {
        List<List<Integer>> g = new ArrayList<>(); for (int i = 0; i < numCourses; i++) g.add(new ArrayList<>());
        int[] in = new int[numCourses];
        for (int[] p : prerequisites) { g.get(p[1]).add(p[0]); in[p[0]]++; }
        Deque<Integer> q = new ArrayDeque<>(); for (int i = 0; i < numCourses; i++) if (in[i] == 0) q.add(i);
        int[] order = new int[numCourses]; int k = 0;
        while (!q.isEmpty()) { int u = q.poll(); order[k++] = u; for (int v : g.get(u)) if (--in[v] == 0) q.add(v); }
        return k == numCourses ? order : new int[0];
    }

    static int[] viaDFS(int n, int[][] pre) {
        List<List<Integer>> g = new ArrayList<>(); for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] p : pre) g.get(p[1]).add(p[0]);
        int[] color = new int[n]; Deque<Integer> stack = new ArrayDeque<>();
        for (int u = 0; u < n; u++) if (color[u] == 0 && !dfs(g, u, color, stack)) return new int[0];
        int[] res = new int[n]; for (int i = 0; i < n; i++) res[i] = stack.pop(); return res;
    }
    private static boolean dfs(List<List<Integer>> g, int u, int[] color, Deque<Integer> stack) {
        color[u] = 1;
        for (int v : g.get(u)) { if (color[v] == 1) return false; if (color[v] == 0 && !dfs(g, v, color, stack)) return false; }
        color[u] = 2; stack.push(u);
        return true;
    }

    static boolean valid(int n, int[][] pre, int[] order) {
        if (order.length != n) return false;
        int[] pos = new int[n]; boolean[] seen = new boolean[n];
        for (int i = 0; i < n; i++) { if (seen[order[i]]) return false; seen[order[i]] = true; pos[order[i]] = i; }
        for (int[] p : pre) if (pos[p[1]] > pos[p[0]]) return false;
        return true;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{0, 1}, findOrder(2, new int[][]{{1, 0}}));
        int[][] ex2 = {{1, 0}, {2, 0}, {3, 1}, {3, 2}};
        check("example 2 valid", true, valid(4, ex2, findOrder(4, ex2)));
        check("example 3", new int[]{0}, findOrder(1, new int[][]{}));
        Random r = new Random(293);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8), m = r.nextInt(2 * n);
            int[][] pre = new int[m][];
            for (int i = 0; i < m; i++) pre[i] = new int[]{r.nextInt(n), r.nextInt(n)};
            boolean want = scans(n, pre).length == n;
            int[] k = findOrder(n, pre), d = viaDFS(n, pre);
            same("kahn exists", want, k.length == n);
            same("dfs exists", want, d.length == n);
            if (want) { same("kahn valid", true, valid(n, pre, k)); same("dfs valid", true, valid(n, pre, d)); }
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
