/*
 * ============================================================================
 *  MEDIUM 02 : JUMP GAME III  (revisited)                     LeetCode #1306
 *  https://leetcode.com/problems/jump-game-iii/
 *  Stage 8 · Pattern 85 · Jump Game
 *  Run:  java M02_JumpGameIII.java
 *  Full write-up (BFS vs DFS with sign marking): 07-Graphs/65-DFS/Medium/M05_JumpGameIII.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN (and why the greedy doesn't apply)
 *    Jump Game I/II allow ANY jump length up to nums[i], so reachable positions form a prefix and the
 *    farthest-reach greedy works. Here only the EXACT jumps i ± arr[i] exist — reachable indices are
 *    not a prefix (you can jump over zeros you can't land on). That's a general graph: BFS/DFS.
 *    This file shows the farthest-reach idea giving wrong answers, and BFS getting them right.
 *
 *  APPROACH 1 · FARTHEST-REACH GREEDY (wrong here, shown)
 *  APPROACH 2 · BFS OVER INDICES                          Time O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "With exact jump lengths, reachability isn't contiguous, so I treat indices as graph nodes with two
 *     edges each and run BFS from start."
 * ============================================================================
 */

import java.util.*;

public class M02_JumpGameIII {

    static boolean wrongReach(int[] arr, int start) {                // pretends any shorter jump is allowed
        int lo = start, hi = start;
        boolean changed = true;
        while (changed) { changed = false; for (int i = lo; i <= hi; i++) { int nl = Math.max(0, i - arr[i]), nh = Math.min(arr.length - 1, i + arr[i]); if (nl < lo || nh > hi) { lo = Math.min(lo, nl); hi = Math.max(hi, nh); changed = true; } } }
        for (int i = lo; i <= hi; i++) if (arr[i] == 0) return true;
        return false;
    }

    static boolean canReach(int[] arr, int start) {
        boolean[] seen = new boolean[arr.length];
        Deque<Integer> q = new ArrayDeque<>(List.of(start)); seen[start] = true;
        while (!q.isEmpty()) {
            int i = q.poll();
            if (arr[i] == 0) return true;
            for (int j : new int[]{i + arr[i], i - arr[i]}) if (j >= 0 && j < arr.length && !seen[j]) { seen[j] = true; q.add(j); }
        }
        return false;
    }

    public static void main(String[] args) {
        check("example 1", true, canReach(new int[]{4, 2, 3, 0, 3, 1, 2}, 5));
        check("example 3", false, canReach(new int[]{3, 0, 2, 1, 2}, 2));
        check("greedy wrongly says true", true, wrongReach(new int[]{3, 0, 2, 1, 2}, 2));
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
