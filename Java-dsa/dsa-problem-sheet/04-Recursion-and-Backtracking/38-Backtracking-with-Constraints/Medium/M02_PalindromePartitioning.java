/*
 * ============================================================================
 *  MEDIUM 02 : PALINDROME PARTITIONING                        LeetCode #131
 *  https://leetcode.com/problems/palindrome-partitioning/
 *  Stage 4 · Pattern 38 · Backtracking with Constraints
 *  Run:  java M02_PalindromePartitioning.java
 * ============================================================================
 *
 *  PROBLEM
 *    Partition s so that every piece is a palindrome. Return all such partitions.
 *      "aab" -> [["a","a","b"],["aa","b"]]       "a" -> [["a"]]
 *
 *  HOW TO THINK ABOUT IT
 *    Choose the FIRST piece s[start..end]; it must be a palindrome (constraint);
 *    then partition the rest recursively.
 *
 *      "aab": first piece "a" ✓ -> partition "ab": "a" ✓ -> "b" ✓  => [a,a,b]
 *                                                "ab" ✗
 *             first piece "aa" ✓ -> partition "b" => [aa,b]
 *             first piece "aab" ✗
 *
 *    Each palindrome check is O(n); precompute pal[i][j] once with DP:
 *        pal[i][j] = s[i] == s[j] && (j - i < 2 || pal[i+1][j-1])
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: each of the n-1 gaps is cut or not (2^(n-1) partitions), keep those whose
 *       pieces are all palindromes.
 *    2. Backtracking: only extend with palindromic prefixes (checked on the fly).
 *    3. Backtracking + O(1) palindrome lookups from a DP table.
 *
 *  APPROACH 1 · BRUTE FORCE — every cut mask              Time O(n · 2^n)
 *  APPROACH 2 · BACKTRACKING, CHECK ON THE FLY            Time O(n · 2^n) worst, pruned
 *  APPROACH 3 · BACKTRACKING + PALINDROME TABLE (best)    Time O(n^2 + output)  Space O(n^2)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Non-palindromic prefixes end a branch immediately, and each check is a table lookup.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every set of cut positions and keep partitions made of palindromes."
 *    Back:  "From start, try every end; if s[start..end] is a palindrome, take it and partition
 *            the rest. Record when start reaches the end."
 *    Table: "Precompute pal[i][j] with DP (outer characters equal and inside is a palindrome) so
 *            each check is O(1)."
 *
 *  EDGE CASES   single character; all equal characters (2^(n-1) partitions).
 * ============================================================================
 */

import java.util.*;

public class M02_PalindromePartitioning {

    static boolean isPal(String s, int i, int j) { while (i < j) if (s.charAt(i++) != s.charAt(j--)) return false; return true; }

    static List<List<String>> partitionBrute(String s) {
        int n = s.length();
        List<List<String>> res = new ArrayList<>();
        for (int mask = 0; mask < (1 << (n - 1)); mask++) {          // bit g set = cut after position g
            List<String> parts = new ArrayList<>();
            int start = 0;
            boolean ok = true;
            for (int g = 0; g < n; g++)
                if (g == n - 1 || (mask >> g & 1) == 1) {
                    if (!isPal(s, start, g)) { ok = false; break; }
                    parts.add(s.substring(start, g + 1));
                    start = g + 1;
                }
            if (ok) res.add(parts);
        }
        return canon(res);
    }

    static List<List<String>> partitionOnTheFly(String s) {
        List<List<String>> res = new ArrayList<>();
        dfs(s, 0, new ArrayList<>(), res, null);
        return canon(res);
    }

    static List<List<String>> partition(String s) {
        int n = s.length();
        boolean[][] pal = new boolean[n][n];
        for (int i = n - 1; i >= 0; i--)
            for (int j = i; j < n; j++)
                pal[i][j] = s.charAt(i) == s.charAt(j) && (j - i < 2 || pal[i + 1][j - 1]);
        List<List<String>> res = new ArrayList<>();
        dfs(s, 0, new ArrayList<>(), res, pal);
        return canon(res);
    }
    private static void dfs(String s, int start, List<String> path, List<List<String>> res, boolean[][] pal) {
        if (start == s.length()) { res.add(new ArrayList<>(path)); return; }
        for (int end = start; end < s.length(); end++) {
            boolean ok = pal != null ? pal[start][end] : isPal(s, start, end);
            if (!ok) continue;                                        // constraint
            path.add(s.substring(start, end + 1));
            dfs(s, end + 1, path, res, pal);
            path.remove(path.size() - 1);
        }
    }

    static List<List<String>> canon(List<List<String>> x) { List<List<String>> c = new ArrayList<>(x); c.sort(Comparator.comparing(Object::toString)); return c; }

    public static void main(String[] args) {
        check("aab", canon(List.of(List.of("a", "a", "b"), List.of("aa", "b"))), partition("aab"));
        check("a", List.of(List.of("a")), partition("a"));
        Random r = new Random(3);
        for (int t = 0; t < 300; t++) {
            String s = randString(r, 1 + r.nextInt(10), "ab");
            List<List<String>> want = partitionBrute(s);
            same("on the fly " + s, want, partitionOnTheFly(s));
            same("table", want, partition(s));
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
