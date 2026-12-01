/*
 * ============================================================================
 *  HARD 03 : SIMILAR STRING GROUPS                            LeetCode #839
 *  https://leetcode.com/problems/similar-string-groups/
 *  Stage 7 · Pattern 72 · Union Find
 *  Run:  java H03_SimilarStringGroups.java
 * ============================================================================
 *
 *  PROBLEM
 *    All strings are anagrams of each other. Two strings are similar if equal, or if swapping two
 *    letters of one gives the other. Groups are connected components of similarity. Count them.
 *    n ≤ 300 strings, length ≤ 300.
 *      ["tars","rats","arts","star"] -> 2       ["omv","ovm"] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Because the strings are anagrams, "similar" = they differ in exactly 0 or 2 positions.
 *    n is small -> check all pairs (O(n^2 · L)) and union similar ones; count roots.
 *    Speed-ups: skip a pair already in the same set (no need to compare); stop comparing a pair as
 *    soon as 3 positions differ.
 *    (When L is tiny and n huge, generating all L^2 swaps of each word and looking them up in a set
 *     wins instead: O(n · L^3).)
 *
 *  APPROACH 1 · ALL PAIRS + DFS ON THE SIMILARITY GRAPH  Time O(n^2 · L)
 *  APPROACH 2 · ALL PAIRS + DSU, SKIP JOINED PAIRS       Time O(n^2 · L) worst, fewer comparisons
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Similarity is a graph edge, and groups are components. For anagrams, similar means differing in
 *     exactly 0 or 2 positions. I compare pairs, skipping those already connected, and union the
 *     similar ones; the answer is the number of sets."
 *
 *  EDGE CASES   duplicate strings (similar, 0 differences); all identical -> 1.
 * ============================================================================
 */

import java.util.*;

public class H03_SimilarStringGroups {

    static boolean similar(String a, String b) {
        int diff = 0;
        for (int i = 0; i < a.length(); i++) if (a.charAt(i) != b.charAt(i) && ++diff > 2) return false;
        return diff == 0 || diff == 2;
    }

    static int viaDFS(String[] strs) {
        int n = strs.length, groups = 0; boolean[] seen = new boolean[n];
        for (int s = 0; s < n; s++) {
            if (seen[s]) continue;
            groups++; Deque<Integer> st = new ArrayDeque<>(List.of(s)); seen[s] = true;
            while (!st.isEmpty()) { int u = st.pop(); for (int v = 0; v < n; v++) if (!seen[v] && similar(strs[u], strs[v])) { seen[v] = true; st.push(v); } }
        }
        return groups;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static int numSimilarGroups(String[] strs) {
        int n = strs.length, groups = n;
        parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                int a = find(i), b = find(j);
                if (a == b) continue;                                     // already connected: skip the comparison
                if (similar(strs[i], strs[j])) { parent[a] = b; groups--; }
            }
        return groups;
    }

    public static void main(String[] args) {
        check("example 1", 2, numSimilarGroups(new String[]{"tars", "rats", "arts", "star"}));
        check("example 2", 1, numSimilarGroups(new String[]{"omv", "ovm"}));
        Random r = new Random(307);
        for (int t = 0; t < 300; t++) {
            char[] base = randString(r, 1 + r.nextInt(5), "abcd").toCharArray();
            String[] s = new String[1 + r.nextInt(8)];
            for (int i = 0; i < s.length; i++) {
                char[] c = base.clone();
                for (int k = r.nextInt(3); k > 0; k--) { int x = r.nextInt(c.length), y = r.nextInt(c.length); char tmp = c[x]; c[x] = c[y]; c[y] = tmp; }
                s[i] = new String(c);
            }
            same("random", viaDFS(s), numSimilarGroups(s));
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
