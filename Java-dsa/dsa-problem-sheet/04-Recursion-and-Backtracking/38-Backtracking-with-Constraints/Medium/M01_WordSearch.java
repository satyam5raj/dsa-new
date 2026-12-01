/*
 * ============================================================================
 *  MEDIUM 01 : WORD SEARCH                                    LeetCode #79
 *  https://leetcode.com/problems/word-search/
 *  Stage 4 · Pattern 38 · Backtracking with Constraints
 *  Run:  java M01_WordSearch.java
 * ============================================================================
 *
 *  PROBLEM
 *    Does the word exist in the grid as a path of horizontally/vertically adjacent
 *    cells, each cell used at most once?
 *      A B C E
 *      S F C S       "ABCCED" -> true    "SEE" -> true    "ABCB" -> false
 *      A D E E
 *
 *  HOW TO THINK ABOUT IT
 *    From every cell matching word[0], DFS: at step i, the current cell must equal
 *    word[i]; mark it used, try the 4 neighbours for word[i+1], then unmark.
 *    Constraints: inside the grid, letter matches, cell not already on the path.
 *
 *      A→B→C→C→E→D:  (0,0)→(0,1)→(0,2)→(1,2)→(2,2)→(2,1) ✓
 *
 *    Speed-ups:
 *      - mark in place (board[r][c] = '#') instead of a visited set,
 *      - if the board doesn't contain enough of some letter, return false at once,
 *      - if the LAST letter of the word is rarer than the first, search the reversed
 *        word (fewer starting points).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. DFS with a HashSet of visited coordinates.
 *    2. In-place marking + early returns + frequency pruning.
 *    Complexity O(R·C·3^L) (after the first step, at most 3 directions are new).
 *
 *  APPROACH 1 · DFS WITH A VISITED SET                    Time O(R·C·3^L)  Space O(L) + set overhead
 *  APPROACH 2 · IN-PLACE MARKING + PRUNING (best)         Time O(R·C·3^L) worst, much less typically
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Hashing coordinates costs more than one char write; frequency checks reject
 *    impossible words without any search.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:   "From each start, DFS matching the next letter, remembering visited cells in a set
 *            and removing them on the way back."
 *    Best:  "Same DFS, but I temporarily overwrite the cell with '#' to mark it, restoring it
 *            after. Before searching I check letter counts, and I search from the rarer end."
 *
 *  EDGE CASES   word longer than the grid; single cell; repeated letters needing backtracking.
 * ============================================================================
 */

import java.util.*;

public class M01_WordSearch {

    static final int[] DR = {1, -1, 0, 0}, DC = {0, 0, 1, -1};

    static boolean existSet(char[][] b, String w) {
        for (int r = 0; r < b.length; r++)
            for (int c = 0; c < b[0].length; c++)
                if (dfsSet(b, w, 0, r, c, new HashSet<>())) return true;
        return false;
    }
    private static boolean dfsSet(char[][] b, String w, int i, int r, int c, Set<Integer> seen) {
        if (i == w.length()) return true;
        if (r < 0 || r >= b.length || c < 0 || c >= b[0].length) return false;
        int key = r * b[0].length + c;
        if (seen.contains(key) || b[r][c] != w.charAt(i)) return false;
        seen.add(key);
        for (int d = 0; d < 4; d++) if (dfsSet(b, w, i + 1, r + DR[d], c + DC[d], seen)) return true;
        seen.remove(key);
        return false;
    }

    static boolean exist(char[][] board, String word) {
        int[] have = new int[128], need = new int[128];
        for (char[] row : board) for (char ch : row) have[ch]++;
        for (char ch : word.toCharArray()) if (++need[ch] > have[ch]) return false;   // impossible
        if (have[word.charAt(word.length() - 1)] < have[word.charAt(0)])                // start at the rarer end
            word = new StringBuilder(word).reverse().toString();
        for (int r = 0; r < board.length; r++)
            for (int c = 0; c < board[0].length; c++)
                if (dfs(board, word, 0, r, c)) return true;
        return false;
    }
    private static boolean dfs(char[][] b, String w, int i, int r, int c) {
        if (i == w.length()) return true;
        if (r < 0 || r >= b.length || c < 0 || c >= b[0].length || b[r][c] != w.charAt(i)) return false;
        char saved = b[r][c];
        b[r][c] = '#';                                               // mark visited in place
        boolean found = false;
        for (int d = 0; d < 4 && !found; d++) found = dfs(b, w, i + 1, r + DR[d], c + DC[d]);
        b[r][c] = saved;                                             // restore
        return found;
    }

    static char[][] grid(String... rows) { char[][] g = new char[rows.length][]; for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray(); return g; }

    public static void main(String[] args) {
        char[][] b = grid("ABCE", "SFCS", "ADEE");
        check("ABCCED", true, exist(b, "ABCCED"));
        check("SEE", true, exist(b, "SEE"));
        check("ABCB", false, exist(b, "ABCB"));
        check("board unchanged", List.of("ABCE", "SFCS", "ADEE"), List.of(new String(b[0]), new String(b[1]), new String(b[2])));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int R = 1 + r.nextInt(4), C = 1 + r.nextInt(4);
            String[] rows = new String[R];
            for (int i = 0; i < R; i++) rows[i] = randString(r, C, "ABC");
            String w = randString(r, 1 + r.nextInt(6), "ABC");
            same(Arrays.toString(rows) + " " + w, existSet(grid(rows), w), exist(grid(rows), w));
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
