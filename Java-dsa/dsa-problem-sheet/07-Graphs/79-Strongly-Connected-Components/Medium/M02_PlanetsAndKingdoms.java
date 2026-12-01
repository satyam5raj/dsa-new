/*
 * ============================================================================
 *  MEDIUM 02 : PLANETS AND KINGDOMS                           CSES #1683
 *  https://cses.fi/problemset/task/1683
 *  Stage 7 · Pattern 79 · Strongly Connected Components
 *  Run:  java M02_PlanetsAndKingdoms.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n planets, m one-way teleporters. Two planets are in the same kingdom iff each can reach the
 *    other. Output the number of kingdoms k and a kingdom label (1..k) for every planet.
 *
 *  HOW TO THINK ABOUT IT
 *    Kingdoms = SCCs. Kosaraju labels each component during its second-pass DFS. Labels are any
 *    numbering, so tests compare the induced PARTITION, not raw labels.
 *
 *  APPROACH 1 · REACHABILITY MATRIX + GROUPING           Time O(n · (n + m))
 *  APPROACH 2 · KOSARAJU LABELLING (best)                Time O(n + m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Kingdoms are strongly connected components; Kosaraju's second pass gives each new tree the next
 *     label."
 *
 *  EDGE CASES   no teleporters -> every planet is its own kingdom.
 * ============================================================================
 */

import java.util.*;

public class M02_PlanetsAndKingdoms {

    static int[] brute(int n, int[][] t) {
        List<List<Integer>> g = new ArrayList<>(); for (int i = 0; i <= n; i++) g.add(new ArrayList<>());
        for (int[] e : t) g.get(e[0]).add(e[1]);
        boolean[][] reach = new boolean[n + 1][];
        for (int s = 1; s <= n; s++) { boolean[] seen = new boolean[n + 1]; seen[s] = true; Deque<Integer> st = new ArrayDeque<>(List.of(s)); while (!st.isEmpty()) for (int v : g.get(st.pop())) if (!seen[v]) { seen[v] = true; st.push(v); } reach[s] = seen; }
        int[] label = new int[n + 1]; int k = 0;
        for (int u = 1; u <= n; u++) { if (label[u] != 0) continue; k++; for (int v = 1; v <= n; v++) if (reach[u][v] && reach[v][u]) label[v] = k; }
        return label;
    }

    static int[] kingdoms(int n, int[][] teleporters) {
        List<List<Integer>> g = new ArrayList<>(), rg = new ArrayList<>();
        for (int i = 0; i <= n; i++) { g.add(new ArrayList<>()); rg.add(new ArrayList<>()); }
        for (int[] e : teleporters) { g.get(e[0]).add(e[1]); rg.get(e[1]).add(e[0]); }
        boolean[] seen = new boolean[n + 1];
        Deque<Integer> finish = new ArrayDeque<>();
        for (int s = 1; s <= n; s++) {
            if (seen[s]) continue;
            Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{s, 0}); seen[s] = true;
            while (!st.isEmpty()) {
                int[] top = st.peek(); int u = top[0];
                if (top[1] < g.get(u).size()) { int v = g.get(u).get(top[1]++); if (!seen[v]) { seen[v] = true; st.push(new int[]{v, 0}); } }
                else { st.pop(); finish.push(u); }
            }
        }
        int[] label = new int[n + 1]; int k = 0;
        while (!finish.isEmpty()) {
            int s = finish.pop();
            if (label[s] != 0) continue;
            k++;
            Deque<Integer> st = new ArrayDeque<>(List.of(s)); label[s] = k;
            while (!st.isEmpty()) for (int v : rg.get(st.pop())) if (label[v] == 0) { label[v] = k; st.push(v); }
        }
        label[0] = k;                                                  // slot 0 holds the count
        return label;
    }

    static boolean samePartition(int n, int[] a, int[] b) {
        for (int i = 1; i <= n; i++) for (int j = 1; j <= n; j++) if ((a[i] == a[j]) != (b[i] == b[j])) return false;
        return true;
    }

    public static void main(String[] args) {
        int[] lab = kingdoms(5, new int[][]{{1, 2}, {2, 3}, {3, 1}, {3, 4}});
        check("example kingdoms count", 3, lab[0]);
        check("1, 2, 3 together", true, lab[1] == lab[2] && lab[2] == lab[3] && lab[4] != lab[1] && lab[5] != lab[4]);
        Random r = new Random(340);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(9), m = r.nextInt(3 * n);
            int[][] e = new int[m][]; for (int i = 0; i < m; i++) e[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(n)};
            same("partition", true, samePartition(n, brute(n, e), kingdoms(n, e)));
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
