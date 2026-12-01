/*
 * ============================================================================
 *  MEDIUM 03 : JUMP GAME VII                                  LeetCode #1871
 *  https://leetcode.com/problems/jump-game-vii/
 *  Stage 8 · Pattern 85 · Jump Game
 *  Run:  java M03_JumpGameVII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Binary string s, s[0] = '0'. From i you may jump to j with i + minJump <= j <= i + maxJump and
 *    s[j] == '0'. Can you reach the last index? n up to 10^5.
 *      "011010", 2, 3 -> true        "01101110", 2, 3 -> false
 *
 *  HOW TO THINK ABOUT IT
 *    dp[j] = s[j] == '0' AND some reachable i lies in [j - maxJump, j - minJump].
 *    Scanning that window per j costs O(n · (max - min)). Keep a SLIDING COUNT of reachable indices
 *    inside the window: when j advances, index j - minJump enters, index j - maxJump - 1 leaves.
 *
 *  APPROACH 1 · BFS / DP SCANNING THE WHOLE WINDOW       Time O(n · (maxJump - minJump))
 *  APPROACH 2 · DP + SLIDING WINDOW COUNT (best)         Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Index j is reachable if it's a '0' and at least one reachable index sits in the window of positions
 *     that can jump to it. As j moves right the window slides by one, so I maintain the count of reachable
 *     indices in it in O(1)."
 *
 *  EDGE CASES   last char '1' -> false; minJump == maxJump.
 * ============================================================================
 */

import java.util.*;

public class M03_JumpGameVII {

    static boolean scanWindow(String s, int mn, int mx) {
        int n = s.length(); boolean[] dp = new boolean[n]; dp[0] = true;
        for (int j = 1; j < n; j++) { if (s.charAt(j) != '0') continue; for (int i = Math.max(0, j - mx); i <= j - mn; i++) if (dp[i]) { dp[j] = true; break; } }
        return dp[n - 1];
    }

    static boolean canReach(String s, int minJump, int maxJump) {
        int n = s.length();
        boolean[] dp = new boolean[n];
        dp[0] = true;
        int inWindow = 0;                                             // reachable indices in [j - maxJump, j - minJump]
        for (int j = 1; j < n; j++) {
            if (j - minJump >= 0 && dp[j - minJump]) inWindow++;          // enters
            if (j - maxJump - 1 >= 0 && dp[j - maxJump - 1]) inWindow--;  // leaves
            dp[j] = s.charAt(j) == '0' && inWindow > 0;
        }
        return dp[n - 1];
    }

    public static void main(String[] args) {
        check("example 1", true, canReach("011010", 2, 3));
        check("example 2", false, canReach("01101110", 2, 3));
        Random r = new Random(384);
        for (int t = 0; t < 400; t++) {
            String s = "0" + randString(r, 1 + r.nextInt(14), "001");
            int mn = 1 + r.nextInt(3), mx = mn + r.nextInt(4);
            same("random", scanWindow(s, mn, mx), canReach(s, mn, mx));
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
