/*
 * ============================================================================
 *  MEDIUM 03 : FLOWER PLANTING WITH NO ADJACENT               LeetCode #1042
 *  https://leetcode.com/problems/flower-planting-with-no-adjacent/
 *  Stage 7 · Pattern 70 · Bipartite Graph
 *  Run:  java M03_FlowerPlanting.java
 * ============================================================================
 *
 *  PROBLEM
 *    n gardens, paths between them; every garden has AT MOST 3 paths. Plant one of 4 flower types
 *    in each garden so connected gardens differ. Return any valid assignment.
 *      n 3, [[1,2],[2,3],[3,1]] -> e.g. [1,2,3]
 *
 *  HOW TO THINK ABOUT IT
 *    Graph colouring generalises bipartite checking (2 colours) to k colours. In general it's
 *    NP-hard, but here max degree 3 < 4 colours: when we colour a garden, at most 3 neighbours
 *    are already coloured, so some colour is always free -> greedy, in any order, never fails.
 *
 *  APPROACH 1 · BACKTRACKING OVER COLOURS                Time exponential worst (never backtracks here)
 *  APPROACH 2 · GREEDY: SMALLEST UNUSED COLOUR (best)    Time O(n + E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Backtrack: "Assign colours garden by garden, undoing on conflict."
 *    Greedy:    "Each garden has at most three neighbours, so of four colours at least one is unused by
 *                them; pick it. The degree bound guarantees greedy works."
 *
 *  EDGE CASES   isolated gardens; n = 1.
 * ============================================================================
 */

import java.util.*;

public class M03_FlowerPlanting {

    static int[] backtrack(int n, int[][] paths) {
        List<List<Integer>> a = adj(n, paths); int[] res = new int[n];
        return bt(a, 0, res) ? res : null;
    }
    private static boolean bt(List<List<Integer>> a, int i, int[] res) {
        if (i == res.length) return true;
        for (int c = 1; c <= 4; c++) {
            boolean ok = true; for (int v : a.get(i)) if (res[v] == c) { ok = false; break; }
            if (!ok) continue;
            res[i] = c; if (bt(a, i + 1, res)) return true; res[i] = 0;
        }
        return false;
    }
    static List<List<Integer>> adj(int n, int[][] paths) { List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>()); for (int[] p : paths) { a.get(p[0] - 1).add(p[1] - 1); a.get(p[1] - 1).add(p[0] - 1); } return a; }

    static int[] gardenNoAdj(int n, int[][] paths) {
        List<List<Integer>> a = adj(n, paths);
        int[] res = new int[n];
        for (int u = 0; u < n; u++) {
            boolean[] used = new boolean[5];
            for (int v : a.get(u)) used[res[v]] = true;
            for (int c = 1; c <= 4; c++) if (!used[c]) { res[u] = c; break; }
        }
        return res;
    }

    static boolean valid(int[][] paths, int[] res) { for (int[] p : paths) if (res[p[0] - 1] == res[p[1] - 1]) return false; for (int x : res) if (x < 1 || x > 4) return false; return true; }

    public static void main(String[] args) {
        int[][] ex = {{1, 2}, {2, 3}, {3, 1}};
        check("example 1 valid", true, valid(ex, gardenNoAdj(3, ex)));
        int[][] ex3 = {{1, 2}, {2, 3}, {3, 4}, {4, 1}, {1, 3}, {2, 4}};
        check("example 3 valid", true, valid(ex3, gardenNoAdj(4, ex3)));
        Random r = new Random(289);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10);
            int[] deg = new int[n]; Set<List<Integer>> s = new HashSet<>();
            for (int k = 0; k < 3 * n; k++) { int a = r.nextInt(n), b = r.nextInt(n); if (a != b && deg[a] < 3 && deg[b] < 3 && s.add(List.of(Math.min(a, b), Math.max(a, b)))) { deg[a]++; deg[b]++; } }
            int[][] paths = s.stream().map(x -> new int[]{x.get(0) + 1, x.get(1) + 1}).toArray(int[][]::new);
            same("backtracking finds one", true, backtrack(n, paths) != null);
            same("greedy valid", true, valid(paths, gardenNoAdj(n, paths)));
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
