/*
 * ============================================================================
 *  MEDIUM 03 : EVALUATE DIVISION  (revisited as Floyd–Warshall)   LeetCode #399
 *  https://leetcode.com/problems/evaluate-division/
 *  Stage 7 · Pattern 75 · Floyd-Warshall
 *  Run:  java M03_EvaluateDivision.java
 *  Full write-up (DFS, weighted union-find): 07-Graphs/64-Graph-Representation/Medium/M04_EvaluateDivision.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    ratio[i][j] = i / j. Known equations fill some entries (and reciprocals), ratio[i][i] = 1.
 *    If i / k and k / j are known, then i / j = (i / k) · (k / j): Floyd–Warshall with
 *    "multiply" instead of "add" and "known?" instead of "min". At most 40 variables -> trivial.
 *    After the triple loop every query is a lookup.
 *
 *  APPROACH 1 · DFS PER QUERY                            Time O(Q · (V + E))
 *  APPROACH 2 · FLOYD ON RATIOS                          Time O(V^3 + Q)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Index the variables; fill known ratios and their reciprocals; then for each middle variable k,
 *     any unknown i/j with known i/k and k/j becomes their product. Queries read the table."
 * ============================================================================
 */

import java.util.*;

public class M03_EvaluateDivision {

    static double[] viaDFS(List<List<String>> eq, double[] values, List<List<String>> queries) {
        Map<String, Map<String, Double>> g = new HashMap<>();
        for (int i = 0; i < eq.size(); i++) {
            g.computeIfAbsent(eq.get(i).get(0), x -> new HashMap<>()).put(eq.get(i).get(1), values[i]);
            g.computeIfAbsent(eq.get(i).get(1), x -> new HashMap<>()).put(eq.get(i).get(0), 1 / values[i]);
        }
        double[] res = new double[queries.size()];
        for (int i = 0; i < res.length; i++) { String c = queries.get(i).get(0), d = queries.get(i).get(1); res[i] = !g.containsKey(c) || !g.containsKey(d) ? -1 : dfs(g, c, d, new HashSet<>()); }
        return res;
    }
    private static double dfs(Map<String, Map<String, Double>> g, String u, String t, Set<String> seen) {
        if (u.equals(t)) return 1; seen.add(u);
        for (var e : g.get(u).entrySet()) if (!seen.contains(e.getKey())) { double r = dfs(g, e.getKey(), t, seen); if (r >= 0) return r * e.getValue(); }
        return -1;
    }

    static double[] calcEquation(List<List<String>> equations, double[] values, List<List<String>> queries) {
        Map<String, Integer> id = new HashMap<>();
        for (List<String> e : equations) for (String s : e) id.putIfAbsent(s, id.size());
        int n = id.size();
        double[][] r = new double[n][n];                              // 0 = unknown
        for (int i = 0; i < n; i++) r[i][i] = 1;
        for (int i = 0; i < equations.size(); i++) {
            int a = id.get(equations.get(i).get(0)), b = id.get(equations.get(i).get(1));
            r[a][b] = values[i]; r[b][a] = 1 / values[i];
        }
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) if (r[i][k] != 0) for (int j = 0; j < n; j++) if (r[i][j] == 0 && r[k][j] != 0) r[i][j] = r[i][k] * r[k][j];
        double[] res = new double[queries.size()];
        for (int q = 0; q < res.length; q++) {
            Integer a = id.get(queries.get(q).get(0)), b = id.get(queries.get(q).get(1));
            res[q] = a == null || b == null || r[a][b] == 0 ? -1.0 : r[a][b];
        }
        return res;
    }

    public static void main(String[] args) {
        List<List<String>> eq = List.of(List.of("a", "b"), List.of("b", "c"));
        List<List<String>> q = List.of(List.of("a", "c"), List.of("b", "a"), List.of("a", "e"), List.of("a", "a"), List.of("x", "x"));
        check("example 1", new double[]{6.0, 0.5, -1.0, 1.0, -1.0}, calcEquation(eq, new double[]{2.0, 3.0}, q));
        Random r = new Random(323);
        String[] names = {"a", "b", "c", "d", "e", "f"};
        for (int t = 0; t < 200; t++) {
            double[] val = new double[6]; for (int i = 0; i < 6; i++) val[i] = 1 + r.nextInt(9);
            List<List<String>> eqs = new ArrayList<>(); List<Double> vs = new ArrayList<>();
            for (int k = r.nextInt(6); k > 0; k--) { int i = r.nextInt(5), j = r.nextInt(5); if (i == j) continue; eqs.add(List.of(names[i], names[j])); vs.add(val[i] / val[j]); }
            double[] values = vs.stream().mapToDouble(Double::doubleValue).toArray();
            List<List<String>> qs = new ArrayList<>(); for (int k = 0; k < 6; k++) qs.add(List.of(names[r.nextInt(6)], names[r.nextInt(6)]));
            double[] a = viaDFS(eqs, values, qs), b = calcEquation(eqs, values, qs);
            boolean ok = true; for (int i = 0; i < a.length; i++) ok &= Math.abs(a[i] - b[i]) < 1e-9;
            same("random", true, ok);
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
