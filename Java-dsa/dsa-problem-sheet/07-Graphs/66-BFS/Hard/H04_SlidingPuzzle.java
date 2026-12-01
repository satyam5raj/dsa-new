/*
 * ============================================================================
 *  HARD 04 : SLIDING PUZZLE                                   LeetCode #773
 *  https://leetcode.com/problems/sliding-puzzle/
 *  Stage 7 · Pattern 66 · BFS
 *  Run:  java H04_SlidingPuzzle.java
 * ============================================================================
 *
 *  PROBLEM
 *    2 x 3 board with tiles 1..5 and an empty square 0. A move swaps 0 with an adjacent tile.
 *    Fewest moves to reach [[1,2,3],[4,5,0]], or -1.
 *      [[1,2,3],[4,0,5]] -> 1      [[1,2,3],[5,4,0]] -> -1      [[4,1,2],[5,0,3]] -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Whole board = one state; encode as a 6-char string "123405". Only 6! = 720 states exist
 *    (and only half are reachable). Moves: swap '0' with its neighbours, precomputed by index:
 *        index layout 0 1 2      neighbours: 0:{1,3} 1:{0,2,4} 2:{1,5}
 *                     3 4 5                  3:{0,4} 4:{1,3,5} 5:{2,4}
 *    BFS from the start until "123450".
 *
 *  APPROACH 1 · ITERATIVE-DEEPENING DFS                  exponential in the answer
 *  APPROACH 2 · BFS OVER BOARD STRINGS (best)            Time O(720 · 3)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    IDDFS: "Try depth 0, 1, 2, … with DFS until the goal appears."
 *    BFS:   "The board is the state; there are at most 720 of them. BFS from the start, swapping the
 *            blank with its neighbours, gives the minimum number of moves; if the goal never appears
 *            it's unsolvable."
 *
 *  EDGE CASES   already solved -> 0; unsolvable parity -> -1.
 * ============================================================================
 */

import java.util.*;

public class H04_SlidingPuzzle {

    static final int[][] NB = {{1, 3}, {0, 2, 4}, {1, 5}, {0, 4}, {1, 3, 5}, {2, 4}};

    static String encode(int[][] b) { StringBuilder sb = new StringBuilder(); for (int[] row : b) for (int x : row) sb.append(x); return sb.toString(); }
    static String swap(String s, int i, int j) { char[] c = s.toCharArray(); char t = c[i]; c[i] = c[j]; c[j] = t; return new String(c); }

    static int iddfs(int[][] board) {
        String s = encode(board);
        for (int depth = 0; depth <= 25; depth++) if (dls(s, s.indexOf('0'), depth, -1)) return depth;
        return -1;
    }
    private static boolean dls(String s, int z, int depth, int prevZero) {
        if (s.equals("123450")) return true;
        if (depth == 0) return false;
        for (int nz : NB[z]) if (nz != prevZero && dls(swap(s, z, nz), nz, depth - 1, z)) return true;   // don't undo the last move
        return false;
    }

    static int slidingPuzzle(int[][] board) {
        String start = encode(board), goal = "123450";
        Set<String> seen = new HashSet<>(List.of(start));
        Deque<String> q = new ArrayDeque<>(List.of(start));
        for (int moves = 0; !q.isEmpty(); moves++)
            for (int k = q.size(); k > 0; k--) {
                String s = q.poll();
                if (s.equals(goal)) return moves;
                int z = s.indexOf('0');
                for (int nz : NB[z]) { String nx = swap(s, z, nz); if (seen.add(nx)) q.add(nx); }
            }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 1, slidingPuzzle(new int[][]{{1, 2, 3}, {4, 0, 5}}));
        check("example 2", -1, slidingPuzzle(new int[][]{{1, 2, 3}, {5, 4, 0}}));
        check("example 3", 5, slidingPuzzle(new int[][]{{4, 1, 2}, {5, 0, 3}}));
        Random r = new Random(260);
        for (int t = 0; t < 40; t++) {
            List<Integer> p = new ArrayList<>(List.of(0, 1, 2, 3, 4, 5));
            Collections.shuffle(p, r);
            int[][] b = {{p.get(0), p.get(1), p.get(2)}, {p.get(3), p.get(4), p.get(5)}};
            int want = slidingPuzzle(b);
            if (want >= 0 && want <= 14) same("iddfs", want, iddfs(b));          // keep IDDFS fast
            else if (want < 0) same("unsolvable stays -1", -1, want);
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
