/*
 * ============================================================================
 *  MIXED 04 : LEXICOGRAPHICALLY SMALLEST EQUIVALENT STRING    LeetCode #1061
 *  https://leetcode.com/problems/lexicographically-smallest-equivalent-string/
 *  Stage 7 · Mixed Test   ->  PATTERN: Union-Find with the smallest letter as root
 *  Run:  java X04_SmallestEquivalentString.java
 * ============================================================================
 *
 *  PROBLEM
 *    s1[i] and s2[i] are equivalent characters (equivalence is reflexive, symmetric, transitive).
 *    Rewrite baseStr replacing each character with the smallest equivalent one.
 *      s1 "parker", s2 "morris", base "parser" -> "makkek"
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Transitive equivalence classes over 26 letters + "smallest member" -> union-find where the root
 *    is always the smaller letter (union by value).
 *
 *  APPROACH 1 · REPEATED RELAXATION OF A 26-LETTER MAP UNTIL STABLE   Time O(26 · L)
 *  APPROACH 2 · DSU WITH MIN ROOT (best)                               Time O((L + B) α(26))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Union each pair of letters, always making the smaller letter the root. Each character of the base
 *     string becomes the root of its set."
 *
 *  EDGE CASES   letters not mentioned stay themselves.
 * ============================================================================
 */

import java.util.*;

public class X04_SmallestEquivalentString {

    static String relax(String s1, String s2, String base) {
        int[] best = new int[26]; for (int i = 0; i < 26; i++) best[i] = i;
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i < s1.length(); i++) {
                int a = s1.charAt(i) - 'a', b = s2.charAt(i) - 'a', m = Math.min(best[a], best[b]);
                if (best[a] != m || best[b] != m) { best[a] = best[b] = m; changed = true; }
            }
            for (int x = 0; x < 26; x++) if (best[best[x]] < best[x]) { best[x] = best[best[x]]; changed = true; }
        }
        StringBuilder sb = new StringBuilder(); for (char c : base.toCharArray()) sb.append((char) ('a' + best[c - 'a'])); return sb.toString();
    }

    static int[] parent = new int[26];
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static String smallestEquivalentString(String s1, String s2, String baseStr) {
        for (int i = 0; i < 26; i++) parent[i] = i;
        for (int i = 0; i < s1.length(); i++) {
            int a = find(s1.charAt(i) - 'a'), b = find(s2.charAt(i) - 'a');
            if (a < b) parent[b] = a; else parent[a] = b;            // smaller letter becomes the root
        }
        StringBuilder sb = new StringBuilder();
        for (char c : baseStr.toCharArray()) sb.append((char) ('a' + find(c - 'a')));
        return sb.toString();
    }

    public static void main(String[] args) {
        check("example 1", "makkek", smallestEquivalentString("parker", "morris", "parser"));
        check("example 2", "hdld", smallestEquivalentString("hello", "world", "hold"));
        check("example 3", "aauaaaaada", smallestEquivalentString("leetcode", "programs", "sourcecode"));
        Random r = new Random(354);
        for (int t = 0; t < 300; t++) {
            int L = 1 + r.nextInt(8);
            String a = randString(r, L, "abcdefg"), b = randString(r, L, "abcdefg"), base = randString(r, 1 + r.nextInt(8), "abcdefgh");
            same("random", relax(a, b, base), smallestEquivalentString(a, b, base));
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
