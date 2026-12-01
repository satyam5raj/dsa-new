/*
 * ============================================================================
 *  MEDIUM 01 : RECONSTRUCT ITINERARY                          LeetCode #332
 *  https://leetcode.com/problems/reconstruct-itinerary/
 *  Stage 7 · Pattern 81 · Eulerian Path and Circuit
 *  Run:  java M01_ReconstructItinerary.java
 * ============================================================================
 *
 *  PROBLEM
 *    Use ALL tickets [from, to] exactly once, starting at "JFK". Among valid itineraries return the
 *    lexicographically smallest. At least one valid itinerary exists.
 *      [["MUC","LHR"],["JFK","MUC"],["SFO","SJC"],["LHR","SFO"]] -> [JFK,MUC,LHR,SFO,SJC]
 *      [["JFK","SFO"],["JFK","ATL"],["SFO","ATL"],["ATL","JFK"],["ATL","SFO"]] -> [JFK,ATL,JFK,SFO,ATL,SFO]
 *
 *  HOW TO THINK ABOUT IT
 *    Tickets are directed edges; using each once = Eulerian path from JFK.
 *    Backtracking with sorted destinations (try smallest first, undo on dead ends) is correct but can
 *    be exponential.
 *    Hierholzer with each airport's destinations in a MIN-HEAP: always fly the smallest remaining
 *    ticket; when stuck, prepend the airport to the route. Dead-end branches get appended late, which
 *    puts them at the END of the itinerary — exactly where they must go.
 *
 *  APPROACH 1 · BACKTRACKING, SMALLEST DESTINATION FIRST  exponential worst
 *  APPROACH 2 · HIERHOLZER WITH MIN-HEAPS (best)          Time O(E log E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BT:    "Try destinations in lexicographic order; the first complete itinerary found is the answer."
 *    Euler: "Post-order DFS that always takes the smallest unused ticket; an airport is added when it
 *            has no tickets left; reverse the result. Any dead-end detour ends up last."
 *
 *  EDGE CASES   duplicate tickets; cycles back to JFK.
 * ============================================================================
 */

import java.util.*;

public class M01_ReconstructItinerary {

    static List<String> backtrack(List<List<String>> tickets) {
        Map<String, List<String>> g = new HashMap<>();
        for (List<String> t : tickets) g.computeIfAbsent(t.get(0), x -> new ArrayList<>()).add(t.get(1));
        for (List<String> l : g.values()) Collections.sort(l);
        LinkedList<String> path = new LinkedList<>(List.of("JFK"));
        bt(g, path, tickets.size() + 1);
        return path;
    }
    private static boolean bt(Map<String, List<String>> g, LinkedList<String> path, int target) {
        if (path.size() == target) return true;
        List<String> dests = g.getOrDefault(path.getLast(), new ArrayList<>());
        for (int i = 0; i < dests.size(); i++) {
            String d = dests.remove(i); path.add(d);
            if (bt(g, path, target)) return true;
            path.removeLast(); dests.add(i, d);
        }
        return false;
    }

    static List<String> findItinerary(List<List<String>> tickets) {
        Map<String, PriorityQueue<String>> g = new HashMap<>();
        for (List<String> t : tickets) g.computeIfAbsent(t.get(0), x -> new PriorityQueue<>()).add(t.get(1));
        LinkedList<String> route = new LinkedList<>();
        Deque<String> st = new ArrayDeque<>(List.of("JFK"));
        while (!st.isEmpty()) {
            PriorityQueue<String> pq = g.get(st.peek());
            if (pq != null && !pq.isEmpty()) st.push(pq.poll());
            else route.addFirst(st.pop());
        }
        return route;
    }

    public static void main(String[] args) {
        check("example 1", List.of("JFK", "MUC", "LHR", "SFO", "SJC"), findItinerary(List.of(List.of("MUC", "LHR"), List.of("JFK", "MUC"), List.of("SFO", "SJC"), List.of("LHR", "SFO"))));
        check("example 2", List.of("JFK", "ATL", "JFK", "SFO", "ATL", "SFO"), findItinerary(List.of(List.of("JFK", "SFO"), List.of("JFK", "ATL"), List.of("SFO", "ATL"), List.of("ATL", "JFK"), List.of("ATL", "SFO"))));
        check("dead end must go last", List.of("JFK", "NRT", "JFK", "KUL"), findItinerary(List.of(List.of("JFK", "KUL"), List.of("JFK", "NRT"), List.of("NRT", "JFK"))));
        Random r = new Random(348);
        String[] ap = {"JFK", "AAA", "BBB", "CCC"};
        for (int t = 0; t < 300; t++) {
            List<List<String>> tk = new ArrayList<>(); String cur = "JFK";            // build from a random walk: always valid
            for (int k = 1 + r.nextInt(7); k > 0; k--) { String nx = ap[r.nextInt(4)]; tk.add(List.of(cur, nx)); cur = nx; }
            Collections.shuffle(tk, r);
            same("random", backtrack(tk), findItinerary(tk));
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
