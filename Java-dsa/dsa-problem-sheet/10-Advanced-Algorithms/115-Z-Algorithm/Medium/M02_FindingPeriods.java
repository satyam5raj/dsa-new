/*
 * ============================================================================
 *  MEDIUM 02 : FINDING PERIODS                                CSES 1733
 *  https://cses.fi/problemset/task/1733
 *  Stage 10 · Pattern 115 · Z Algorithm
 *  Run:  java M02_FindingPeriods.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    p is a period of s (|s| <= 10^6) if s is a prefix of the infinite repetition of s[0..p). List all periods
 *    in increasing order (n itself always counts).
 *      "abcabca" -> 3 6 7
 *
 *  HOW TO THINK ABOUT IT
 *    p is a period iff s[i] == s[i − p] for all i >= p, i.e. the suffix s[p..] equals the prefix of the same
 *    length: z[p] == n − p. Collect every p with that property, then n.
 *
 *  APPROACH 1 · CHECK EVERY p DIRECTLY                   Time O(n^2)
 *  APPROACH 2 · z[p] == n − p (best)                     Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Shifting the string by p must line it up with itself, which means the suffix starting at p equals a
 *     prefix — exactly z[p] reaching the end."
 *
 *  EDGE CASES   all same characters -> 1..n; no proper period -> just n.
 * ============================================================================
 */

import java.util.*;

public class M02_FindingPeriods {

    static List<Integer> brute(String s) { List<Integer> out = new ArrayList<>(); int n = s.length(); for (int p = 1; p <= n; p++) { boolean ok = true; for (int i = p; i < n && ok; i++) if (s.charAt(i) != s.charAt(i - p)) ok = false; if (ok) out.add(p); } return out; }

    static List<Integer> periods(String s) {
        int n = s.length(); int[] z = new int[n];
        List<Integer> out = new ArrayList<>();
        for (int i = 1, l = 0, r = 0; i < n; i++) {
            if (i < r) z[i] = Math.min(r - i, z[i - l]);
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
            if (i + z[i] > r) { l = i; r = i + z[i]; }
            if (z[i] == n - i) out.add(i);
        }
        out.add(n);
        return out;
    }

    public static void main(String[] args) {
        check("CSES sample", List.of(3, 6, 7), periods("abcabca"));
        Random r = new Random(605);
        for (int t = 0; t < 500; t++) { String s = r.nextBoolean() ? randString(r, 1 + r.nextInt(4), "ab").repeat(1 + r.nextInt(4)) : randString(r, 1 + r.nextInt(14), "ab"); same("random", brute(s), periods(s)); }
        check("10^6 a's: 10^6 periods", 1_000_000, periods("a".repeat(1_000_000)).size());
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
