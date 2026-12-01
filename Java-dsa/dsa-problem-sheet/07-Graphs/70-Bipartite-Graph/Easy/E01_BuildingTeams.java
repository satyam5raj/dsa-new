/*
 * ============================================================================
 *  EASY 01 : BUILDING TEAMS                                   CSES #1668
 *  https://cses.fi/problemset/task/1668
 *  Stage 7 · Pattern 70 · Bipartite Graph
 *  Run:  java E01_BuildingTeams.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n pupils, m friendships. Split pupils into two teams so no two friends are in the same team.
 *    Output team numbers (1 or 2) for every pupil, or "IMPOSSIBLE".
 *      n 5, friendships 1-2 1-3 4-5 -> e.g. [1,2,2,1,2]
 *
 *  HOW TO THINK ABOUT IT
 *    Friendship graph must be 2-coloured: BFS each component, giving neighbours the opposite team.
 *    A friend already in the same team = odd cycle -> impossible.
 *
 *  APPROACH 1 · TRY ALL 2^n SPLITS                       Time O(2^n · m)
 *  APPROACH 2 · BFS 2-COLOURING (best)                   Time O(n + m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Assign teams in every possible way and check each friendship."
 *    BFS:   "Start each component in team 1; every friend goes to the other team. A conflict means an
 *            odd cycle, so no split exists."
 *
 *  EDGE CASES   isolated pupils (any team); multiple components.
 * ============================================================================
 */

import java.util.*;

public class E01_BuildingTeams {

    static boolean bruteExists(int n, int[][] f) {
        for (int mask = 0; mask < (1 << n); mask++) {
            boolean ok = true;
            for (int[] e : f) if ((mask >> (e[0] - 1) & 1) == (mask >> (e[1] - 1) & 1)) { ok = false; break; }
            if (ok) return true;
        }
        return false;
    }

    static int[] buildTeams(int n, int[][] friendships) {             // null = IMPOSSIBLE
        List<List<Integer>> a = new ArrayList<>();
        for (int i = 0; i <= n; i++) a.add(new ArrayList<>());
        for (int[] e : friendships) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); }
        int[] team = new int[n + 1];
        for (int s = 1; s <= n; s++) {
            if (team[s] != 0) continue;
            team[s] = 1;
            Deque<Integer> q = new ArrayDeque<>(List.of(s));
            while (!q.isEmpty()) {
                int u = q.poll();
                for (int v : a.get(u)) {
                    if (team[v] == 0) { team[v] = 3 - team[u]; q.add(v); }
                    else if (team[v] == team[u]) return null;
                }
            }
        }
        return Arrays.copyOfRange(team, 1, n + 1);
    }

    static boolean valid(int[][] f, int[] team) { for (int[] e : f) if (team[e[0] - 1] == team[e[1] - 1]) return false; return true; }

    public static void main(String[] args) {
        int[][] ex = {{1, 2}, {1, 3}, {4, 5}};
        int[] t = buildTeams(5, ex);
        check("example valid", true, t != null && valid(ex, t));
        check("triangle impossible", true, buildTeams(3, new int[][]{{1, 2}, {2, 3}, {1, 3}}) == null);
        Random r = new Random(286);
        for (int k = 0; k < 300; k++) {
            int n = 1 + r.nextInt(10);
            Set<List<Integer>> s = new HashSet<>();
            for (int i = r.nextInt(n + 3); i > 0; i--) { int a = 1 + r.nextInt(n), b = 1 + r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] f = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            int[] got = buildTeams(n, f);
            same("exists", bruteExists(n, f), got != null);
            if (got != null) same("valid", true, valid(f, got));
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
