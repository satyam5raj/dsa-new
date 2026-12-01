/*
 * ============================================================================
 *  HARD 02 : PALINDROME PAIRS                                 LeetCode #336
 *  https://leetcode.com/problems/palindrome-pairs/
 *  Stage 5 · Pattern 51 · Trie
 *  Run:  java H02_PalindromePairs.java
 * ============================================================================
 *
 *  PROBLEM
 *    Unique words. Return all pairs (i, j), i != j, such that words[i] + words[j] is a
 *    palindrome. n up to 5000, word length up to 300.
 *      ["abcd","dcba","lls","s","sssll"] -> [[0,1],[1,0],[3,2],[2,4]]
 *      ["a",""] -> [[0,1],[1,0]]
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: check all n^2 concatenations, O(L) each -> 25M · 600: too slow.
 *
 *    Split each word w at every position k into prefix | suffix:
 *      - if prefix is a palindrome, and reverse(suffix) is another word u, then
 *            u + w = rev(suffix) + prefix + suffix  is a palindrome  -> pair (u, w)
 *      - if suffix is a palindrome, and reverse(prefix) is another word u, then
 *            w + u = prefix + suffix + rev(prefix)  is a palindrome  -> pair (w, u)
 *    With a HashMap word -> index, each word costs O(L^2) (L splits, O(L) checks).
 *
 *        w = "lls": split "ll" | "s": prefix "ll" palindrome, rev("s") = "s" is a word
 *               -> "s" + "lls" = "slls" ✓ (pair [3,2])
 *
 *    Duplicates: the empty prefix/suffix split appears in both rules; skip one side
 *    (k == 0 only in the first rule, k == L only in the second) to avoid double counting.
 *
 *    A trie of REVERSED words gives the same complexity and is the "trie" angle: walk w
 *    through the reversed-word trie; at each node that ends a word, check the remainder
 *    of w is a palindrome; at the end of w, every word below with a palindromic remainder
 *    also pairs. The hash-map version is simpler to write and equally fast.
 *
 *  APPROACH 1 · ALL PAIRS                                Time O(n^2 · L)
 *  APPROACH 2 · SPLIT POINTS + HASHMAP OF WORDS (best)   Time O(n · L^2)  Space O(n · L)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Instead of pairing w with every other word, w can only pair with words equal to the
 *    reverse of one of its L+1 prefixes/suffixes — a direct lookup.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Concatenate every ordered pair and test."
 *    Split: "For each word and each cut, if the left part is a palindrome then the reversed right part
 *            must be a word placed in front; if the right part is a palindrome, the reversed left
 *            part must be a word placed after. Look them up in a hashmap and skip the duplicate
 *            empty-cut case."
 *
 *  EDGE CASES   empty string pairs with every palindrome (both orders); a word that is its own reverse.
 * ============================================================================
 */

import java.util.*;

public class H02_PalindromePairs {

    static boolean isPal(String s, int i, int j) { while (i < j) if (s.charAt(i++) != s.charAt(j--)) return false; return true; }
    static boolean isPal(String s) { return isPal(s, 0, s.length() - 1); }

    static List<List<Integer>> brute(String[] words) {
        List<List<Integer>> res = new ArrayList<>();
        for (int i = 0; i < words.length; i++)
            for (int j = 0; j < words.length; j++)
                if (i != j && isPal(words[i] + words[j])) res.add(List.of(i, j));
        return canon(res);
    }

    static List<List<Integer>> palindromePairs(String[] words) {
        Map<String, Integer> idx = new HashMap<>();
        for (int i = 0; i < words.length; i++) idx.put(new StringBuilder(words[i]).reverse().toString(), i);   // reversed word -> index
        List<List<Integer>> res = new ArrayList<>();
        for (int i = 0; i < words.length; i++) {
            String w = words[i];
            int L = w.length();
            for (int k = 0; k <= L; k++) {
                // w = w[0..k) + w[k..L)
                if (isPal(w, k, L - 1)) {                               // suffix palindrome -> need reverse(prefix) after w
                    Integer j = idx.get(w.substring(0, k));
                    if (j != null && j != i) res.add(List.of(i, j));
                }
                if (k > 0 && isPal(w, 0, k - 1)) {                      // prefix palindrome -> need reverse(suffix) before w
                    Integer j = idx.get(w.substring(k));
                    if (j != null && j != i) res.add(List.of(j, i));
                }
            }
        }
        return canon(res);
    }

    static List<List<Integer>> canon(List<List<Integer>> x) { List<List<Integer>> c = new ArrayList<>(new LinkedHashSet<>(x)); c.sort(Comparator.comparing((List<Integer> a) -> a.get(0)).thenComparing(a -> a.get(1))); return c; }

    public static void main(String[] args) {
        check("example 1", canon(List.of(List.of(0, 1), List.of(1, 0), List.of(3, 2), List.of(2, 4))), palindromePairs(new String[]{"abcd", "dcba", "lls", "s", "sssll"}));
        check("example 2", canon(List.of(List.of(0, 1), List.of(1, 0))), palindromePairs(new String[]{"bat", "tab", "cat"}));
        check("example 3", canon(List.of(List.of(0, 1), List.of(1, 0))), palindromePairs(new String[]{"a", ""}));
        Random r = new Random(128);
        for (int t = 0; t < 400; t++) {
            Set<String> s = new LinkedHashSet<>();
            int n = 1 + r.nextInt(10);
            while (s.size() < n) s.add(randString(r, r.nextInt(5), "ab"));
            String[] w = s.toArray(new String[0]);
            List<List<Integer>> want = brute(w), got = palindromePairs(w);
            same("random", want, got);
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
