/*
 * ============================================================================
 *  HARD 01 : COUNT SORTED VOWEL STRINGS                       LeetCode #1641
 *  https://leetcode.com/problems/count-sorted-vowel-strings/
 *  Stage 4 · Pattern 36 · Combinations
 *  Run:  java H01_CountSortedVowelStrings.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count strings of length n made of vowels (a,e,i,o,u) that are lexicographically
 *    sorted (each char >= the previous one).
 *      n=1 -> 5     n=2 -> 15     n=33 -> 66045
 *
 *  HOW TO THINK ABOUT IT
 *    A sorted string is determined by HOW MANY of each vowel it uses: a multiset of
 *    size n from 5 kinds. "Combinations with repetition" = stars and bars:
 *        C(n + 5 - 1, 5 - 1) = C(n + 4, 4)
 *
 *      n=2: C(6,4) = 15  (aa ae ai ao au ee ei eo eu ii io iu oo ou uu)
 *
 *    DP view: dp[v] = number of sorted strings of the current length whose FIRST vowel
 *    is v. Prepending v to a string is allowed when its first vowel is >= v, so
 *    one more character gives new[v] = Σ_{w >= v} old[w] (a suffix sum).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: backtracking that only appends vowels >= the last one; count leaves.
 *       -> O(answer) ~ O(n^4).
 *    2. DP over (length, last vowel) -> O(5n).
 *    3. Combinatorics: C(n+4, 4) -> O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — backtracking count          Time O(n^4)   Space O(n)
 *  APPROACH 2 · DP ON LAST VOWEL                          Time O(5n)    Space O(5)
 *  APPROACH 3 · STARS AND BARS C(n+4, 4) (best)           Time O(1)     Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The order inside a sorted string is forced, so only the counts matter; counting
 *    multisets has a closed formula.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Build strings choosing each next vowel no smaller than the last; count complete ones."
 *    DP:    "dp[v] counts sorted strings starting with v; growing by one character, new dp[v]
 *            is the sum of old dp[w] for w >= v."
 *    Math:  "Choosing a sorted string = choosing how many of each of 5 vowels, summing to n:
 *            stars and bars gives C(n+4, 4) = (n+1)(n+2)(n+3)(n+4)/24."
 *
 *  EDGE CASES   n = 1 -> 5.
 * ============================================================================
 */

import java.util.*;

public class H01_CountSortedVowelStrings {

    static int countBrute(int n) { return dfs(n, 0); }
    private static int dfs(int left, int minVowel) {
        if (left == 0) return 1;
        int c = 0;
        for (int v = minVowel; v < 5; v++) c += dfs(left - 1, v);   // never go back to a smaller vowel
        return c;
    }

    static int countDP(int n) {
        int[] dp = {1, 1, 1, 1, 1};                       // length 1: one string starting with each vowel
        for (int len = 2; len <= n; len++)
            for (int v = 3; v >= 0; v--) dp[v] += dp[v + 1]; // new dp[v] = Σ old dp[w] for w >= v
        int s = 0;
        for (int x : dp) s += x;
        return s;
    }

    static int countVowelStrings(int n) { return (n + 1) * (n + 2) * (n + 3) * (n + 4) / 24; }

    public static void main(String[] args) {
        check("n=1", 5, countVowelStrings(1));
        check("n=2", 15, countVowelStrings(2));
        check("n=33", 66045, countVowelStrings(33));
        for (int n = 1; n <= 30; n++) {
            int want = countBrute(n);
            same("dp n=" + n, want, countDP(n));
            same("math n=" + n, want, countVowelStrings(n));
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
