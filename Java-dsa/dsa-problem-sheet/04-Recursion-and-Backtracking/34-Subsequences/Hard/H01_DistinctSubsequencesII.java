/*
 * ============================================================================
 *  HARD 01 : DISTINCT SUBSEQUENCES II                         LeetCode #940
 *  https://leetcode.com/problems/distinct-subsequences-ii/
 *  Stage 4 · Pattern 34 · Subsequences
 *  Run:  java H01_DistinctSubsequencesII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count DISTINCT non-empty subsequences of s, mod 10^9 + 7. |s| <= 2000.
 *      "abc" -> 7      "aba" -> 6      "aaa" -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Let total = number of distinct subsequences (including empty) of the prefix so far.
 *    Appending character c: every existing subsequence can be extended by c, so
 *    total doubles... but some of those extensions already existed: exactly the ones
 *    created the LAST time we appended c (they ended with c the same way). Subtract them:
 *
 *        newTotal = 2 · total - addedLastTime[c]
 *        addedLastTime[c] = total            (the subsequences we just extended with c)
 *
 *      "aba":  start total = 1 {""}
 *      'a': total = 2·1 - 0 = 2     {"", a}             last[a] = 1
 *      'b': total = 2·2 - 0 = 4     {"", a, b, ab}      last[b] = 2
 *      'a': total = 2·4 - 1 = 7     ("a" from "" + a already existed) last[a] = 4
 *      answer = 7 - 1 (empty) = 6
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: generate all 2^n subsequences into a HashSet -> exponential.
 *    2. DP with the "subtract what this character added last time" correction -> O(n),
 *       O(26) space.
 *
 *  APPROACH 1 · BRUTE FORCE — HashSet of all subsequences   Time O(n · 2^n)  Space O(2^n)
 *  APPROACH 2 · COUNTING DP WITH LAST-OCCURRENCE (best)     Time O(n)        Space O(26)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The DP counts subsequences by how they END instead of listing them, and the only
 *    duplicates come from the previous time the same character was appended.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Put every subsequence into a set and count it: exponential."
 *    DP:    "Adding character c doubles the count (every subsequence with or without c), except
 *            the ones ending in c that were already created the previous time c appeared; I
 *            remember that amount per letter and subtract it. Finally drop the empty one."
 *
 *  EDGE CASES   all same letters ("aaa" -> 3); the mod (keep values non-negative).
 * ============================================================================
 */

import java.util.*;

public class H01_DistinctSubsequencesII {

    static final long MOD = 1_000_000_007L;

    static int distinctBrute(String s) {
        Set<String> set = new HashSet<>();
        int n = s.length();
        for (int mask = 1; mask < (1 << n); mask++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) sb.append(s.charAt(i));
            set.add(sb.toString());
        }
        return set.size();
    }

    static int distinctSubseqII(String s) {
        long total = 1;                                    // includes the empty subsequence
        long[] last = new long[26];
        for (char ch : s.toCharArray()) {
            int c = ch - 'a';
            long added = total;                            // subsequences we extend with c now
            total = ((2 * total - last[c]) % MOD + MOD) % MOD;
            last[c] = added;
        }
        return (int) ((total - 1 + MOD) % MOD);            // remove the empty subsequence
    }

    public static void main(String[] args) {
        check("abc", 7, distinctSubseqII("abc"));
        check("aba", 6, distinctSubseqII("aba"));
        check("aaa", 3, distinctSubseqII("aaa"));
        Random r = new Random(7);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, 1 + r.nextInt(12), "abc");
            same(s, distinctBrute(s), distinctSubseqII(s));
        }
        check("long input runs (mod)", true, distinctSubseqII("abcdefghij".repeat(200)) >= 0);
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
