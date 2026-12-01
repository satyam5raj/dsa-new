/*
 * ============================================================================
 *  HARD 02 : SUBSTRING WITH LARGEST VARIANCE                  LeetCode #2272
 *  https://leetcode.com/problems/substring-with-largest-variance/
 *  Stage 1 · Pattern 05 · Frequency Counting
 *  Run:  java H02_SubstringWithLargestVariance.java
 * ============================================================================
 *
 *  PROBLEM
 *    The variance of a string is the largest difference between the counts of
 *    any two characters that BOTH appear in it. Return the max variance over all
 *    substrings.   "aababbb" -> 3  ("babbb": b4 - a1)      "abcde" -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Fix the pair: a = the frequent letter, b = the rare letter (26 * 25 pairs).
 *    Map each character to +1 (a), -1 (b), 0 (other). Now the variance for this
 *    pair is the maximum subarray sum — Kadane! — with one extra rule: the
 *    subarray must contain at least one b.
 *
 *      s:     a a b a b b b        pair (a='b' frequent, b='a' rare)
 *      value -1-1+1-1+1+1+1
 *      best subarray containing a -1:  [-1 +1 +1 +1] at "abbb"... with the
 *      leading b: "babbb" = +1 -1 +1 +1 +1 = 3 ✓
 *
 *    Kadane tweak: track `diff` (current sum) and `hasB`. When we reset because
 *    diff < 0, we keep the knowledge that a b was just seen by allowing a
 *    "borrowed" b: track `diffWithB` = best sum of a window that contains a b.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every substring, maintain 26 counts while extending the end,
 *       compute max - min over present letters -> O(26 · n^2).
 *    2. Notice the answer always comes from SOME pair of letters -> loop pairs.
 *    3. For a pair it's a max-subarray problem with a constraint -> Kadane with
 *       two running values.
 *
 *  APPROACH 1 · BRUTE FORCE — all substrings, incremental counts   Time O(26 · n^2)  Space O(26)
 *  APPROACH 2 · KADANE FOR EACH (frequent, rare) PAIR (best)        Time O(26^2 · n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    n = 10^4: brute ≈ 2.6 · 10^9 operations; pair Kadane ≈ 6.5 · 10^6.
 *    Fixing the two letters collapses a 2-D search (start, end) into one pass.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For every start I extend the end, updating 26 counts, and take max minus
 *            min among letters present: O(26·n^2)."
 *    Best:  "The best substring maximises count(a) − count(b) for some pair. For a fixed
 *            pair, a is +1, b is −1, others 0, so it's a maximum subarray sum that must
 *            include at least one b. I run Kadane keeping two values: the running sum, and
 *            the best sum of a window that contains a b. 650 pairs × n: O(26²·n)."
 *
 *  EDGE CASES   one distinct letter -> 0; rare letter only at the start or end.
 * ============================================================================
 */

import java.util.*;

public class H02_SubstringWithLargestVariance {

    // APPROACH 1: every substring with incremental counts
    static int largestVarianceBrute(String s) {
        int best = 0, n = s.length();
        for (int i = 0; i < n; i++) {
            int[] cnt = new int[26];
            for (int j = i; j < n; j++) {
                cnt[s.charAt(j) - 'a']++;
                int mx = 0, mn = Integer.MAX_VALUE;
                for (int c : cnt) if (c > 0) { mx = Math.max(mx, c); mn = Math.min(mn, c); }
                best = Math.max(best, mx - mn);
            }
        }
        return best;
    }

    // APPROACH 2: Kadane for every (frequent a, rare b) pair
    static int largestVariance(String s) {
        int[] total = new int[26];
        for (char c : s.toCharArray()) total[c - 'a']++;
        int best = 0;
        for (int a = 0; a < 26; a++)
            for (int b = 0; b < 26; b++) {
                if (a == b || total[a] == 0 || total[b] == 0) continue;
                int diff = 0;                         // count(a) - count(b) of the current window
                int diffWithB = Integer.MIN_VALUE;    // same, but for a window known to contain a b
                for (char ch : s.toCharArray()) {
                    int c = ch - 'a';
                    if (c == a) { diff++; if (diffWithB != Integer.MIN_VALUE) diffWithB++; }
                    else if (c == b) {
                        diffWithB = --diff;           // this window now contains a b
                        if (diff < 0) diff = 0;       // restart AFTER this b; next window can "reuse" it via diffWithB
                    }
                    if (diffWithB != Integer.MIN_VALUE) best = Math.max(best, diffWithB);
                }
            }
        return best;
    }

    public static void main(String[] args) {
        check("aababbb", 3, largestVariance("aababbb"));
        check("abcde", 0, largestVariance("abcde"));
        check("aaaa (one letter)", 0, largestVariance("aaaa"));
        check("baaaa (rare letter first)", 3, largestVariance("baaaa"));
        check("aaaab (rare letter last)", 3, largestVariance("aaaab"));
        Random r = new Random(8);
        for (int t = 0; t < 800; t++) {
            String s = randString(r, 1 + r.nextInt(12), "abc");
            same(s, largestVarianceBrute(s), largestVariance(s));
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
