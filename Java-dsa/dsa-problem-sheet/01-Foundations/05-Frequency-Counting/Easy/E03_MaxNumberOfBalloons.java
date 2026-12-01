/*
 * ============================================================================
 *  EASY 03 : MAXIMUM NUMBER OF BALLOONS                       LeetCode #1189
 *  https://leetcode.com/problems/maximum-number-of-balloons/
 *  Stage 1 · Pattern 05 · Frequency Counting
 *  Run:  java E03_MaxNumberOfBalloons.java
 * ============================================================================
 *
 *  PROBLEM
 *    How many copies of "balloon" can you form from the letters of text
 *    (each letter used at most once)?
 *      "nlaebolko" -> 1          "loonbalxballpoon" -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    "balloon" needs b1 a1 l2 o2 n1. Each letter limits the answer:
 *
 *      have:   b2 a2 l4 o4 n2      ("loonbalxballpoon")
 *      need:   b1 a1 l2 o2 n1
 *      have/need: 2  2  2  2  2   -> min = 2
 *
 *    The bottleneck letter decides: answer = min over letters of have / need.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: repeatedly try to "spend" one balloon's letters until you can't.
 *    2. Count once; answer = min(have[c] / need[c]).
 *    3. Generalise: works for any target word (LC 2287).
 *
 *  APPROACH 1 · BRUTE FORCE — spend one word at a time    Time O(n · answer)  Space O(1)
 *  APPROACH 2 · COUNT / REQUIRED RATIO (best)             Time O(n)           Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Instead of simulating k rounds, divide: each letter can support
 *    have/need copies, and the scarcest letter is the limit.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Keep removing the letters of 'balloon' from the counts until one runs out."
 *    Ratio: "Count letters once. The word needs two l's and two o's, so the answer is
 *            min(b, a, l/2, o/2, n). O(n) time, O(1) space."
 *
 *  EDGE CASES   no 'b' at all -> 0; only one 'l'.
 * ============================================================================
 */

import java.util.*;

public class E03_MaxNumberOfBalloons {

    static final String WORD = "balloon";

    // APPROACH 1: spend one "balloon" at a time
    static int maxBalloonsBrute(String text) {
        int[] cnt = new int[26];
        for (char c : text.toCharArray()) cnt[c - 'a']++;
        int made = 0;
        while (true) {
            for (char c : WORD.toCharArray()) if (--cnt[c - 'a'] < 0) return made;
            made++;
        }
    }

    // APPROACH 2: have / need for every letter of the word
    static int maxNumberOfBalloons(String text) {
        int[] have = new int[26], need = new int[26];
        for (char c : text.toCharArray()) have[c - 'a']++;
        for (char c : WORD.toCharArray()) need[c - 'a']++;
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < 26; i++) if (need[i] > 0) best = Math.min(best, have[i] / need[i]);
        return best;
    }

    public static void main(String[] args) {
        check("nlaebolko", 1, maxNumberOfBalloons("nlaebolko"));
        check("loonbalxballpoon", 2, maxNumberOfBalloons("loonbalxballpoon"));
        check("leetcode", 0, maxNumberOfBalloons("leetcode"));
        Random r = new Random(3);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, r.nextInt(25), "balonxy");
            same(s, maxBalloonsBrute(s), maxNumberOfBalloons(s));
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
