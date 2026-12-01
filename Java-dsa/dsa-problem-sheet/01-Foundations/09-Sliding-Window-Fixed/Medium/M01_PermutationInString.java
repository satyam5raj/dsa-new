/*
 * ============================================================================
 *  MEDIUM 01 : PERMUTATION IN STRING                          LeetCode #567
 *  https://leetcode.com/problems/permutation-in-string/
 *  Stage 1 · Pattern 09 · Sliding Window — Fixed Size
 *  Run:  java M01_PermutationInString.java
 * ============================================================================
 *
 *  PROBLEM
 *    Does s2 contain a permutation of s1 as a substring?
 *      s1 = "ab", s2 = "eidbaooo" -> true ("ba")      s2 = "eidboaoo" -> false
 *
 *  HOW TO THINK ABOUT IT
 *    "Permutation of s1" = same letter counts, same length. So slide a window of
 *    length |s1| over s2 and compare its counts with s1's counts.
 *
 *      need: a1 b1           s2 = e i d b a o o o
 *      window [e i] ✗  [i d] ✗  [d b] ✗  [b a] ✓
 *
 *    Comparing two int[26] arrays per step is O(26). Better: keep `matches` =
 *    how many of the 26 letters currently have equal counts. When a letter's
 *    count changes, only that letter's match status can flip.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: generate all permutations of s1 and search -> O(m! · n). Say it, discard it.
 *    2. For each window, sort and compare -> O(n · m log m).
 *    3. Rolling counts compared with Arrays.equals -> O(26 · n).
 *    4. `matches` counter -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — sort every window            Time O(n · m log m)  Space O(m)
 *  APPROACH 2 · ROLLING COUNTS + ARRAY COMPARE             Time O(26 · n)       Space O(26)
 *  APPROACH 3 · ROLLING COUNTS + MATCHES COUNTER (best)    Time O(n)            Space O(26)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The window changes by one letter in and one letter out, so its "signature"
 *    should be updated, not rebuilt. `matches` makes even the comparison O(1).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:    "Each window of length |s1| is a permutation iff its sorted form equals
 *              sorted s1: O(n·m log m)."
 *    Counts:  "Keep letter counts of the current window, update them as it slides, and
 *              compare with s1's counts: O(26·n)."
 *    Matches: "I also track how many letters have equal counts. Each slide changes two
 *              letters, and I adjust matches only for those. If matches hits 26, found.
 *              O(n)."
 *
 *  EDGE CASES   s1 longer than s2 -> false; repeated letters in s1.
 * ============================================================================
 */

import java.util.*;

public class M01_PermutationInString {

    static boolean checkInclusionBrute(String s1, String s2) {
        int m = s1.length();
        char[] t = s1.toCharArray();
        Arrays.sort(t);
        for (int i = 0; i + m <= s2.length(); i++) {
            char[] w = s2.substring(i, i + m).toCharArray();
            Arrays.sort(w);
            if (Arrays.equals(t, w)) return true;
        }
        return false;
    }

    static boolean checkInclusionCounts(String s1, String s2) {
        int m = s1.length();
        if (m > s2.length()) return false;
        int[] need = new int[26], win = new int[26];
        for (char c : s1.toCharArray()) need[c - 'a']++;
        for (int r = 0; r < s2.length(); r++) {
            win[s2.charAt(r) - 'a']++;
            if (r >= m) win[s2.charAt(r - m) - 'a']--;
            if (r >= m - 1 && Arrays.equals(need, win)) return true;
        }
        return false;
    }

    static boolean checkInclusion(String s1, String s2) {
        int m = s1.length();
        if (m > s2.length()) return false;
        int[] diff = new int[26];                       // diff = window count - needed count
        for (char c : s1.toCharArray()) diff[c - 'a']--;
        int matches = 0;
        for (int d : diff) if (d == 0) matches++;
        for (int r = 0; r < s2.length(); r++) {
            int in = s2.charAt(r) - 'a';
            if (diff[in] == 0) matches--;               // was matching, about to change
            if (++diff[in] == 0) matches++;
            if (r >= m) {
                int out = s2.charAt(r - m) - 'a';
                if (diff[out] == 0) matches--;
                if (--diff[out] == 0) matches++;
            }
            if (matches == 26) return true;
        }
        return false;
    }

    public static void main(String[] args) {
        check("ab in eidbaooo", true, checkInclusion("ab", "eidbaooo"));
        check("ab in eidboaoo", false, checkInclusion("ab", "eidboaoo"));
        check("adc in dcda", true, checkInclusion("adc", "dcda"));
        check("s1 longer", false, checkInclusion("abc", "ab"));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            String s1 = randString(r, 1 + r.nextInt(3), "abc"), s2 = randString(r, r.nextInt(9), "abc");
            boolean want = checkInclusionBrute(s1, s2);
            same("counts " + s1 + "/" + s2, want, checkInclusionCounts(s1, s2));
            same("matches " + s1 + "/" + s2, want, checkInclusion(s1, s2));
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
