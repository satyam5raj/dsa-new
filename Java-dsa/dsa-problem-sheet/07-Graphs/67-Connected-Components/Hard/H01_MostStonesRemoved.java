/*
 * ============================================================================
 *  HARD 01 : MOST STONES REMOVED WITH SAME ROW OR COLUMN      LeetCode #947
 *  https://leetcode.com/problems/most-stones-removed-with-same-row-or-column/
 *  Stage 7 · Pattern 67 · Connected Components
 *  Run:  java H01_MostStonesRemoved.java
 * ============================================================================
 *
 *  PROBLEM
 *    Stones on integer points (distinct). A stone can be removed if another remaining stone
 *    shares its row or column. Maximum removable stones. n ≤ 1000, coordinates ≤ 10^4.
 *      [[0,0],[0,1],[1,0],[1,2],[2,1],[2,2]] -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Connect stones that share a row or column. Inside one component you can always remove all
 *    stones but one (remove leaves of a spanning tree first). So:
 *        answer = stones - components
 *    Building edges pairwise is O(n^2). Better: union-find over ROWS and COLUMNS as nodes: each
 *    stone (x, y) unions row x with column y (offset columns, e.g. y + 10001). Components that
 *    contain stones = distinct roots among the used rows/columns.
 *
 *  APPROACH 1 · DFS OVER STONE PAIRS (share row/col)     Time O(n^2)
 *  APPROACH 2 · UNION ROWS WITH COLUMNS (best)           Time O(n α)
 *  (Brute force for the PROOF: simulate removals by trying every order on tiny inputs — tests.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Pairs: "Stones sharing a row or column are adjacent; each component can be reduced to one stone,
 *            so the answer is n minus the number of components."
 *    Rows:  "Instead of stone-to-stone edges, a stone is an edge between its row and its column. Union
 *            them; the number of distinct roots among used rows/columns is the component count."
 *
 *  EDGE CASES   single stone -> 0; all in one row -> n - 1.
 * ============================================================================
 */

import java.util.*;

public class H01_MostStonesRemoved {

    static int bestBrute;
    static int bruteRemovals(int[][] stones) { bestBrute = 0; remove(stones, new boolean[stones.length], 0); return bestBrute; }
    private static void remove(int[][] s, boolean[] gone, int removed) {
        bestBrute = Math.max(bestBrute, removed);
        for (int i = 0; i < s.length; i++) {
            if (gone[i]) continue;
            boolean ok = false;
            for (int j = 0; j < s.length && !ok; j++) if (j != i && !gone[j] && (s[i][0] == s[j][0] || s[i][1] == s[j][1])) ok = true;
            if (ok) { gone[i] = true; remove(s, gone, removed + 1); gone[i] = false; }
        }
    }

    static int viaPairs(int[][] stones) {
        int n = stones.length, comps = 0; boolean[] seen = new boolean[n];
        for (int s = 0; s < n; s++) {
            if (seen[s]) continue;
            comps++; Deque<Integer> st = new ArrayDeque<>(List.of(s)); seen[s] = true;
            while (!st.isEmpty()) { int u = st.pop(); for (int v = 0; v < n; v++) if (!seen[v] && (stones[u][0] == stones[v][0] || stones[u][1] == stones[v][1])) { seen[v] = true; st.push(v); } }
        }
        return n - comps;
    }

    static Map<Integer, Integer> parent;
    static int find(int x) { parent.putIfAbsent(x, x); int p = parent.get(x); if (p != x) { p = find(p); parent.put(x, p); } return p; }
    static int removeStones(int[][] stones) {
        parent = new HashMap<>();
        for (int[] s : stones) parent.put(find(s[0]), find(s[1] + 10001));   // row x  —  column y
        Set<Integer> roots = new HashSet<>();
        for (int key : parent.keySet()) roots.add(find(key));
        return stones.length - roots.size();
    }

    public static void main(String[] args) {
        check("example 1", 5, removeStones(new int[][]{{0, 0}, {0, 1}, {1, 0}, {1, 2}, {2, 1}, {2, 2}}));
        check("example 2", 3, removeStones(new int[][]{{0, 0}, {0, 2}, {1, 1}, {2, 0}, {2, 2}}));
        check("example 3", 0, removeStones(new int[][]{{0, 0}}));
        Random r = new Random(267);
        for (int t = 0; t < 300; t++) {
            Set<List<Integer>> s = new HashSet<>();
            int n = 1 + r.nextInt(7);
            while (s.size() < n) s.add(List.of(r.nextInt(4), r.nextInt(4)));
            int[][] st = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            int want = bruteRemovals(st);
            same("pairs", want, viaPairs(st));
            same("rows-cols UF", want, removeStones(st));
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
