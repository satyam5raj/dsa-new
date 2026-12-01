/*
 * ============================================================================
 *  MEDIUM 02 : DIFFERENT WAYS TO ADD PARENTHESES              LeetCode #241
 *  https://leetcode.com/problems/different-ways-to-add-parentheses/
 *  Stage 3 · Pattern 30 · Divide and Conquer
 *  Run:  java M02_DifferentWaysAddParentheses.java
 * ============================================================================
 *
 *  PROBLEM
 *    expression has non-negative integers and + - *. Return the results of EVERY
 *    way to fully parenthesise it (duplicates included, any order).
 *      "2-1-1" -> [0, 2]        "2*3-4*5" -> [-34, -14, -10, -10, 10]
 *
 *  HOW TO THINK ABOUT IT
 *    Every parenthesisation has a LAST operator applied. Split there:
 *        ways(expr) = for each operator op at position i:
 *                       for a in ways(left part), b in ways(right part): a op b
 *
 *      "2*3-4*5"   split at '-':  ways("2*3") = [6]   ways("4*5") = [20]  -> 6-20 = -14
 *                  split at first '*': 2 * ways("3-4*5") = 2 * [-17, -5] -> -34, -10
 *                  split at last '*':  ways("2*3-4") * 5 = [2, -2] * 5 -> 10, -10
 *
 *    The same substrings are solved many times -> memoize by (start, end).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Plain D&C recursion on the string -> exponential (Catalan number of results).
 *    2. Memoize results per substring range.
 *    3. Bottom-up DP over token ranges (interval DP).
 *    The output itself can be exponential in size, so nothing beats that bound.
 *
 *  APPROACH 1 · PLAIN DIVIDE AND CONQUER                  Time exponential (repeats work)
 *  APPROACH 2 · D&C + MEMOIZATION (best to explain)       Time ~ output size × splits
 *  APPROACH 3 · BOTTOM-UP INTERVAL DP                     same complexity, no recursion
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    "2*3" is solved once and reused by every larger expression containing it.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    D&C:  "Pick the operator evaluated last; recursively get all values of the left and right
 *           sides and combine every pair. Base case: a lone number."
 *    Memo: "Subexpressions repeat, so I cache results by (i, j) over the token list."
 *    DP:   "Fill results for token ranges of increasing length: dp[i][j] combines dp[i][k] and
 *           dp[k+1][j] for every operator between them."
 *
 *  EDGE CASES   a single number; multi-digit numbers like "11"; many operators.
 * ============================================================================
 */

import java.util.*;

public class M02_DifferentWaysAddParentheses {

    static int apply(int a, int b, char op) { return op == '+' ? a + b : op == '-' ? a - b : a * b; }

    // APPROACH 1: plain recursion on the string
    static List<Integer> diffWaysPlain(String e) {
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < e.length(); i++) {
            char c = e.charAt(i);
            if (c == '+' || c == '-' || c == '*')
                for (int a : diffWaysPlain(e.substring(0, i)))
                    for (int b : diffWaysPlain(e.substring(i + 1))) res.add(apply(a, b, c));
        }
        if (res.isEmpty()) res.add(Integer.parseInt(e));          // no operator: a number
        return res;
    }

    // tokenise: nums[0..k], ops[0..k-1]
    static List<Integer> nums; static List<Character> ops;
    static void tokenise(String e) {
        nums = new ArrayList<>(); ops = new ArrayList<>();
        int v = 0;
        for (char c : e.toCharArray()) { if (Character.isDigit(c)) v = v * 10 + (c - '0'); else { nums.add(v); ops.add(c); v = 0; } }
        nums.add(v);
    }

    // APPROACH 2: memoized D&C over token ranges
    static List<Integer> diffWaysToCompute(String e) {
        tokenise(e);
        int n = nums.size();
        return memo(0, n - 1, new HashMap<>());
    }
    private static List<Integer> memo(int i, int j, Map<Integer, List<Integer>> cache) {
        int key = i * 1000 + j;
        if (cache.containsKey(key)) return cache.get(key);
        List<Integer> res = new ArrayList<>();
        if (i == j) res.add(nums.get(i));
        for (int k = i; k < j; k++)                              // ops.get(k) sits between nums k and k+1
            for (int a : memo(i, k, cache)) for (int b : memo(k + 1, j, cache)) res.add(apply(a, b, ops.get(k)));
        cache.put(key, res);
        return res;
    }

    // APPROACH 3: bottom-up interval DP
    static List<Integer> diffWaysDP(String e) {
        tokenise(e);
        int n = nums.size();
        List<Integer>[][] dp = new List[n][n];
        for (int i = 0; i < n; i++) dp[i][i] = new ArrayList<>(List.of(nums.get(i)));
        for (int len = 2; len <= n; len++)
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                dp[i][j] = new ArrayList<>();
                for (int k = i; k < j; k++)
                    for (int a : dp[i][k]) for (int b : dp[k + 1][j]) dp[i][j].add(apply(a, b, ops.get(k)));
            }
        return dp[0][n - 1];
    }

    static List<Integer> sorted(List<Integer> l) { List<Integer> c = new ArrayList<>(l); Collections.sort(c); return c; }

    public static void main(String[] args) {
        check("2-1-1", List.of(0, 2), sorted(diffWaysToCompute("2-1-1")));
        check("2*3-4*5", List.of(-34, -14, -10, -10, 10), sorted(diffWaysToCompute("2*3-4*5")));
        check("11", List.of(11), diffWaysToCompute("11"));
        Random r = new Random(4);
        for (int t = 0; t < 300; t++) {
            StringBuilder sb = new StringBuilder().append(r.nextInt(12));
            for (int k = r.nextInt(5); k > 0; k--) sb.append("+-*".charAt(r.nextInt(3))).append(r.nextInt(12));
            String e = sb.toString();
            List<Integer> want = sorted(diffWaysPlain(e));
            same("memo " + e, want, sorted(diffWaysToCompute(e)));
            same("dp " + e, want, sorted(diffWaysDP(e)));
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
