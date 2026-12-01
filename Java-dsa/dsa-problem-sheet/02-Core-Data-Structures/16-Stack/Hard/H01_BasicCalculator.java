/*
 * ============================================================================
 *  HARD 01 : BASIC CALCULATOR                                 LeetCode #224
 *  https://leetcode.com/problems/basic-calculator/
 *  Stage 2 · Pattern 16 · Stack
 *  Run:  java H01_BasicCalculator.java
 * ============================================================================
 *
 *  PROBLEM
 *    Evaluate a valid expression with digits, '+', '-', '(', ')', spaces.
 *    '-' can be unary ("-(2+3)", "-1"). No eval() allowed.
 *      "1 + 1" -> 2      " 2-1 + 2 " -> 3      "(1+(4+5+2)-3)+(6+8)" -> 23
 *
 *  HOW TO THINK ABOUT IT
 *    With only + and -, every number is simply ADDED with a sign. The sign of a
 *    number = its own sign × the signs of all enclosing parentheses.
 *    Keep a running `result` and `sign`. On '(' push (result, sign) and start a
 *    fresh sub-result; on ')' combine: result = savedResult + savedSign × result.
 *
 *      "1 - (2 + 3)"
 *      1      result = 1
 *      -      sign = -1
 *      (      push (1, -1); result = 0, sign = +1
 *      2 + 3  result = 5
 *      )      pop: result = 1 + (-1) × 5 = -4
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Recursive descent: expr := term (('+'|'-') term)*, term := number | '(' expr ')'
 *       | '-' term. Clean and extensible (add * / later).
 *    2. Single pass with a stack of (result, sign) at each '(' -> O(n).
 *    3. Mention LC 227 (* and /) and LC 772 (both) as follow-ups.
 *
 *  APPROACH 1 · RECURSIVE DESCENT PARSER                  Time O(n)  Space O(depth)
 *  APPROACH 2 · RESULT/SIGN STACK (best for + - only)     Time O(n)  Space O(depth)
 *  (Both are linear; the "brute" view here is building a full parse tree / converting
 *   to postfix first, which costs extra passes and memory.)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    No tokens list, no tree: one scan, the stack only stores context at each '('.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Parser: "A small grammar: an expression is terms joined by + or −, a term is a number,
 *             a parenthesised expression, or a unary minus term. Each function consumes
 *             characters and returns a value."
 *    Stack:  "Since only + and − exist, I accumulate result += sign × number. At '(' I push
 *             the current result and the sign before it, then reset. At ')' I compute
 *             pushedResult + pushedSign × result. Multi-digit numbers are accumulated.
 *             O(n) time."
 *
 *  EDGE CASES   unary minus at the start or after "("; nested parentheses; spaces; long numbers.
 *               LC guarantees no two consecutive operators ("1 - -2" never appears), which the
 *               sign-stack version relies on; the parser would handle it anyway.
 * ============================================================================
 */

import java.util.*;

public class H01_BasicCalculator {

    // APPROACH 1: recursive descent
    static String src; static int pos;
    static int calculateParser(String s) { src = s.replace(" ", ""); pos = 0; return expr(); }
    private static int expr() {
        int v = term();
        while (pos < src.length() && (src.charAt(pos) == '+' || src.charAt(pos) == '-'))
            v = src.charAt(pos++) == '+' ? v + term() : v - term();
        return v;
    }
    private static int term() {
        char c = src.charAt(pos);
        if (c == '-') { pos++; return -term(); }                 // unary minus
        if (c == '(') { pos++; int v = expr(); pos++; return v; } // skip ')'
        int v = 0;
        while (pos < src.length() && Character.isDigit(src.charAt(pos))) v = v * 10 + (src.charAt(pos++) - '0');
        return v;
    }

    // APPROACH 2: running result + sign, stack at each '('
    static int calculate(String s) {
        Deque<Integer> st = new ArrayDeque<>();
        int result = 0, sign = 1, num = 0;
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) num = num * 10 + (c - '0');
            else if (c == '+' || c == '-') { result += sign * num; num = 0; sign = c == '+' ? 1 : -1; }
            else if (c == '(') { st.push(result); st.push(sign); result = 0; sign = 1; }
            else if (c == ')') {
                result += sign * num; num = 0;
                int savedSign = st.pop(), savedResult = st.pop();
                result = savedResult + savedSign * result;
            }
        }
        return result + sign * num;
    }

    // generator: random VALID expression (LC guarantees no two consecutive operators) and its value
    static int gen(Random r, int depth, StringBuilder sb, boolean unaryOk) {
        int v = atom(r, depth, sb, unaryOk);                     // unary minus only at the start of an expression
        for (int k = r.nextInt(3); k > 0; k--) {
            boolean plus = r.nextBoolean();
            sb.append(r.nextBoolean() ? " " : "").append(plus ? '+' : '-').append(r.nextBoolean() ? " " : "");
            int w = atom(r, depth, sb, false);                   // never "- -x"
            v = plus ? v + w : v - w;
        }
        return v;
    }
    static int atom(Random r, int depth, StringBuilder sb, boolean unaryOk) {
        int k = r.nextInt(4);
        if (k == 0 && depth > 0) { sb.append('('); int v = gen(r, depth - 1, sb, true); sb.append(')'); return v; }
        if (k == 1 && depth > 0 && unaryOk) { sb.append("-("); int v = gen(r, depth - 1, sb, true); sb.append(')'); return -v; }
        int v = r.nextInt(r.nextInt(4) == 0 ? 10000 : 10);
        if (k == 2 && unaryOk) { sb.append('-').append(v); return -v; }   // "-7" at the start of an expression
        sb.append(v);
        return v;
    }

    public static void main(String[] args) {
        check("1 + 1", 2, calculate("1 + 1"));
        check(" 2-1 + 2 ", 3, calculate(" 2-1 + 2 "));
        check("(1+(4+5+2)-3)+(6+8)", 23, calculate("(1+(4+5+2)-3)+(6+8)"));
        check("-(2+3)", -5, calculate("-(2+3)"));
        check("1-(     -2)", 3, calculate("1-(     -2)"));
        Random r = new Random(9);
        for (int t = 0; t < 800; t++) {
            StringBuilder sb = new StringBuilder();
            int want = gen(r, 3, sb, true);
            String s = sb.toString();
            same("parser " + s, want, calculateParser(s));
            same("stack " + s, want, calculate(s));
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
