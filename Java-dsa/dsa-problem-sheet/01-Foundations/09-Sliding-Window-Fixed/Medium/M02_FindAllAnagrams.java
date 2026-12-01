/*
 * ============================================================================
 *  MEDIUM 02 : FIND ALL ANAGRAMS IN A STRING                  LeetCode #438
 *  https://leetcode.com/problems/find-all-anagrams-in-a-string/
 *  Stage 1 · Pattern 09 · Sliding Window — Fixed Size
 *  Run:  java M02_FindAllAnagrams.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return every start index in s where an anagram of p begins.
 *      s = "cbaebabacd", p = "abc" -> [0, 6]
 *
 *  HOW TO THINK ABOUT IT
 *    LC 567 again, but collect ALL matching windows instead of stopping at one.
 *
 *      c b a e b a b a c d        window size 3
 *      [c b a] ✓ 0
 *        [b a e] [a e b] [e b a] [b a b] [a b a]
 *                                        [b a c] ✓ 6   -> [0, 6]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: count letters of every window from scratch -> O(n · m).
 *    2. Rolling counts + Arrays.equals -> O(26 · n).
 *    3. Rolling counts + `matches` counter -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — count every window          Time O(n · m)   Space O(26)
 *  APPROACH 2 · ROLLING COUNTS + ARRAY COMPARE            Time O(26 · n)  Space O(26)
 *  APPROACH 3 · ROLLING COUNTS + MATCHES (best)           Time O(n)       Space O(26)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Building a count for each window repeats m-1 letters of work; the rolling
 *    window repeats none.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:   "For each start, count the window's letters and compare with p: O(n·m)."
 *    Rolling: "Slide a window of length |p|, updating counts for the entering and leaving
 *              letters; compare 26 counts: O(26·n)."
 *    Matches: "Track how many letters match; only the two letters that changed can flip.
 *              Record the start whenever all 26 match. O(n)."
 *
 *  EDGE CASES   p longer than s -> []; overlapping answers (s = "abab", p = "ab").
 * ============================================================================
 */

import java.util.*;

public class M02_FindAllAnagrams {

    static List<Integer> findAnagramsBrute(String s, String p) {
        List<Integer> res = new ArrayList<>();
        int m = p.length();
        int[] need = new int[26];
        for (char c : p.toCharArray()) need[c - 'a']++;
        for (int i = 0; i + m <= s.length(); i++) {
            int[] w = new int[26];
            for (int j = i; j < i + m; j++) w[s.charAt(j) - 'a']++;
            if (Arrays.equals(w, need)) res.add(i);
        }
        return res;
    }

    static List<Integer> findAnagramsCounts(String s, String p) {
        List<Integer> res = new ArrayList<>();
        int m = p.length();
        int[] need = new int[26], w = new int[26];
        for (char c : p.toCharArray()) need[c - 'a']++;
        for (int r = 0; r < s.length(); r++) {
            w[s.charAt(r) - 'a']++;
            if (r >= m) w[s.charAt(r - m) - 'a']--;
            if (r >= m - 1 && Arrays.equals(w, need)) res.add(r - m + 1);
        }
        return res;
    }

    static List<Integer> findAnagrams(String s, String p) {
        List<Integer> res = new ArrayList<>();
        int m = p.length();
        int[] diff = new int[26];                      // window - need
        for (char c : p.toCharArray()) diff[c - 'a']--;
        int matches = 0;
        for (int d : diff) if (d == 0) matches++;
        for (int r = 0; r < s.length(); r++) {
            int in = s.charAt(r) - 'a';
            if (diff[in] == 0) matches--;
            if (++diff[in] == 0) matches++;
            if (r >= m) {
                int out = s.charAt(r - m) - 'a';
                if (diff[out] == 0) matches--;
                if (--diff[out] == 0) matches++;
            }
            if (matches == 26) res.add(r - m + 1);
        }
        return res;
    }

    public static void main(String[] args) {
        check("cbaebabacd / abc", List.of(0, 6), findAnagrams("cbaebabacd", "abc"));
        check("abab / ab", List.of(0, 1, 2), findAnagrams("abab", "ab"));
        check("p longer", List.of(), findAnagrams("a", "ab"));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, r.nextInt(10), "abc"), p = randString(r, 1 + r.nextInt(3), "abc");
            List<Integer> want = findAnagramsBrute(s, p);
            same("counts " + s + "/" + p, want, findAnagramsCounts(s, p));
            same("matches " + s + "/" + p, want, findAnagrams(s, p));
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
