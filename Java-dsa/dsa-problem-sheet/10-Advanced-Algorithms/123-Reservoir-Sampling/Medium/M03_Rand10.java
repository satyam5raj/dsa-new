/*
 * ============================================================================
 *  MEDIUM 03 : IMPLEMENT RAND10() USING RAND7()               LeetCode #470
 *  https://leetcode.com/problems/implement-rand10-using-rand7/
 *  Stage 10 · Pattern 123 · Reservoir Sampling
 *  Run:  java M03_Rand10.java
 * ============================================================================
 *
 *  PROBLEM
 *    Given rand7() (uniform 1..7), implement rand10() (uniform 1..10). Follow-up: minimise expected rand7 calls.
 *
 *  HOW TO THINK ABOUT IT
 *    rand7() % 10-style tricks are BIASED (7 outcomes can't split evenly into 10). Two calls give a uniform
 *    number in 1..49: idx = (a − 1) · 7 + b. Keep idx <= 40 (4 copies of each of 1..10) and return
 *    (idx − 1) % 10 + 1; reject 41..49 and retry. Expected calls = 2 / (40/49) ≈ 2.45.
 *    (Refinement: reuse the rejected 41..49 as a uniform 1..9 to cut calls further.)
 *
 *  APPROACH 1 · (rand7() + rand7()) % 10 OR SIMILAR      biased — shown to fail the uniformity check
 *  APPROACH 2 · REJECTION SAMPLING ON 49 OUTCOMES (best) Expected ≈ 2.45 calls
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Two rand7 calls form a uniform number from 1 to 49. The first 40 split evenly into ten groups of four,
 *     so mapping them mod 10 is uniform; I reject 41–49 and retry, which happens with probability 9/49."
 *
 *  EDGE CASES   none — but test the distribution, not single outputs.
 * ============================================================================
 */

import java.util.*;

public class M03_Rand10 {

    static Random RNG = new Random(667); static long calls = 0;
    static int rand7() { calls++; return 1 + RNG.nextInt(7); }

    static int biased() { return (rand7() + rand7()) % 10 + 1; }

    static int rand10() {
        while (true) {
            int idx = (rand7() - 1) * 7 + rand7();                       // uniform 1..49
            if (idx <= 40) return (idx - 1) % 10 + 1;
        }
    }

    static boolean uniform(int[] counts, double expected) { for (int i = 1; i <= 10; i++) if (Math.abs(counts[i] - expected) > 5 * Math.sqrt(expected)) return false; return true; }

    public static void main(String[] args) {
        int T = 100000; int[] good = new int[11], bad = new int[11];
        calls = 0; for (int t = 0; t < T; t++) good[rand10()]++;
        double perCall = (double) calls / T;
        for (int t = 0; t < T; t++) bad[biased()]++;
        check("rejection sampling is uniform", true, uniform(good, T / 10.0));
        check("expected rand7 calls about 2.45", true, Math.abs(perCall - 2.45) < 0.05);
        check("the (a + b) % 10 shortcut is NOT uniform", false, uniform(bad, T / 10.0));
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
