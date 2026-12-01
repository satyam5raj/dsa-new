/*
 * ============================================================================
 *  MEDIUM 05 : WORD BREAK  (revisited as 1D DP)               LeetCode #139
 *  https://leetcode.com/problems/word-break/
 *  Stage 9 · Pattern 93 · 1D DP
 *  Run:  java M05_WordBreak.java
 *  Full write-up (recursion, memo, bottom-up): 09-Dynamic-Programming/90-Recursion-to-Memoization/Medium/M03_WordBreak.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    ok[j] = the first j chars can be segmented. The LAST word ends at j and starts at some i:
 *        ok[j] = OR over dictionary words w with s ending in w at j of ok[j − |w|],   ok[0] = true
 *    Looping over WORDS (not all split points) costs O(n · #words · L) and avoids building every
 *    substring — a good alternative when the dictionary is small.
 *      "leetcode", ["leet","code"] -> true      "catsandog", [...] -> false
 *
 *  APPROACH 1 · RECURSION OVER THE FIRST WORD            Time exponential
 *  APPROACH 2 · ok[j] TRYING EACH WORD AS THE LAST ONE   Time O(n · W · L)  Space O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "A prefix is breakable if some dictionary word ends exactly at its end and the part before that word
 *     is breakable."
 * ============================================================================
 */

import java.util.*;

public class M05_WordBreak {

    static boolean plain(String s, Set<String> d, int i) {
        if (i == s.length()) return true;
        for (int j = i + 1; j <= s.length(); j++) if (d.contains(s.substring(i, j)) && plain(s, d, j)) return true;
        return false;
    }

    static boolean wordBreak(String s, List<String> wordDict) {
        int n = s.length(); boolean[] ok = new boolean[n + 1]; ok[0] = true;
        for (int j = 1; j <= n; j++)
            for (String w : wordDict) {
                int i = j - w.length();
                if (i >= 0 && ok[i] && s.startsWith(w, i)) { ok[j] = true; break; }
            }
        return ok[n];
    }

    public static void main(String[] args) {
        check("example 1", true, wordBreak("leetcode", List.of("leet", "code")));
        check("example 2", true, wordBreak("applepenapple", List.of("apple", "pen")));
        check("example 3", false, wordBreak("catsandog", List.of("cats", "dog", "sand", "and", "cat")));
        Random r = new Random(442);
        for (int t = 0; t < 300; t++) {
            List<String> w = new ArrayList<>(); for (int k = 0; k < 1 + r.nextInt(4); k++) w.add(randString(r, 1 + r.nextInt(3), "ab"));
            String s = randString(r, 1 + r.nextInt(12), "ab");
            same("random", plain(s, new HashSet<>(w), 0), wordBreak(s, w));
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
