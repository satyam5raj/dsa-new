/*
 * ============================================================================
 *  MEDIUM 01 : JUMP GAME II                                   LeetCode #45
 *  https://leetcode.com/problems/jump-game-ii/
 *  Stage 8 · Pattern 85 · Jump Game
 *  Run:  java M01_JumpGameII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Minimum number of jumps to reach the last index (it is always reachable).
 *      [2,3,1,1,4] -> 2        [2,3,0,1,4] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    BFS on indices, but levels are CONTIGUOUS windows: level 0 = [0,0]; level k+1 = (end of level k,
 *    farthest reach from level k]. Count windows until the last index is inside.
 *        [2,3,1,1,4]: window [0,0] reaches 2 -> window [1,2] reaches 4 -> done: 2 jumps
 *
 *  APPROACH 1 · DP: min jumps for each index from earlier ones   Time O(n · maxJump)
 *  APPROACH 2 · BFS WINDOWS / GREEDY (best)                     Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DP:     "jumps[j] = min(jumps[i] + 1) over i that can reach j."
 *    Greedy: "Everything I can reach with k jumps is a range. While scanning it, track the farthest index
 *             reachable with k+1 jumps; when I hit the end of the current range, take a jump and move to
 *             the next range."
 *
 *  EDGE CASES   single element -> 0.
 * ============================================================================
 */

import java.util.*;

public class M01_JumpGameII {

    static int viaDP(int[] a) {
        int n = a.length; int[] d = new int[n]; Arrays.fill(d, Integer.MAX_VALUE); d[0] = 0;
        for (int i = 0; i < n; i++) if (d[i] != Integer.MAX_VALUE) for (int s = 1; s <= a[i] && i + s < n; s++) d[i + s] = Math.min(d[i + s], d[i] + 1);
        return d[n - 1];
    }

    static int jump(int[] nums) {
        int jumps = 0, curEnd = 0, farthest = 0;
        for (int i = 0; i < nums.length - 1; i++) {
            farthest = Math.max(farthest, i + nums[i]);
            if (i == curEnd) { jumps++; curEnd = farthest; }          // leave the current window
        }
        return jumps;
    }

    public static void main(String[] args) {
        check("example 1", 2, jump(new int[]{2, 3, 1, 1, 4}));
        check("example 2", 2, jump(new int[]{2, 3, 0, 1, 4}));
        check("single", 0, jump(new int[]{0}));
        Random r = new Random(383);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(15); int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = 1 + r.nextInt(4);            // always reachable
            same("random", viaDP(a), jump(a));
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
