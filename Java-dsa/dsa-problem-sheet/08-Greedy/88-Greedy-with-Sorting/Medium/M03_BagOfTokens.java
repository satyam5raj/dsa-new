/*
 * ============================================================================
 *  MEDIUM 03 : BAG OF TOKENS                                  LeetCode #948
 *  https://leetcode.com/problems/bag-of-tokens/
 *  Stage 8 · Pattern 88 · Greedy with Sorting
 *  Run:  java M03_BagOfTokens.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each token can be used at most once, in any order:
 *      face-up:   if power >= t: power -= t, score += 1
 *      face-down: if score >= 1: power += t, score -= 1
 *    Maximum score achievable (at any moment).
 *      [100], 50 -> 0      [200,100], 150 -> 1      [100,200,300,400], 200 -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    A point always costs the same (1 score), so BUY points with the CHEAPEST tokens and SELL points for
 *    the most EXPENSIVE tokens. Sort; lo pointer buys while affordable; when stuck, sell the hi token
 *    (only if a token remains to buy afterwards — selling the last one is pointless). Track the best
 *    score seen.
 *
 *  APPROACH 1 · TRY EVERY SEQUENCE OF PLAYS              exponential
 *  APPROACH 2 · SORT + TWO POINTERS (best)               Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Every face-up gives exactly one point, so pay the least power for it; every face-down costs one
 *     point, so get the most power for it. Sorting and moving pointers from both ends does exactly that;
 *     I record the maximum score as I go."
 *
 *  EDGE CASES   empty tokens -> 0; can't afford anything -> 0.
 * ============================================================================
 */

import java.util.*;

public class M03_BagOfTokens {

    static int brute(int[] t, boolean[] used, int power, int score) {
        int best = score;
        for (int i = 0; i < t.length; i++) if (!used[i]) {
            used[i] = true;
            if (power >= t[i]) best = Math.max(best, brute(t, used, power - t[i], score + 1));
            if (score >= 1) best = Math.max(best, brute(t, used, power + t[i], score - 1));
            used[i] = false;
        }
        return best;
    }

    static int bagOfTokensScore(int[] tokens, int power) {
        int[] t = tokens.clone(); Arrays.sort(t);
        int lo = 0, hi = t.length - 1, score = 0, best = 0;
        while (lo <= hi) {
            if (power >= t[lo]) { power -= t[lo++]; best = Math.max(best, ++score); }
            else if (score > 0 && lo < hi) { power += t[hi--]; score--; }
            else break;
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 0, bagOfTokensScore(new int[]{100}, 50));
        check("example 2", 1, bagOfTokensScore(new int[]{200, 100}, 150));
        check("example 3", 2, bagOfTokensScore(new int[]{100, 200, 300, 400}, 200));
        Random r = new Random(400);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, r.nextInt(6), 1, 20); int p = r.nextInt(25);
            same("random", brute(a, new boolean[a.length], p, 0), bagOfTokensScore(a, p));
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
