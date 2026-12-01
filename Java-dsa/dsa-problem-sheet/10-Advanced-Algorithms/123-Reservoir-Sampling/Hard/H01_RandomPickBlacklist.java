/*
 * ============================================================================
 *  HARD 01 : RANDOM PICK WITH BLACKLIST                       LeetCode #710
 *  https://leetcode.com/problems/random-pick-with-blacklist/
 *  Stage 10 · Pattern 123 · Reservoir Sampling
 *  Run:  java H01_RandomPickBlacklist.java
 * ============================================================================
 *
 *  PROBLEM
 *    n <= 10^9, blacklist of up to 10^5 distinct values in [0, n). pick() returns a uniform integer in [0, n)
 *    NOT in the blacklist, minimising rand calls.
 *      n 7, blacklist [2,3,5]: pick() -> 0, 1, 4 or 6, each with probability 1/4
 *
 *  HOW TO THINK ABOUT IT
 *    Let W = n − |blacklist| allowed values. Draw r uniform in [0, W). If r isn't blacklisted, return it.
 *    Blacklisted values below W must be REMAPPED to allowed values in [W, n) — there are exactly as many
 *    allowed values in [W, n) as blacklisted values in [0, W). Build that map once; each pick is one rand call.
 *
 *  APPROACH 1 · RETRY UNTIL NOT BLACKLISTED              Expected n / W calls per pick (bad when most are blocked)
 *  APPROACH 2 · REMAP BLACKLISTED SLOTS BELOW W (best)   O(1) per pick, O(|blacklist|) setup and memory
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I shrink the range to the number of allowed values and draw from it. The blacklisted numbers inside
 *     that shrunken range are redirected, one-to-one, to the allowed numbers that fell outside it."
 *
 *  EDGE CASES   empty blacklist; blacklist containing everything except one value.
 * ============================================================================
 */

import java.util.*;

public class H01_RandomPickBlacklist {

    static final class Retry { final int n; final Set<Integer> black; final Random rnd; Retry(int n, int[] b, Random r) { this.n = n; black = new HashSet<>(); for (int x : b) black.add(x); rnd = r; } int pick() { while (true) { int x = rnd.nextInt(n); if (!black.contains(x)) return x; } } }

    static final class Solution {
        final int W; final Map<Integer, Integer> remap = new HashMap<>(); final Random rnd;
        Solution(int n, int[] blacklist, Random rnd) {
            this.rnd = rnd; W = n - blacklist.length;
            Set<Integer> black = new HashSet<>(); for (int b : blacklist) black.add(b);
            int hi = W;                                                        // scan allowed values in [W, n)
            for (int b : blacklist) if (b < W) { while (black.contains(hi)) hi++; remap.put(b, hi++); }
        }
        int pick() { int r = rnd.nextInt(W); return remap.getOrDefault(r, r); }
    }

    public static void main(String[] args) {
        Solution s = new Solution(7, new int[]{2, 3, 5}, new Random(670)); Retry rt = new Retry(7, new int[]{2, 3, 5}, new Random(671));
        int T = 40000; int[] c = new int[7], cr = new int[7];
        for (int t = 0; t < T; t++) { c[s.pick()]++; cr[rt.pick()]++; }
        check("never blacklisted", 0, c[2] + c[3] + c[5] + cr[2] + cr[3] + cr[5]);
        boolean ok = true, okR = true; double e = T / 4.0;
        for (int v : new int[]{0, 1, 4, 6}) { if (Math.abs(c[v] - e) > 5 * Math.sqrt(e)) ok = false; if (Math.abs(cr[v] - e) > 5 * Math.sqrt(e)) okR = false; }
        check("remap uniform", true, ok); check("retry uniform", true, okR);
        Random r = new Random(672);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(20); int[] bl = r.ints(r.nextInt(n), 0, n).distinct().toArray(); Set<Integer> bs = new HashSet<>(); for (int x : bl) bs.add(x);
            Solution sol = new Solution(n, bl, new Random(t)); for (int k = 0; k < 20; k++) { int p = sol.pick(); same("valid pick", true, p >= 0 && p < n && !bs.contains(p)); }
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
