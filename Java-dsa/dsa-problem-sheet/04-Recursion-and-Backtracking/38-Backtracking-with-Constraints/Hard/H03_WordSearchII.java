/*
 * ============================================================================
 *  HARD 03 : WORD SEARCH II                                   LeetCode #212
 *  https://leetcode.com/problems/word-search-ii/
 *  Stage 4 · Pattern 38 · Backtracking with Constraints
 *  Run:  java H03_WordSearchII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return every word from `words` that can be traced in the board (adjacent cells,
 *    no cell reused within a word). Up to 3·10^4 words, board up to 12x12.
 *
 *  HOW TO THINK ABOUT IT
 *    Running Word Search (LC 79) once per word repeats the same DFS prefixes again and
 *    again ("oath", "oat", "oak" all start with "oa"). Put all words in a TRIE and run
 *    ONE DFS from each cell, walking the trie alongside: a path is only extended while
 *    it's a prefix of some word.
 *
 *      trie:  o ─ a ─ t ─ h*         DFS from 'o': o → a (prefix ok) → t (ok) → h: word "oath" ✓
 *                  └─ k*             a neighbour that isn't a child in the trie is skipped
 *
 *    Pruning: store the word at its end node, clear it once found (no duplicates), and
 *    delete trie leaves that have no words left so later searches skip dead branches.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: LC 79 for each word -> O(W · R·C·3^L).
 *    2. Trie + one DFS per cell -> shared prefixes searched once.
 *    3. Prune found words and empty trie branches.
 *
 *  APPROACH 1 · BRUTE FORCE — Word Search per word         Time O(W · R·C·3^L)
 *  APPROACH 2 · TRIE + BACKTRACKING + PRUNING (best)       Time O(R·C·3^L) shared  Space O(total letters)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The work depends on the board and the trie's branching, not on the number of
 *    words; paths that aren't any word's prefix die immediately.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Search each word independently with the single-word DFS."
 *    Trie:  "Insert all words into a trie. DFS from every cell, moving to the trie child for the
 *            current letter; if there's no child, stop. When a node marks a word, record it and
 *            unmark it. Mark cells in place while on the path. Removing exhausted trie nodes
 *            prunes later searches."
 *
 *  EDGE CASES   duplicate words in the input; words sharing prefixes; a word longer than the board.
 * ============================================================================
 */

import java.util.*;

public class H03_WordSearchII {

    static final int[] DR = {1, -1, 0, 0}, DC = {0, 0, 1, -1};

    // APPROACH 1: LC 79 per word
    static List<String> findWordsBrute(char[][] b, String[] words) {
        Set<String> res = new TreeSet<>();
        for (String w : words)
            outer:
            for (int r = 0; r < b.length; r++)
                for (int c = 0; c < b[0].length; c++)
                    if (single(b, w, 0, r, c)) { res.add(w); break outer; }
        return new ArrayList<>(res);
    }
    private static boolean single(char[][] b, String w, int i, int r, int c) {
        if (i == w.length()) return true;
        if (r < 0 || r >= b.length || c < 0 || c >= b[0].length || b[r][c] != w.charAt(i)) return false;
        char s = b[r][c]; b[r][c] = '#';
        boolean f = false;
        for (int d = 0; d < 4 && !f; d++) f = single(b, w, i + 1, r + DR[d], c + DC[d]);
        b[r][c] = s;
        return f;
    }

    // APPROACH 2: trie + one DFS
    static class Node { Node[] next = new Node[26]; String word; int count; }   // count = words still below

    static List<String> findWords(char[][] board, String[] words) {
        Node root = new Node();
        for (String w : words) {
            Node n = root;
            n.count++;
            for (char ch : w.toCharArray()) { if (n.next[ch - 'a'] == null) n.next[ch - 'a'] = new Node(); n = n.next[ch - 'a']; n.count++; }
            n.word = w;
        }
        List<String> res = new ArrayList<>();
        for (int r = 0; r < board.length; r++)
            for (int c = 0; c < board[0].length; c++) dfs(board, r, c, root, res);
        Collections.sort(res);
        return res;
    }
    private static int dfs(char[][] b, int r, int c, Node parent, List<String> res) {
        if (r < 0 || r >= b.length || c < 0 || c >= b[0].length || b[r][c] == '#') return 0;
        Node node = parent.next[b[r][c] - 'a'];
        if (node == null || node.count == 0) return 0;               // not a live prefix: prune
        int found = 0;
        if (node.word != null) { res.add(node.word); node.word = null; found++; }   // record once
        char saved = b[r][c];
        b[r][c] = '#';
        for (int d = 0; d < 4; d++) found += dfs(b, r + DR[d], c + DC[d], node, res);
        b[r][c] = saved;
        node.count -= found;                                         // words found below are gone
        return found;
    }

    static char[][] grid(String... rows) { char[][] g = new char[rows.length][]; for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray(); return g; }

    public static void main(String[] args) {
        check("example 1", List.of("eat", "oath"), findWords(grid("oaan", "etae", "ihkr", "iflv"), new String[]{"oath", "pea", "eat", "rain"}));
        check("example 2", List.of(), findWords(grid("ab", "cd"), new String[]{"abcb"}));
        check("duplicates in words", List.of("a"), findWords(grid("a"), new String[]{"a", "a"}));
        Random r = new Random(7);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(4), C = 1 + r.nextInt(4);
            String[] rows = new String[R];
            for (int i = 0; i < R; i++) rows[i] = randString(r, C, "abc");
            String[] words = new String[1 + r.nextInt(8)];
            for (int i = 0; i < words.length; i++) words[i] = randString(r, 1 + r.nextInt(5), "abc");
            Set<String> uniq = new TreeSet<>(Arrays.asList(words));
            String[] w = uniq.toArray(new String[0]);
            same(Arrays.toString(rows) + " " + uniq, findWordsBrute(grid(rows), w), findWords(grid(rows), w));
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
