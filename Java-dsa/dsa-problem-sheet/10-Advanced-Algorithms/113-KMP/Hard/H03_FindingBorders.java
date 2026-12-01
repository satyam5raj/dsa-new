/*
 * ============================================================================
 *  HARD 03 : FINDING BORDERS                                  CSES 1732
 *  https://cses.fi/problemset/task/1732
 *  Stage 10 · Pattern 113 · KMP
 *  Run:  java H03_FindingBorders.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    A border is a proper prefix that is also a suffix. List the lengths of ALL borders of s (|s| <= 10^6)
 *    in increasing order.
 *      "abcababcab" -> 2 5
 *
 *  HOW TO THINK ABOUT IT
 *    The longest border is b1 = lps[n−1]. Every shorter border of s is also a border of that border (it's a
 *    prefix of the prefix and a suffix of the suffix) -> the next one is lps[b1 − 1], and so on until 0.
 *    Follow the chain and reverse it.
 *
 *  APPROACH 1 · CHECK EVERY LENGTH                       Time O(n^2)
 *  APPROACH 2 · FOLLOW THE lps CHAIN (best)              Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Borders nest: a border of s that's shorter than the longest one is a border of the longest one. So
 *     after finding the longest border with the prefix function, I keep jumping lps[len − 1]."
 *
 *  EDGE CASES   no borders -> empty list; all same characters -> 1..n−1.
 * ============================================================================
 */

import java.util.*;

public class H03_FindingBorders {

    static List<Integer> brute(String s) { List<Integer> out = new ArrayList<>(); for (int L = 1; L < s.length(); L++) if (s.startsWith(s.substring(s.length() - L))) out.add(L); return out; }

    static List<Integer> borders(String s) {
        int n = s.length(); int[] lps = new int[n];
        for (int i = 1, len = 0; i < n; ) { if (s.charAt(i) == s.charAt(len)) lps[i++] = ++len; else if (len > 0) len = lps[len - 1]; else lps[i++] = 0; }
        LinkedList<Integer> out = new LinkedList<>();
        for (int b = lps[n - 1]; b > 0; b = lps[b - 1]) out.addFirst(b);
        return out;
    }

    public static void main(String[] args) {
        check("CSES sample", List.of(2, 5), borders("abcababcab"));
        Random r = new Random(596);
        for (int t = 0; t < 500; t++) { String s = randString(r, 1 + r.nextInt(16), "ab"); same("random", brute(s), borders(s)); }
        check("10^6 a's has 999999 borders", 999999, borders("a".repeat(1_000_000)).size());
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
