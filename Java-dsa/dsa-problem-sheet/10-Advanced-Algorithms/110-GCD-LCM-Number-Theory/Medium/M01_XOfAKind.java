/*
 * ============================================================================
 *  MEDIUM 01 : X OF A KIND IN A DECK OF CARDS                 LeetCode #914
 *  https://leetcode.com/problems/x-of-a-kind-in-a-deck-of-cards/
 *  Stage 10 · Pattern 110 · GCD, LCM and Number Theory
 *  Run:  java M01_XOfAKind.java
 * ============================================================================
 *
 *  PROBLEM
 *    Can the deck be split into groups of the same size x >= 2, each group all the same card value?
 *      [1,2,3,4,4,3,2,1] -> true (x 2)        [1,1,1,2,2,2,3,3] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    x must divide every value's count. Such an x >= 2 exists iff gcd(all counts) >= 2.
 *
 *  APPROACH 1 · TRY EVERY x FROM 2 TO n                  Time O(n · distinct)
 *  APPROACH 2 · gcd OF THE COUNTS (best)                 Time O(n + distinct · log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Group size must be a common divisor of all the counts; the largest common divisor is the gcd, so the
 *     answer is whether that gcd is at least 2."
 *
 *  EDGE CASES   single card -> false; one value only with count >= 2 -> true.
 * ============================================================================
 */

import java.util.*;

public class M01_XOfAKind {

    static boolean brute(int[] deck) {
        Map<Integer, Integer> c = new HashMap<>(); for (int x : deck) c.merge(x, 1, Integer::sum);
        for (int x = 2; x <= deck.length; x++) { boolean ok = true; for (int v : c.values()) if (v % x != 0) ok = false; if (ok) return true; }
        return false;
    }

    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }
    static boolean hasGroupsSizeX(int[] deck) {
        Map<Integer, Integer> c = new HashMap<>(); for (int x : deck) c.merge(x, 1, Integer::sum);
        int g = 0; for (int v : c.values()) g = gcd(g, v);
        return g >= 2;
    }

    public static void main(String[] args) {
        check("example 1", true, hasGroupsSizeX(new int[]{1, 2, 3, 4, 4, 3, 2, 1}));
        check("example 2", false, hasGroupsSizeX(new int[]{1, 1, 1, 2, 2, 2, 3, 3}));
        Random r = new Random(571);
        for (int t = 0; t < 400; t++) {
            List<Integer> l = new ArrayList<>(); int g = 1 + r.nextInt(4);
            for (int v = 0; v < 1 + r.nextInt(4); v++) for (int k = g * (1 + r.nextInt(3)) + (r.nextInt(4) == 0 ? 1 : 0); k > 0; k--) l.add(v);
            int[] a = l.stream().mapToInt(Integer::intValue).toArray();
            same("random", brute(a), hasGroupsSizeX(a));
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
