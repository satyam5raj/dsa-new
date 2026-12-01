/*
 * ============================================================================
 *  MEDIUM 03 : MINIMUM NUMBER OF VERTICES TO REACH ALL NODES  LeetCode #1557
 *  https://leetcode.com/problems/minimum-number-of-vertices-to-reach-all-nodes/
 *  Stage 7 · Pattern 64 · Graph Representation
 *  Run:  java M03_MinVertices.java
 * ============================================================================
 *
 *  PROBLEM
 *    DAG with n nodes. Smallest set of vertices from which every node is reachable (unique).
 *      n 6, [[0,1],[0,2],[2,5],[3,4],[4,2]] -> [0,3]
 *
 *  HOW TO THINK ABOUT IT
 *    A node with in-degree 0 can't be reached from anywhere else -> it MUST be in the set.
 *    Every other node has a parent; following parents backwards in a DAG ends at an in-degree-0
 *    node -> reachable from the set. So the answer is exactly the in-degree-0 nodes.
 *
 *  APPROACH 1 · TRY SUBSETS BY SIZE + REACHABILITY       Time O(2^n · (n + E))
 *  APPROACH 2 · IN-DEGREE ZERO NODES (best)              Time O(n + E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try sets of increasing size and BFS from them until everything is covered."
 *    Degree:"Nodes nobody points to must be chosen, and they already reach everything in a DAG."
 *
 *  EDGE CASES   isolated nodes (in-degree 0 -> included).
 * ============================================================================
 */

import java.util.*;

public class M03_MinVertices {

    static List<Integer> brute(int n, List<List<Integer>> edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (List<Integer> e : edges) adj.get(e.get(0)).add(e.get(1));
        for (int size = 1; size <= n; size++)
            for (int mask = 0; mask < (1 << n); mask++) {
                if (Integer.bitCount(mask) != size) continue;
                boolean[] seen = new boolean[n]; Deque<Integer> st = new ArrayDeque<>();
                for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { seen[i] = true; st.push(i); }
                while (!st.isEmpty()) for (int v : adj.get(st.pop())) if (!seen[v]) { seen[v] = true; st.push(v); }
                boolean all = true; for (boolean b : seen) all &= b;
                if (all) { List<Integer> res = new ArrayList<>(); for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) res.add(i); return res; }
            }
        return null;
    }

    static List<Integer> findSmallestSetOfVertices(int n, List<List<Integer>> edges) {
        boolean[] hasIncoming = new boolean[n];
        for (List<Integer> e : edges) hasIncoming[e.get(1)] = true;
        List<Integer> res = new ArrayList<>();
        for (int v = 0; v < n; v++) if (!hasIncoming[v]) res.add(v);
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of(0, 3), findSmallestSetOfVertices(6, List.of(List.of(0, 1), List.of(0, 2), List.of(2, 5), List.of(3, 4), List.of(4, 2))));
        check("example 2", List.of(0, 2, 3), findSmallestSetOfVertices(5, List.of(List.of(0, 1), List.of(2, 1), List.of(3, 1), List.of(1, 4), List.of(2, 4))));
        Random r = new Random(239);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(9);
            int[] perm = new int[n]; for (int i = 0; i < n; i++) perm[i] = i;
            for (int i = n - 1; i > 0; i--) { int j = r.nextInt(i + 1); int x = perm[i]; perm[i] = perm[j]; perm[j] = x; }
            Set<List<Integer>> es = new HashSet<>();
            for (int k = r.nextInt(2 * n); k > 0; k--) { int a = r.nextInt(n), b = r.nextInt(n); if (a < b) es.add(List.of(perm[a], perm[b])); }   // DAG via topological order
            List<List<Integer>> edges = new ArrayList<>(es);
            same("random", brute(n, edges), findSmallestSetOfVertices(n, edges));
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
