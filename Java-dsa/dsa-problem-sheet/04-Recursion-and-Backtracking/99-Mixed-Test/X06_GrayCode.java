/*
 * ============================================================================
 *  MIXED 06 : GRAY CODE                                       LeetCode #89
 *  https://leetcode.com/problems/gray-code/
 *  Stage 4 · Mixed Test   ->  PATTERN: Recursion (reflect and prefix)
 *  Run:  java X06_GrayCode.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return a sequence of all 2^n integers in [0, 2^n) starting at 0, where consecutive
 *    numbers (including last -> first) differ in exactly one bit.
 *      n=2 -> [0,1,3,2]          n=1 -> [0,1]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Sequence for n" can be built from "sequence for n-1" -> recursion.
 *
 *  HOW TO THINK ABOUT IT
 *    Reflect and prefix:
 *      G(1) = 0, 1
 *      G(2) = 0 0, 0 1 | 1 1, 1 0       = G(1) then REVERSED G(1) with the new top bit set
 *      G(3) = 000 001 011 010 | 110 111 101 100
 *    Inside each half consecutive codes differ by one bit (by induction); at the seam the
 *    two codes are equal except for the new top bit; last (100) and first (000) also
 *    differ only in the top bit.
 *
 *    Formula: the i-th Gray code is i ^ (i >> 1) — the same sequence, no recursion.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Backtracking: DFS from 0, at each step flip some bit to reach an unvisited number
 *       (Hamiltonian path on the hypercube). Works, but it's a search.
 *    2. Reflect-and-prefix recursion / iteration.
 *    3. i ^ (i >> 1).
 *
 *  APPROACH 1 · BACKTRACKING OVER BIT FLIPS              Time O(2^n · n) (finds it without backtracking in practice)
 *  APPROACH 2 · REFLECT AND PREFIX (pattern)             Time O(2^n)   Space O(2^n)
 *  APPROACH 3 · FORMULA i ^ (i >> 1) (best)              Time O(2^n)   Space O(1) extra
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS:     "Treat numbers as hypercube vertices; DFS flipping one bit at a time, never revisiting."
 *    Reflect: "Take the answer for n − 1, append it reversed with bit n − 1 set. The seam and
 *              the wrap-around differ only in that bit."
 *    Formula: "Gray(i) = i XOR (i >> 1): adjacent i and i+1 produce codes differing in one bit."
 *
 *  EDGE CASES   n = 1; n = 16 (65536 numbers).
 * ============================================================================
 */

import java.util.*;

public class X06_GrayCode {

    static List<Integer> grayDFS(int n) {
        List<Integer> res = new ArrayList<>();
        boolean[] seen = new boolean[1 << n];
        seen[0] = true; res.add(0);
        dfs(n, 0, seen, res);
        return res;
    }
    private static boolean dfs(int n, int cur, boolean[] seen, List<Integer> res) {
        if (res.size() == (1 << n)) return true;
        for (int b = 0; b < n; b++) {
            int nxt = cur ^ (1 << b);
            if (seen[nxt]) continue;
            seen[nxt] = true; res.add(nxt);
            if (dfs(n, nxt, seen, res)) return true;
            seen[nxt] = false; res.remove(res.size() - 1);
        }
        return false;
    }

    static List<Integer> grayReflect(int n) {
        if (n == 0) return new ArrayList<>(List.of(0));
        List<Integer> prev = grayReflect(n - 1);
        List<Integer> res = new ArrayList<>(prev);
        for (int i = prev.size() - 1; i >= 0; i--) res.add(prev.get(i) | 1 << (n - 1));   // mirrored, top bit set
        return res;
    }

    static List<Integer> grayCode(int n) {
        List<Integer> res = new ArrayList<>(1 << n);
        for (int i = 0; i < (1 << n); i++) res.add(i ^ (i >> 1));
        return res;
    }

    static boolean valid(List<Integer> g, int n) {
        if (g.size() != (1 << n) || g.get(0) != 0 || new HashSet<>(g).size() != g.size()) return false;
        for (int i = 0; i < g.size(); i++) {
            int x = g.get(i), y = g.get((i + 1) % g.size());
            if (x < 0 || x >= (1 << n) || Integer.bitCount(x ^ y) != 1) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        check("n=2", List.of(0, 1, 3, 2), grayCode(2));
        check("n=1", List.of(0, 1), grayCode(1));
        for (int n = 1; n <= 12; n++) {
            same("formula valid n=" + n, true, valid(grayCode(n), n));
            same("reflect == formula n=" + n, grayCode(n), grayReflect(n));
            if (n <= 10) same("dfs valid n=" + n, true, valid(grayDFS(n), n));
        }
        check("n=16 valid", true, valid(grayCode(16), 16));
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
