/*
 * ============================================================================
 *  MEDIUM 01 : CLONE GRAPH                                    LeetCode #133
 *  https://leetcode.com/problems/clone-graph/
 *  Stage 7 · Pattern 64 · Graph Representation
 *  Run:  java M01_CloneGraph.java
 * ============================================================================
 *
 *  PROBLEM
 *    Deep-copy a connected undirected graph given by a reference to node 1 (val = 1..n,
 *    each node has a neighbours list).
 *      adjList [[2,4],[1,3],[2,4],[1,3]] -> same structure, all new nodes
 *
 *  HOW TO THINK ABOUT IT
 *    The graph has cycles, so a naive recursive copy loops forever. Keep a map
 *    original -> copy. When visiting a node: if it's in the map return its copy; otherwise
 *    create the copy, PUT IT IN THE MAP FIRST (so cycles find it), then copy neighbours.
 *
 *  APPROACH 1 · DFS WITH old -> new MAP                  Time O(V + E)  Space O(V)
 *  APPROACH 2 · BFS WITH old -> new MAP                  Time O(V + E)  Space O(V)  (no recursion)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS: "clone(node): if already cloned return the copy; else create it, register it, then set its
 *          neighbours to clone(neighbour) for each."
 *    BFS: "Clone the start, queue it; for each dequeued original, create missing neighbour copies
 *          (enqueue them) and append the copies to the current copy's list."
 *
 *  EDGE CASES   null graph; single node without neighbours; tests check no node is shared.
 * ============================================================================
 */

import java.util.*;

public class M01_CloneGraph {

    static class Node { int val; List<Node> neighbors = new ArrayList<>(); Node(int v) { val = v; } }

    static Node build(int[][] adjList) {
        if (adjList.length == 0) return null;
        Node[] nodes = new Node[adjList.length + 1];
        for (int i = 1; i <= adjList.length; i++) nodes[i] = new Node(i);
        for (int i = 1; i <= adjList.length; i++) for (int v : adjList[i - 1]) nodes[i].neighbors.add(nodes[v]);
        return nodes[1];
    }
    static List<List<Integer>> dump(Node start, Set<Node> seenOut) {   // adjacency list by val, collects nodes
        if (start == null) return List.of();
        Map<Integer, Node> byVal = new TreeMap<>();
        Deque<Node> q = new ArrayDeque<>(List.of(start));
        byVal.put(start.val, start);
        while (!q.isEmpty()) { Node u = q.poll(); seenOut.add(u); for (Node v : u.neighbors) if (byVal.putIfAbsent(v.val, v) == null) q.add(v); }
        List<List<Integer>> res = new ArrayList<>();
        for (Node u : byVal.values()) { List<Integer> l = new ArrayList<>(); for (Node v : u.neighbors) l.add(v.val); res.add(l); }
        return res;
    }

    static Node cloneDFS(Node node) { return dfs(node, new HashMap<>()); }
    private static Node dfs(Node node, Map<Node, Node> copies) {
        if (node == null) return null;
        Node c = copies.get(node);
        if (c != null) return c;
        c = new Node(node.val);
        copies.put(node, c);                                         // register before recursing (cycles)
        for (Node nb : node.neighbors) c.neighbors.add(dfs(nb, copies));
        return c;
    }

    static Node cloneGraph(Node node) {
        if (node == null) return null;
        Map<Node, Node> copies = new HashMap<>();
        copies.put(node, new Node(node.val));
        Deque<Node> q = new ArrayDeque<>(List.of(node));
        while (!q.isEmpty()) {
            Node u = q.poll();
            for (Node v : u.neighbors) {
                if (!copies.containsKey(v)) { copies.put(v, new Node(v.val)); q.add(v); }
                copies.get(u).neighbors.add(copies.get(v));
            }
        }
        return copies.get(node);
    }

    public static void main(String[] args) {
        int[][] ex = {{2, 4}, {1, 3}, {2, 4}, {1, 3}};
        Node g = build(ex);
        Set<Node> orig = new HashSet<>(), copy = new HashSet<>();
        List<List<Integer>> want = dump(g, orig);
        check("example structure", want, dump(cloneGraph(g), copy));
        copy.retainAll(orig);
        check("no shared nodes", 0, copy.size());
        check("null", List.of(), dump(cloneGraph(null), new HashSet<>()));
        Random r = new Random(237);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(10);
            List<Set<Integer>> adj = new ArrayList<>();
            for (int i = 0; i <= n; i++) adj.add(new TreeSet<>());
            for (int v = 2; v <= n; v++) { int u = 1 + r.nextInt(v - 1); adj.get(u).add(v); adj.get(v).add(u); }   // connected
            for (int k = r.nextInt(n); k > 0; k--) { int a = 1 + r.nextInt(n), b = 1 + r.nextInt(n); if (a != b) { adj.get(a).add(b); adj.get(b).add(a); } }
            int[][] al = new int[n][];
            for (int i = 1; i <= n; i++) al[i - 1] = adj.get(i).stream().mapToInt(Integer::intValue).toArray();
            Node x = build(al);
            Set<Node> o = new HashSet<>(), c1 = new HashSet<>(), c2 = new HashSet<>();
            List<List<Integer>> w = dump(x, o);
            same("bfs", w, dump(cloneGraph(x), c1));
            same("dfs", w, dump(cloneDFS(x), c2));
            c1.retainAll(o); c2.retainAll(o);
            same("deep copy", 0, c1.size() + c2.size());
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
