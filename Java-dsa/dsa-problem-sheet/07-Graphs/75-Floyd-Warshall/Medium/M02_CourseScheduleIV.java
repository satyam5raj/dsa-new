/*
 * ============================================================================
 *  MEDIUM 02 : COURSE SCHEDULE IV  (revisited as Floyd–Warshall)   LeetCode #1462
 *  https://leetcode.com/problems/course-schedule-iv/
 *  Stage 7 · Pattern 75 · Floyd-Warshall
 *  Run:  java M02_CourseScheduleIV.java
 *  Full write-up (DFS per query, topo + bitsets, Floyd): 07-Graphs/71-Topological-Sort/Medium/M03_CourseScheduleIV.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    "Is u a prerequisite of v?" for many pairs = TRANSITIVE CLOSURE. Floyd–Warshall with booleans:
 *        reach[i][j] |= reach[i][k] && reach[k][j]
 *    Same three loops, (OR, AND) instead of (min, +). n ≤ 100 -> 10^6 steps; queries O(1).
 *    Here the inner loop uses BitSets: if reach[i][k], OR row k into row i — 64 columns at a time.
 *
 *  APPROACH 1 · BOOLEAN FLOYD                            Time O(n^3)
 *  APPROACH 2 · BITSET-ROW FLOYD                         Time O(n^3 / 64)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Reachability through intermediate nodes is the same DP as shortest paths, with OR and AND.
 *     Representing rows as bitsets turns the inner loop into one word-wise OR."
 * ============================================================================
 */

import java.util.*;

public class M02_CourseScheduleIV {

    static List<Boolean> boolFloyd(int n, int[][] pre, int[][] queries) {
        boolean[][] r = new boolean[n][n];
        for (int[] p : pre) r[p[0]][p[1]] = true;
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) if (r[i][k]) for (int j = 0; j < n; j++) if (r[k][j]) r[i][j] = true;
        List<Boolean> res = new ArrayList<>(); for (int[] q : queries) res.add(r[q[0]][q[1]]); return res;
    }

    static List<Boolean> checkIfPrerequisite(int numCourses, int[][] prerequisites, int[][] queries) {
        int n = numCourses;
        BitSet[] row = new BitSet[n];
        for (int i = 0; i < n; i++) row[i] = new BitSet(n);
        for (int[] p : prerequisites) row[p[0]].set(p[1]);
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) if (row[i].get(k)) row[i].or(row[k]);
        List<Boolean> res = new ArrayList<>();
        for (int[] q : queries) res.add(row[q[0]].get(q[1]));
        return res;
    }

    public static void main(String[] args) {
        check("example 3", List.of(true, true), checkIfPrerequisite(3, new int[][]{{1, 2}, {1, 0}, {2, 0}}, new int[][]{{1, 0}, {1, 2}}));
        Random r = new Random(322);
        for (int t = 0; t < 200; t++) {
            int n = 2 + r.nextInt(12);
            int[] perm = new int[n]; for (int i = 0; i < n; i++) perm[i] = i;
            for (int i = n - 1; i > 0; i--) { int j = r.nextInt(i + 1); int x = perm[i]; perm[i] = perm[j]; perm[j] = x; }
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(2 * n); k > 0; k--) { int a = r.nextInt(n), b = r.nextInt(n); if (a < b) s.add(List.of(perm[a], perm[b])); }
            int[][] pre = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            int[][] qs = new int[8][]; for (int i = 0; i < 8; i++) { int a = r.nextInt(n), b; do b = r.nextInt(n); while (b == a); qs[i] = new int[]{a, b}; }
            same("random", boolFloyd(n, pre, qs), checkIfPrerequisite(n, pre, qs));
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
