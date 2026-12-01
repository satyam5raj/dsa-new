/*
 * ============================================================================
 *  MEDIUM 03 : SEARCH SUGGESTIONS SYSTEM                      LeetCode #1268
 *  https://leetcode.com/problems/search-suggestions-system/
 *  Stage 5 · Pattern 51 · Trie
 *  Run:  java M03_SearchSuggestions.java
 * ============================================================================
 *
 *  PROBLEM
 *    After each typed character of searchWord, return up to 3 products (lexicographically
 *    smallest) that start with the typed prefix.
 *      products ["mobile","mouse","moneypot","monitor","mousepad"], searchWord "mouse"
 *      -> [[mobile,moneypot,monitor],[mobile,moneypot,monitor],[mouse,mousepad],[mouse,mousepad],[mouse,mousepad]]
 *
 *  HOW TO THINK ABOUT IT
 *    Sorting makes "the 3 smallest with this prefix" = the 3 CONSECUTIVE products
 *    starting at the first product >= prefix (binary search / lower bound), if they
 *    actually start with the prefix.
 *
 *    Trie: store at each node the (up to) 3 smallest words passing through it — insert
 *    products in sorted order and append while the node's list has < 3. Each typed
 *    character moves one node; the answer is that node's list.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. For each prefix, filter all products and sort -> O(L · N · log N).
 *    2. Sort once + lower-bound binary search per prefix -> O(N log N + L log N).
 *    3. Trie with top-3 lists per node -> O(total chars) build, O(L) query.
 *
 *  APPROACH 1 · FILTER + SORT PER PREFIX                 Time O(L · N log N)
 *  APPROACH 2 · SORT + BINARY SEARCH (best simple)       Time O(N log N + L · log N)
 *  APPROACH 3 · TRIE WITH TOP-3 AT EACH NODE             Build O(Σ chars), query O(L)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Filter: "For every prefix, collect matching products, sort, take three."
 *    BS:     "Sort products; the matches for a prefix are a contiguous block starting at its lower
 *             bound. Check up to three entries from there."
 *    Trie:   "Insert sorted products; each node keeps the first three words that pass through it,
 *             which are the three smallest. Typing walks one node per character."
 *
 *  EDGE CASES   prefix with no matches -> [] for it and all later ones (products are unique).
 * ============================================================================
 */

import java.util.*;

public class M03_SearchSuggestions {

    static List<List<String>> filter(String[] products, String word) {
        List<List<String>> res = new ArrayList<>();
        for (int k = 1; k <= word.length(); k++) {
            String p = word.substring(0, k);
            List<String> m = new ArrayList<>();
            for (String s : products) if (s.startsWith(p)) m.add(s);
            Collections.sort(m);
            res.add(new ArrayList<>(m.subList(0, Math.min(3, m.size()))));
        }
        return res;
    }

    static List<List<String>> suggestedProducts(String[] products, String searchWord) {
        String[] a = products.clone(); Arrays.sort(a);
        List<List<String>> res = new ArrayList<>();
        for (int k = 1; k <= searchWord.length(); k++) {
            String p = searchWord.substring(0, k);
            int lo = 0, hi = a.length;
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (a[mid].compareTo(p) < 0) lo = mid + 1; else hi = mid; }
            List<String> m = new ArrayList<>();
            for (int i = lo; i < Math.min(lo + 3, a.length) && a[i].startsWith(p); i++) m.add(a[i]);
            res.add(m);
        }
        return res;
    }

    static class Node { Node[] next = new Node[26]; List<String> top = new ArrayList<>(); }
    static List<List<String>> viaTrie(String[] products, String searchWord) {
        String[] a = products.clone(); Arrays.sort(a);
        Node root = new Node();
        for (String s : a) {
            Node n = root;
            for (char c : s.toCharArray()) {
                if (n.next[c - 'a'] == null) n.next[c - 'a'] = new Node();
                n = n.next[c - 'a'];
                if (n.top.size() < 3) n.top.add(s);                      // sorted insertion: first 3 are smallest
            }
        }
        List<List<String>> res = new ArrayList<>();
        Node n = root;
        for (char c : searchWord.toCharArray()) {
            n = n == null ? null : n.next[c - 'a'];
            res.add(n == null ? new ArrayList<>() : new ArrayList<>(n.top));
        }
        return res;
    }

    public static void main(String[] args) {
        String[] p = {"mobile", "mouse", "moneypot", "monitor", "mousepad"};
        List<List<String>> want = List.of(List.of("mobile", "moneypot", "monitor"), List.of("mobile", "moneypot", "monitor"),
                List.of("mouse", "mousepad"), List.of("mouse", "mousepad"), List.of("mouse", "mousepad"));
        check("example 1", want, suggestedProducts(p, "mouse"));
        check("example 1 trie", want, viaTrie(p, "mouse"));
        check("example 2", List.of(List.of("havana"), List.of("havana"), List.of("havana"), List.of("havana"), List.of("havana"), List.of("havana")),
              suggestedProducts(new String[]{"havana"}, "havana"));
        Random r = new Random(124);
        for (int t = 0; t < 300; t++) {
            Set<String> uniq = new LinkedHashSet<>();                 // LC: products are unique
            for (int i = 0; i < 1 + r.nextInt(12); i++) uniq.add(randString(r, 1 + r.nextInt(4), "abc"));
            String[] prods = uniq.toArray(new String[0]);
            String w = randString(r, 1 + r.nextInt(4), "abc");
            List<List<String>> ref = filter(prods, w);
            same("binary search", ref, suggestedProducts(prods, w));
            same("trie", ref, viaTrie(prods, w));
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
