/*
 * ============================================================================
 *  EASY 02 : FIND THE TOWN JUDGE                              LeetCode #997
 *  https://leetcode.com/problems/find-the-town-judge/
 *  Stage 7 · Pattern 64 · Graph Representation
 *  Run:  java E02_TownJudge.java
 * ============================================================================
 *
 *  PROBLEM
 *    People 1..n; trust[i] = [a, b] means a trusts b. The judge trusts nobody and is trusted
 *    by everyone else. Return the judge or -1.
 *      n 3, [[1,3],[2,3]] -> 3        n 3, [[1,3],[2,3],[3,1]] -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    Directed graph: judge has out-degree 0 and in-degree n - 1.
 *    One array is enough: score[v] = in - out. Only the judge can reach n - 1 (anyone with an
 *    outgoing trust loses a point, and in-degree is at most n - 1).
 *
 *  APPROACH 1 · FOR EACH CANDIDATE, SCAN ALL TRUSTS      Time O(n · E)
 *  APPROACH 2 · IN/OUT DEGREE ARRAYS                     Time O(n + E)  Space O(n)
 *  APPROACH 3 · SINGLE SCORE ARRAY (best)                Time O(n + E)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan:   "For each person, check they trust no one and everyone else trusts them."
 *    Degree: "Count in- and out-degrees; the judge has in = n − 1 and out = 0."
 *    Score:  "in − out = n − 1 is only possible for the judge."
 *
 *  EDGE CASES   n = 1 with no trust -> 1; duplicate-free trust pairs per LC.
 * ============================================================================
 */

import java.util.*;

public class E02_TownJudge {

    static int brute(int n, int[][] trust) {
        for (int c = 1; c <= n; c++) {
            boolean ok = true; int trustedBy = 0;
            for (int[] t : trust) { if (t[0] == c) ok = false; if (t[1] == c) trustedBy++; }
            if (ok && trustedBy == n - 1) return c;
        }
        return -1;
    }

    static int findJudge(int n, int[][] trust) {
        int[] score = new int[n + 1];
        for (int[] t : trust) { score[t[0]]--; score[t[1]]++; }
        for (int v = 1; v <= n; v++) if (score[v] == n - 1) return v;
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 2, findJudge(2, new int[][]{{1, 2}}));
        check("example 2", 3, findJudge(3, new int[][]{{1, 3}, {2, 3}}));
        check("example 3", -1, findJudge(3, new int[][]{{1, 3}, {2, 3}, {3, 1}}));
        check("n=1", 1, findJudge(1, new int[][]{}));
        Random r = new Random(235);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(7);
            Set<List<Integer>> s = new HashSet<>();
            if (r.nextBoolean()) { int j = 1 + r.nextInt(n); for (int v = 1; v <= n; v++) if (v != j) s.add(List.of(v, j)); }
            for (int k = r.nextInt(6); k > 0; k--) { int a = 1 + r.nextInt(n), b = 1 + r.nextInt(n); if (a != b) s.add(List.of(a, b)); }
            int[][] tr = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            same("random", brute(n, tr), findJudge(n, tr));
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
