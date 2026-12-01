/*
 * ============================================================================
 *  EASY 02 : CONSECUTIVE CHARACTERS                           LeetCode #1446
 *  https://leetcode.com/problems/consecutive-characters/
 *  Stage 1 · Pattern 10 · Sliding Window — Variable Size
 *  Run:  java E02_ConsecutiveCharacters.java
 * ============================================================================
 *
 *  PROBLEM
 *    The power of a string is the length of the longest substring of ONE repeated
 *    character. Return it.   "leetcode" -> 2 ("ee")     "abbcccddddeeeeedcba" -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    The simplest variable window: it's valid while every char equals s[L].
 *    When a different char arrives, the window must restart AT that char (any
 *    window containing the boundary is invalid).
 *
 *      a b b c c c d d d d e e e e e d c b a
 *          L R            run "bb" = 2
 *              L   R      run "ccc" = 3  ...  "eeeee" = 5
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: from each start, extend while equal -> O(n^2) worst (all equal).
 *    2. One pass: run length grows on equal neighbours, resets to 1 otherwise.
 *
 *  APPROACH 1 · BRUTE FORCE — extend from every start     Time O(n^2)  Space O(1)
 *  APPROACH 2 · RUN LENGTH / WINDOW RESET (best)          Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    A run starting at i+1 inside a run from i is shorter, so restarting at every
 *    index wastes work; the window jumps straight to the next run.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "From each index extend while the char repeats: O(n^2) on 'aaaa…'."
 *    Pass:  "Track the current run: +1 when s[i] == s[i-1], else reset to 1. The max
 *            run is the answer. O(n)."
 *
 *  EDGE CASES   single char -> 1; whole string one char.
 * ============================================================================
 */

import java.util.*;

public class E02_ConsecutiveCharacters {

    static int maxPowerBrute(String s) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            int j = i;
            while (j < s.length() && s.charAt(j) == s.charAt(i)) j++;
            best = Math.max(best, j - i);
        }
        return best;
    }

    static int maxPower(String s) {
        int run = 1, best = 1;
        for (int i = 1; i < s.length(); i++) {
            run = s.charAt(i) == s.charAt(i - 1) ? run + 1 : 1;   // window restarts at a new char
            best = Math.max(best, run);
        }
        return best;
    }

    public static void main(String[] args) {
        check("leetcode", 2, maxPower("leetcode"));
        check("abbcccddddeeeeedcba", 5, maxPower("abbcccddddeeeeedcba"));
        check("j", 1, maxPower("j"));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, 1 + r.nextInt(12), "ab");
            same(s, maxPowerBrute(s), maxPower(s));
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
