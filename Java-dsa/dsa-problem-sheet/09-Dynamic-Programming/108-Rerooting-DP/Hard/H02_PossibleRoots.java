/*
 * ============================================================================
 *  HARD 02 : COUNT NUMBER OF POSSIBLE ROOT NODES              LeetCode #2581
 *  https://leetcode.com/problems/count-number-of-possible-root-nodes/
 *  Stage 9 · Pattern 108 · Rerooting DP
 *  Run:  java H02_PossibleRoots.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected tree (n <= 10^5). Bob made guesses [u, v] meaning "u is the parent of v". For how many
 *    possible roots are AT LEAST k guesses correct?
 *      edges [[0,1],[1,2],[1,3],[4,2]], guesses [[1,3],[0,1],[1,0],[2,4]], k 3 -> 3
 *      edges [[0,1],[1,2],[2,3],[3,4]], guesses [[1,0],[3,4],[2,1],[3,2]], k 1 -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Store guesses in a hash set keyed by (u, v). With root 0, correct(0) = #guesses (parent, child) that
 *    match the rooted tree. Moving the root from p to child c flips just the p–c edge:
 *        correct(c) = correct(p) − [guess (p, c) exists] + [guess (c, p) exists]
 *
 *  APPROACH 1 · RE-ROOT AND RECOUNT FOR EVERY NODE       Time O(n · (n + g))
 *  APPROACH 2 · COUNT ONCE + REROOT ±1 (best)            Time O(n + g)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "A guess is about one edge's direction. Re-rooting across an edge reverses only that edge, so the
 *     number of correct guesses changes by at most one guess in each direction. Count for root 0, then
 *     propagate."
 *
 *  EDGE CASES   duplicate guesses can't happen (LC: unique); k = 0 -> every node.
 * ============================================================================
 */

import java.util.*;

public class H02_PossibleRoots {

    static int brute(int n, int[][] edges, int[][] guesses, int k) {
        List<List<Integer>> a = adj(n, edges); int count = 0;
        for (int root = 0; root < n; root++) {
            int[] par = new int[n]; Arrays.fill(par, -2); par[root] = -1; Deque<Integer> q = new ArrayDeque<>(List.of(root));
            while (!q.isEmpty()) { int u = q.poll(); for (int v : a.get(u)) if (par[v] == -2) { par[v] = u; q.add(v); } }
            int ok = 0; for (int[] g : guesses) if (par[g[1]] == g[0]) ok++;
            if (ok >= k) count++;
        }
        return count;
    }
    static List<List<Integer>> adj(int n, int[][] e) { List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>()); for (int[] x : e) { a.get(x[0]).add(x[1]); a.get(x[1]).add(x[0]); } return a; }

    static int rootCount(int[][] edges, int[][] guesses, int k) {
        int n = edges.length + 1; List<List<Integer>> a = adj(n, edges);
        Set<Long> g = new HashSet<>(); for (int[] x : guesses) g.add((long) x[0] * n + x[1]);
        int[] parent = new int[n], order = new int[n]; Arrays.fill(parent, -1); int h = 0, t = 0; order[t++] = 0;
        while (h < t) { int u = order[h++]; for (int v : a.get(u)) if (v != parent[u]) { parent[v] = u; order[t++] = v; } }
        int[] correct = new int[n];
        for (int v = 1; v < n; v++) if (g.contains((long) parent[v] * n + v)) correct[0]++;
        int count = correct[0] >= k ? 1 : 0;
        for (int i = 1; i < n; i++) {
            int c = order[i], p = parent[c];
            correct[c] = correct[p] - (g.contains((long) p * n + c) ? 1 : 0) + (g.contains((long) c * n + p) ? 1 : 0);
            if (correct[c] >= k) count++;
        }
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 3, rootCount(new int[][]{{0, 1}, {1, 2}, {1, 3}, {4, 2}}, new int[][]{{1, 3}, {0, 1}, {1, 0}, {2, 4}}, 3));
        check("example 2", 5, rootCount(new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}}, new int[][]{{1, 0}, {3, 4}, {2, 1}, {3, 2}}, 1));
        Random r = new Random(546);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(12); int[][] e = new int[n - 1][]; for (int v = 1; v < n; v++) e[v - 1] = new int[]{r.nextInt(v), v};
            Set<String> used = new HashSet<>(); List<int[]> gl = new ArrayList<>();
            for (int[] x : e) { if (r.nextBoolean() && used.add(x[0] + "," + x[1])) gl.add(new int[]{x[0], x[1]}); if (r.nextBoolean() && used.add(x[1] + "," + x[0])) gl.add(new int[]{x[1], x[0]}); }
            int[][] gs = gl.toArray(new int[0][]); int k = r.nextInt(gs.length + 1);
            same("random", brute(n, e, gs, k), rootCount(e, gs, k));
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
