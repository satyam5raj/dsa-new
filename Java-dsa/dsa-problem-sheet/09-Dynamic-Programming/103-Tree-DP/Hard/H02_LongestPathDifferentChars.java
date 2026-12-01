/*
 * ============================================================================
 *  HARD 02 : LONGEST PATH WITH DIFFERENT ADJACENT CHARACTERS  (revisited as tree DP)   LeetCode #2246
 *  https://leetcode.com/problems/longest-path-with-different-adjacent-characters/
 *  Stage 9 · Pattern 103 · Tree DP
 *  Run:  java H02_LongestPathDifferentChars.java
 *  Full write-up: 05-Trees-and-BST/46-Diameter-and-Balanced-Trees/Hard/H02_LongestPathDifferentChars.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    General tree (parent array, n <= 10^5), each node has a letter; longest path (in NODES) where
 *    adjacent nodes have different letters. Diameter DP with a FILTER: a child's chain extends the
 *    parent only if their letters differ; bend at v = 1 + top two valid child chains.
 *    LC doesn't promise parent[i] < i, and the tree can be 10^5 deep, so process nodes in reverse BFS
 *    order from the root 0 (children before parents) — no recursion.
 *      parent [-1,0,0,1,1,2], s "abacbe" -> 3      parent [-1,0,0,0], s "aabc" -> 3
 *
 *  APPROACH 1 · DFS FROM EVERY NODE OVER VALID EDGES     Time O(n^2)
 *  APPROACH 2 · TOP-TWO CHAINS TREE DP                   Time O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "It's the diameter, except an edge only counts when the letters differ. Each node keeps its longest
 *     valid downward chain; the answer bends at a node through its two longest valid child chains."
 * ============================================================================
 */

import java.util.*;

public class H02_LongestPathDifferentChars {

    static int brute(int[] parent, String s) {
        int n = parent.length; List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>());
        for (int i = 1; i < n; i++) if (s.charAt(i) != s.charAt(parent[i])) { a.get(i).add(parent[i]); a.get(parent[i]).add(i); }
        int best = 0;
        for (int src = 0; src < n; src++) { int[] d = new int[n]; Arrays.fill(d, -1); d[src] = 1; Deque<Integer> q = new ArrayDeque<>(List.of(src)); while (!q.isEmpty()) { int u = q.poll(); best = Math.max(best, d[u]); for (int v : a.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } } }
        return best;
    }

    static int longestPath(int[] parent, String s) {
        int n = parent.length; List<List<Integer>> kids = new ArrayList<>(); for (int i = 0; i < n; i++) kids.add(new ArrayList<>());
        for (int i = 1; i < n; i++) kids.get(parent[i]).add(i);
        int[] order = new int[n]; int h = 0, t = 0; order[t++] = 0;
        while (h < t) for (int c : kids.get(order[h++])) order[t++] = c;
        int[] chain = new int[n]; int best = 1;
        for (int k = n - 1; k >= 0; k--) {
            int v = order[k], top1 = 0, top2 = 0;
            for (int c : kids.get(v)) {
                if (s.charAt(c) == s.charAt(v)) continue;
                if (chain[c] > top1) { top2 = top1; top1 = chain[c]; } else if (chain[c] > top2) top2 = chain[c];
            }
            chain[v] = 1 + top1;
            best = Math.max(best, 1 + top1 + top2);
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 3, longestPath(new int[]{-1, 0, 0, 1, 1, 2}, "abacbe"));
        check("example 2", 3, longestPath(new int[]{-1, 0, 0, 0}, "aabc"));
        Random r = new Random(514);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(15); int[] p = new int[n]; p[0] = -1; for (int i = 1; i < n; i++) p[i] = r.nextInt(i);
            String s = randString(r, n, "abc");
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
