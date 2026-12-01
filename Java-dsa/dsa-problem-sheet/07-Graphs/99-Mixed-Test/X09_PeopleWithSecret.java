/*
 * ============================================================================
 *  MIXED 09 : FIND ALL PEOPLE WITH SECRET                     LeetCode #2092
 *  https://leetcode.com/problems/find-all-people-with-secret/
 *  Stage 7 · Mixed Test   ->  PATTERN: Union-Find (or BFS) grouped by time
 *  Run:  java X09_PeopleWithSecret.java
 * ============================================================================
 *
 *  PROBLEM
 *    Person 0 knows a secret and shares it with firstPerson at time 0. meetings [x, y, time]: if x or y
 *    knows the secret at that time, both know it afterwards. Secrets spread INSTANTLY within the same
 *    time (chains of meetings at one time). Return everyone who knows it at the end.
 *      n 6, meetings [[1,2,5],[2,3,8],[1,5,10]], firstPerson 1 -> [0,1,2,3,5]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Connectivity that changes with TIME: process meetings in time order, and within one time slot
 *    merge everyone who meets (union-find). After the slot, anyone not connected to person 0 must be
 *    RESET (their union in this slot didn't give them the secret).
 *
 *  APPROACH 1 · BFS PER TIME SLOT FROM CURRENT KNOWERS   Time O(M log M + M)
 *  APPROACH 2 · UNION-FIND WITH RESETS PER TIME SLOT (best)   Time O(M log M + M α)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS: "For each time slot build a small graph of that slot's meetings and BFS from the people who
 *          already know; everyone reached learns it."
 *    DSU: "Union both people of every meeting in the slot; afterwards, for each participant not connected
 *          to person 0, undo by making them their own parent again. Finally everyone connected to 0
 *          knows."
 *
 *  EDGE CASES   several meetings at the same time forming a chain; secret can't travel back in time.
 * ============================================================================
 */

import java.util.*;

public class X09_PeopleWithSecret {

    static List<Integer> viaBFS(int n, int[][] meetings, int first) {
        boolean[] knows = new boolean[n]; knows[0] = knows[first] = true;
        int[][] m = meetings.clone(); Arrays.sort(m, (a, b) -> a[2] - b[2]);
        for (int i = 0; i < m.length; ) {
            int j = i; Map<Integer, List<Integer>> g = new HashMap<>();
            while (j < m.length && m[j][2] == m[i][2]) { g.computeIfAbsent(m[j][0], x -> new ArrayList<>()).add(m[j][1]); g.computeIfAbsent(m[j][1], x -> new ArrayList<>()).add(m[j][0]); j++; }
            Deque<Integer> q = new ArrayDeque<>(); for (int p : g.keySet()) if (knows[p]) q.add(p);
            while (!q.isEmpty()) for (int v : g.get(q.poll())) if (!knows[v]) { knows[v] = true; q.add(v); }
            i = j;
        }
        List<Integer> res = new ArrayList<>(); for (int p = 0; p < n; p++) if (knows[p]) res.add(p); return res;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static void union(int a, int b) { a = find(a); b = find(b); if (a == b) return; if (a == find(0)) parent[b] = a; else parent[a] = b; }   // prefer 0's root as the new root
    static List<Integer> findAllPeople(int n, int[][] meetings, int firstPerson) {
        parent = new int[n]; for (int i = 0; i < n; i++) parent[i] = i;
        union(0, firstPerson);
        int[][] m = meetings.clone(); Arrays.sort(m, (a, b) -> a[2] - b[2]);
        for (int i = 0; i < m.length; ) {
            int j = i;
            while (j < m.length && m[j][2] == m[i][2]) { union(m[j][0], m[j][1]); j++; }
            for (int k = i; k < j; k++)                               // reset those who didn't get the secret
                for (int p : new int[]{m[k][0], m[k][1]}) if (find(p) != find(0)) parent[p] = p;
            i = j;
        }
        List<Integer> res = new ArrayList<>();
        for (int p = 0; p < n; p++) if (find(p) == find(0)) res.add(p);
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of(0, 1, 2, 3, 5), findAllPeople(6, new int[][]{{1, 2, 5}, {2, 3, 8}, {1, 5, 10}}, 1));
        check("example 2", List.of(0, 1, 3), findAllPeople(4, new int[][]{{3, 1, 3}, {1, 2, 2}, {0, 3, 3}}, 3));
        check("example 3", List.of(0, 1, 2, 3, 4), findAllPeople(5, new int[][]{{3, 4, 2}, {1, 2, 1}, {2, 3, 1}}, 1));
        Random r = new Random(359);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(8), m = r.nextInt(10);
            int[][] mt = new int[m][];
            for (int i = 0; i < m; i++) { int x = r.nextInt(n), y; do y = r.nextInt(n); while (y == x); mt[i] = new int[]{x, y, 1 + r.nextInt(4)}; }
            int first = 1 + r.nextInt(n - 1);
            same("random", viaBFS(n, mt, first), findAllPeople(n, mt, first));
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
