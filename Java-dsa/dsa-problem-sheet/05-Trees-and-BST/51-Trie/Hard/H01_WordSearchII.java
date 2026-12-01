/*
 * ============================================================================
 *  HARD 01 : WORD SEARCH II  (revisited as a trie problem)    LeetCode #212
 *  https://leetcode.com/problems/word-search-ii/
 *  Stage 5 · Pattern 51 · Trie
 *  Run:  java H01_WordSearchII.java
 *  Full write-up (brute per word vs trie + pruning):
 *    04-Recursion-and-Backtracking/38-Backtracking-with-Constraints/Hard/H03_WordSearchII.java
 * ============================================================================
 *
 *  WHY IT'S A TRIE PROBLEM
 *    The grid DFS must answer, at every step, "is the current path a prefix of ANY
 *    word?" — that is exactly what a trie node answers in O(1). Walking the trie in
 *    parallel with the grid shares all common prefixes between words.
 *    This version also shows the "remove leaf after finding" pruning by physically
 *    deleting exhausted trie children (instead of a counter).
 *
 *  APPROACH 1 · TRIE + DFS (no pruning)                  Time O(R·C·3^L)
 *  APPROACH 2 · TRIE + DFS + DELETE EXHAUSTED NODES      same bound, much faster in practice
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "All words go in a trie. From each cell I DFS while the path is a trie path; on reaching a
 *     node holding a word I record it and clear it. If a child becomes empty after the search, I
 *     unlink it so future searches skip that dead branch."
 * ============================================================================
 */

import java.util.*;

public class H01_WordSearchII {

    static final int[] DR = {1, -1, 0, 0}, DC = {0, 0, 1, -1};
    static class Node { Node[] next = new Node[26]; String word; int kids; }

    static Node build(String[] words) {
        Node root = new Node();
        for (String w : words) {
            Node n = root;
            for (char c : w.toCharArray()) { if (n.next[c - 'a'] == null) { n.next[c - 'a'] = new Node(); n.kids++; } n = n.next[c - 'a']; }
            n.word = w;
        }
        return root;
    }

    static List<String> noPrune(char[][] b, String[] words) {
        Node root = build(words);
        Set<String> res = new TreeSet<>();
        for (int r = 0; r < b.length; r++) for (int c = 0; c < b[0].length; c++) plain(b, r, c, root, res);
        return new ArrayList<>(res);
    }
    private static void plain(char[][] b, int r, int c, Node parent, Set<String> res) {
        if (r < 0 || r >= b.length || c < 0 || c >= b[0].length || b[r][c] == '#') return;
        Node n = parent.next[b[r][c] - 'a'];
        if (n == null) return;
        if (n.word != null) res.add(n.word);
        char s = b[r][c]; b[r][c] = '#';
        for (int d = 0; d < 4; d++) plain(b, r + DR[d], c + DC[d], n, res);
        b[r][c] = s;
    }

    static List<String> findWords(char[][] board, String[] words) {
        Node root = build(words);
        List<String> res = new ArrayList<>();
        for (int r = 0; r < board.length; r++) for (int c = 0; c < board[0].length; c++) dfs(board, r, c, root, res);
        Collections.sort(res);
        return res;
    }
    private static void dfs(char[][] b, int r, int c, Node parent, List<String> res) {
        if (r < 0 || r >= b.length || c < 0 || c >= b[0].length || b[r][c] == '#') return;
        int idx = b[r][c] - 'a';
        Node n = parent.next[idx];
        if (n == null) return;
        if (n.word != null) { res.add(n.word); n.word = null; }
        char s = b[r][c]; b[r][c] = '#';
        for (int d = 0; d < 4; d++) dfs(b, r + DR[d], c + DC[d], n, res);
        b[r][c] = s;
        if (n.kids == 0 && n.word == null) { parent.next[idx] = null; parent.kids--; }   // prune dead branch
    }

    static char[][] grid(String... rows) { char[][] g = new char[rows.length][]; for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray(); return g; }

    public static void main(String[] args) {
        check("example 1", List.of("eat", "oath"), findWords(grid("oaan", "etae", "ihkr", "iflv"), new String[]{"oath", "pea", "eat", "rain"}));
        check("example 2", List.of(), findWords(grid("ab", "cd"), new String[]{"abcb"}));
        Random r = new Random(127);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(4), C = 1 + r.nextInt(4);
            String[] rows = new String[R];
            for (int i = 0; i < R; i++) rows[i] = randString(r, C, "abc");
            Set<String> uniq = new TreeSet<>();
            for (int i = 0; i < 1 + r.nextInt(8); i++) uniq.add(randString(r, 1 + r.nextInt(5), "abc"));
            String[] w = uniq.toArray(new String[0]);
            same("random", noPrune(grid(rows), w), findWords(grid(rows), w));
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
