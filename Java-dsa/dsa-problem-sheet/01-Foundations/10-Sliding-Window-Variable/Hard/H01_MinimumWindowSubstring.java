/*
 * ============================================================================
 *  HARD 01 : MINIMUM WINDOW SUBSTRING                         LeetCode #76
 *  https://leetcode.com/problems/minimum-window-substring/
 *  Stage 1 · Pattern 10 · Sliding Window — Variable Size
 *  Run:  java H01_MinimumWindowSubstring.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the shortest substring of s that contains every character of t
 *    (with multiplicity). "" if none.
 *      s = "ADOBECODEBANC", t = "ABC" -> "BANC"
 *
 *  HOW TO THINK ABOUT IT
 *    "Shortest window satisfying a condition" template: expand R until the window
 *    covers t, then shrink L while it still covers t, recording the best.
 *    To test "covers t" in O(1), keep `missing` = how many characters of t are
 *    still not covered (counting multiplicity).
 *
 *      s = A D O B E C O D E B A N C      need A1 B1 C1, missing 3
 *      R=5  "ADOBEC" covers t (missing 0) -> record 6; drop A -> missing 1
 *      R=10 'A' covers again: window "DOBECODEBA" -> shrink to "CODEBA" (6);
 *           drop C -> missing 1
 *      R=12 'C' covers again: "ODEBANC" -> shrink to "BANC" (4) <- best
 *
 *    need[c] goes negative for surplus characters; a char only matters for
 *    `missing` while need[c] > 0.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every substring, check coverage with counts -> O(n^2 · 52) or worse.
 *    2. Fix L, extend R until covered (incremental counts) -> O(n^2).
 *    3. Sliding window with `missing` -> O(n + m).
 *
 *  APPROACH 1 · BRUTE FORCE — check every substring        Time O(n^2 · Σ)  Space O(Σ)
 *  APPROACH 2 · SLIDING WINDOW + MISSING COUNTER (best)    Time O(n + m)    Space O(128)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Once [L, R] covers t, extending R can't give a SHORTER window from L, so we
 *    shrink instead; once it stops covering, moving L further only loses more.
 *    Both pointers move forward only.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check every substring's counts against t: O(n²) windows."
 *    Best:  "need[] holds what t still requires and `missing` counts unmatched characters.
 *            Moving R decrements need[s[R]]; if it was positive, missing drops. When
 *            missing is 0 the window is valid: I record it and move L, incrementing
 *            need[s[L]]; if it becomes positive, the window is short a char and I stop
 *            shrinking. Each char enters and leaves once: O(n + m)."
 *
 *  EDGE CASES   t longer than s; t has duplicates ("AA"); answer is all of s.
 * ============================================================================
 */

import java.util.*;

public class H01_MinimumWindowSubstring {

    static String minWindowBrute(String s, String t) {
        int[] need = new int[128];
        for (char c : t.toCharArray()) need[c]++;
        String best = "";
        for (int i = 0; i < s.length(); i++) {
            int[] have = new int[128];
            for (int j = i; j < s.length(); j++) {
                have[s.charAt(j)]++;
                boolean ok = true;
                for (int c = 0; c < 128 && ok; c++) ok = have[c] >= need[c];
                if (ok) {
                    if (best.isEmpty() || j - i + 1 < best.length()) best = s.substring(i, j + 1);
                    break;                                   // longer windows from i aren't shorter
                }
            }
        }
        return best;
    }

    static String minWindow(String s, String t) {
        int[] need = new int[128];
        for (char c : t.toCharArray()) need[c]++;
        int missing = t.length(), bestL = 0, bestLen = Integer.MAX_VALUE;
        for (int L = 0, R = 0; R < s.length(); R++) {
            if (need[s.charAt(R)]-- > 0) missing--;          // this char was still needed
            while (missing == 0) {                           // window covers t: shrink
                if (R - L + 1 < bestLen) { bestLen = R - L + 1; bestL = L; }
                if (++need[s.charAt(L++)] > 0) missing++;    // removed a needed char
            }
        }
        return bestLen == Integer.MAX_VALUE ? "" : s.substring(bestL, bestL + bestLen);
    }

    public static void main(String[] args) {
        check("ADOBECODEBANC / ABC", "BANC", minWindow("ADOBECODEBANC", "ABC"));
        check("a / a", "a", minWindow("a", "a"));
        check("a / aa", "", minWindow("a", "aa"));
        check("aa / aa", "aa", minWindow("aa", "aa"));
        Random r = new Random(8);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, r.nextInt(12), "abc"), p = randString(r, 1 + r.nextInt(3), "abc");
            String want = minWindowBrute(s, p), got = minWindow(s, p);
            same("length " + s + "/" + p, want.length(), got.length());   // ties may pick a different window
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
