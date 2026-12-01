/*
 * ============================================================================
 *  MEDIUM 01 : COURSE SCHEDULE                                LeetCode #207
 *  https://leetcode.com/problems/course-schedule/
 *  Stage 7 · Pattern 68 · Cycle Detection
 *  Run:  java M01_CourseSchedule.java
 * ============================================================================
 *
 *  PROBLEM
 *    prerequisites[i] = [a, b]: take b before a. Can all numCourses be finished?
 *      2, [[1,0]] -> true        2, [[1,0],[0,1]] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Finishable  <=>  the dependency graph (b -> a) has NO directed cycle.
 *    3-colour DFS: grey = on the current path. Edge to a grey node = cycle.
 *    Kahn: repeatedly take courses with in-degree 0; if fewer than n get taken, a cycle blocks
 *    the rest.
 *    Brute: DFS from every node looking for a path back to itself, without remembering safe
 *    nodes -> O(V · (V + E)).
 *
 *  APPROACH 1 · DFS FROM EVERY NODE, NO MEMO             Time O(V · (V + E))
 *  APPROACH 2 · 3-COLOUR DFS (pattern)                   Time O(V + E)
 *  APPROACH 3 · KAHN'S ALGORITHM                         Time O(V + E), iterative
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "From each course, see if I can come back to it."
 *    Color: "White unvisited, grey on the DFS stack, black finished. Meeting a grey node again means
 *            a cycle. Black nodes are never explored twice."
 *    Kahn:  "Take courses with no remaining prerequisites, reducing others' counts; success iff all
 *            courses get taken."
 *
 *  EDGE CASES   self-dependency [a, a]; disconnected courses.
 * ============================================================================
 */

import java.util.*;

public class M01_CourseSchedule {

    static List<List<Integer>> graph(int n, int[][] pre) { List<List<Integer>> g = new ArrayList<>(); for (int i = 0; i < n; i++) g.add(new ArrayList<>()); for (int[] p : pre) g.get(p[1]).add(p[0]); return g; }

    static boolean brute(int n, int[][] pre) {
        List<List<Integer>> g = graph(n, pre);
        for (int s = 0; s < n; s++) {
            boolean[] seen = new boolean[n]; Deque<Integer> st = new ArrayDeque<>(g.get(s));
            while (!st.isEmpty()) { int u = st.pop(); if (u == s) return false; if (seen[u]) continue; seen[u] = true; st.addAll(g.get(u)); }
        }
        return true;
    }

    static boolean canFinish(int numCourses, int[][] prerequisites) {
        List<List<Integer>> g = graph(numCourses, prerequisites);
        int[] color = new int[numCourses];
        for (int u = 0; u < numCourses; u++) if (color[u] == 0 && hasCycle(g, u, color)) return false;
        return true;
    }
    private static boolean hasCycle(List<List<Integer>> g, int u, int[] color) {
        color[u] = 1;
        for (int v : g.get(u)) {
            if (color[v] == 1) return true;
            if (color[v] == 0 && hasCycle(g, v, color)) return true;
        }
        color[u] = 2;
        return false;
    }

    static boolean viaKahn(int n, int[][] pre) {
        List<List<Integer>> g = graph(n, pre);
        int[] indeg = new int[n];
        for (int[] p : pre) indeg[p[0]]++;
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) q.add(i);
        int taken = 0;
        while (!q.isEmpty()) { int u = q.poll(); taken++; for (int v : g.get(u)) if (--indeg[v] == 0) q.add(v); }
        return taken == n;
    }

    public static void main(String[] args) {
        check("example 1", true, canFinish(2, new int[][]{{1, 0}}));
        check("example 2", false, canFinish(2, new int[][]{{1, 0}, {0, 1}}));
        check("self loop", false, canFinish(1, new int[][]{{0, 0}}));
        Random r = new Random(271);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8), m = r.nextInt(2 * n);
            int[][] pre = new int[m][];
            for (int i = 0; i < m; i++) pre[i] = new int[]{r.nextInt(n), r.nextInt(n)};
            boolean want = brute(n, pre);
            same("colors", want, canFinish(n, pre));
            same("kahn", want, viaKahn(n, pre));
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
