/*
 * ============================================================================
 *  MEDIUM 03 : LONGEST REPEATING CHARACTER REPLACEMENT        LeetCode #424
 *  https://leetcode.com/problems/longest-repeating-character-replacement/
 *  Stage 1 · Pattern 10 · Sliding Window — Variable Size
 *  Run:  java M03_LongestRepeatingReplacement.java
 * ============================================================================
 *
 *  PROBLEM
 *    Uppercase string s. You may replace at most k characters. Return the length
 *    of the longest substring of one repeated letter you can get.
 *      "ABAB", k=2 -> 4       "AABABBA", k=1 -> 4  (replace the B in "AABA" -> "AAAA")
 *
 *  HOW TO THINK ABOUT IT
 *    A window can be made uniform iff  (window length) - (count of its most
 *    frequent letter) <= k   — replace everything that isn't the majority letter.
 *
 *      A A B A B B A    k = 1
 *      [A A B A]  len 4, maxFreq A=3, 4-3 = 1 <= 1 ✓
 *      [A A B A B] len 5, 5-3 = 2 > 1 ✗ -> shrink
 *
 *    Subtle optimisation: maxFreq never needs to DECREASE. A window only beats
 *    the best answer if it has a larger maxFreq, so a stale (too big) maxFreq
 *    can only keep the window the same size, never produce a wrong bigger answer.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every substring, count letters, check len - max <= k -> O(26·n^2).
 *    2. For each target letter c, longest window with at most k non-c letters
 *       (like LC 1004) -> O(26·n).
 *    3. Single window with maxFreq -> O(n) (explain the stale-maxFreq argument).
 *
 *  APPROACH 1 · BRUTE FORCE — every substring             Time O(26·n^2)  Space O(26)
 *  APPROACH 2 · ONE WINDOW PER TARGET LETTER              Time O(26·n)    Space O(1)
 *  APPROACH 3 · SINGLE WINDOW WITH maxFreq (best)         Time O(n)       Space O(26)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The validity test needs only two numbers (length and maxFreq), both updated
 *    in O(1) as the window slides.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:   "For every substring check length − most frequent count <= k: O(26·n^2)."
 *    Per-char:"Fix the letter I'll keep; then it's 'longest window with at most k other
 *              letters', a standard window: O(26·n)."
 *    Best:    "One window with letter counts and the max count seen. If length − maxFreq
 *              exceeds k, move L by one. maxFreq doesn't need to shrink, because only a
 *              larger maxFreq can produce a longer valid window. O(n)."
 *
 *  EDGE CASES   k >= n -> n; k = 0 -> longest run.
 * ============================================================================
 */

import java.util.*;

public class M03_LongestRepeatingReplacement {

    static int characterReplacementBrute(String s, int k) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            int[] cnt = new int[26];
            int mx = 0;
            for (int j = i; j < s.length(); j++) {
                mx = Math.max(mx, ++cnt[s.charAt(j) - 'A']);
                if (j - i + 1 - mx <= k) best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    static int characterReplacementPerChar(String s, int k) {
        int best = 0;
        for (char c = 'A'; c <= 'Z'; c++) {
            int others = 0;
            for (int L = 0, R = 0; R < s.length(); R++) {
                if (s.charAt(R) != c) others++;
                while (others > k) if (s.charAt(L++) != c) others--;
                best = Math.max(best, R - L + 1);
            }
        }
        return best;
    }

    static int characterReplacement(String s, int k) {
        int[] cnt = new int[26];
        int maxFreq = 0, best = 0;
        for (int L = 0, R = 0; R < s.length(); R++) {
            maxFreq = Math.max(maxFreq, ++cnt[s.charAt(R) - 'A']);
            if (R - L + 1 - maxFreq > k) cnt[s.charAt(L++) - 'A']--;   // slide (window size stays)
            best = Math.max(best, R - L + 1);
        }
        return best;
    }

    public static void main(String[] args) {
        check("ABAB k=2", 4, characterReplacement("ABAB", 2));
        check("AABABBA k=1", 4, characterReplacement("AABABBA", 1));
        check("AAAA k=0", 4, characterReplacement("AAAA", 0));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, 1 + r.nextInt(10), "ABC");
            int k = r.nextInt(4);
            int want = characterReplacementBrute(s, k);
            same("per char", want, characterReplacementPerChar(s, k));
            same("maxFreq " + s + " k=" + k, want, characterReplacement(s, k));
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
