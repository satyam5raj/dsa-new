/*
 * ============================================================================
 *  HARD 03 : LONGEST COMMON SUBPATH                           LeetCode #1923
 *  https://leetcode.com/problems/longest-common-subpath/
 *  Stage 10 · Pattern 114 · Rabin-Karp
 *  Run:  java H03_LongestCommonSubpath.java
 * ============================================================================
 *
 *  PROBLEM
 *    m friends' paths (arrays of city ids < n, total length <= 10^5). Longest subpath (contiguous) shared
 *    by ALL of them.
 *      n 5, [[0,1,2,3,4],[2,3,4],[4,0,1,2,3]] -> 2 ([2,3])      n 3, [[0],[1],[2]] -> 0
 *      n 5, [[0,1,2,3,4],[4,3,2,1,0]] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Monotone in length -> binary search L in [0, shortest path]. For a fixed L: hash every window of the
 *    first path into a set; for each next path keep only hashes that also appear in it (intersection). If
 *    something survives all paths, L works. Each check is O(total length). Double modulus (adversarial
 *    tests on LC target single 64-bit hashes).
 *
 *  APPROACH 1 · FOR EACH LENGTH, SETS OF ACTUAL SUBARRAYS   Time O(total · L) per length
 *  APPROACH 2 · BINARY SEARCH + ROLLING-HASH INTERSECTION (best)   Time O(total · log minLen)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "If all paths share a piece of length L they share one of every shorter length, so I binary-search L.
 *     For one L, I intersect the sets of window hashes across all paths; non-empty means yes."
 *
 *  EDGE CASES   one path -> its length; no common city -> 0.
 * ============================================================================
 */

import java.util.*;

public class H03_LongestCommonSubpath {

    static int brute(int[][] paths) {
        int minLen = Integer.MAX_VALUE; for (int[] p : paths) minLen = Math.min(minLen, p.length);
        for (int L = minLen; L > 0; L--) {
            Set<List<Integer>> common = null;
            for (int[] p : paths) { Set<List<Integer>> s = new HashSet<>(); for (int i = 0; i + L <= p.length; i++) { List<Integer> w = new ArrayList<>(); for (int k = i; k < i + L; k++) w.add(p[k]); s.add(w); } if (common == null) common = s; else common.retainAll(s); }
            if (!common.isEmpty()) return L;
        }
        return 0;
    }

    static final long M1 = 1_000_000_007L, M2 = 998_244_353L, B = 100_003;

    static int longestCommonSubpath(int n, int[][] paths) {
        int lo = 0, hi = Integer.MAX_VALUE; for (int[] p : paths) hi = Math.min(hi, p.length);
        while (lo < hi) { int mid = (lo + hi + 1) / 2; if (shared(paths, mid)) lo = mid; else hi = mid - 1; }
        return lo;
    }
    private static boolean shared(int[][] paths, int L) {
        Set<Long> common = null;
        for (int[] p : paths) {
            Set<Long> cur = new HashSet<>(); long h1 = 0, h2 = 0, p1 = 1, p2 = 1;
            for (int i = 0; i < L; i++) { p1 = p1 * B % M1; p2 = p2 * B % M2; }
            for (int i = 0; i < p.length; i++) {
                h1 = (h1 * B + p[i] + 1) % M1; h2 = (h2 * B + p[i] + 1) % M2;
                if (i >= L) { h1 = ((h1 - (p[i - L] + 1) * p1) % M1 + M1) % M1; h2 = ((h2 - (p[i - L] + 1) * p2) % M2 + M2) % M2; }
                if (i >= L - 1) { long key = h1 * M2 + h2; if (common == null || common.contains(key)) cur.add(key); }
            }
            common = cur;
            if (common.isEmpty()) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", 2, longestCommonSubpath(5, new int[][]{{0, 1, 2, 3, 4}, {2, 3, 4}, {4, 0, 1, 2, 3}}));
        check("example 2", 0, longestCommonSubpath(3, new int[][]{{0}, {1}, {2}}));
        check("example 3", 1, longestCommonSubpath(5, new int[][]{{0, 1, 2, 3, 4}, {4, 3, 2, 1, 0}}));
        Random r = new Random(602);
        for (int t = 0; t < 300; t++) { int m = 1 + r.nextInt(4); int[][] ps = new int[m][]; for (int i = 0; i < m; i++) ps[i] = randArray(r, 1 + r.nextInt(10), 0, 2); same("random", brute(ps), longestCommonSubpath(3, ps)); }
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
