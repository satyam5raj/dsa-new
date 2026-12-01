/*
 * ============================================================================
 *  HARD 02 : COUNT THE NUMBER OF COMPLETE COMPONENTS          LeetCode #2685
 *  https://leetcode.com/problems/count-the-number-of-complete-components/
 *  Stage 7 · Pattern 67 · Connected Components
 *  Run:  java H02_CompleteComponents.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected simple graph. A component is COMPLETE if every pair of its vertices has an edge.
 *    Count complete components.
 *      n 6, [[0,1],[0,2],[1,2],[3,4]] -> 3    ({0,1,2}, {3,4}, {5})
 *
 *  HOW TO THINK ABOUT IT
 *    A component with k vertices is complete iff it has k(k-1)/2 edges (no duplicates, no
 *    self-loops). Equivalently every vertex in it has degree k - 1.
 *    So per component collect: vertex count and the sum of degrees (= 2 · edges).
 *
 *  APPROACH 1 · CHECK EVERY PAIR INSIDE EACH COMPONENT   Time O(n^2) with an adjacency matrix
 *  APPROACH 2 · COUNT NODES + EDGES PER COMPONENT (best) Time O(n + E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Pairs: "For each component, verify every vertex pair is adjacent."
 *    Count: "During the traversal count vertices k and degree sum; complete iff degreeSum ==
 *            k(k − 1), i.e. every possible edge is there."
 *
 *  EDGE CASES   isolated vertex (k = 1, 0 edges) is complete.
 * ============================================================================
 */

import java.util.*;

public class H02_CompleteComponents {

    static List<List<Integer>> adj(int n, int[][] edges) { List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>()); for (int[] e : edges) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); } return a; }

    static int viaPairs(int n, int[][] edges) {
        boolean[][] m = new boolean[n][n]; for (int[] e : edges) m[e[0]][e[1]] = m[e[1]][e[0]] = true;
        List<List<Integer>> a = adj(n, edges);
        boolean[] seen = new boolean[n]; int count = 0;
        for (int s = 0; s < n; s++) {
            if (seen[s]) continue;
            List<Integer> comp = new ArrayList<>(); Deque<Integer> st = new ArrayDeque<>(List.of(s)); seen[s] = true;
            while (!st.isEmpty()) { int u = st.pop(); comp.add(u); for (int v : a.get(u)) if (!seen[v]) { seen[v] = true; st.push(v); } }
            boolean ok = true;
            for (int i = 0; i < comp.size() && ok; i++) for (int j = i + 1; j < comp.size() && ok; j++) ok = m[comp.get(i)][comp.get(j)];
            if (ok) count++;
        }
        return count;
    }

    static int countCompleteComponents(int n, int[][] edges) {
        List<List<Integer>> a = adj(n, edges);
        boolean[] seen = new boolean[n]; int count = 0;
        for (int s = 0; s < n; s++) {
            if (seen[s]) continue;
            long k = 0, degSum = 0;
            Deque<Integer> st = new ArrayDeque<>(List.of(s)); seen[s] = true;
            while (!st.isEmpty()) { int u = st.pop(); k++; degSum += a.get(u).size(); for (int v : a.get(u)) if (!seen[v]) { seen[v] = true; st.push(v); } }
            if (degSum == k * (k - 1)) count++;                       // 2 · edges == k(k-1)
        }
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 3, countCompleteComponents(6, new int[][]{{0, 1}, {0, 2}, {1, 2}, {3, 4}}));
        check("example 2", 1, countCompleteComponents(6, new int[][]{{0, 1}, {0, 2}, {1, 2}, {3, 4}, {3, 5}}));
        Random r = new Random(268);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(9);
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(2 * n); k > 0; k--) { int a = r.nextInt(n), b = r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] e = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            same("random", viaPairs(n, e), countCompleteComponents(n, e));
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
