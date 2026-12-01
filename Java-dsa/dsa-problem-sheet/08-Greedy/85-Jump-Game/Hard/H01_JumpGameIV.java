/*
 * ============================================================================
 *  HARD 01 : JUMP GAME IV                                     LeetCode #1345
 *  https://leetcode.com/problems/jump-game-iv/
 *  Stage 8 · Pattern 85 · Jump Game
 *  Run:  java H01_JumpGameIV.java
 * ============================================================================
 *
 *  PROBLEM
 *    From i you can go to i - 1, i + 1, or ANY j with arr[j] == arr[i]. Minimum steps from index 0 to
 *    the last index. n up to 5·10^4.
 *      [100,-23,-23,404,100,23,23,23,3,404] -> 3       [7] -> 0      [7,6,9,6,9,6,9,7] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Unweighted graph -> BFS. Build value -> list of indices. The trap: a value repeated k times creates
 *    k² edges; scanning the whole list from every one of its indices is O(n²).
 *    Fix: the first time ANY index of value v is dequeued, enqueue all indices of v and then CLEAR the
 *    list — later visits of the same value would find nothing new anyway.
 *
 *  APPROACH 1 · BFS SCANNING EQUAL-VALUE LISTS EVERY TIME   Time O(n^2) worst
 *  APPROACH 2 · BFS + CLEAR EACH VALUE'S LIST ONCE (best)   Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "BFS where neighbours are i ± 1 and every index with the same value. After using a value's group once,
 *     I delete it from the map, because all those indices are already queued at the best distance. That
 *     keeps total work linear."
 *
 *  EDGE CASES   n = 1 -> 0; all equal values -> 1.
 * ============================================================================
 */

import java.util.*;

public class H01_JumpGameIV {

    static int naive(int[] arr) {
        int n = arr.length; Map<Integer, List<Integer>> g = new HashMap<>();
        for (int i = 0; i < n; i++) g.computeIfAbsent(arr[i], x -> new ArrayList<>()).add(i);
        int[] d = new int[n]; Arrays.fill(d, -1); d[0] = 0; Deque<Integer> q = new ArrayDeque<>(List.of(0));
        while (!q.isEmpty()) {
            int i = q.poll();
            List<Integer> nb = new ArrayList<>(g.get(arr[i])); nb.add(i - 1); nb.add(i + 1);
            for (int j : nb) if (j >= 0 && j < n && d[j] < 0) { d[j] = d[i] + 1; q.add(j); }
        }
        return d[n - 1];
    }

    static int minJumps(int[] arr) {
        int n = arr.length;
        Map<Integer, List<Integer>> same = new HashMap<>();
        for (int i = 0; i < n; i++) same.computeIfAbsent(arr[i], x -> new ArrayList<>()).add(i);
        boolean[] seen = new boolean[n]; seen[0] = true;
        Deque<Integer> q = new ArrayDeque<>(List.of(0));
        for (int steps = 0; !q.isEmpty(); steps++)
            for (int k = q.size(); k > 0; k--) {
                int i = q.poll();
                if (i == n - 1) return steps;
                List<Integer> group = same.remove(arr[i]);                    // use the group once
                if (group == null) group = new ArrayList<>();
                group.add(i - 1); group.add(i + 1);
                for (int j : group) if (j >= 0 && j < n && !seen[j]) { seen[j] = true; q.add(j); }
            }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 3, minJumps(new int[]{100, -23, -23, 404, 100, 23, 23, 23, 3, 404}));
        check("example 2", 0, minJumps(new int[]{7}));
        check("example 3", 1, minJumps(new int[]{7, 6, 9, 6, 9, 6, 9, 7}));
        Random r = new Random(385);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(20), 0, 4); same("random", naive(a), minJumps(a)); }
        int[] big = new int[50000]; Arrays.fill(big, 7); big[49999] = 8;
        check("50000 equal values (fast)", 2, minJumps(big));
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
