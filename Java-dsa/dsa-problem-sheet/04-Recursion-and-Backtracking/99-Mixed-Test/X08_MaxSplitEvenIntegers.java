/*
 * ============================================================================
 *  MIXED 08 : MAXIMUM SPLIT OF POSITIVE EVEN INTEGERS         LeetCode #2178
 *  https://leetcode.com/problems/maximum-split-of-positive-even-integers/
 *  Stage 4 · Mixed Test   ->  PATTERN: GREEDY (trap — it looks like backtracking)
 *  Run:  java X08_MaxSplitEvenIntegers.java
 * ============================================================================
 *
 *  PROBLEM
 *    Write finalSum (≤ 10^10) as a sum of the MAXIMUM number of DISTINCT positive even
 *    integers. Return any such list, or [] if impossible.
 *      12 -> [2,4,6]       7 -> []        28 -> [2,4,6,16]  (any valid max split)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    It reads like Combination Sum, but finalSum is up to 10^10 -> no search can work.
 *    "Maximise the COUNT of distinct parts" -> use the SMALLEST parts possible: greedy.
 *
 *  HOW TO THINK ABOUT IT
 *    Odd -> impossible. Otherwise take 2, 4, 6, ... while the next even fits in what's
 *    left; dump the leftover onto the LAST part (it stays even and distinct because the
 *    leftover is < the next even, so the last part grows past nothing already used).
 *
 *      28: take 2 (26 left), 4 (22), 6 (16), next 8 ≤ 16 -> 8 (8 left), next 10 > 8 -> stop
 *          leftover 8 -> last part 8 + 8 = 16  -> [2,4,6,16]
 *
 *    Why it's optimal: any k distinct positive evens sum to at least 2+4+...+2k = k(k+1).
 *    Greedy reaches the largest k with k(k+1) ≤ finalSum.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: backtracking over distinct evens, maximise the count (tiny sums only).
 *    2. Greedy with the exchange/lower-bound argument above.
 *
 *  APPROACH 1 · BACKTRACKING (only for small sums)       Time exponential
 *  APPROACH 2 · GREEDY SMALLEST EVENS (best)             Time O(√finalSum)  Space O(√finalSum)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Back:   "Choose increasing evens that sum to the target and keep the longest list — fine for
 *             tiny inputs, impossible at 10^10."
 *    Greedy: "If it's odd return empty. Take 2, 4, 6... while the next one still fits; add the
 *             remainder to the last chosen number. k distinct evens need at least k(k+1), so no
 *             split can have more parts."
 *
 *  EDGE CASES   odd -> []; 2 -> [2]; 4 -> [4] (2 + 2 not distinct); huge values (use long).
 * ============================================================================
 */

import java.util.*;

public class X08_MaxSplitEvenIntegers {

    static int bruteCount(long s) { if (s % 2 != 0) return 0; return dfs(s, 2); }
    private static int dfs(long left, long next) {                    // max parts using evens >= next
        if (left == 0) return 0;
        int best = -1_000_000;
        for (long e = next; e <= left; e += 2) best = Math.max(best, 1 + dfs(left - e, e + 2));
        return best;
    }

    static List<Long> maximumEvenSplit(long finalSum) {
        List<Long> res = new ArrayList<>();
        if (finalSum % 2 != 0) return res;
        long next = 2;
        while (finalSum >= next) { res.add(next); finalSum -= next; next += 2; }
        res.set(res.size() - 1, res.get(res.size() - 1) + finalSum);    // leftover onto the last part
        return res;
    }

    static boolean validSplit(List<Long> parts, long sum) {
        Set<Long> seen = new HashSet<>();
        long total = 0;
        for (long p : parts) { if (p <= 0 || p % 2 != 0 || !seen.add(p)) return false; total += p; }
        return total == sum;
    }

    public static void main(String[] args) {
        check("12", List.of(2L, 4L, 6L), maximumEvenSplit(12));
        check("7", List.of(), maximumEvenSplit(7));
        check("28", List.of(2L, 4L, 6L, 16L), maximumEvenSplit(28));
        check("4", List.of(4L), maximumEvenSplit(4));
        List<Long> big = maximumEvenSplit(10_000_000_000L);
        check("10^10 valid", true, validSplit(big, 10_000_000_000L));
        check("10^10 count = largest k with k(k+1) <= sum", 99999, big.size());
        for (long s = 1; s <= 60; s++) {
            List<Long> g = maximumEvenSplit(s);
            same("count s=" + s, bruteCount(s), g.size());
            if (s % 2 == 0) same("valid s=" + s, true, validSplit(g, s));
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
