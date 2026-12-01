/*
 * ============================================================================
 *  MIXED 08 : MINIMUM ROUNDS TO COMPLETE ALL TASKS            LeetCode #2244
 *  https://leetcode.com/problems/minimum-rounds-to-complete-all-tasks/
 *  Stage 8 · Mixed Test   ->  PATTERN: frequency + greedy
 *  Run:  java X08_MinRounds.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each round completes 2 or 3 tasks of the SAME difficulty. Minimum rounds, or -1.
 *      [2,2,3,3,2,4,4,4,4,4] -> 4        [2,3,3] -> -1
 *
 *  SIGNAL YOU SHOULD SPOT
 *    It's X01 (LC 2870) in a different story: difficulties are independent, count each, ceil(f / 3),
 *    and f == 1 is impossible. Recognising "I've solved this before" is the whole point.
 *
 *  APPROACH 1 · COUNT + TRY ALL (#3s, #2s) SPLITS PER COUNT   Time O(n + Σ f/3)
 *  APPROACH 2 · COUNT + ceil(f / 3) (pattern)                 Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Group by difficulty. For a count f, using as many triples as possible minimises rounds; a leftover of
 *     1 becomes two pairs instead of one triple. That's ceil(f/3), and a count of 1 can't be done."
 *
 *  EDGE CASES   any count 1 -> -1; all equal.
 * ============================================================================
 */

import java.util.*;

public class X08_MinRounds {

    static int splits(int[] tasks) {
        Map<Integer, Integer> cnt = new HashMap<>(); for (int x : tasks) cnt.merge(x, 1, Integer::sum);
        int total3 = 0;
        for (int f : cnt.values()) {
            int best = -1;
            for (int threes = 0; 3 * threes <= f; threes++) if ((f - 3 * threes) % 2 == 0) { int r = threes + (f - 3 * threes) / 2; if (best < 0 || r < best) best = r; }
            if (best < 0) return -1; total3 += best;
        }
        return total3;
    }

    static int minimumRounds(int[] tasks) {
        Map<Integer, Integer> cnt = new HashMap<>();
        for (int x : tasks) cnt.merge(x, 1, Integer::sum);
        int rounds = 0;
        for (int f : cnt.values()) { if (f == 1) return -1; rounds += (f + 2) / 3; }
        return rounds;
    }

    public static void main(String[] args) {
        check("example 1", 4, minimumRounds(new int[]{2, 2, 3, 3, 2, 4, 4, 4, 4, 4}));
        check("example 2", -1, minimumRounds(new int[]{2, 3, 3}));
        Random r = new Random(420);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(20), 1, 4); same("random", splits(a), minimumRounds(a)); }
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
