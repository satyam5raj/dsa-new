/*
 * ============================================================================
 *  MEDIUM 05 : MINIMUM REMOVE TO MAKE VALID PARENTHESES       LeetCode #1249
 *  https://leetcode.com/problems/minimum-remove-to-make-valid-parentheses/
 *  Stage 2 · Pattern 16 · Stack
 *  Run:  java M05_MinRemoveValidParentheses.java
 * ============================================================================
 *
 *  PROBLEM
 *    s has letters and '(' ')'. Remove the minimum number of parentheses so the
 *    result is valid; return ANY such result.
 *      "lee(t(c)o)de)" -> "lee(t(c)o)de"      "a)b(c)d" -> "ab(c)d"      "))((" -> ""
 *
 *  HOW TO THINK ABOUT IT
 *    A ')' with no open '(' to match must go. A '(' that's never closed must go.
 *    Stack of indexes of unmatched '(':
 *
 *      a ) b ( c ) d
 *        ^ ')' with empty stack -> remove index 1
 *            ( push 3      ) pop 3 (matched)
 *      leftover stack empty -> remove only index 1 -> "ab(c)d"
 *
 *    O(1)-extra variant: pass 1 left->right drops unmatched ')' (count opens);
 *    pass 2 right->left drops the excess '(' (the last unmatched ones).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: BFS over strings, removing one parenthesis per level; the first valid
 *       level is minimal -> exponential. (That's LC 301, which wants ALL answers.)
 *    2. Index stack + a set of indexes to delete -> O(n).
 *    3. Two passes with a counter -> O(n), no stack.
 *
 *  APPROACH 1 · BRUTE FORCE — BFS over removals           Time exponential  Space exponential
 *  APPROACH 2 · STACK OF '(' INDEXES (best to explain)    Time O(n)         Space O(n)
 *  APPROACH 3 · TWO PASSES WITH A COUNTER                 Time O(n)         Space O(n) output only
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    We don't need all minimal answers, just one. Unmatched parentheses are
 *    identifiable locally, so a single scan (plus cleanup) suffices.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS:   "Remove one parenthesis at a time level by level; the first valid string is
 *            minimal. Exponential."
 *    Stack: "Push the index of each '('. A ')' pops a match, or is marked for deletion if
 *            the stack is empty. Indexes left in the stack are unmatched '(' to delete too.
 *            Build the string skipping marked indexes. O(n)."
 *    Two:   "Left to right, skip ')' when no '(' is open. Then right to left, skip '(' while
 *            there are more '(' than were closed. O(n) with just counters."
 *
 *  EDGE CASES   no parentheses; all invalid "))(("; nested.
 * ============================================================================
 */

import java.util.*;

public class M05_MinRemoveValidParentheses {

    static boolean valid(String s) {
        int open = 0;
        for (char c : s.toCharArray()) { if (c == '(') open++; else if (c == ')' && --open < 0) return false; }
        return open == 0;
    }

    /** Brute: BFS, returns the max valid length (all minimal answers share it). */
    static int minRemoveBFSLength(String s) {
        Set<String> level = new HashSet<>(List.of(s));
        while (true) {
            for (String x : level) if (valid(x)) return x.length();
            Set<String> next = new HashSet<>();
            for (String x : level)
                for (int i = 0; i < x.length(); i++)
                    if (x.charAt(i) == '(' || x.charAt(i) == ')') next.add(x.substring(0, i) + x.substring(i + 1));
            level = next;
        }
    }

    static String minRemoveStack(String s) {
        Deque<Integer> open = new ArrayDeque<>();
        boolean[] drop = new boolean[s.length()];
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(') open.push(i);
            else if (c == ')') { if (open.isEmpty()) drop[i] = true; else open.pop(); }
        }
        while (!open.isEmpty()) drop[open.pop()] = true;      // never closed
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) if (!drop[i]) sb.append(s.charAt(i));
        return sb.toString();
    }

    static String minRemoveToMakeValid(String s) {
        StringBuilder sb = new StringBuilder();
        int open = 0;
        for (char c : s.toCharArray()) {                       // pass 1: drop unmatched ')'
            if (c == '(') open++;
            else if (c == ')') { if (open == 0) continue; open--; }
            sb.append(c);
        }
        StringBuilder out = new StringBuilder();
        for (int i = sb.length() - 1; i >= 0; i--) {          // pass 2: drop the last `open` '('
            char c = sb.charAt(i);
            if (c == '(' && open > 0) { open--; continue; }
            out.append(c);
        }
        return out.reverse().toString();
    }

    static boolean isSubsequence(String small, String big) {
        int i = 0;
        for (int j = 0; j < big.length() && i < small.length(); j++) if (small.charAt(i) == big.charAt(j)) i++;
        return i == small.length();
    }

    public static void main(String[] args) {
        check("lee(t(c)o)de)", "lee(t(c)o)de", minRemoveToMakeValid("lee(t(c)o)de)"));
        check("a)b(c)d", "ab(c)d", minRemoveToMakeValid("a)b(c)d"));
        check("))((", "", minRemoveToMakeValid("))(("));
        Random r = new Random(8);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, r.nextInt(9), "()a");
            int wantLen = minRemoveBFSLength(s);
            for (String got : new String[]{minRemoveStack(s), minRemoveToMakeValid(s)}) {
                same("valid " + s, true, valid(got));
                same("minimal " + s, wantLen, got.length());
                same("subsequence " + s, true, isSubsequence(got, s));
            }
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
