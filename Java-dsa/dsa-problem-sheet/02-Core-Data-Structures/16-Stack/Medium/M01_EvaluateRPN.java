/*
 * ============================================================================
 *  MEDIUM 01 : EVALUATE REVERSE POLISH NOTATION               LeetCode #150
 *  https://leetcode.com/problems/evaluate-reverse-polish-notation/
 *  Stage 2 · Pattern 16 · Stack
 *  Run:  java M01_EvaluateRPN.java
 * ============================================================================
 *
 *  PROBLEM
 *    Evaluate a postfix expression with + - * / (division truncates toward zero).
 *      ["2","1","+","3","*"] -> 9   ((2+1)*3)
 *      ["4","13","5","/","+"] -> 6  (4 + 13/5)
 *
 *  HOW TO THINK ABOUT IT
 *    In postfix, an operator applies to the two MOST RECENT values:
 *
 *      token  stack
 *      2      [2]
 *      1      [2, 1]
 *      +      [3]          pop 1, pop 2, push 2+1
 *      3      [3, 3]
 *      *      [9]
 *
 *    Order matters for - and /: the first pop is the RIGHT operand.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: find the first operator in the token list, replace "a b op" with the
 *       result, repeat -> O(n^2).
 *    2. Stack: numbers push; operators pop two, push the result -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — collapse the first operator repeatedly   Time O(n^2)  Space O(n)
 *  APPROACH 2 · STACK (best)                                          Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The stack always holds exactly the operands still waiting for an operator,
 *    so no rescanning is needed.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Find the first operator, combine the two tokens before it, splice the result
 *            back in, and repeat: O(n^2)."
 *    Stack: "Push numbers. On an operator pop b then a, push a op b. Java's integer division
 *            already truncates toward zero. The last value is the answer. O(n)."
 *
 *  EDGE CASES   negative numbers like "-11" (it's a number, not an operator); single number.
 * ============================================================================
 */

import java.util.*;

public class M01_EvaluateRPN {

    static boolean isOp(String s) { return s.length() == 1 && "+-*/".contains(s); }
    static int apply(int a, int b, String op) {
        return switch (op) { case "+" -> a + b; case "-" -> a - b; case "*" -> a * b; default -> a / b; };
    }

    static int evalRPNBrute(String[] tokens) {
        List<String> t = new ArrayList<>(Arrays.asList(tokens));
        while (t.size() > 1) {
            int i = 0;
            while (!isOp(t.get(i))) i++;                                 // first operator
            int v = apply(Integer.parseInt(t.get(i - 2)), Integer.parseInt(t.get(i - 1)), t.get(i));
            t.subList(i - 2, i + 1).clear();
            t.add(i - 2, String.valueOf(v));
        }
        return Integer.parseInt(t.get(0));
    }

    static int evalRPN(String[] tokens) {
        Deque<Integer> st = new ArrayDeque<>();
        for (String tok : tokens) {
            if (isOp(tok)) {
                int b = st.pop(), a = st.pop();                          // b is the right operand
                st.push(apply(a, b, tok));
            } else st.push(Integer.parseInt(tok));
        }
        return st.pop();
    }

    // random expression generator: returns RPN tokens and the value computed directly
    static int gen(Random r, int depth, List<String> out) {
        if (depth == 0 || r.nextInt(3) == 0) { int v = r.nextInt(21) - 10; out.add(String.valueOf(v)); return v; }
        int a = gen(r, depth - 1, out), b = gen(r, depth - 1, out);
        String op = "+-*/".charAt(r.nextInt(4)) + "";
        if (op.equals("/") && b == 0) op = "+";
        out.add(op);
        return apply(a, b, op);
    }

    public static void main(String[] args) {
        check("2 1 + 3 *", 9, evalRPN(new String[]{"2", "1", "+", "3", "*"}));
        check("4 13 5 / +", 6, evalRPN(new String[]{"4", "13", "5", "/", "+"}));
        check("LeetCode example 3", 22, evalRPN(new String[]{"10", "6", "9", "3", "+", "-11", "*", "/", "*", "17", "+", "5", "+"}));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            List<String> toks = new ArrayList<>();
            int want = gen(r, 4, toks);
            String[] a = toks.toArray(new String[0]);
            same("brute", want, evalRPNBrute(a));
            same("stack " + toks, want, evalRPN(a));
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
