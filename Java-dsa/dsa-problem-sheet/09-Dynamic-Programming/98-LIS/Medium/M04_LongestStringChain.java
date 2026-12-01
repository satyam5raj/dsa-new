/*
 * ============================================================================
 *  MEDIUM 04 : LONGEST STRING CHAIN                           LeetCode #1048
 *  https://leetcode.com/problems/longest-string-chain/
 *  Stage 9 · Pattern 98 · LIS
 *  Run:  java M04_LongestStringChain.java
 * ============================================================================
 *
 *  PROBLEM
 *    wordA is a predecessor of wordB if inserting exactly one letter anywhere in A gives B. Longest chain
 *    w1 -> w2 -> ... using words from the list (n <= 1000, length <= 16).
 *      ["a","b","ba","bca","bda","bdca"] -> 4 (a -> ba -> bda -> bdca)
 *      ["xbc","pcxbcf","xb","cxbc","pcxbc"] -> 5
 *      ["abcd","dbqca"] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    LIS where "a can precede b" replaces "<". Sort by length so predecessors come first.
 *    Checking every earlier word is O(n^2 · L). Better: a word of length L has only L possible
 *    predecessors (delete one char) — look each up in a map word -> best chain ending there.
 *
 *  APPROACH 1 · DFS FROM EVERY WORD, TRYING EVERY LONGER WORD   exponential without memo
 *  APPROACH 2 · SORT + O(n^2) PREDECESSOR CHECKS               Time O(n^2 · L)
 *  APPROACH 3 · SORT + DELETE-ONE-CHAR LOOKUPS (best)          Time O(n · L^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "It's a longest chain with a custom link. Process words shortest first; for each word, try deleting
 *     each character and look the result up in a map of best chain lengths. That's L lookups per word
 *     instead of comparing against all earlier words."
 *
 *  EDGE CASES   duplicates of the same length don't chain; single word -> 1.
 * ============================================================================
 */

import java.util.*;

public class M04_LongestStringChain {

    static boolean pred(String a, String b) {
        if (a.length() + 1 != b.length()) return false;
        int i = 0, j = 0; boolean skipped = false;
        while (i < a.length() && j < b.length()) { if (a.charAt(i) == b.charAt(j)) { i++; j++; } else if (!skipped) { skipped = true; j++; } else return false; }
        return true;
    }

    static int dfs(String[] w, int i) { int best = 1; for (int j = 0; j < w.length; j++) if (pred(w[i], w[j])) best = Math.max(best, 1 + dfs(w, j)); return best; }
    static int brute(String[] w) { int b = 0; for (int i = 0; i < w.length; i++) b = Math.max(b, dfs(w, i)); return b; }

    static int quadratic(String[] words) {
        String[] w = words.clone(); Arrays.sort(w, Comparator.comparingInt(String::length));
        int n = w.length, best = 0; int[] dp = new int[n];
        for (int i = 0; i < n; i++) { dp[i] = 1; for (int j = 0; j < i; j++) if (pred(w[j], w[i])) dp[i] = Math.max(dp[i], dp[j] + 1); best = Math.max(best, dp[i]); }
        return best;
    }

    static int longestStrChain(String[] words) {
        String[] w = words.clone(); Arrays.sort(w, Comparator.comparingInt(String::length));
        Map<String, Integer> best = new HashMap<>(); int ans = 0;
        for (String s : w) {
            int cur = 1;
            for (int k = 0; k < s.length(); k++) cur = Math.max(cur, best.getOrDefault(s.substring(0, k) + s.substring(k + 1), 0) + 1);
            best.put(s, Math.max(best.getOrDefault(s, 0), cur));
            ans = Math.max(ans, cur);
        }
        return ans;
    }

    public static void main(String[] args) {
        check("example 1", 4, longestStrChain(new String[]{"a", "b", "ba", "bca", "bda", "bdca"}));
        check("example 2", 5, longestStrChain(new String[]{"xbc", "pcxbcf", "xb", "cxbc", "pcxbc"}));
        check("example 3", 1, longestStrChain(new String[]{"abcd", "dbqca"}));
        Random r = new Random(474);
        for (int t = 0; t < 300; t++) {
            String[] w = new String[1 + r.nextInt(8)]; for (int i = 0; i < w.length; i++) w[i] = randString(r, 1 + r.nextInt(4), "ab");
            int want = brute(w);
            same("n^2", want, quadratic(w)); same("lookups", want, longestStrChain(w));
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
