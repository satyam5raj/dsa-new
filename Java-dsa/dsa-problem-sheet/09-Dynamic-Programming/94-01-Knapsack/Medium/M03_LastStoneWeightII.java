/*
 * ============================================================================
 *  MEDIUM 03 : LAST STONE WEIGHT II                           LeetCode #1049
 *  https://leetcode.com/problems/last-stone-weight-ii/
 *  Stage 9 · Pattern 94 · 0/1 Knapsack
 *  Run:  java M03_LastStoneWeightII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Smash any two stones x <= y: both vanish if equal, else one stone y − x remains. Smallest possible
 *    weight of the final stone (0 if none). n <= 30, weights <= 100.
 *      [2,7,4,1,8,1] -> 1        [31,26,33,21,40] -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Every final result is Σ ±stone_i for some sign assignment (each smash subtracts one pile from
 *    another), and every split into two groups is achievable. So: split stones into groups A and B with
 *    sums as close as possible -> answer = S − 2·(largest subset sum <= S/2). Boolean 0/1 knapsack.
 *
 *  APPROACH 1 · SIMULATE EVERY SMASH ORDER               Time exponential (tiny n)
 *  APPROACH 2 · REACHABLE SUBSET SUMS UP TO S/2          Time O(n · S)  Space O(S)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Smashing is just assigning plus or minus signs, so the answer is the minimum |A − B| over ways to
 *     split the stones in two. I find the largest reachable subset sum not above half the total with a
 *     boolean knapsack; the answer is total minus twice that."
 *
 *  EDGE CASES   one stone -> its weight; all equal pairs -> 0.
 * ============================================================================
 */

import java.util.*;

public class M03_LastStoneWeightII {

    static int simulate(List<Integer> s) {
        if (s.size() <= 1) return s.isEmpty() ? 0 : s.get(0);
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < s.size(); i++) for (int j = i + 1; j < s.size(); j++) {
            List<Integer> rest = new ArrayList<>(); for (int k = 0; k < s.size(); k++) if (k != i && k != j) rest.add(s.get(k));
            int d = Math.abs(s.get(i) - s.get(j)); if (d > 0) rest.add(d);
            best = Math.min(best, simulate(rest));
        }
        return best;
    }

    static int lastStoneWeightII(int[] stones) {
        int S = 0; for (int x : stones) S += x;
        boolean[] can = new boolean[S / 2 + 1]; can[0] = true;
        for (int x : stones) for (int c = S / 2; c >= x; c--) can[c] |= can[c - x];
        for (int c = S / 2; ; c--) if (can[c]) return S - 2 * c;
    }

    public static void main(String[] args) {
        check("example 1", 1, lastStoneWeightII(new int[]{2, 7, 4, 1, 8, 1}));
        check("example 2", 5, lastStoneWeightII(new int[]{31, 26, 33, 21, 40}));
        Random r = new Random(449);
        for (int t = 0; t < 200; t++) {
            int[] a = randArray(r, 1 + r.nextInt(5), 1, 15);
            List<Integer> l = new ArrayList<>(); for (int x : a) l.add(x);
            same("random", simulate(l), lastStoneWeightII(a));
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
