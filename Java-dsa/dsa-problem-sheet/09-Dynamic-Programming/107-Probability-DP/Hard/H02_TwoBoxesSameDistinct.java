/*
 * ============================================================================
 *  HARD 02 : PROBABILITY OF A TWO BOXES HAVING THE SAME NUMBER OF DISTINCT BALLS   LeetCode #1467
 *  https://leetcode.com/problems/probability-of-a-two-boxes-having-the-same-number-of-distinct-balls/
 *  Stage 9 · Pattern 107 · Probability DP
 *  Run:  java H02_TwoBoxesSameDistinct.java
 * ============================================================================
 *
 *  PROBLEM
 *    2n balls of k <= 8 colours (balls[i] of colour i, each <= 6, total even <= 48). Shuffle uniformly, put
 *    the first n in box 1 and the rest in box 2. Probability that both boxes contain the same NUMBER of
 *    distinct colours.
 *      [1,1] -> 1.0      [2,1,1] -> 0.66667      [1,2,1,2] -> 0.6
 *
 *  HOW TO THINK ABOUT IT
 *    Treat balls as distinguishable: a uniform shuffle makes every choice of WHICH n balls land in box 1
 *    equally likely — C(2n, n) choices. A choice that puts c_i balls of colour i in box 1 can be made in
 *    Π C(balls[i], c_i) ways. So:
 *        P = Σ over valid splits [Σ c_i = n and distinct1 == distinct2] Π C(balls_i, c_i)  /  C(2n, n)
 *    DFS over colours carrying (balls in box 1, distinct in box 1, distinct in box 2, weight).
 *    7^8 ≈ 5.7M leaves worst case — fine; memoising on (colour, count1, distinctDiff) makes it tiny.
 *
 *  APPROACH 1 · ENUMERATE ALL DISTINCT ARRANGEMENTS OF THE BALLS   Time O((2n)! / Π balls_i!)  (tiny only)
 *  APPROACH 2 · DP OVER COLOURS WITH BINOMIAL WEIGHTS (best)       Time O(k · n · k · 7)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Only how many balls of each colour land in box 1 matters; each such split is realised by a product of
 *     binomials. I sum those products over splits with n balls in box 1 and equal distinct counts, and
 *     divide by C(2n, n), the total number of ways to choose box 1's balls."
 *
 *  EDGE CASES   one colour -> 1.0 (both boxes have it); colours with a single ball.
 * ============================================================================
 */

import java.util.*;

public class H02_TwoBoxesSameDistinct {

    static double brute(int[] balls) {                                     // enumerate distinct permutations of the multiset
        List<Integer> seq = new ArrayList<>(); for (int c = 0; c < balls.length; c++) for (int j = 0; j < balls[c]; j++) seq.add(c);
        int[] cnt = balls.clone(); int total = seq.size(); long[] res = new long[2];
        enumerate(cnt, new int[total], 0, total, res);
        return (double) res[0] / res[1];
    }
    private static void enumerate(int[] cnt, int[] cur, int i, int total, long[] res) {
        if (i == total) {
            Set<Integer> a = new HashSet<>(), b = new HashSet<>();
            for (int j = 0; j < total; j++) (j < total / 2 ? a : b).add(cur[j]);
            res[1]++; if (a.size() == b.size()) res[0]++; return;
        }
        for (int c = 0; c < cnt.length; c++) if (cnt[c] > 0) { cnt[c]--; cur[i] = c; enumerate(cnt, cur, i + 1, total, res); cnt[c]++; }
    }

    static double[][] C = new double[50][50];
    static { for (int i = 0; i < 50; i++) { C[i][0] = 1; for (int j = 1; j <= i; j++) C[i][j] = C[i - 1][j - 1] + C[i - 1][j]; } }

    static double getProbability(int[] balls) {
        int total = 0; for (int b : balls) total += b;
        int n = total / 2;
        Map<String, Double> memo = new HashMap<>();
        return ways(balls, 0, n, 0, memo) / C[total][n];
    }
    // ways(i, need, diff): weighted count of splits of colours i.. putting exactly `need` more balls in box 1,
    // ending with distinct1 − distinct2 == 0 given the current difference `diff`.
    private static double ways(int[] balls, int i, int need, int diff, Map<String, Double> memo) {
        if (need < 0) return 0;
        if (i == balls.length) return need == 0 && diff == 0 ? 1 : 0;
        String key = i + "," + need + "," + diff; Double c = memo.get(key); if (c != null) return c;
        double res = 0;
        for (int take = 0; take <= balls[i]; take++) {
            int d = diff + (take > 0 ? 1 : 0) - (take < balls[i] ? 1 : 0);
            res += C[balls[i]][take] * ways(balls, i + 1, need - take, d, memo);
        }
        memo.put(key, res);
        return res;
    }

    public static void main(String[] args) {
        check("example 1", true, Math.abs(getProbability(new int[]{1, 1}) - 1.0) < 1e-5);
        check("example 2", true, Math.abs(getProbability(new int[]{2, 1, 1}) - 0.66667) < 1e-5);
        check("example 3", true, Math.abs(getProbability(new int[]{1, 2, 1, 2}) - 0.6) < 1e-5);
        Random r = new Random(541);
        for (int t = 0; t < 150; t++) {
            int k = 1 + r.nextInt(4); int[] b = randArray(r, k, 1, 3); int s = 0; for (int x : b) s += x;
            if (s % 2 == 1) b[0]++;
            if (s > 9) continue;
            same("random", true, Math.abs(brute(b) - getProbability(b)) < 1e-9);
        }
        check("8 colours × 6 balls (fast)", true, getProbability(new int[]{6, 6, 6, 6, 6, 6, 6, 6}) > 0);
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
