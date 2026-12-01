/*
 * ============================================================================
 *  HARD 02 : FIND THE SHORTEST SUPERSTRING                    LeetCode #943
 *  https://leetcode.com/problems/find-the-shortest-superstring/
 *  Stage 9 · Pattern 105 · Bitmask DP
 *  Run:  java H02_ShortestSuperstring.java
 * ============================================================================
 *
 *  PROBLEM
 *    n <= 12 words, none a substring of another. Return the shortest string containing all of them as
 *    substrings (any one if tied).
 *      ["alex","loves","leetcode"] -> "alexlovesleetcode" (length 17)
 *      ["catg","ctaagt","gcta","ttca","atgcatc"] -> "gctaagttcatgcatc" (length 16)
 *
 *  HOW TO THINK ABOUT IT
 *    Since no word contains another, the superstring is the words in SOME ORDER with maximal overlaps
 *    merged. overlap[i][j] = longest suffix of word i that is a prefix of word j. Then it's TSP-like:
 *        dp[mask][last] = max total overlap using words in mask, ending with `last`
 *        dp[mask | bit(j)][j] = max(dp[mask][last] + overlap[last][j])
 *    Keep parent pointers to rebuild the order, then glue words skipping the overlaps.
 *
 *  APPROACH 1 · TRY ALL n! ORDERS                        Time O(n! · n · L)
 *  APPROACH 2 · dp[mask][last] + RECONSTRUCTION (best)   Time O(2^n · n^2 + n^2 · L^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Minimising length = maximising total overlap between consecutive words. Only the set of placed words
 *     and the last word matter for the future, so it's Hamiltonian-path DP over (mask, last) with
 *     overlap weights, plus parent pointers to output the string."
 *
 *  EDGE CASES   single word; no overlaps at all -> concatenation.
 * ============================================================================
 */

import java.util.*;

public class H02_ShortestSuperstring {

    static int overlap(String a, String b) { for (int k = Math.min(a.length(), b.length()); k > 0; k--) if (a.endsWith(b.substring(0, k))) return k; return 0; }

    static int bruteLen(String[] w) { int[] p = new int[w.length]; for (int i = 0; i < p.length; i++) p[i] = i; return perm(w, p, 0); }
    private static int perm(String[] w, int[] p, int i) {
        if (i == p.length) { int len = w[p[0]].length(); for (int k = 1; k < p.length; k++) len += w[p[k]].length() - overlap(w[p[k - 1]], w[p[k]]); return len; }
        int best = Integer.MAX_VALUE;
        for (int j = i; j < p.length; j++) { int t = p[i]; p[i] = p[j]; p[j] = t; best = Math.min(best, perm(w, p, i + 1)); t = p[i]; p[i] = p[j]; p[j] = t; }
        return best;
    }

    static String shortestSuperstring(String[] words) {
        int n = words.length, full = (1 << n) - 1;
        int[][] ov = new int[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i != j) ov[i][j] = overlap(words[i], words[j]);
        int[][] dp = new int[1 << n][n], parent = new int[1 << n][n];
        for (int[] row : dp) Arrays.fill(row, -1);
        for (int[] row : parent) Arrays.fill(row, -1);
        for (int i = 0; i < n; i++) dp[1 << i][i] = 0;
        for (int mask = 1; mask <= full; mask++)
            for (int last = 0; last < n; last++) {
                if (dp[mask][last] < 0) continue;
                for (int j = 0; j < n; j++) {
                    if ((mask >> j & 1) == 1) continue;
                    int nm = mask | 1 << j, val = dp[mask][last] + ov[last][j];
                    if (val > dp[nm][j]) { dp[nm][j] = val; parent[nm][j] = last; }
                }
            }
        int last = 0; for (int i = 1; i < n; i++) if (dp[full][i] > dp[full][last]) last = i;
        LinkedList<Integer> order = new LinkedList<>();
        for (int mask = full, cur = last; cur >= 0; ) { order.addFirst(cur); int p = parent[mask][cur]; mask ^= 1 << cur; cur = p; }
        StringBuilder sb = new StringBuilder(words[order.get(0)]);
        for (int k = 1; k < order.size(); k++) sb.append(words[order.get(k)].substring(ov[order.get(k - 1)][order.get(k)]));
        return sb.toString();
    }

    public static void main(String[] args) {
        String[] ex1 = {"alex", "loves", "leetcode"}, ex2 = {"catg", "ctaagt", "gcta", "ttca", "atgcatc"};
        check("example 1 length", 17, shortestSuperstring(ex1).length());
        check("example 2", "gctaagttcatgcatc", shortestSuperstring(ex2));
        Random r = new Random(527);
        for (int t = 0; t < 200; t++) {
            List<String> ws = new ArrayList<>();
            while (ws.size() < 1 + r.nextInt(6)) {
                String w = randString(r, 2 + r.nextInt(4), "ab");
                boolean ok = true; for (String x : ws) if (x.contains(w) || w.contains(x)) ok = false;
                if (ok) ws.add(w); else if (r.nextInt(10) == 0) break;
            }
            if (ws.isEmpty()) continue;
            String[] w = ws.toArray(new String[0]); String got = shortestSuperstring(w);
            same("shortest", bruteLen(w), got.length());
            boolean all = true; for (String x : w) if (!got.contains(x)) all = false;
            same("contains all", true, all);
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
