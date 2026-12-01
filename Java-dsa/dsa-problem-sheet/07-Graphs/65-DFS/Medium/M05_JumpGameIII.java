/*
 * ============================================================================
 *  MEDIUM 05 : JUMP GAME III                                  LeetCode #1306
 *  https://leetcode.com/problems/jump-game-iii/
 *  Stage 7 · Pattern 65 · DFS
 *  Run:  java M05_JumpGameIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    From index i you can jump to i + arr[i] or i - arr[i] (staying in bounds). Starting at
 *    `start`, can you reach any index with value 0?
 *      [4,2,3,0,3,1,2], start 5 -> true       [3,0,2,1,2], start 2 -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Implicit graph: node i has edges to i ± arr[i]. Reachability -> DFS/BFS with visited.
 *    Without visited the search loops forever (jumping back and forth).
 *    Space trick: mark visited by negating arr[i] (restore afterwards if needed).
 *
 *  APPROACH 1 · BFS WITH A VISITED ARRAY                 Time O(n)  Space O(n)
 *  APPROACH 2 · DFS, MARK BY NEGATION (pattern)          Time O(n)  Space O(n) stack, O(1) extra
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS: "Indices are nodes with two outgoing jumps; BFS from start until a zero is found."
 *    DFS: "Recurse into both jumps; mark the index visited by flipping its sign so I never revisit."
 *
 *  EDGE CASES   start already at 0; arr[start] == 0 handled first.
 * ============================================================================
 */

import java.util.*;

public class M05_JumpGameIII {

    static boolean viaBFS(int[] arr, int start) {
        boolean[] seen = new boolean[arr.length];
        Deque<Integer> q = new ArrayDeque<>(List.of(start)); seen[start] = true;
        while (!q.isEmpty()) {
            int i = q.poll();
            if (arr[i] == 0) return true;
            for (int j : new int[]{i + arr[i], i - arr[i]}) if (j >= 0 && j < arr.length && !seen[j]) { seen[j] = true; q.add(j); }
        }
        return false;
    }

    static boolean canReach(int[] arr, int start) {
        if (start < 0 || start >= arr.length || arr[start] < 0) return false;   // out of bounds or visited
        if (arr[start] == 0) return true;
        arr[start] = -arr[start];                                    // mark
        int step = -arr[start];
        return canReach(arr, start + step) || canReach(arr, start - step);
    }

    public static void main(String[] args) {
        check("example 1", true, canReach(new int[]{4, 2, 3, 0, 3, 1, 2}, 5));
        check("example 2", true, canReach(new int[]{4, 2, 3, 0, 3, 1, 2}, 0));
        check("example 3", false, canReach(new int[]{3, 0, 2, 1, 2}, 2));
        Random r = new Random(248);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(15), 0, 6);
            int s = r.nextInt(a.length);
            same("random", viaBFS(a, s), canReach(a.clone(), s));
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
