/*
 * ============================================================================
 *  HARD 02 : MINIMUM TIME TO REVERT WORD TO INITIAL STATE II  LeetCode #3031
 *  https://leetcode.com/problems/minimum-time-to-revert-word-to-initial-state-ii/
 *  Stage 10 · Pattern 115 · Z Algorithm
 *  Run:  java H02_RevertWord.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each second: remove the first k characters of word and append ANY k characters. Minimum time t > 0
 *    after which word can equal its initial state. |word| <= 10^6.
 *      "abacaba", k 3 -> 2        "abacaba", k 4 -> 1        "abcbabcd", k 2 -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    After t seconds the first t·k original characters are gone; what's left is word[t·k ..], followed by
 *    characters we choose freely. We can restore word iff word[t·k ..] is a PREFIX of word, i.e.
 *    z[t·k] == n − t·k — or t·k >= n (everything replaced; choose all characters).
 *    Answer = smallest t >= 1 satisfying that.
 *
 *  APPROACH 1 · FOR EACH t, CHECK word.startsWith(word.substring(t·k))   Time O(n^2 / k)
 *  APPROACH 2 · Z-FUNCTION, TEST z AT MULTIPLES OF k (best)               Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Whatever survives from the original must line up with the beginning of the word, because everything
 *     appended is under my control. So I need the first multiple of k whose suffix is also a prefix — z
 *     answers that for every position at once."
 *
 *  EDGE CASES   k >= n -> 1; no valid multiple before n -> ceil(n / k).
 * ============================================================================
 */

import java.util.*;

public class H02_RevertWord {

    static int brute(String w, int k) { int n = w.length(); for (int t = 1; ; t++) { if ((long) t * k >= n) return t; if (w.startsWith(w.substring(t * k))) return t; } }

    static int minimumTimeToInitialState(String word, int k) {
        int n = word.length(); int[] z = new int[n];
        for (int i = 1, l = 0, r = 0; i < n; i++) {
            if (i < r) z[i] = Math.min(r - i, z[i - l]);
            while (i + z[i] < n && word.charAt(z[i]) == word.charAt(i + z[i])) z[i]++;
            if (i + z[i] > r) { l = i; r = i + z[i]; }
        }
        for (int t = 1; ; t++) {
            long pos = (long) t * k;
            if (pos >= n || z[(int) pos] == n - pos) return t;
        }
    }

    public static void main(String[] args) {
        check("example 1", 2, minimumTimeToInitialState("abacaba", 3));
        check("example 2", 1, minimumTimeToInitialState("abacaba", 4));
        check("example 3", 4, minimumTimeToInitialState("abcbabcd", 2));
        Random r = new Random(607);
        for (int t = 0; t < 500; t++) { String w = r.nextBoolean() ? randString(r, 1 + r.nextInt(3), "ab").repeat(1 + r.nextInt(5)) : randString(r, 1 + r.nextInt(14), "ab"); int k = 1 + r.nextInt(5); same("random", brute(w, k), minimumTimeToInitialState(w, k)); }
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
