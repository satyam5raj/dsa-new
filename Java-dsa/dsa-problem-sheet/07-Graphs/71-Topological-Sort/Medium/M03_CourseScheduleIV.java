/*
 * ============================================================================
 *  MEDIUM 03 : COURSE SCHEDULE IV                             LeetCode #1462
 *  https://leetcode.com/problems/course-schedule-iv/
 *  Stage 7 · Pattern 71 · Topological Sort
 *  Run:  java M03_CourseScheduleIV.java
 * ============================================================================
 *
 *  PROBLEM
 *    n ≤ 100 courses, DAG of direct prerequisites [a, b] (a before b). Queries [u, v] (≤ 10^4):
 *    is u a (direct or indirect) prerequisite of v?
 *      n 3, [[1,2],[1,0],[2,0]], queries [[1,0],[1,2]] -> [true,true]
 *
 *  HOW TO THINK ABOUT IT
 *    Transitive closure. Options:
 *      (a) DFS from u per query: O(Q · (V + E)).
 *      (b) Process nodes in TOPOLOGICAL order; reach[v] = union of ({u} ∪ reach[u]) over direct
 *          prerequisites u of v. With BitSets each union is O(V/64). Then each query is O(1).
 *      (c) Floyd–Warshall on booleans: reach[i][j] |= reach[i][k] && reach[k][j]; O(V^3) = 10^6.
 *
 *  APPROACH 1 · DFS PER QUERY                            Time O(Q · (V + E))
 *  APPROACH 2 · TOPO ORDER + ANCESTOR BITSETS (pattern)  Time O(V · E / 64 + Q)
 *  APPROACH 3 · FLOYD–WARSHALL CLOSURE                   Time O(V^3 + Q)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS:  "For each query, search from u to see if v is reachable."
 *    Topo: "Visit courses in topological order; a course's set of prerequisites is the union of its
 *           direct prerequisites and their sets. Bitsets make the unions fast."
 *    FW:   "Boolean Floyd–Warshall computes reachability for all pairs in V³."
 *
 *  EDGE CASES   u == v is not asked; no prerequisites -> all false.
 * ============================================================================
 */

import java.util.*;

public class M03_CourseScheduleIV {

    static List<Boolean> viaDFS(int n, int[][] pre, int[][] queries) {
        List<List<Integer>> g = new ArrayList<>(); for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] p : pre) g.get(p[0]).add(p[1]);
        List<Boolean> res = new ArrayList<>();
        for (int[] q : queries) {
            boolean[] seen = new boolean[n]; Deque<Integer> st = new ArrayDeque<>(List.of(q[0])); boolean found = false;
            while (!st.isEmpty() && !found) { int u = st.pop(); for (int v : g.get(u)) { if (v == q[1]) found = true; if (!seen[v]) { seen[v] = true; st.push(v); } } }
            res.add(found);
        }
        return res;
    }

    static List<Boolean> checkIfPrerequisite(int numCourses, int[][] prerequisites, int[][] queries) {
        int n = numCourses;
        List<List<Integer>> g = new ArrayList<>(); for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        int[] in = new int[n];
        for (int[] p : prerequisites) { g.get(p[0]).add(p[1]); in[p[1]]++; }
        BitSet[] anc = new BitSet[n];                                 // anc[v] = all prerequisites of v
        for (int i = 0; i < n; i++) anc[i] = new BitSet(n);
        Deque<Integer> q = new ArrayDeque<>(); for (int i = 0; i < n; i++) if (in[i] == 0) q.add(i);
        while (!q.isEmpty()) {
            int u = q.poll();
            for (int v : g.get(u)) {
                anc[v].set(u); anc[v].or(anc[u]);                     // u and everything before u
                if (--in[v] == 0) q.add(v);
            }
        }
        List<Boolean> res = new ArrayList<>();
        for (int[] qu : queries) res.add(anc[qu[1]].get(qu[0]));
        return res;
    }

    static List<Boolean> viaFloyd(int n, int[][] pre, int[][] queries) {
        boolean[][] reach = new boolean[n][n];
        for (int[] p : pre) reach[p[0]][p[1]] = true;
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) if (reach[i][k]) for (int j = 0; j < n; j++) if (reach[k][j]) reach[i][j] = true;
        List<Boolean> res = new ArrayList<>(); for (int[] q : queries) res.add(reach[q[0]][q[1]]); return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of(false, true), checkIfPrerequisite(2, new int[][]{{1, 0}}, new int[][]{{0, 1}, {1, 0}}));
        check("example 2", List.of(false, false), checkIfPrerequisite(2, new int[][]{}, new int[][]{{1, 0}, {0, 1}}));
        check("example 3", List.of(true, true), checkIfPrerequisite(3, new int[][]{{1, 2}, {1, 0}, {2, 0}}, new int[][]{{1, 0}, {1, 2}}));
        Random r = new Random(294);
        for (int t = 0; t < 200; t++) {
            int n = 2 + r.nextInt(10);
            int[] perm = new int[n]; for (int i = 0; i < n; i++) perm[i] = i;
            for (int i = n - 1; i > 0; i--) { int j = r.nextInt(i + 1); int x = perm[i]; perm[i] = perm[j]; perm[j] = x; }
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(2 * n); k > 0; k--) { int a = r.nextInt(n), b = r.nextInt(n); if (a < b) s.add(List.of(perm[a], perm[b])); }
            int[][] pre = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            int[][] qs = new int[8][];
            for (int i = 0; i < 8; i++) { int a = r.nextInt(n), b; do b = r.nextInt(n); while (b == a); qs[i] = new int[]{a, b}; }
            List<Boolean> want = viaDFS(n, pre, qs);
            same("bitsets", want, checkIfPrerequisite(n, pre, qs));
            same("floyd", want, viaFloyd(n, pre, qs));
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
