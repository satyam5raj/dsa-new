/*
 * ============================================================================
 *  HARD 01 : LONGEST CYCLE IN A GRAPH                         LeetCode #2360
 *  https://leetcode.com/problems/longest-cycle-in-a-graph/
 *  Stage 7 · Pattern 68 · Cycle Detection
 *  Run:  java H01_LongestCycle.java
 * ============================================================================
 *
 *  PROBLEM
 *    n ≤ 10^5 nodes, each with AT MOST one outgoing edge: edges[i] (or -1). Length of the longest
 *    cycle, or -1.
 *      [3,3,4,2,3] -> 3   (2 -> 4 -> 3 -> 2)        [2,-1,3,1] -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    Functional graph: from any node there's only one walk. Walk from each unvisited node,
 *    stamping each node with a global time counter. If the walk hits a node stamped DURING THIS
 *    WALK (stamp >= this walk's start time), a cycle closes, with length = now - stamp[node].
 *    If it hits a node from an earlier walk, stop: that part was already explored.
 *    Every node is stamped once -> O(n).
 *
 *        walk from 0: 0(t0) -> 3(t1) -> 2(t2) -> 4(t3) -> 3 (stamped t1 >= start 0)
 *        cycle length = 4 - 1 = 3
 *
 *  APPROACH 1 · WALK FROM EVERY NODE WITH A FRESH MAP    Time O(n^2)
 *  APPROACH 2 · GLOBAL TIMESTAMPS PER WALK (best)        Time O(n)  Space O(n)
 *  (Kahn alternative: remove nodes with in-degree 0 repeatedly; what remains are pure cycles,
 *   then measure each.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Follow the single edge from each node, recording positions in a map, until a repeat."
 *    Stamps:"One global clock. A node first seen in the current walk closes a cycle whose length is
 *            the clock difference; a node from an older walk means nothing new ahead."
 *
 *  EDGE CASES   self-loop (length 1); no cycles -> -1.
 * ============================================================================
 */

import java.util.*;

public class H01_LongestCycle {

    static int brute(int[] edges) {
        int best = -1;
        for (int s = 0; s < edges.length; s++) {
            Map<Integer, Integer> pos = new HashMap<>(); int step = 0;
            for (int u = s; u != -1; u = edges[u]) {
                Integer p = pos.get(u);
                if (p != null) { best = Math.max(best, step - p); break; }
                pos.put(u, step++);
            }
        }
        return best;
    }

    static int longestCycle(int[] edges) {
        int n = edges.length, clock = 1, best = -1;
        int[] stamp = new int[n];                                    // 0 = never visited
        for (int s = 0; s < n; s++) {
            if (stamp[s] != 0) continue;
            int start = clock, u = s;
            while (u != -1 && stamp[u] == 0) { stamp[u] = clock++; u = edges[u]; }
            if (u != -1 && stamp[u] >= start) best = Math.max(best, clock - stamp[u]);   // closed in this walk
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 3, longestCycle(new int[]{3, 3, 4, 2, 3}));
        check("example 2", -1, longestCycle(new int[]{2, -1, 3, 1}));
        check("self loop", 1, longestCycle(new int[]{0}));
        Random r = new Random(275);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(15);
            int[] e = new int[n];
            for (int i = 0; i < n; i++) e[i] = r.nextInt(4) == 0 ? -1 : r.nextInt(n);
            same("random", brute(e), longestCycle(e));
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
