/*
 * ============================================================================
 *  MEDIUM 04 : SMALLEST STRING WITH SWAPS                     LeetCode #1202
 *  https://leetcode.com/problems/smallest-string-with-swaps/
 *  Stage 7 · Pattern 72 · Union Find
 *  Run:  java M04_SmallestStringWithSwaps.java
 * ============================================================================
 *
 *  PROBLEM
 *    You may swap s[a] and s[b] for any pair in `pairs`, any number of times. Return the
 *    lexicographically smallest string possible.
 *      "dcab", [[0,3],[1,2]] -> "bacd"       "dcab", [[0,3],[1,2],[0,2]] -> "abcd"
 *
 *  HOW TO THINK ABOUT IT
 *    Swaps compose: within a connected group of indices, ANY permutation is reachable (swaps along a
 *    spanning tree generate all permutations). So: union the pairs, then for each group sort its
 *    characters and write them back into its sorted indices.
 *    Brute: BFS over every string reachable by swaps and keep the smallest (exponential; tiny n).
 *    (Greedy "swap whenever it helps" is NOT enough — it can get stuck in a local optimum.)
 *
 *  APPROACH 1 · BFS OVER REACHABLE STRINGS               Time O(n! · P) worst
 *  APPROACH 2 · DSU GROUPS + SORT EACH GROUP (best)      Time O(P α + n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Explore every arrangement reachable through the swaps and take the smallest."
 *    DSU:   "Connected indices can be rearranged arbitrarily. Group them with union-find, sort each
 *            group's characters, and place them into that group's indices in increasing order."
 *
 *  EDGE CASES   no pairs -> unchanged; repeated pairs.
 * ============================================================================
 */

import java.util.*;

public class M04_SmallestStringWithSwaps {

    static String bfsAll(String s, List<List<Integer>> pairs) {   // explore every reachable string (tiny n)
        Set<String> seen = new HashSet<>(List.of(s)); Deque<String> q = new ArrayDeque<>(List.of(s)); String best = s;
        while (!q.isEmpty()) {
            String cur = q.poll(); if (cur.compareTo(best) < 0) best = cur;
            for (List<Integer> p : pairs) {
                char[] c = cur.toCharArray(); char t = c[p.get(0)]; c[p.get(0)] = c[p.get(1)]; c[p.get(1)] = t;
                String nx = new String(c); if (seen.add(nx)) q.add(nx);
            }
        }
        return best;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static String smallestStringWithSwaps(String s, List<List<Integer>> pairs) {
        int n = s.length();
        parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        for (List<Integer> p : pairs) parent[find(p.get(0))] = find(p.get(1));
        Map<Integer, List<Integer>> groups = new HashMap<>();
        for (int i = 0; i < n; i++) groups.computeIfAbsent(find(i), x -> new ArrayList<>()).add(i);   // indices ascending
        char[] res = new char[n];
        for (List<Integer> idx : groups.values()) {
            char[] cs = new char[idx.size()];
            for (int k = 0; k < cs.length; k++) cs[k] = s.charAt(idx.get(k));
            Arrays.sort(cs);
            for (int k = 0; k < cs.length; k++) res[idx.get(k)] = cs[k];
        }
        return new String(res);
    }

    public static void main(String[] args) {
        check("example 1", "bacd", smallestStringWithSwaps("dcab", List.of(List.of(0, 3), List.of(1, 2))));
        check("example 2", "abcd", smallestStringWithSwaps("dcab", List.of(List.of(0, 3), List.of(1, 2), List.of(0, 2))));
        check("example 3", "abc", smallestStringWithSwaps("cba", List.of(List.of(0, 1), List.of(1, 2))));
        Random r = new Random(304);
        for (int t = 0; t < 300; t++) {
            String s = randString(r, 1 + r.nextInt(7), "abcd");
            List<List<Integer>> pairs = new ArrayList<>();
            for (int k = r.nextInt(s.length() + 2); k > 0; k--) pairs.add(List.of(r.nextInt(s.length()), r.nextInt(s.length())));
            same("random", bfsAll(s, pairs), smallestStringWithSwaps(s, pairs));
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
