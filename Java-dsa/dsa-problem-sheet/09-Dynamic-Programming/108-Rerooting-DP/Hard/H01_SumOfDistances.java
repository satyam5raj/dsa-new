/*
 * ============================================================================
 *  HARD 01 : SUM OF DISTANCES IN TREE                         LeetCode #834
 *  https://leetcode.com/problems/sum-of-distances-in-tree/
 *  Stage 9 · Pattern 108 · Rerooting DP
 *  Run:  java H01_SumOfDistances.java
 * ============================================================================
 *
 *  PROBLEM
 *    Tree with n nodes (<= 3·10^4). For every node, the sum of distances to all other nodes.
 *      n 6, [[0,1],[0,2],[2,3],[2,4],[2,5]] -> [8,12,6,10,10,10]      n 1 -> [0]      n 2, [[1,0]] -> [1,1]
 *
 *  HOW TO THINK ABOUT IT
 *    Down pass from root 0: size[v] = nodes in v's subtree; sub[v] = Σ distances from v to its subtree
 *        sub[v] = Σ (sub[c] + size[c])          -> ans[0] = sub[0]
 *    Up pass: moving the root from p to child c, the size[c] nodes in c's subtree get 1 closer and the other
 *    n − size[c] nodes get 1 farther:
 *        ans[c] = ans[p] − size[c] + (n − size[c])
 *
 *  APPROACH 1 · BFS FROM EVERY NODE                      Time O(n^2)
 *  APPROACH 2 · SUBTREE SIZES + REROOT (best)            Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I get the answer for one root with subtree sizes. When the root moves across an edge to child c, c's
 *     subtree is one step closer and everything else one step farther, so the new sum is the old sum minus
 *     size[c] plus n − size[c]. A second pass fills every node."
 *
 *  EDGE CASES   n = 1; star; path.
 * ============================================================================
 */

import java.util.*;

public class H01_SumOfDistances {

    static int[] brute(int n, int[][] e) {
        List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>()); for (int[] x : e) { a.get(x[0]).add(x[1]); a.get(x[1]).add(x[0]); }
        int[] ans = new int[n];
        for (int s = 0; s < n; s++) { int[] d = new int[n]; Arrays.fill(d, -1); d[s] = 0; Deque<Integer> q = new ArrayDeque<>(List.of(s)); while (!q.isEmpty()) { int u = q.poll(); ans[s] += d[u]; for (int v : a.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } } }
        return ans;
    }

    static int[] sumOfDistancesInTree(int n, int[][] edges) {
        List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>());
        for (int[] e : edges) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); }
        int[] parent = new int[n], order = new int[n]; Arrays.fill(parent, -1); int h = 0, t = 0; order[t++] = 0;
        while (h < t) { int u = order[h++]; for (int v : a.get(u)) if (v != parent[u]) { parent[v] = u; order[t++] = v; } }
        int[] size = new int[n], ans = new int[n];
        for (int k = n - 1; k >= 0; k--) {                          // down pass
            int v = order[k]; size[v] += 1;
            if (parent[v] >= 0) { size[parent[v]] += size[v]; ans[parent[v]] += ans[v] + size[v]; }
        }
        for (int k = 1; k < n; k++) { int c = order[k]; ans[c] = ans[parent[c]] - size[c] + (n - size[c]); }   // up pass
        return ans;
    }

    public static void main(String[] args) {
        check("example 1", "[8, 12, 6, 10, 10, 10]", Arrays.toString(sumOfDistancesInTree(6, new int[][]{{0, 1}, {0, 2}, {2, 3}, {2, 4}, {2, 5}})));
        check("example 2", "[0]", Arrays.toString(sumOfDistancesInTree(1, new int[0][])));
        check("example 3", "[1, 1]", Arrays.toString(sumOfDistancesInTree(2, new int[][]{{1, 0}})));
        Random r = new Random(545);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(15); int[][] e = new int[n - 1][]; for (int v = 1; v < n; v++) e[v - 1] = new int[]{r.nextInt(v), v}; same("random", Arrays.toString(brute(n, e)), Arrays.toString(sumOfDistancesInTree(n, e))); }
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
