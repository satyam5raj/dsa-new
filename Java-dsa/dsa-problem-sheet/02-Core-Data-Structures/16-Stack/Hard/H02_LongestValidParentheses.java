/*
 * ============================================================================
 *  HARD 02 : LONGEST VALID PARENTHESES                        LeetCode #32
 *  https://leetcode.com/problems/longest-valid-parentheses/
 *  Stage 2 · Pattern 16 · Stack
 *  Run:  java H02_LongestValidParentheses.java
 * ============================================================================
 *
 *  PROBLEM
 *    Length of the longest well-formed parentheses SUBSTRING.
 *      "(()" -> 2      ")()())" -> 4      "" -> 0      "()(())" -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    Stack of INDEXES, with a "base" index at the bottom = the position just
 *    before the current valid run (start with -1):
 *
 *      s     )  (  )  (  )  )
 *      i     0  1  2  3  4  5
 *      start: stack [-1]
 *      i=0 ')' pop -1 -> empty -> push 0 as the new base      [0]
 *      i=1 '(' push                                          [0,1]
 *      i=2 ')' pop 1 -> top 0 -> length 2 - 0 = 2            [0]
 *      i=3 '(' push                                          [0,3]
 *      i=4 ')' pop 3 -> length 4 - 0 = 4  ✓                  [0]
 *      i=5 ')' pop 0 -> empty -> new base 5                  [5]
 *
 *    O(1) space: scan left->right counting open/close; when equal, a valid run of
 *    2·close; when close > open, reset. Repeat right->left (catches "(()").
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every even-length substring, check validity -> O(n^3).
 *    2. DP: dp[i] = longest valid ending at i. For ')' after '(' -> dp[i-2] + 2;
 *       for "))" look at the char before the matching '(' -> O(n).
 *    3. Index stack with a base -> O(n).
 *    4. Two counters, two directions -> O(1) space.
 *
 *  APPROACH 1 · BRUTE FORCE — check every substring       Time O(n^3)  Space O(1)
 *  APPROACH 2 · DYNAMIC PROGRAMMING                       Time O(n)    Space O(n)
 *  APPROACH 3 · INDEX STACK WITH A BASE                   Time O(n)    Space O(n)
 *  APPROACH 4 · TWO COUNTERS, BOTH DIRECTIONS (best)      Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    A valid run can only be broken by an unmatched ')' (or an unclosed '(');
 *    tracking those boundaries replaces checking every substring.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:   "Check every substring with a counter: O(n^3)."
 *    DP:      "dp[i] is the longest valid substring ending at i. A ')' closing a '(' right
 *              before it gives dp[i−2]+2; a ')' after another ')' matches the '(' before
 *              that run, adding the run before it too."
 *    Stack:   "The stack bottom is the index before the current run. '(' pushes its index;
 *              ')' pops; if the stack empties, this ')' becomes the new base, otherwise the
 *              run length is i − top."
 *    Counters:"Count opens and closes left to right: equal means a valid run; more closes
 *              resets both. Then the same right to left to handle extra opens. O(1) space."
 *
 *  EDGE CASES   empty string; all '('; all ')'; valid runs separated by one bad char.
 * ============================================================================
 */

import java.util.*;

public class H02_LongestValidParentheses {

    static int brute(String s) {
        int best = 0;
        for (int i = 0; i < s.length(); i++)
            for (int j = i + 2; j <= s.length(); j += 2) {
                int open = 0;
                boolean ok = true;
                for (int k = i; k < j && ok; k++) ok = (open += s.charAt(k) == '(' ? 1 : -1) >= 0;
                if (ok && open == 0) best = Math.max(best, j - i);
            }
        return best;
    }

    static int dp(String s) {
        int n = s.length(), best = 0;
        int[] dp = new int[n];
        for (int i = 1; i < n; i++) {
            if (s.charAt(i) != ')') continue;
            if (s.charAt(i - 1) == '(') dp[i] = (i >= 2 ? dp[i - 2] : 0) + 2;
            else {
                int j = i - dp[i - 1] - 1;                         // char before the run ending at i-1
                if (j >= 0 && s.charAt(j) == '(') dp[i] = dp[i - 1] + 2 + (j >= 1 ? dp[j - 1] : 0);
            }
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    static int stack(String s) {
        Deque<Integer> st = new ArrayDeque<>();
        st.push(-1);                                               // base
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') st.push(i);
            else {
                st.pop();
                if (st.isEmpty()) st.push(i);                      // unmatched ')' -> new base
                else best = Math.max(best, i - st.peek());
            }
        }
        return best;
    }

    static int longestValidParentheses(String s) {
        int best = 0, open = 0, close = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') open++; else close++;
            if (open == close) best = Math.max(best, 2 * close);
            else if (close > open) open = close = 0;
        }
        open = close = 0;
        for (int i = s.length() - 1; i >= 0; i--) {
            if (s.charAt(i) == '(') open++; else close++;
            if (open == close) best = Math.max(best, 2 * open);
            else if (open > close) open = close = 0;
        }
        return best;
    }

    public static void main(String[] args) {
        check("(()", 2, longestValidParentheses("(()"));
        check(")()())", 4, longestValidParentheses(")()())"));
        check("empty", 0, longestValidParentheses(""));
        check("()(())", 6, longestValidParentheses("()(())"));
        Random r = new Random(10);
        for (int t = 0; t < 1000; t++) {
            String s = randString(r, r.nextInt(12), "()");
            int want = brute(s);
            same("dp " + s, want, dp(s));
            same("stack " + s, want, stack(s));
            same("counters " + s, want, longestValidParentheses(s));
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
