/*
 * ============================================================================
 *  HARD 02 : DISTINCT ECHO SUBSTRINGS                         LeetCode #1316
 *  https://leetcode.com/problems/distinct-echo-substrings/
 *  Stage 10 · Pattern 114 · Rabin-Karp
 *  Run:  java H02_DistinctEchoSubstrings.java
 * ============================================================================
 *
 *  PROBLEM
 *    Number of DISTINCT non-empty substrings of text (|text| <= 2000) of the form a + a.
 *      "abcabcabc" -> 3 ("abcabc","bcabca","cabcab")        "leetcodeleetcode" -> 2 ("ee","leetcodeleetcode")
 *
 *  HOW TO THINK ABOUT IT
 *    There are O(n^2) candidates (start i, half-length L). Comparing the halves char by char makes it
 *    O(n^3). With prefix hashes, "first half == second half" is an O(1) hash comparison, and
 *    distinctness is a set of the half's hash, one set per length (double modulus).
 *
 *  APPROACH 1 · COMPARE HALVES DIRECTLY, SET OF STRINGS  Time O(n^3)
 *  APPROACH 2 · PREFIX HASHES: O(1) HALF CHECK + HASH SET (best)   Time O(n^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "For every start and half-length I need two substring comparisons: the halves must be equal, and the
 *     whole thing must be new. Prefix hashes make both O(1), so the whole scan is quadratic."
 *
 *  EDGE CASES   overlapping occurrences of the same echo counted once.
 * ============================================================================
 */

import java.util.*;

public class H02_DistinctEchoSubstrings {

    static int brute(String t) {
        Set<String> s = new HashSet<>(); int n = t.length();
        for (int i = 0; i < n; i++) for (int L = 1; i + 2 * L <= n; L++) if (t.regionMatches(i, t, i + L, L)) s.add(t.substring(i, i + 2 * L));
        return s.size();
    }

    static final long M1 = 1_000_000_007L, M2 = 998_244_353L, B = 131;
    static long[] P1, P2, W1, W2;
    static long hash(int l, int r) {                                     // s[l..r), combined double hash
        long a = ((P1[r] - P1[l] * W1[r - l]) % M1 + M1) % M1, b = ((P2[r] - P2[l] * W2[r - l]) % M2 + M2) % M2;
        return a * M2 + b;
    }

    static int distinctEchoSubstrings(String text) {
        int n = text.length(); P1 = new long[n + 1]; P2 = new long[n + 1]; W1 = new long[n + 1]; W2 = new long[n + 1]; W1[0] = W2[0] = 1;
        for (int i = 0; i < n; i++) { P1[i + 1] = (P1[i] * B + text.charAt(i)) % M1; P2[i + 1] = (P2[i] * B + text.charAt(i)) % M2; W1[i + 1] = W1[i] * B % M1; W2[i + 1] = W2[i] * B % M2; }
        List<Set<Long>> seenByLen = new ArrayList<>(); for (int L = 0; L <= n / 2; L++) seenByLen.add(new HashSet<>());   // one set per half-length
        for (int i = 0; i < n; i++)
            for (int L = 1; i + 2 * L <= n; L++)
                if (hash(i, i + L) == hash(i + L, i + 2 * L)) seenByLen.get(L).add(hash(i, i + L));      // the echo is determined by its half
        int total = 0; for (Set<Long> s : seenByLen) total += s.size();
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 3, distinctEchoSubstrings("abcabcabc"));
        check("example 2", 2, distinctEchoSubstrings("leetcodeleetcode"));
        Random r = new Random(601);
        for (int t = 0; t < 300; t++) { String s = randString(r, 1 + r.nextInt(30), "ab"); same("random", brute(s), distinctEchoSubstrings(s)); }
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
