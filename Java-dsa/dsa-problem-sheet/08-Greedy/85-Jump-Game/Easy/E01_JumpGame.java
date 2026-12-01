/*
 * ============================================================================
 *  EASY 01 : JUMP GAME                                        LeetCode #55
 *  https://leetcode.com/problems/jump-game/
 *  Stage 8 · Pattern 85 · Jump Game
 *  Run:  java E01_JumpGame.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums[i] = maximum jump length from index i. Starting at 0, can you reach the last index?
 *      [2,3,1,1,4] -> true        [3,2,1,0,4] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Reachable indices always form a PREFIX [0, reach]: if i is reachable, so is every index before it
 *    (you can jump shorter). Sweep i while i <= reach, extending reach = max(reach, i + nums[i]).
 *
 *        [3,2,1,0,4]: reach 3 after i=0; i=1..3 can't push past 3; i=4 > reach -> false
 *
 *  APPROACH 1 · DFS OVER ALL JUMPS                       exponential (no memo)
 *  APPROACH 2 · DP: canReach[i] FROM EARLIER INDICES     Time O(n · maxJump)
 *  APPROACH 3 · FARTHEST REACH (best)                    Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DP:     "An index is reachable if some reachable earlier index can jump to it."
 *    Greedy: "The set of reachable indices is a prefix, so I only need its right end; I extend it while
 *             scanning and fail if I step past it."
 *
 *  EDGE CASES   single element -> true; zeros.
 * ============================================================================
 */

import java.util.*;

public class E01_JumpGame {

    static boolean dfs(int[] a, int i) { if (i >= a.length - 1) return true; for (int s = 1; s <= a[i]; s++) if (dfs(a, i + s)) return true; return false; }

    static boolean viaDP(int[] a) {
        boolean[] ok = new boolean[a.length]; ok[0] = true;
        for (int i = 0; i < a.length; i++) if (ok[i]) for (int s = 1; s <= a[i] && i + s < a.length; s++) ok[i + s] = true;
        return ok[a.length - 1];
    }

    static boolean canJump(int[] nums) {
        int reach = 0;
        for (int i = 0; i < nums.length && i <= reach; i++) reach = Math.max(reach, i + nums[i]);
        return reach >= nums.length - 1;
    }

    public static void main(String[] args) {
        check("example 1", true, canJump(new int[]{2, 3, 1, 1, 4}));
        check("example 2", false, canJump(new int[]{3, 2, 1, 0, 4}));
        Random r = new Random(382);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 3);
            boolean want = dfs(a, 0);
            same("dp", want, viaDP(a));
            same("greedy", want, canJump(a));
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
