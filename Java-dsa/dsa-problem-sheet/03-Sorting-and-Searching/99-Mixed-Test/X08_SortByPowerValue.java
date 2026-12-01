/*
 * ============================================================================
 *  MIXED 08 : SORT INTEGERS BY THE POWER VALUE                LeetCode #1387
 *  https://leetcode.com/problems/sort-integers-by-the-power-value/
 *  Stage 3 · Mixed Test   ->  PATTERN: Sorting with a memoised key
 *  Run:  java X08_SortByPowerValue.java
 * ============================================================================
 *
 *  PROBLEM
 *    power(x) = number of steps to reach 1 with x -> x/2 (even) or 3x + 1 (odd).
 *    Sort the integers lo..hi by (power asc, value asc) and return the k-th.
 *      lo 12, hi 15, k 2 -> 13    (powers: 12→9, 13→9, 14→17, 15→17)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    A sort whose key is EXPENSIVE to compute and shared across numbers (Collatz
 *    chains merge): compute each key once, cache intermediate results.
 *
 *  HOW TO THINK ABOUT IT
 *      power(12): 12→6→3→10→5→16→8→4→2→1 = 9 steps
 *      power(13): 13→40→20→10→... reuses power(10) = 6 -> 3 + 6 = 9
 *
 *  APPROACH 1 · BRUTE FORCE — recompute power inside the comparator   Time O(n log n · chain)
 *  APPROACH 2 · PRECOMPUTE KEYS ONCE, THEN SORT                       Time O(n · chain + n log n)
 *  APPROACH 3 · MEMOISED POWER + SORT (best)                          Time ≈ O(n log n) with shared chains
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "A comparator that runs the Collatz loop on every comparison: wasteful."
 *    Keys:  "Compute power once per number into an array, then sort indexes by (power, value)."
 *    Memo:  "Chains overlap (13 passes through 10), so a memo map makes most power lookups O(1)."
 *
 *  EDGE CASES   lo == hi; power(1) = 0; intermediate values exceed int? (they stay < 2^31 for
 *               inputs <= 1000, but use long to be safe).
 * ============================================================================
 */

import java.util.*;

public class X08_SortByPowerValue {

    static int powerLoop(long x) { int steps = 0; while (x != 1) { x = x % 2 == 0 ? x / 2 : 3 * x + 1; steps++; } return steps; }

    static int getKthBrute(int lo, int hi, int k) {
        Integer[] a = new Integer[hi - lo + 1];
        for (int i = 0; i < a.length; i++) a[i] = lo + i;
        Arrays.sort(a, (x, y) -> { int px = powerLoop(x), py = powerLoop(y); return px != py ? px - py : x - y; });
        return a[k - 1];
    }

    static int getKthKeys(int lo, int hi, int k) {
        int n = hi - lo + 1;
        int[] p = new int[n];
        for (int i = 0; i < n; i++) p[i] = powerLoop(lo + i);
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> p[a] != p[b] ? p[a] - p[b] : a - b);
        return lo + idx[k - 1];
    }

    static final Map<Long, Integer> memo = new HashMap<>();
    static int power(long x) {
        if (x == 1) return 0;
        Integer c = memo.get(x);
        if (c != null) return c;
        int v = 1 + power(x % 2 == 0 ? x / 2 : 3 * x + 1);
        memo.put(x, v);
        return v;
    }

    static int getKth(int lo, int hi, int k) {
        Integer[] a = new Integer[hi - lo + 1];
        for (int i = 0; i < a.length; i++) a[i] = lo + i;
        Arrays.sort(a, Comparator.<Integer>comparingInt(x -> power(x)).thenComparingInt(x -> x));
        return a[k - 1];
    }

    public static void main(String[] args) {
        check("12..15 k=2", 13, getKth(12, 15, 2));
        check("7..11 k=4", 7, getKth(7, 11, 4));
        check("1..1 k=1", 1, getKth(1, 1, 1));
        Random r = new Random(8);
        for (int t = 0; t < 300; t++) {
            int lo = 1 + r.nextInt(200), hi = lo + r.nextInt(30), k = 1 + r.nextInt(hi - lo + 1);
            int want = getKthBrute(lo, hi, k);
            same("keys", want, getKthKeys(lo, hi, k));
            same("memo " + lo + ".." + hi + " k=" + k, want, getKth(lo, hi, k));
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
