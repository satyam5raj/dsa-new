/*
 * ============================================================================
 *  MEDIUM 01 : GENERATE PARENTHESES                           LeetCode #22
 *  https://leetcode.com/problems/generate-parentheses/
 *  Stage 4 · Pattern 36 · Combinations
 *  Run:  java M01_GenerateParentheses.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return all well-formed strings of n pairs of parentheses.
 *      n=3 -> ["((()))","(()())","(())()","()(())","()()()"]
 *
 *  HOW TO THINK ABOUT IT
 *    It's choosing WHERE the n '(' go among 2n positions, but only choices that keep
 *    the string valid. Build left to right with two counters:
 *      - add '(' if open < n
 *      - add ')' if close < open   (never close more than opened)
 *    Every leaf is valid, so nothing is generated and thrown away.
 *
 *                  (
 *            ((        ()
 *         (((  (()    ()(
 *        ...
 *
 *    Catalan view: every valid string is "(" + A + ")" + B where A and B are valid
 *    strings with i and n-1-i pairs. Build bottom-up for 0..n.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all 2^(2n) strings of '(' and ')', keep the valid ones -> O(n · 4^n).
 *    2. Backtracking with open/close counts -> O(n · Catalan(n)) ≈ O(4^n / sqrt n).
 *    3. Closure-number DP: "(" + left + ")" + right.
 *
 *  APPROACH 1 · BRUTE FORCE — all strings, filter          Time O(n · 4^n)
 *  APPROACH 2 · BACKTRACKING WITH COUNTS (best)            Time O(n · C_n)   Space O(n)
 *  APPROACH 3 · CATALAN DP (closure number)                Time O(n · C_n)   Space O(output)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    For n = 8: 65536 strings vs 1430 valid ones. The counters prune every invalid
 *    prefix the moment it appears.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Generate every string of length 2n and test it with a balance counter."
 *    Back:  "Build the string left to right: I may open if fewer than n are open, and close if
 *            closes < opens. Those two rules keep every prefix valid, so every completed string
 *            is an answer."
 *    DP:    "A valid string starts with '(' matched by some ')': '(' + inside + ')' + after,
 *            where inside has i pairs and after has n−1−i pairs."
 *
 *  EDGE CASES   n = 1 -> ["()"].
 * ============================================================================
 */

import java.util.*;

public class M01_GenerateParentheses {

    static List<String> generateBrute(int n) {
        List<String> res = new ArrayList<>();
        for (int mask = 0; mask < (1 << 2 * n); mask++) {
            StringBuilder sb = new StringBuilder();
            int bal = 0;
            boolean ok = true;
            for (int i = 0; i < 2 * n; i++) {
                boolean open = (mask >> i & 1) == 1;
                sb.append(open ? '(' : ')');
                if ((bal += open ? 1 : -1) < 0) ok = false;
            }
            if (ok && bal == 0) res.add(sb.toString());
        }
        Collections.sort(res);
        return res;
    }

    static List<String> generateParenthesis(int n) {
        List<String> res = new ArrayList<>();
        dfs(n, 0, 0, new StringBuilder(), res);
        Collections.sort(res);
        return res;
    }
    private static void dfs(int n, int open, int close, StringBuilder sb, List<String> res) {
        if (sb.length() == 2 * n) { res.add(sb.toString()); return; }
        if (open < n) { sb.append('('); dfs(n, open + 1, close, sb, res); sb.deleteCharAt(sb.length() - 1); }
        if (close < open) { sb.append(')'); dfs(n, open, close + 1, sb, res); sb.deleteCharAt(sb.length() - 1); }
    }

    static List<String> generateDP(int n) {
        List<List<String>> dp = new ArrayList<>();
        dp.add(List.of(""));
        for (int k = 1; k <= n; k++) {
            List<String> cur = new ArrayList<>();
            for (int i = 0; i < k; i++)
                for (String in : dp.get(i)) for (String after : dp.get(k - 1 - i)) cur.add("(" + in + ")" + after);
            dp.add(cur);
        }
        List<String> res = new ArrayList<>(dp.get(n));
        Collections.sort(res);
        return res;
    }

    public static void main(String[] args) {
        check("n=3", List.of("((()))", "(()())", "(())()", "()(())", "()()()"), generateParenthesis(3));
        check("n=1", List.of("()"), generateParenthesis(1));
        check("n=8 count (Catalan)", 1430, generateParenthesis(8).size());
        for (int n = 1; n <= 8; n++) {
            List<String> want = generateBrute(n);
            same("backtracking n=" + n, want, generateParenthesis(n));
            same("dp n=" + n, want, generateDP(n));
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
