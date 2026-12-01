/*
 * ============================================================================
 *  EASY 01 : VALID PARENTHESES                                LeetCode #20
 *  https://leetcode.com/problems/valid-parentheses/
 *  Stage 2 · Pattern 16 · Stack
 *  Run:  java E01_ValidParentheses.java
 * ============================================================================
 *
 *  PROBLEM
 *    s contains only ()[]{}. Valid if every opener is closed by the same type, in
 *    the correct order.   "()[]{}" -> true   "(]" -> false   "([)]" -> false   "{[]}" -> true
 *
 *  HOW TO THINK ABOUT IT
 *    The LAST unclosed opener must be closed FIRST -> stack.
 *
 *      "{[]}"      {        push      stack: {
 *                  [        push      stack: { [
 *                  ]        pop [ ✓   stack: {
 *                  }        pop { ✓   stack: (empty) -> valid
 *
 *      "([)]"      (  [  then ')' pops '[' ✗ -> invalid
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: repeatedly delete "()", "[]", "{}" until the string stops changing;
 *       valid if it becomes empty -> O(n^2).
 *    2. Stack of openers -> O(n).
 *    3. Micro-trick: push the EXPECTED closer, then compare directly.
 *
 *  APPROACH 1 · BRUTE FORCE — delete adjacent pairs       Time O(n^2)  Space O(n)
 *  APPROACH 2 · STACK (best)                              Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Deleting pairs rescans the string many times; the stack resolves each closer
 *    the moment it appears.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Remove matching adjacent pairs until nothing changes; valid if empty. O(n^2)."
 *    Stack: "For an opener I push the closer I expect; for a closer I pop and compare. Any
 *            mismatch or an empty stack is invalid; at the end the stack must be empty. O(n)."
 *
 *  EDGE CASES   odd length -> false; starts with a closer; only openers.
 * ============================================================================
 */

import java.util.*;

public class E01_ValidParentheses {

    static boolean isValidBrute(String s) {
        String prev;
        do {
            prev = s;
            s = s.replace("()", "").replace("[]", "").replace("{}", "");
        } while (!s.equals(prev));
        return s.isEmpty();
    }

    static boolean isValid(String s) {
        if (s.length() % 2 == 1) return false;
        Deque<Character> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (c == '(') st.push(')');
            else if (c == '[') st.push(']');
            else if (c == '{') st.push('}');
            else if (st.isEmpty() || st.pop() != c) return false;   // closer must match the last opener
        }
        return st.isEmpty();
    }

    public static void main(String[] args) {
        check("()", true, isValid("()"));
        check("()[]{}", true, isValid("()[]{}"));
        check("(]", false, isValid("(]"));
        check("([)]", false, isValid("([)]"));
        check("{[]}", true, isValid("{[]}"));
        check("((", false, isValid("(("));
        Random r = new Random(1);
        for (int t = 0; t < 2000; t++) {
            String s = randString(r, r.nextInt(9), "()[]{}");
            same(s, isValidBrute(s), isValid(s));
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
