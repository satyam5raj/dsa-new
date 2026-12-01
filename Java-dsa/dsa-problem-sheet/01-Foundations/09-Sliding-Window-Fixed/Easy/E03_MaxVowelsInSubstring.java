/*
 * ============================================================================
 *  EASY 03 : MAXIMUM NUMBER OF VOWELS IN A SUBSTRING OF GIVEN LENGTH   LC #1456
 *  https://leetcode.com/problems/maximum-number-of-vowels-in-a-substring-of-given-length/
 *  Stage 1 · Pattern 09 · Sliding Window — Fixed Size
 *  Run:  java E03_MaxVowelsInSubstring.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the maximum number of vowels in any substring of length k.
 *      "abciiidef", k = 3 -> 3   ("iii")
 *
 *  HOW TO THINK ABOUT IT
 *    Same as a rolling sum, where each char is 1 (vowel) or 0:
 *
 *      a b c i i i d e f        k=3
 *      1 0 0 1 1 1 0 1 0
 *      [1 0 0] = 1 → [0 0 1] = 1 → [0 1 1] = 2 → [1 1 1] = 3 ✓ → ...
 *
 *    Early exit: if the count ever reaches k, nothing can beat it.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: count vowels in every window -> O(n·k).
 *    2. Rolling count: +1 if the entering char is a vowel, -1 if the leaving one was.
 *
 *  APPROACH 1 · BRUTE FORCE — recount each window         Time O(n·k)  Space O(1)
 *  APPROACH 2 · ROLLING VOWEL COUNT (best)                Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Two character checks per step instead of k.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Count vowels in each length-k window: O(n·k)."
 *    Rolling:"Treat vowels as 1 and others as 0 and keep a rolling sum. Add the new
 *             char, remove the one that left, track the max, and stop early if it
 *             reaches k. O(n), O(1)."
 *
 *  EDGE CASES   k = n; no vowels.
 * ============================================================================
 */

import java.util.*;

public class E03_MaxVowelsInSubstring {

    static boolean isVowel(char c) { return "aeiou".indexOf(c) >= 0; }

    static int maxVowelsBrute(String s, int k) {
        int best = 0;
        for (int i = 0; i + k <= s.length(); i++) {
            int c = 0;
            for (int j = i; j < i + k; j++) if (isVowel(s.charAt(j))) c++;
            best = Math.max(best, c);
        }
        return best;
    }

    static int maxVowels(String s, int k) {
        int cnt = 0, best = 0;
        for (int r = 0; r < s.length(); r++) {
            if (isVowel(s.charAt(r))) cnt++;                       // enters
            if (r >= k && isVowel(s.charAt(r - k))) cnt--;         // leaves
            best = Math.max(best, cnt);
            if (best == k) return k;                                // can't do better
        }
        return best;
    }

    public static void main(String[] args) {
        check("abciiidef k=3", 3, maxVowels("abciiidef", 3));
        check("aeiou k=2", 2, maxVowels("aeiou", 2));
        check("leetcode k=3", 2, maxVowels("leetcode", 3));
        check("rhythms k=4 (no vowels)", 0, maxVowels("rhythms", 4));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, 1 + r.nextInt(12), "aebcx");
            int k = 1 + r.nextInt(s.length());
            same(s + " k=" + k, maxVowelsBrute(s, k), maxVowels(s, k));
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
