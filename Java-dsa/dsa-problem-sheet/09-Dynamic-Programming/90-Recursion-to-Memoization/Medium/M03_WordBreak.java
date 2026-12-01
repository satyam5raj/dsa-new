/*
 * ============================================================================
 *  MEDIUM 03 : WORD BREAK                                     LeetCode #139
 *  https://leetcode.com/problems/word-break/
 *  Stage 9 · Pattern 90 · Recursion to Memoization
 *  Run:  java M03_WordBreak.java
 * ============================================================================
 *
 *  PROBLEM
 *    Can s be split into a sequence of dictionary words (words reusable)? |s| <= 300.
 *      "leetcode", ["leet","code"] -> true
 *      "applepenapple", ["apple","pen"] -> true
 *      "catsandog", ["cats","dog","sand","and","cat"] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    can(i) = "the suffix starting at i can be split": try every word/prefix s[i..j) in the dictionary
 *    and recurse on can(j). Without memo, "aaaa...ab" with words {a, aa, aaa} explores exponentially
 *    many splits that all fail at the 'b'. The state is just the start index -> n states.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Recursion over the first word. 2. Spot the repeated suffix indices -> memo (Boolean[]).
 *    3. Optionally bottom-up: ok[j] = any ok[i] && dict has s[i..j). Limit j − i to maxWordLen.
 *
 *  APPROACH 1 · TRY EVERY PREFIX RECURSIVELY             Time O(2^n) worst
 *  APPROACH 2 · MEMO ON START INDEX                      Time O(n · L · L)   (L = max word length; substring cost)
 *  APPROACH 3 · BOTTOM-UP BOOLEAN ARRAY                  same complexity, no recursion
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Whether the rest of the string from index i can be segmented doesn't depend on how I got to i, so
 *     I cache it per index. Each index tries at most L word lengths."
 *
 *  EDGE CASES   word longer than s; dictionary words overlapping; failure late in the string.
 * ============================================================================
 */

import java.util.*;

public class M03_WordBreak {

    static long calls;

    static boolean plain(String s, Set<String> d, int i) {
        calls++;
        if (i == s.length()) return true;
        for (int j = i + 1; j <= s.length(); j++) if (d.contains(s.substring(i, j)) && plain(s, d, j)) return true;
        return false;
    }

    static boolean wordBreak(String s, List<String> wordDict) {
        Set<String> d = new HashSet<>(wordDict);
        int maxLen = 0; for (String w : wordDict) maxLen = Math.max(maxLen, w.length());
        return memo(s, d, maxLen, 0, new Boolean[s.length()]);
    }
    private static boolean memo(String s, Set<String> d, int maxLen, int i, Boolean[] m) {
        calls++;
        if (i == s.length()) return true;
        if (m[i] != null) return m[i];
        for (int j = i + 1; j <= Math.min(s.length(), i + maxLen); j++)
            if (d.contains(s.substring(i, j)) && memo(s, d, maxLen, j, m)) return m[i] = true;
        return m[i] = false;
    }

    static boolean bottomUp(String s, List<String> words) {
        Set<String> d = new HashSet<>(words); int n = s.length();
        boolean[] ok = new boolean[n + 1]; ok[0] = true;
        for (int j = 1; j <= n; j++) for (int i = 0; i < j && !ok[j]; i++) ok[j] = ok[i] && d.contains(s.substring(i, j));
        return ok[n];
    }

    public static void main(String[] args) {
        check("example 1", true, wordBreak("leetcode", List.of("leet", "code")));
        check("example 2", true, wordBreak("applepenapple", List.of("apple", "pen")));
        check("example 3", false, wordBreak("catsandog", List.of("cats", "dog", "sand", "and", "cat")));
        String hard = "a".repeat(22) + "b"; List<String> as = List.of("a", "aa", "aaa");
        calls = 0; plain(hard, new HashSet<>(as), 0); long plainCalls = calls;
        calls = 0; check("aaaa...b is false", false, wordBreak(hard, as));
        check("memo makes far fewer calls", true, calls * 1000 < plainCalls);
        Random r = new Random(423);
        for (int t = 0; t < 300; t++) {
            List<String> words = new ArrayList<>(); for (int k = 0; k < 1 + r.nextInt(4); k++) words.add(randString(r, 1 + r.nextInt(3), "ab"));
            String s = randString(r, 1 + r.nextInt(12), "ab");
            boolean want = plain(s, new HashSet<>(words), 0);
            same("memo", want, wordBreak(s, words));
            same("bottom-up", want, bottomUp(s, words));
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
