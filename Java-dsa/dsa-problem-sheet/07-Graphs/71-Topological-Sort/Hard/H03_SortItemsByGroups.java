/*
 * ============================================================================
 *  HARD 03 : SORT ITEMS BY GROUPS RESPECTING DEPENDENCIES     LeetCode #1203
 *  https://leetcode.com/problems/sort-items-by-groups-respecting-dependencies/
 *  Stage 7 · Pattern 71 · Topological Sort
 *  Run:  java H03_SortItemsByGroups.java
 * ============================================================================
 *
 *  PROBLEM
 *    n items, item i in group[i] (or -1 = no group), m groups. beforeItems[i] lists items that must
 *    come before i. Return an order where (1) items of the same group are CONTIGUOUS and (2) every
 *    dependency holds; or [] if impossible.
 *      n 8, m 2, group [-1,-1,1,0,0,1,0,-1], before [[],[6],[5],[6],[3,6],[],[],[]]
 *      -> e.g. [6,3,4,1,5,2,0,7]
 *
 *  HOW TO THINK ABOUT IT
 *    Give every ungrouped item its own new group (m, m+1, ...). Then two levels:
 *      - item graph: edge b -> i for each dependency (topo sort all items)
 *      - group graph: edge group[b] -> group[i] when they differ (topo sort groups)
 *    Output: groups in group-topo order; inside each group, its items in item-topo order.
 *    Any cycle in either graph -> [].
 *    Why it works: a dependency within a group is respected by the item order; across groups by the
 *    group order; contiguity holds because each group is emitted as one block.
 *
 *  APPROACH 1 · TRY PERMUTATIONS (tiny n)                Time O(n! · n)
 *  APPROACH 2 · TWO-LEVEL TOPOLOGICAL SORT (best)        Time O(n + m + dependencies)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check permutations for contiguity and dependencies."
 *    Two:   "Make singleton groups for loners. Topologically sort items, and separately sort groups
 *            using cross-group dependencies. Emit groups in order, each with its items in item order."
 *
 *  EDGE CASES   dependency cycles inside a group; cycles between groups only.
 * ============================================================================
 */

import java.util.*;

public class H03_SortItemsByGroups {

    static boolean valid(int n, int[] group, List<List<Integer>> before, int[] order) {
        if (order.length != n) return false;
        int[] pos = new int[n]; boolean[] seen = new boolean[n];
        for (int i = 0; i < n; i++) { if (seen[order[i]]) return false; seen[order[i]] = true; pos[order[i]] = i; }
        for (int i = 0; i < n; i++) for (int b : before.get(i)) if (pos[b] > pos[i]) return false;
        Map<Integer, int[]> span = new HashMap<>();
        for (int i = 0; i < n; i++) if (group[order[i]] != -1) span.merge(group[order[i]], new int[]{i, i, 1}, (a, b) -> new int[]{Math.min(a[0], b[0]), Math.max(a[1], b[1]), a[2] + b[2]});
        for (int[] s : span.values()) if (s[1] - s[0] + 1 != s[2]) return false;
        return true;
    }
    static boolean bruteExists(int n, int[] group, List<List<Integer>> before) {
        int[] p = new int[n]; for (int i = 0; i < n; i++) p[i] = i;
        return perm(p, 0, group, before);
    }
    private static boolean perm(int[] p, int i, int[] g, List<List<Integer>> b) {
        if (i == p.length) return valid(p.length, g, b, p);
        for (int j = i; j < p.length; j++) { int t = p[i]; p[i] = p[j]; p[j] = t; boolean ok = perm(p, i + 1, g, b); t = p[i]; p[i] = p[j]; p[j] = t; if (ok) return true; }
        return false;
    }

    static List<Integer> topo(int size, List<List<Integer>> adj, int[] in) {
        Deque<Integer> q = new ArrayDeque<>(); for (int i = 0; i < size; i++) if (in[i] == 0) q.add(i);
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) { int u = q.poll(); order.add(u); for (int v : adj.get(u)) if (--in[v] == 0) q.add(v); }
        return order.size() == size ? order : null;
    }

    static int[] sortItems(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        int[] g = group.clone();
        int groups = m;
        for (int i = 0; i < n; i++) if (g[i] == -1) g[i] = groups++;   // singleton groups
        List<List<Integer>> itemAdj = new ArrayList<>(), groupAdj = new ArrayList<>();
        for (int i = 0; i < n; i++) itemAdj.add(new ArrayList<>());
        for (int i = 0; i < groups; i++) groupAdj.add(new ArrayList<>());
        int[] itemIn = new int[n], groupIn = new int[groups];
        for (int i = 0; i < n; i++)
            for (int b : beforeItems.get(i)) {
                itemAdj.get(b).add(i); itemIn[i]++;
                if (g[b] != g[i]) { groupAdj.get(g[b]).add(g[i]); groupIn[g[i]]++; }
            }
        List<Integer> itemOrder = topo(n, itemAdj, itemIn), groupOrder = topo(groups, groupAdj, groupIn);
        if (itemOrder == null || groupOrder == null) return new int[0];
        Map<Integer, List<Integer>> members = new HashMap<>();
        for (int it : itemOrder) members.computeIfAbsent(g[it], x -> new ArrayList<>()).add(it);   // keeps item order
        int[] res = new int[n]; int k = 0;
        for (int gr : groupOrder) for (int it : members.getOrDefault(gr, List.of())) res[k++] = it;
        return res;
    }

    public static void main(String[] args) {
        List<List<Integer>> b1 = List.of(List.of(), List.of(6), List.of(5), List.of(6), List.of(3, 6), List.of(), List.of(), List.of());
        int[] g1 = {-1, -1, 1, 0, 0, 1, 0, -1};
        check("example 1 valid", true, valid(8, g1, b1, sortItems(8, 2, g1, b1)));
        List<List<Integer>> b2 = List.of(List.of(), List.of(6), List.of(5), List.of(6), List.of(3), List.of(), List.of(4), List.of());
        check("example 2", 0, sortItems(8, 2, g1, b2).length);
        Random r = new Random(298);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(6), m = 1 + r.nextInt(3);
            int[] g = new int[n]; for (int i = 0; i < n; i++) g[i] = r.nextInt(m + 1) - 1;
            List<List<Integer>> before = new ArrayList<>();
            for (int i = 0; i < n; i++) { Set<Integer> s = new TreeSet<>(); for (int k = r.nextInt(2); k > 0; k--) { int b = r.nextInt(n); if (b != i) s.add(b); } before.add(new ArrayList<>(s)); }
            boolean want = bruteExists(n, g, before);
            int[] got = sortItems(n, m, g, before);
            same("exists", want, got.length == n);
            if (want) same("valid", true, valid(n, g, before, got));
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
