/*
 * ============================================================================
 *  MEDIUM 04 : EVALUATE DIVISION                              LeetCode #399
 *  https://leetcode.com/problems/evaluate-division/
 *  Stage 7 · Pattern 64 · Graph Representation
 *  Run:  java M04_EvaluateDivision.java
 * ============================================================================
 *
 *  PROBLEM
 *    equations[i] = [A, B] with values[i] = A / B. For each query [C, D] return C / D, or -1.0
 *    if it can't be determined (unknown variable or no relation).
 *      a/b = 2, b/c = 3 -> a/c = 6, b/a = 0.5, a/e = -1, a/a = 1, x/x = -1
 *
 *  HOW TO THINK ABOUT IT
 *    Variables are nodes; A / B = k is an edge A -> B with weight k AND B -> A with 1/k.
 *    C / D = product of weights along ANY path C -> D (all paths agree for consistent input).
 *    -> weighted adjacency list + DFS per query.
 *
 *    Weighted union-find: store weight[x] = x / parent(x). find compresses paths and
 *    multiplies weights, so x / root is known; C / D = (C / root) / (D / root) if same root.
 *
 *  APPROACH 1 · WEIGHTED GRAPH + DFS PER QUERY           Time O(Q · (V + E))
 *  APPROACH 2 · WEIGHTED UNION-FIND (best for many Q)    Time O((E + Q) α(V))
 *  (Floyd–Warshall on ratios also works: O(V^3) once, O(1) per query — see Pattern 75.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS: "Each equation adds two directed edges with reciprocal weights; a query multiplies the
 *          weights along a DFS path from C to D."
 *    UF:  "Each variable stores its ratio to its parent; find() compresses the path while
 *          multiplying ratios. union sets parent weights so that A / B = value holds. Answer is
 *          ratio(C) / ratio(D) when both share a root."
 *
 *  EDGE CASES   unknown variables -> -1 (even x/x); same variable -> 1.
 * ============================================================================
 */

import java.util.*;

public class M04_EvaluateDivision {

    static double[] viaDFS(List<List<String>> eq, double[] values, List<List<String>> queries) {
        Map<String, Map<String, Double>> g = new HashMap<>();
        for (int i = 0; i < eq.size(); i++) {
            String a = eq.get(i).get(0), b = eq.get(i).get(1);
            g.computeIfAbsent(a, x -> new HashMap<>()).put(b, values[i]);
            g.computeIfAbsent(b, x -> new HashMap<>()).put(a, 1 / values[i]);
        }
        double[] res = new double[queries.size()];
        for (int i = 0; i < res.length; i++) {
            String c = queries.get(i).get(0), d = queries.get(i).get(1);
            res[i] = !g.containsKey(c) || !g.containsKey(d) ? -1.0 : dfs(g, c, d, new HashSet<>());
        }
        return res;
    }
    private static double dfs(Map<String, Map<String, Double>> g, String u, String target, Set<String> seen) {
        if (u.equals(target)) return 1.0;
        seen.add(u);
        for (Map.Entry<String, Double> e : g.get(u).entrySet())
            if (!seen.contains(e.getKey())) { double r = dfs(g, e.getKey(), target, seen); if (r >= 0) return r * e.getValue(); }
        return -1.0;
    }

    static Map<String, String> parent;
    static Map<String, Double> ratio;                               // node / parent
    static String find(String x) {
        String p = parent.get(x);
        if (!p.equals(x)) { String root = find(p); ratio.put(x, ratio.get(x) * ratio.get(p)); parent.put(x, root); }
        return parent.get(x);
    }
    static double[] calcEquation(List<List<String>> equations, double[] values, List<List<String>> queries) {
        parent = new HashMap<>(); ratio = new HashMap<>();
        for (int i = 0; i < equations.size(); i++) {
            String a = equations.get(i).get(0), b = equations.get(i).get(1);
            for (String s : new String[]{a, b}) if (!parent.containsKey(s)) { parent.put(s, s); ratio.put(s, 1.0); }
            String ra = find(a), rb = find(b);
            if (!ra.equals(rb)) {                                   // a/ra * ra/rb = a/b  ->  ra/rb = value * (b/rb) / (a/ra)
                parent.put(ra, rb);
                ratio.put(ra, values[i] * ratio.get(b) / ratio.get(a));
            }
        }
        double[] res = new double[queries.size()];
        for (int i = 0; i < res.length; i++) {
            String c = queries.get(i).get(0), d = queries.get(i).get(1);
            if (!parent.containsKey(c) || !parent.containsKey(d) || !find(c).equals(find(d))) res[i] = -1.0;
            else res[i] = ratio.get(c) / ratio.get(d);
        }
        return res;
    }

    public static void main(String[] args) {
        List<List<String>> eq = List.of(List.of("a", "b"), List.of("b", "c"));
        List<List<String>> q = List.of(List.of("a", "c"), List.of("b", "a"), List.of("a", "e"), List.of("a", "a"), List.of("x", "x"));
        check("example 1", new double[]{6.0, 0.5, -1.0, 1.0, -1.0}, calcEquation(eq, new double[]{2.0, 3.0}, q));
        check("example 1 dfs", new double[]{6.0, 0.5, -1.0, 1.0, -1.0}, viaDFS(eq, new double[]{2.0, 3.0}, q));
        Random r = new Random(240);
        String[] names = {"a", "b", "c", "d", "e", "f"};
        for (int t = 0; t < 200; t++) {
            double[] val = new double[names.length];                    // hidden true values -> consistent equations
            for (int i = 0; i < val.length; i++) val[i] = 1 + r.nextInt(9);
            List<List<String>> eqs = new ArrayList<>(); List<Double> vs = new ArrayList<>();
            for (int k = r.nextInt(6); k > 0; k--) { int i = r.nextInt(5), j = r.nextInt(5); if (i == j) continue; eqs.add(List.of(names[i], names[j])); vs.add(val[i] / val[j]); }
            double[] values = vs.stream().mapToDouble(Double::doubleValue).toArray();
            List<List<String>> qs = new ArrayList<>();
            for (int k = 0; k < 6; k++) qs.add(List.of(names[r.nextInt(6)], names[r.nextInt(6)]));
            double[] a = viaDFS(eqs, values, qs), b = calcEquation(eqs, values, qs);
            boolean ok = true;
            for (int i = 0; i < a.length; i++) ok &= Math.abs(a[i] - b[i]) < 1e-9;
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
