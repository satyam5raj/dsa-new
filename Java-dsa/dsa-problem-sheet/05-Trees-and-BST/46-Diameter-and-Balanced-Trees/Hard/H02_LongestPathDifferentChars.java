/*
 * ============================================================================
 *  HARD 02 : LONGEST PATH WITH DIFFERENT ADJACENT CHARACTERS  LeetCode #2246
 *  https://leetcode.com/problems/longest-path-with-different-adjacent-characters/
 *  Stage 5 · Pattern 46 · Diameter and Balanced Trees
 *  Run:  java H02_LongestPathDifferentChars.java
 * ============================================================================
 *
 *  PROBLEM
 *    General tree given by parent[] (parent[0] = -1), node i has character s[i].
 *    Longest path (in NODES) where no two adjacent nodes have the same character.
 *    n up to 10^5.
 *      parent [-1,0,0,1,1,2], s "abacbe" -> 3      parent [-1,0,0,0], s "aabc" -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Diameter in a GENERAL tree: a node can have many children, but a path through it
 *    uses at most TWO of their arms. So keep the TOP TWO valid arms:
 *        for each child c with s[c] != s[node]:  arm candidate = chain(c)
 *        best = max(best, 1 + top1 + top2);  chain(node) = 1 + top1
 *    Children with the same character can't join, but must still be processed (their
 *    own subtrees may contain the answer).
 *
 *          a(0)            children of 0: 1 'b' (chain 2: b-c? 1->3 'c' ok), 2 'a' (same: skip)
 *         /    \           at 0: top1 = 2 -> path 3 (a-b-c)
 *       b(1)   a(2)
 *       /  \     \
 *     c(3) b(4)  e(5)
 *
 *    Iterative order: process nodes so children come before parents (BFS order reversed,
 *    or Kahn-style from the leaves) — avoids recursion depth 10^5.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: from every node, DFS over valid edges for the farthest node -> O(n^2).
 *    2. Postorder with top-two arms -> O(n).
 *
 *  APPROACH 1 · DFS FROM EVERY NODE                      Time O(n^2)  Space O(n)
 *  APPROACH 2 · TOP-TWO ARMS, CHILDREN BEFORE PARENTS (best)  Time O(n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each node's longest downward chain is computed once and combined at the parent; only
 *    the two biggest arms matter for a path through a node.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Build the graph of allowed edges (different characters) and from each node find the
 *            longest simple path."
 *    Best:  "Bottom-up, each node's chain = 1 + the longest chain among children with a different
 *            character. While scanning children I keep the two longest; the path through the node
 *            is 1 + top1 + top2. Process nodes in reverse BFS order so it's iterative."
 *
 *  EDGE CASES   n = 1 -> 1; all characters equal -> 1; star with distinct leaves -> 3.
 * ============================================================================
 */

import java.util.*;

public class H02_LongestPathDifferentChars {

    static int brute(int[] parent, String s) {
        int n = parent.length;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int i = 1; i < n; i++) if (s.charAt(i) != s.charAt(parent[i])) { adj.get(i).add(parent[i]); adj.get(parent[i]).add(i); }
        int best = 0;
        for (int i = 0; i < n; i++) best = Math.max(best, far(i, -1, adj));
        return best;
    }
    private static int far(int u, int from, List<List<Integer>> adj) {
        int best = 1;
        for (int v : adj.get(u)) if (v != from) best = Math.max(best, 1 + far(v, u, adj));
        return best;
    }

    static int longestPath(int[] parent, String s) {
        int n = parent.length;
        List<List<Integer>> children = new ArrayList<>();
        for (int i = 0; i < n; i++) children.add(new ArrayList<>());
        for (int i = 1; i < n; i++) children.get(parent[i]).add(i);
        int[] order = new int[n];                                    // BFS order: parents before children
        int head = 0, tail = 0;
        order[tail++] = 0;
        while (head < tail) for (int c : children.get(order[head++])) order[tail++] = c;
        int[] chain = new int[n];
        int best = 1;
        for (int k = n - 1; k >= 0; k--) {                           // reversed: children first
            int u = order[k], top1 = 0, top2 = 0;
            for (int c : children.get(u)) {
                if (s.charAt(c) == s.charAt(u)) continue;            // can't connect
                if (chain[c] > top1) { top2 = top1; top1 = chain[c]; }
                else if (chain[c] > top2) top2 = chain[c];
            }
            best = Math.max(best, 1 + top1 + top2);
            chain[u] = 1 + top1;
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 3, longestPath(new int[]{-1, 0, 0, 1, 1, 2}, "abacbe"));
        check("example 2", 3, longestPath(new int[]{-1, 0, 0, 0}, "aabc"));
        int n = 100_000;
        int[] chainParents = new int[n]; chainParents[0] = -1;
        StringBuilder sb = new StringBuilder("a");
        for (int i = 1; i < n; i++) { chainParents[i] = i - 1; sb.append(i % 2 == 0 ? 'a' : 'b'); }
        check("100k chain, alternating", n, longestPath(chainParents, sb.toString()));
        Random r = new Random(91);
        for (int t = 0; t < 300; t++) {
            int m = 1 + r.nextInt(25);
            int[] p = new int[m]; p[0] = -1;
            for (int i = 1; i < m; i++) p[i] = r.nextInt(i);
            String s = randString(r, m, "abc");
            same("random", brute(p, s), longestPath(p, s));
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
