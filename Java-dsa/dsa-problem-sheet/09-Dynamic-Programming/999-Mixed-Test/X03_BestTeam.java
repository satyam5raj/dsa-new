/*
 * ============================================================================
 *  MIXED 03 : BEST TEAM WITH NO CONFLICTS                     LeetCode #1626
 *  https://leetcode.com/problems/best-team-with-no-conflicts/
 *  Stage 9 · Mixed Test   ->  PATTERN: LIS variant (max-sum chain after sorting)
 *  Run:  java X03_BestTeam.java
 * ============================================================================
 *
 *  PROBLEM
 *    Players with scores and ages (n <= 1000). A conflict: a strictly younger player has a strictly higher
 *    score than an older one. Max total score of a team with no conflicts.
 *      scores [1,3,5,10,15], ages [1,2,3,4,5] -> 34      [4,5,6,5], [2,1,2,1] -> 16      [1,2,3,5], [8,9,10,1] -> 6
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Sort by (age, score). Then a valid team is a subsequence whose SCORES are non-decreasing (equal ages
 *    never conflict, and sorting them by score keeps them in order). That's LIS — maximising the SUM
 *    instead of the length:  best[i] = score[i] + max best[j] over j < i with score[j] <= score[i].
 *
 *  APPROACH 1 · ALL SUBSETS, CHECK CONFLICTS             Time O(2^n · n^2)
 *  APPROACH 2 · SORT + O(n^2) MAX-SUM LIS (pattern)      Time O(n^2)
 *  APPROACH 3 · SORT + FENWICK TREE OVER SCORES (prefix max)   Time O(n log maxScore)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Once players are sorted by age then score, any team must have non-decreasing scores in that order.
 *     So I want the heaviest non-decreasing subsequence — LIS dp with sums. A Fenwick tree over score
 *     values gives the prefix max in log time."
 *
 *  EDGE CASES   equal ages with different scores; all same score.
 * ============================================================================
 */

import java.util.*;

public class X03_BestTeam {

    static int brute(int[] s, int[] a) {
        int n = s.length, best = 0;
        for (int m = 1; m < 1 << n; m++) {
            boolean ok = true; int sum = 0;
            for (int i = 0; i < n && ok; i++) if ((m >> i & 1) == 1) { sum += s[i]; for (int j = 0; j < n; j++) if ((m >> j & 1) == 1 && a[i] < a[j] && s[i] > s[j]) { ok = false; break; } }
            if (ok) best = Math.max(best, sum);
        }
        return best;
    }

    static Integer[] sortedIdx(int[] s, int[] a) { Integer[] idx = new Integer[s.length]; for (int i = 0; i < s.length; i++) idx[i] = i; Arrays.sort(idx, (x, y) -> a[x] != a[y] ? a[x] - a[y] : s[x] - s[y]); return idx; }

    static int bestTeamScore(int[] scores, int[] ages) {
        Integer[] idx = sortedIdx(scores, ages); int n = scores.length, ans = 0; int[] best = new int[n];
        for (int i = 0; i < n; i++) {
            best[i] = scores[idx[i]];
            for (int j = 0; j < i; j++) if (scores[idx[j]] <= scores[idx[i]]) best[i] = Math.max(best[i], best[j] + scores[idx[i]]);
            ans = Math.max(ans, best[i]);
        }
        return ans;
    }

    static int fenwick(int[] scores, int[] ages) {
        Integer[] idx = sortedIdx(scores, ages); int maxS = 0; for (int x : scores) maxS = Math.max(maxS, x);
        int[] bit = new int[maxS + 1]; int ans = 0;
        for (int i : idx) {
            int s = scores[i], q = 0; for (int p = s; p > 0; p -= p & -p) q = Math.max(q, bit[p]);   // best with score <= s
            int cur = q + s; ans = Math.max(ans, cur);
            for (int p = s; p <= maxS; p += p & -p) bit[p] = Math.max(bit[p], cur);
        }
        return ans;
    }

    public static void main(String[] args) {
        check("example 1", 34, bestTeamScore(new int[]{1, 3, 5, 10, 15}, new int[]{1, 2, 3, 4, 5}));
        check("example 2", 16, bestTeamScore(new int[]{4, 5, 6, 5}, new int[]{2, 1, 2, 1}));
        check("example 3", 6, bestTeamScore(new int[]{1, 2, 3, 5}, new int[]{8, 9, 10, 1}));
        Random r = new Random(550);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(10); int[] s = randArray(r, n, 1, 10), a = randArray(r, n, 1, 5); int want = brute(s, a); same("n^2", want, bestTeamScore(s, a)); same("fenwick", want, fenwick(s, a)); }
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
