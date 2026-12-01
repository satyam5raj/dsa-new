/*
 * ============================================================================
 *  HARD 01 : ALIEN DICTIONARY                                 LeetCode #269 (premium)
 *  https://leetcode.com/problems/alien-dictionary/
 *  Stage 7 · Pattern 71 · Topological Sort
 *  Run:  java H01_AlienDictionary.java
 * ============================================================================
 *
 *  PROBLEM
 *    Words sorted lexicographically by an unknown alphabet order (lowercase letters). Return ANY
 *    letter order consistent with the list (containing exactly the letters used), or "" if invalid.
 *      ["wrt","wrf","er","ett","rftt"] -> "wertf"
 *      ["z","x","z"] -> ""        ["abc","ab"] -> "" (a longer word before its own prefix)
 *
 *  HOW TO THINK ABOUT IT
 *    Only ADJACENT word pairs give information: the first position where they differ says
 *    w1[j] < w2[j] -> edge w1[j] -> w2[j]. If w2 is a strict prefix of w1 -> invalid.
 *    Then topologically sort all letters that appear; a cycle -> "".
 *    Why adjacent pairs suffice: the order relation is transitive along the sorted list.
 *
 *  APPROACH 1 · TRY PERMUTATIONS OF THE LETTERS (tiny)    Time O(k! · total length)
 *  APPROACH 2 · EDGES FROM ADJACENT WORDS + KAHN (best)   Time O(total length + 26^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try orders of the letters and check the list is sorted under each."
 *    Kahn:  "Compare each pair of neighbouring words; the first differing letters give one ordering
 *            edge. Detect the prefix case. Kahn's algorithm over the letters gives the order or finds
 *            a cycle."
 *
 *  EDGE CASES   single word (any order of its letters); duplicate edges (count once).
 * ============================================================================
 */

import java.util.*;

public class H01_AlienDictionary {

    static boolean sortedUnder(String[] words, int[] rank) {
        for (int i = 0; i + 1 < words.length; i++) {
            String a = words[i], b = words[i + 1]; int j = 0;
            while (j < a.length() && j < b.length() && a.charAt(j) == b.charAt(j)) j++;
            if (j == a.length()) continue;                            // a is a prefix of b (or equal)
            if (j == b.length()) return false;                        // b is a strict prefix of a
            if (rank[a.charAt(j) - 'a'] > rank[b.charAt(j) - 'a']) return false;
        }
        return true;
    }
    static boolean bruteExists(String[] words) {
        TreeSet<Character> letters = new TreeSet<>(); for (String w : words) for (char c : w.toCharArray()) letters.add(c);
        List<Character> l = new ArrayList<>(letters);
        return perm(l, 0, words);
    }
    private static boolean perm(List<Character> l, int i, String[] words) {
        if (i == l.size()) { int[] rank = new int[26]; for (int k = 0; k < l.size(); k++) rank[l.get(k) - 'a'] = k; return sortedUnder(words, rank); }
        for (int j = i; j < l.size(); j++) { Collections.swap(l, i, j); boolean ok = perm(l, i + 1, words); Collections.swap(l, i, j); if (ok) return true; }
        return false;
    }

    static String alienOrder(String[] words) {
        boolean[] present = new boolean[26];
        for (String w : words) for (char c : w.toCharArray()) present[c - 'a'] = true;
        boolean[][] edge = new boolean[26][26];
        int[] in = new int[26];
        for (int i = 0; i + 1 < words.length; i++) {
            String a = words[i], b = words[i + 1];
            int j = 0;
            while (j < a.length() && j < b.length() && a.charAt(j) == b.charAt(j)) j++;
            if (j == a.length()) continue;
            if (j == b.length()) return "";                           // invalid prefix order
            int u = a.charAt(j) - 'a', v = b.charAt(j) - 'a';
            if (!edge[u][v]) { edge[u][v] = true; in[v]++; }
        }
        Deque<Integer> q = new ArrayDeque<>();
        int letters = 0;
        for (int c = 0; c < 26; c++) if (present[c]) { letters++; if (in[c] == 0) q.add(c); }
        StringBuilder sb = new StringBuilder();
        while (!q.isEmpty()) {
            int u = q.poll(); sb.append((char) ('a' + u));
            for (int v = 0; v < 26; v++) if (edge[u][v] && --in[v] == 0) q.add(v);
        }
        return sb.length() == letters ? sb.toString() : "";
    }

    static boolean validOrder(String[] words, String order) {
        Set<Character> letters = new HashSet<>(); for (String w : words) for (char c : w.toCharArray()) letters.add(c);
        if (order.length() != letters.size()) return false;
        int[] rank = new int[26]; for (int k = 0; k < order.length(); k++) { if (!letters.contains(order.charAt(k))) return false; rank[order.charAt(k) - 'a'] = k; }
        return sortedUnder(words, rank);
    }

    public static void main(String[] args) {
        check("example 1", "wertf", alienOrder(new String[]{"wrt", "wrf", "er", "ett", "rftt"}));
        check("example 2", "zx", alienOrder(new String[]{"z", "x"}));
        check("example 3", "", alienOrder(new String[]{"z", "x", "z"}));
        check("prefix invalid", "", alienOrder(new String[]{"abc", "ab"}));
        Random r = new Random(296);
        for (int t = 0; t < 300; t++) {
            String[] w = new String[1 + r.nextInt(5)];
            for (int i = 0; i < w.length; i++) w[i] = randString(r, 1 + r.nextInt(3), "abcd");
            if (r.nextBoolean()) Arrays.sort(w);                          // often consistent (normal alphabet)
            boolean want = bruteExists(w);
            String got = alienOrder(w);
            same("exists", want, !got.isEmpty());
            if (want) same("valid", true, validOrder(w, got));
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
