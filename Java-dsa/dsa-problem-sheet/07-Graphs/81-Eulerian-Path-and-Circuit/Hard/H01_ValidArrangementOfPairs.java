/*
 * ============================================================================
 *  HARD 01 : VALID ARRANGEMENT OF PAIRS                       LeetCode #2097
 *  https://leetcode.com/problems/valid-arrangement-of-pairs/
 *  Stage 7 · Pattern 81 · Eulerian Path and Circuit
 *  Run:  java H01_ValidArrangementOfPairs.java
 * ============================================================================
 *
 *  PROBLEM
 *    pairs[i] = [start, end]. Arrange ALL pairs so each pair's end equals the next pair's start. A
 *    valid arrangement is guaranteed. n up to 10^5, values up to 10^9.
 *      [[5,1],[4,5],[11,9],[9,4]] -> [[11,9],[9,4],[4,5],[5,1]]
 *
 *  HOW TO THINK ABOUT IT
 *    Values are nodes, each pair is a directed edge start -> end. Using every pair once in a chain =
 *    Eulerian path. Start node: the value with out - in = 1 if it exists, otherwise any value (it's
 *    a circuit). Hierholzer, but record EDGES: when popping a node reached via an edge, prepend that
 *    edge.
 *
 *  APPROACH 1 · BACKTRACKING OVER ORDERS (tiny)          exponential
 *  APPROACH 2 · EULER PATH ON VALUES (best)              Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each pair is an edge between numbers; chaining all pairs is an Euler path. Start where out-degree
 *     exceeds in-degree, run Hierholzer, and output the edges in reverse pop order."
 *
 *  EDGE CASES   circuit (no imbalance); repeated identical pairs; self-loops [x, x].
 * ============================================================================
 */

import java.util.*;

public class H01_ValidArrangementOfPairs {

    static boolean bruteExists(int[][] p) { for (int s = 0; s < p.length; s++) { boolean[] used = new boolean[p.length]; used[s] = true; if (bt(p, p[s][1], used, 1)) return true; } return p.length == 0; }
    private static boolean bt(int[][] p, int end, boolean[] used, int c) {
        if (c == p.length) return true;
        for (int i = 0; i < p.length; i++) if (!used[i] && p[i][0] == end) { used[i] = true; if (bt(p, p[i][1], used, c + 1)) return true; used[i] = false; }
        return false;
    }

    static int[][] validArrangement(int[][] pairs) {
        Map<Integer, List<Integer>> adj = new HashMap<>();             // value -> list of pair indices
        Map<Integer, Integer> balance = new HashMap<>();
        for (int i = 0; i < pairs.length; i++) {
            adj.computeIfAbsent(pairs[i][0], x -> new ArrayList<>()).add(i);
            balance.merge(pairs[i][0], 1, Integer::sum);
            balance.merge(pairs[i][1], -1, Integer::sum);
        }
        int start = pairs[0][0];
        for (Map.Entry<Integer, Integer> e : balance.entrySet()) if (e.getValue() == 1) { start = e.getKey(); break; }
        Map<Integer, Integer> ptr = new HashMap<>();
        Deque<int[]> st = new ArrayDeque<>();                          // {node, edge used to get here (-1 for start)}
        st.push(new int[]{start, -1});
        LinkedList<int[]> res = new LinkedList<>();
        while (!st.isEmpty()) {
            int[] top = st.peek(); int u = top[0];
            List<Integer> out = adj.getOrDefault(u, List.of());
            int k = ptr.getOrDefault(u, 0);
            if (k < out.size()) { ptr.put(u, k + 1); int ei = out.get(k); st.push(new int[]{pairs[ei][1], ei}); }
            else { st.pop(); if (top[1] >= 0) res.addFirst(pairs[top[1]]); }
        }
        return res.toArray(new int[0][]);
    }

    static boolean valid(int[][] pairs, int[][] arr) {
        if (arr.length != pairs.length) return false;
        Map<Long, Integer> avail = new HashMap<>(); for (int[] p : pairs) avail.merge((long) p[0] * 1_000_000 + p[1], 1, Integer::sum);
        for (int i = 0; i < arr.length; i++) { if (avail.merge((long) arr[i][0] * 1_000_000 + arr[i][1], -1, Integer::sum) < 0) return false; if (i > 0 && arr[i - 1][1] != arr[i][0]) return false; }
        return true;
    }

    public static void main(String[] args) {
        int[][] e1 = {{5, 1}, {4, 5}, {11, 9}, {9, 4}};
        check("example 1", "[[11, 9], [9, 4], [4, 5], [5, 1]]", Arrays.deepToString(validArrangement(e1)));
        int[][] e2 = {{1, 3}, {3, 2}, {2, 1}};
        check("example 2 valid", true, valid(e2, validArrangement(e2)));
        int[][] e3 = {{1, 2}, {1, 3}, {2, 1}};
        check("example 3 valid", true, valid(e3, validArrangement(e3)));
        Random r = new Random(350);
        for (int t = 0; t < 300; t++) {
            int m = 1 + r.nextInt(7), cur = r.nextInt(5);
            List<int[]> w = new ArrayList<>();
            for (int k = 0; k < m; k++) { int nx = r.nextInt(5); w.add(new int[]{cur, nx}); cur = nx; }   // guaranteed arrangement
            Collections.shuffle(w, r);
            int[][] p = w.toArray(new int[0][]);
            same("brute agrees one exists", true, bruteExists(p));
            same("valid", true, valid(p, validArrangement(p)));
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
