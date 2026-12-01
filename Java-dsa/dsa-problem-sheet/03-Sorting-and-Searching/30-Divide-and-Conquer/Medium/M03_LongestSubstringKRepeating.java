/*
 * ============================================================================
 *  MEDIUM 03 : LONGEST SUBSTRING WITH AT LEAST K REPEATING CHARACTERS   LeetCode #395
 *  https://leetcode.com/problems/longest-substring-with-at-least-k-repeating-characters/
 *  Stage 3 · Pattern 30 · Divide and Conquer
 *  Run:  java M03_LongestSubstringKRepeating.java
 * ============================================================================
 *
 *  PROBLEM
 *    Longest substring in which EVERY character appears at least k times.
 *      "aaabb", k=3 -> 3 ("aaa")        "ababbc", k=2 -> 5 ("ababb")
 *
 *  HOW TO THINK ABOUT IT
 *    A character that appears fewer than k times in the WHOLE range can't be in any
 *    valid substring of that range. So it's a wall: split around it and solve each
 *    piece independently (divide and conquer). If every character appears >= k
 *    times, the whole range is valid.
 *
 *      "ababbc", k=2: 'c' appears once -> split -> "ababb" | ""
 *      "ababb": a×2, b×3 -> all >= 2 -> valid, length 5
 *
 *    Sliding-window alternative: a plain window fails (validity isn't monotone), but
 *    if we FIX the number of distinct characters u (1..26) it becomes monotone:
 *    longest window with exactly u distinct chars, all with count >= k.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all substrings with incremental counts -> O(26 · n^2).
 *    2. D&C on rare characters -> O(26 · n) depth-limited (each level removes a letter).
 *    3. Sliding window for each u in 1..26 -> O(26 · n).
 *
 *  APPROACH 1 · BRUTE FORCE — every substring             Time O(26 · n^2)  Space O(26)
 *  APPROACH 2 · DIVIDE ON RARE CHARACTERS (best to explain)  Time O(26 · n)  Space O(26 · depth)
 *  APPROACH 3 · SLIDING WINDOW PER #DISTINCT              Time O(26 · n)    Space O(26)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Rare characters partition the problem into independent pieces, and each split
 *    eliminates a letter from consideration, so the recursion depth is at most 26.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check every substring's counts: O(26·n²)."
 *    D&C:   "Count characters in the range. Any character with count < k can't be in the answer,
 *            so I split the range at those characters and recurse on the pieces, returning the
 *            best. If none is rare, the whole range is the answer for it."
 *    Window:"For each target number of distinct letters u, slide a window keeping at most u
 *            distinct and track how many have count >= k; when both equal u, it's valid."
 *
 *  EDGE CASES   k = 1 (whole string); k > n -> 0; all same character.
 * ============================================================================
 */

import java.util.*;

public class M03_LongestSubstringKRepeating {

    static int longestBrute(String s, int k) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            int[] c = new int[26];
            for (int j = i; j < s.length(); j++) {
                c[s.charAt(j) - 'a']++;
                boolean ok = true;
                for (int x : c) if (x > 0 && x < k) { ok = false; break; }
                if (ok) best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    static int longestSubstring(String s, int k) { return dc(s, 0, s.length(), k); }
    private static int dc(String s, int lo, int hi, int k) {           // range [lo, hi)
        if (hi - lo < k) return 0;
        int[] c = new int[26];
        for (int i = lo; i < hi; i++) c[s.charAt(i) - 'a']++;
        for (int i = lo; i < hi; i++) {
            if (c[s.charAt(i) - 'a'] >= k) continue;
            int j = i + 1;                                             // split around the rare char(s)
            while (j < hi && c[s.charAt(j) - 'a'] < k) j++;
            return Math.max(dc(s, lo, i, k), dc(s, j, hi, k));
        }
        return hi - lo;                                                // every char is frequent enough
    }

    static int longestWindow(String s, int k) {
        int best = 0;
        for (int u = 1; u <= 26; u++) {
            int[] c = new int[26];
            int distinct = 0, enough = 0;
            for (int L = 0, R = 0; R < s.length(); R++) {
                if (c[s.charAt(R) - 'a']++ == 0) distinct++;
                if (c[s.charAt(R) - 'a'] == k) enough++;
                while (distinct > u) {
                    int ch = s.charAt(L++) - 'a';
                    if (c[ch]-- == k) enough--;
                    if (c[ch] == 0) distinct--;
                }
                if (distinct == u && enough == u) best = Math.max(best, R - L + 1);
            }
        }
        return best;
    }

    public static void main(String[] args) {
        check("aaabb k=3", 3, longestSubstring("aaabb", 3));
        check("ababbc k=2", 5, longestSubstring("ababbc", 2));
        check("k > n", 0, longestSubstring("ab", 3));
        Random r = new Random(5);
        for (int t = 0; t < 600; t++) {
            String s = randString(r, 1 + r.nextInt(12), "abc");
            int k = 1 + r.nextInt(4);
            int want = longestBrute(s, k);
            same("d&c " + s + " k=" + k, want, longestSubstring(s, k));
            same("window", want, longestWindow(s, k));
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
