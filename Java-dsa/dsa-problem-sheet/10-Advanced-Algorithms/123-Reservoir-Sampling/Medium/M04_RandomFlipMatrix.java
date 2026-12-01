/*
 * ============================================================================
 *  MEDIUM 04 : RANDOM FLIP MATRIX                             LeetCode #519
 *  https://leetcode.com/problems/random-flip-matrix/
 *  Stage 10 · Pattern 123 · Reservoir Sampling
 *  Run:  java M04_RandomFlipMatrix.java
 * ============================================================================
 *
 *  PROBLEM
 *    m x n zero matrix (up to 10^4 x 10^4). flip(): pick a uniformly random cell that is still 0, set it to 1,
 *    return [r, c]. reset(): all zeros again. At most 1000 calls; minimise rand calls and memory.
 *
 *  HOW TO THINK ABOUT IT
 *    Retrying random cells until a zero is found works while few are flipped but degrades (and calls rand
 *    many times). Fisher–Yates on an IMPLICIT array of the m·n cell ids: keep `remaining`; pick j uniform in
 *    [0, remaining); the cell is map.getOrDefault(j, j); then move the last live id into slot j:
 *    map[j] = map.getOrDefault(remaining − 1, remaining − 1); remaining−−. Only swapped slots are stored.
 *
 *  APPROACH 1 · RETRY RANDOM CELLS, SET OF FLIPPED       Expected O(total / zeros) calls per flip
 *  APPROACH 2 · VIRTUAL FISHER–YATES WITH A HashMap (best)   O(1) per flip, one rand call, O(flips) memory
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I pretend there's an array of all cell ids and shuffle it lazily: drawing a random position among the
 *     unused prefix and swapping the last unused id into it. The array is virtual — the hash map only records
 *     positions that were swapped."
 *
 *  EDGE CASES   flipping every cell before a reset; reset clears the map.
 * ============================================================================
 */

import java.util.*;

public class M04_RandomFlipMatrix {

    static final class Retry { final int m, n; final Set<Integer> used = new HashSet<>(); final Random rnd; Retry(int m, int n, Random r) { this.m = m; this.n = n; rnd = r; } int[] flip() { while (true) { int x = rnd.nextInt(m * n); if (used.add(x)) return new int[]{x / n, x % n}; } } void reset() { used.clear(); } }

    static final class Solution {
        final int m, n; final Random rnd; final Map<Integer, Integer> map = new HashMap<>(); int remaining;
        Solution(int m, int n, Random rnd) { this.m = m; this.n = n; this.rnd = rnd; remaining = m * n; }
        int[] flip() {
            int j = rnd.nextInt(remaining--);
            int cell = map.getOrDefault(j, j);
            map.put(j, map.getOrDefault(remaining, remaining));            // move the last live id into slot j
            return new int[]{cell / n, cell % n};
        }
        void reset() { map.clear(); remaining = m * n; }
    }

    public static void main(String[] args) {
        Solution s = new Solution(3, 4, new Random(668)); Set<String> seen = new HashSet<>();
        for (int k = 0; k < 12; k++) { int[] c = s.flip(); seen.add(c[0] + "," + c[1]); }
        check("all 12 cells exactly once before reset", 12, seen.size());
        int T = 60000; int[] first = new int[12], firstR = new int[12]; Retry rt = new Retry(3, 4, new Random(669));
        for (int t = 0; t < T; t++) { s.reset(); int[] c = s.flip(); first[c[0] * 4 + c[1]]++; rt.reset(); int[] d = rt.flip(); firstR[d[0] * 4 + d[1]]++; }
        boolean ok = true, okR = true; double e = T / 12.0;
        for (int i = 0; i < 12; i++) { if (Math.abs(first[i] - e) > 5 * Math.sqrt(e)) ok = false; if (Math.abs(firstR[i] - e) > 5 * Math.sqrt(e)) okR = false; }
        check("first flip uniform (virtual shuffle)", true, ok);
        check("first flip uniform (retry)", true, okR);
        Solution big = new Solution(10000, 10000, new Random(3)); Set<Long> bs = new HashSet<>();
        for (int k = 0; k < 1000; k++) { int[] c = big.flip(); bs.add((long) c[0] * 10000 + c[1]); }
        check("10^4 x 10^4, 1000 distinct flips", 1000, bs.size());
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
