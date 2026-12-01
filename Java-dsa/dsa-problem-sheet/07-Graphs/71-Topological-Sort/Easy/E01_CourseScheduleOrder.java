/*
 * ============================================================================
 *  EASY 01 : COURSE SCHEDULE                                  CSES #1679
 *  https://cses.fi/problemset/task/1679
 *  Stage 7 · Pattern 71 · Topological Sort
 *  Run:  java E01_CourseScheduleOrder.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n courses, m requirements "a must be completed before b". Output any order of all courses
 *    that respects every requirement, or "IMPOSSIBLE".
 *      n 5, requirements 1->2 3->1 4->5 -> e.g. [3,4,1,5,2]
 *
 *  HOW TO THINK ABOUT IT
 *    Topological sort. Kahn: queue courses with no remaining prerequisites; output them, release
 *    their dependants. DFS: reverse post-order. Cycle -> impossible.
 *
 *  APPROACH 1 · TRY PERMUTATIONS (tiny n)                Time O(n! · m)
 *  APPROACH 2 · KAHN (pattern)                           Time O(n + m)
 *  APPROACH 3 · DFS REVERSE POST-ORDER + CYCLE CHECK     Time O(n + m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Perm: "Check orders until one satisfies all constraints."
 *    Kahn: "In-degree counts unmet prerequisites; process zero-in-degree courses and decrement."
 *    DFS:  "DFS over a -> b edges finishes b before a, so reversing the finishing order puts every a
 *           before its b. Meeting a node that is still on the stack (grey) means a cycle."
 *
 *  EDGE CASES   cycle -> impossible; no requirements -> any order.
 * ============================================================================
 */

import java.util.*;

public class E01_CourseScheduleOrder {

    static boolean valid(int n, int[][] req, List<Integer> order) {
        if (order.size() != n) return false;
        int[] pos = new int[n + 1];
        for (int i = 0; i < n; i++) pos[order.get(i)] = i;
        for (int[] e : req) if (pos[e[0]] > pos[e[1]]) return false;
        return true;
    }

    static boolean bruteExists(int n, int[][] req) {
        int[] p = new int[n]; for (int i = 0; i < n; i++) p[i] = i + 1;
        return perm(p, 0, n, req);
    }
    private static boolean perm(int[] p, int i, int n, int[][] req) {
        if (i == n) { List<Integer> l = new ArrayList<>(); for (int x : p) l.add(x); return valid(n, req, l); }
        for (int j = i; j < n; j++) { int t = p[i]; p[i] = p[j]; p[j] = t; boolean ok = perm(p, i + 1, n, req); t = p[i]; p[i] = p[j]; p[j] = t; if (ok) return true; }
        return false;
    }

    static List<Integer> kahn(int n, int[][] req) {
        List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>());
        int[] indeg = new int[n + 1];
        for (int[] e : req) { a.get(e[0]).add(e[1]); indeg[e[1]]++; }
        Deque<Integer> q = new ArrayDeque<>();
        for (int v = 1; v <= n; v++) if (indeg[v] == 0) q.add(v);
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) { int u = q.poll(); order.add(u); for (int v : a.get(u)) if (--indeg[v] == 0) q.add(v); }
        return order.size() == n ? order : List.of();                // empty = IMPOSSIBLE
    }

    static List<Integer> viaDFS(int n, int[][] req) {
        List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>());
        for (int[] e : req) a.get(e[0]).add(e[1]);
        int[] color = new int[n + 1];
        LinkedList<Integer> order = new LinkedList<>();
        for (int v = 1; v <= n; v++) if (color[v] == 0 && !dfs(a, v, color, order)) return List.of();
        return order;
    }
    private static boolean dfs(List<List<Integer>> a, int u, int[] color, LinkedList<Integer> order) {
        color[u] = 1;
        for (int v : a.get(u)) { if (color[v] == 1) return false; if (color[v] == 0 && !dfs(a, v, color, order)) return false; }
        color[u] = 2;
        order.addFirst(u);                                           // reverse post-order
        return true;
    }

    public static void main(String[] args) {
        int[][] ex = {{1, 2}, {3, 1}, {4, 5}};
        check("example kahn valid", true, valid(5, ex, kahn(5, ex)));
        check("example dfs valid", true, valid(5, ex, viaDFS(5, ex)));
        check("cycle", List.of(), kahn(2, new int[][]{{1, 2}, {2, 1}}));
        Random r = new Random(291);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(6), m = r.nextInt(2 * n);
            int[][] req = new int[m][];
            for (int i = 0; i < m; i++) { int a = 1 + r.nextInt(n), b; do b = 1 + r.nextInt(n); while (n > 1 && b == a); req[i] = new int[]{a, b}; }
            if (n == 1) req = new int[0][];
            boolean want = bruteExists(n, req);
            List<Integer> k = kahn(n, req), d = viaDFS(n, req);
            same("kahn exists", want, !k.isEmpty());
            same("dfs exists", want, !d.isEmpty());
            if (want) { same("kahn valid", true, valid(n, req, k)); same("dfs valid", true, valid(n, req, d)); }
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
