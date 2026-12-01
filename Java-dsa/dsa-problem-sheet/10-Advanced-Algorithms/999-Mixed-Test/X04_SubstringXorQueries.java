/*
 * ============================================================================
 *  MIXED 04 : SUBSTRING XOR QUERIES                           LeetCode #2564
 *  https://leetcode.com/problems/substring-xor-queries/
 *  Stage 10 · Mixed Test   ->  PATTERN: bit manipulation + precomputed substrings
 *  Run:  java X04_SubstringXorQueries.java
 * ============================================================================
 *
 *  PROBLEM
 *    Binary string s (<= 10^4), queries [first, second] (values <= 10^9). For each, find the SHORTEST substring
 *    of s whose decimal value val satisfies val ^ first == second (ties: smallest left); return [left, right]
 *    or [-1, -1].
 *      "101101", [[0,5],[1,2]] -> [[0,2],[2,3]]      "0101", [[12,8]] -> [[-1,-1]]      "1", [[4,5]] -> [[0,0]]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    val = first ^ second — a fixed target < 2^30, so a matching substring has at most 30 meaningful bits.
 *    The shortest representation never has a leading zero (except "0" itself). So precompute, for every
 *    start i and length 1..30 (starting with '1', or the single "0"), value -> best (left, right): 30n entries.
 *
 *  APPROACH 1 · FOR EACH QUERY, SCAN ALL SUBSTRINGS      Time O(q · n · 30)
 *  APPROACH 2 · PRECOMPUTE ALL <= 30-BIT VALUES (pattern) Time O(30n + q)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "XOR is invertible, so each query asks for one specific value. Values fit in 30 bits, so there are only
 *     30n candidate substrings; I map each value to its shortest, leftmost occurrence once."
 *
 *  EDGE CASES   target 0 -> a single '0' if present; no match -> [-1,-1].
 * ============================================================================
 */

import java.util.*;

public class X04_SubstringXorQueries {

    static int[][] brute(String s, int[][] q) {
        int[][] out = new int[q.length][];
        for (int k = 0; k < q.length; k++) {
            long want = q[k][0] ^ q[k][1]; int[] best = {-1, -1};
            for (int len = 1; len <= s.length() && best[0] < 0; len++) for (int i = 0; i + len <= s.length(); i++) {
                long v = 0; boolean overflow = false; for (int j = i; j < i + len; j++) { v = v * 2 + (s.charAt(j) - '0'); if (v > (1L << 31)) { overflow = true; break; } }
                if (!overflow && v == want) { best = new int[]{i, i + len - 1}; break; }
            }
            out[k] = best;
        }
        return out;
    }

    static int[][] substringXorQueries(String s, int[][] queries) {
        Map<Integer, int[]> best = new HashMap<>(); int n = s.length();
        for (int i = 0; i < n; i++) {
            if (s.charAt(i) == '0') { best.putIfAbsent(0, new int[]{i, i}); continue; }   // only "0" itself is useful
            int v = 0;
            for (int j = i; j < n && j < i + 30; j++) {
                v = v * 2 + (s.charAt(j) - '0');
                int[] cur = best.get(v);
                if (cur == null || j - i < cur[1] - cur[0]) best.put(v, new int[]{i, j});   // shorter wins; equal length keeps the earlier left
            }
        }
        int[][] out = new int[queries.length][];
        for (int k = 0; k < queries.length; k++) { int[] b = best.get(queries[k][0] ^ queries[k][1]); out[k] = b == null ? new int[]{-1, -1} : b; }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", "[[0, 2], [2, 3]]", Arrays.deepToString(substringXorQueries("101101", new int[][]{{0, 5}, {1, 2}})));
        check("example 2", "[[-1, -1]]", Arrays.deepToString(substringXorQueries("0101", new int[][]{{12, 8}})));
        check("example 3", "[[0, 0]]", Arrays.deepToString(substringXorQueries("1", new int[][]{{4, 5}})));
        Random r = new Random(678);
        for (int t = 0; t < 300; t++) { String s = randString(r, 1 + r.nextInt(14), "01"); int[][] q = new int[5][]; for (int i = 0; i < 5; i++) q[i] = new int[]{r.nextInt(40), r.nextInt(40)}; same("random", Arrays.deepToString(brute(s, q)), Arrays.deepToString(substringXorQueries(s, q))); }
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
