/*
 * ============================================================================
 *  MEDIUM 02 : KEYS AND ROOMS                                 LeetCode #841
 *  https://leetcode.com/problems/keys-and-rooms/
 *  Stage 7 · Pattern 64 · Graph Representation
 *  Run:  java M02_KeysAndRooms.java
 * ============================================================================
 *
 *  PROBLEM
 *    Room 0 is open; rooms[i] lists keys found in room i. Can you visit every room?
 *      [[1],[2],[3],[]] -> true       [[1,3],[3,0,1],[2],[0]] -> false (room 2 locked)
 *
 *  HOW TO THINK ABOUT IT
 *    rooms IS an adjacency list of a directed graph (room i -> rooms whose keys it holds).
 *    Question = "is every node reachable from 0?" -> DFS/BFS, then count visited.
 *
 *  APPROACH 1 · REPEATED SWEEPS UNTIL NO NEW ROOM OPENS   Time O(n · (n + keys))
 *  APPROACH 2 · DFS / BFS FROM ROOM 0 (best)              Time O(n + keys)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sweep: "Keep scanning opened rooms for new keys until nothing changes."
 *    DFS:   "The input already is an adjacency list; run DFS from room 0 and check I visited n rooms."
 *
 *  EDGE CASES   keys to already-open rooms; self keys.
 * ============================================================================
 */

import java.util.*;

public class M02_KeysAndRooms {

    static boolean sweeps(List<List<Integer>> rooms) {
        boolean[] open = new boolean[rooms.size()]; open[0] = true;
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i < rooms.size(); i++) if (open[i]) for (int k : rooms.get(i)) if (!open[k]) { open[k] = true; changed = true; }
        }
        for (boolean b : open) if (!b) return false;
        return true;
    }

    static boolean canVisitAllRooms(List<List<Integer>> rooms) {
        boolean[] seen = new boolean[rooms.size()];
        Deque<Integer> st = new ArrayDeque<>(List.of(0));
        seen[0] = true;
        int visited = 1;
        while (!st.isEmpty())
            for (int k : rooms.get(st.pop()))
                if (!seen[k]) { seen[k] = true; visited++; st.push(k); }
        return visited == rooms.size();
    }

    public static void main(String[] args) {
        check("example 1", true, canVisitAllRooms(List.of(List.of(1), List.of(2), List.of(3), List.of())));
        check("example 2", false, canVisitAllRooms(List.of(List.of(1, 3), List.of(3, 0, 1), List.of(2), List.of(0))));
        Random r = new Random(238);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10);
            List<List<Integer>> rooms = new ArrayList<>();
            for (int i = 0; i < n; i++) { List<Integer> l = new ArrayList<>(); for (int k = r.nextInt(3); k > 0; k--) l.add(r.nextInt(n)); rooms.add(l); }
            same("random", sweeps(rooms), canVisitAllRooms(rooms));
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
