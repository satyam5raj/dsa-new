/*
 * ============================================================================
 *  MEDIUM 01 : IMPLEMENT TRIE (PREFIX TREE)                   LeetCode #208
 *  https://leetcode.com/problems/implement-trie-prefix-tree/
 *  Stage 5 · Pattern 51 · Trie
 *  Run:  java M01_ImplementTrie.java
 * ============================================================================
 *
 *  PROBLEM
 *    insert(word), search(word) (exact), startsWith(prefix). Lowercase letters.
 *      insert "apple"; search "apple" -> true; search "app" -> false;
 *      startsWith "app" -> true; insert "app"; search "app" -> true
 *
 *  HOW TO THINK ABOUT IT
 *    Each node: 26 child pointers + an `end` flag. Walk character by character.
 *      search     -> walk; must exist AND end at a node with end = true
 *      startsWith -> walk; just must exist
 *
 *        root -a-> . -p-> . -p-> .(end after "app") -l-> . -e-> .(end)
 *
 *  APPROACH 1 · LIST OF WORDS, SCAN ON EVERY QUERY       insert O(1), query O(N · L)
 *  APPROACH 2 · HASHMAP-CHILDREN TRIE                    O(L) per op, flexible alphabet
 *  APPROACH 3 · ARRAY-CHILDREN TRIE (best for a-z)       O(L) per op, fastest constant
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Query cost no longer depends on how many words are stored; common prefixes are
 *    stored once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List:  "Store words; search compares with each; startsWith checks each word's prefix."
 *    Trie:  "A node per prefix. insert creates missing children and marks the last node as a word
 *            end. search walks and checks the end flag; startsWith only needs the walk to succeed.
 *            Array of 26 when the alphabet is fixed, HashMap otherwise."
 *
 *  EDGE CASES   word is a prefix of another; repeated inserts.
 * ============================================================================
 */

import java.util.*;

public class M01_ImplementTrie {

    static class ListTrie {
        final List<String> words = new ArrayList<>();
        void insert(String w) { words.add(w); }
        boolean search(String w) { return words.contains(w); }
        boolean startsWith(String p) { for (String w : words) if (w.startsWith(p)) return true; return false; }
    }

    static class MapTrie {
        static class Node { Map<Character, Node> next = new HashMap<>(); boolean end; }
        final Node root = new Node();
        void insert(String w) { Node n = root; for (char c : w.toCharArray()) n = n.next.computeIfAbsent(c, k -> new Node()); n.end = true; }
        Node walk(String s) { Node n = root; for (char c : s.toCharArray()) { n = n.next.get(c); if (n == null) return null; } return n; }
        boolean search(String w) { Node n = walk(w); return n != null && n.end; }
        boolean startsWith(String p) { return walk(p) != null; }
    }

    static class Trie {
        static class Node { Node[] next = new Node[26]; boolean end; }
        private final Node root = new Node();
        void insert(String word) {
            Node n = root;
            for (int i = 0; i < word.length(); i++) {
                int c = word.charAt(i) - 'a';
                if (n.next[c] == null) n.next[c] = new Node();
                n = n.next[c];
            }
            n.end = true;
        }
        private Node walk(String s) {
            Node n = root;
            for (int i = 0; i < s.length() && n != null; i++) n = n.next[s.charAt(i) - 'a'];
            return n;
        }
        boolean search(String word) { Node n = walk(word); return n != null && n.end; }
        boolean startsWith(String prefix) { return walk(prefix) != null; }
    }

    public static void main(String[] args) {
        Trie t = new Trie();
        List<Object> got = new ArrayList<>();
        t.insert("apple"); got.add(t.search("apple")); got.add(t.search("app")); got.add(t.startsWith("app"));
        t.insert("app"); got.add(t.search("app"));
        check("example", List.of(true, false, true, true), got);
        Random r = new Random(122);
        for (int round = 0; round < 50; round++) {
            ListTrie a = new ListTrie(); MapTrie b = new MapTrie(); Trie c = new Trie();
            for (int op = 0; op < 60; op++) {
                String s = randString(r, 1 + r.nextInt(4), "abc");
                switch (r.nextInt(3)) {
                    case 0 -> { a.insert(s); b.insert(s); c.insert(s); }
                    case 1 -> { boolean w = a.search(s); same("search map", w, b.search(s)); same("search arr", w, c.search(s)); }
                    default -> { boolean w = a.startsWith(s); same("prefix map", w, b.startsWith(s)); same("prefix arr", w, c.startsWith(s)); }
                }
            }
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
