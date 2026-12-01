/*
 * ============================================================================
 *  MEDIUM 02 : POSSIBLE BIPARTITION                           LeetCode #886
 *  https://leetcode.com/problems/possible-bipartition/
 *  Stage 7 · Pattern 70 · Bipartite Graph
 *  Run:  java M02_PossibleBipartition.java
 * ============================================================================
 *
 *  PROBLEM
 *    n people (1..n); dislikes[i] = [a, b] means a and b can't be in the same group. Can everyone be
 *    split into two groups?
 *      n 4, [[1,2],[1,3],[2,4]] -> true      n 3, [[1,2],[1,3],[2,3]] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    "Dislike" edges must cross groups -> is the dislike graph bipartite? This file uses recursive
 *    DFS colouring (vs BFS in M01) to show both work.
 *
 *  APPROACH 1 · TRY ALL 2^n GROUPINGS                    Time O(2^n · E)
 *  APPROACH 2 · DFS 2-COLOURING (best)                   Time O(n + E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Build the dislike graph; DFS assigns each neighbour the opposite group; a dislike edge inside
 *     one group means it's impossible."
 *
 *  EDGE CASES   no dislikes -> true.
 * ============================================================================
 */

import java.util.*;

public class M02_PossibleBipartition {

    static boolean brute(int n, int[][] d) {
        for (int mask = 0; mask < (1 << n); mask++) {
            boolean ok = true;
            for (int[] e : d) if ((mask >> (e[0] - 1) & 1) == (mask >> (e[1] - 1) & 1)) { ok = false; break; }
            if (ok) return true;
        }
        return false;
    }

    static boolean possibleBipartition(int n, int[][] dislikes) {
        List<List<Integer>> a = new ArrayList<>();
        for (int i = 0; i <= n; i++) a.add(new ArrayList<>());
        for (int[] e : dislikes) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); }
        int[] group = new int[n + 1];
        for (int s = 1; s <= n; s++) if (group[s] == 0 && !dfs(a, s, 1, group)) return false;
        return true;
    }
    private static boolean dfs(List<List<Integer>> a, int u, int g, int[] group) {
        group[u] = g;
        for (int v : a.get(u)) {
            if (group[v] == g) return false;
            if (group[v] == 0 && !dfs(a, v, -g, group)) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", true, possibleBipartition(4, new int[][]{{1, 2}, {1, 3}, {2, 4}}));
        check("example 2", false, possibleBipartition(3, new int[][]{{1, 2}, {1, 3}, {2, 3}}));
        Random r = new Random(288);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10);
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(n + 3); k > 0; k--) { int a = 1 + r.nextInt(n), b = 1 + r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] d = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            same("random", brute(n, d), possibleBipartition(n, d));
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
