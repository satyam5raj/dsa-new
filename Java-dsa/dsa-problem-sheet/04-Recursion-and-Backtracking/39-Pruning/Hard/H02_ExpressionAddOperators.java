/*
 * ============================================================================
 *  HARD 02 : EXPRESSION ADD OPERATORS                         LeetCode #282
 *  https://leetcode.com/problems/expression-add-operators/
 *  Stage 4 · Pattern 39 · Pruning
 *  Run:  java H02_ExpressionAddOperators.java
 * ============================================================================
 *
 *  PROBLEM
 *    Insert '+', '-', '*' (or nothing) between the digits of num so the expression
 *    evaluates to target. Operands can't have leading zeros. Return all expressions.
 *      "123", 6 -> ["1*2*3","1+2+3"]     "232", 8 -> ["2*3+2","2+3*2"]
 *      "3456237490", 9191 -> []          "105", 5 -> ["1*0+5","10-5"]
 *
 *  HOW TO THINK ABOUT IT
 *    Between each pair of digits there are 4 choices -> 4^(n-1) expressions.
 *    Brute: build every string, then PARSE it with operator precedence. Wasteful: the
 *    same prefix is re-evaluated in every expression that shares it.
 *
 *    Evaluate WHILE building: keep `value` (the expression so far) and `last` (the last
 *    multiplicative term, signed). Multiplication binds tighter, so '*' must undo the
 *    last term and redo it multiplied:
 *        '+' x :  value + x,              last = x
 *        '-' x :  value - x,              last = -x
 *        '*' x :  value - last + last*x,  last = last*x
 *
 *        "1+2*3":  1 -> (+2) value 3, last 2 -> (*3) value 3-2+6 = 7, last 6 ✓
 *
 *    Pruning: an operand starting with '0' can only be "0" itself -> stop extending.
 *    Use long arithmetic (products of up to 10-digit numbers overflow int).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Generate all 4^(n-1) strings, evaluate each with a precedence parser.
 *    2. DFS choosing the next operand (any length) and operator, carrying value/last.
 *
 *  APPROACH 1 · BRUTE FORCE — build + parse                Time O(n · 4^n)
 *  APPROACH 2 · DFS WITH RUNNING VALUE & LAST (best)       Time O(4^n) (output-bound)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each node does O(1) arithmetic instead of re-parsing the full string at each leaf;
 *    leading-zero branches are cut immediately.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Every gap gets one of +, −, *, or nothing; evaluate each candidate with a small
 *            stack-based parser that does * first."
 *    DFS:   "I pick the next operand num[i..j] and the operator before it. I track the total and
 *            the last term; for '*' I subtract the last term and add last·operand, which applies
 *            precedence without a parser. Operands with a leading zero stop at length 1."
 *
 *  EDGE CASES   leading zeros ("105"); overflow (long); single digit equal / not equal to target.
 * ============================================================================
 */

import java.util.*;

public class H02_ExpressionAddOperators {

    static List<String> brute(String num, int target) {
        List<String> res = new ArrayList<>();
        int gaps = num.length() - 1;
        int total = 1;
        for (int g = 0; g < gaps; g++) total *= 4;
        String ops = " +-*";                                       // ' ' = no operator (concatenate)
        for (int code = 0; code < total; code++) {
            StringBuilder sb = new StringBuilder().append(num.charAt(0));
            int c = code;
            for (int g = 0; g < gaps; g++) { char op = ops.charAt(c % 4); c /= 4; if (op != ' ') sb.append(op); sb.append(num.charAt(g + 1)); }
            String e = sb.toString();
            if (noLeadingZeros(e) && eval(e) == target) res.add(e);
        }
        Collections.sort(res);
        return res;
    }
    static boolean noLeadingZeros(String e) {
        for (String operand : e.split("[+\\-*]")) if (operand.length() > 1 && operand.charAt(0) == '0') return false;
        return true;
    }
    static long eval(String e) {                                   // precedence parser: sum of products
        long sum = 0, product = 1;
        int i = 0;
        char pendingSign = '+';
        while (i < e.length()) {
            long n = 0;
            while (i < e.length() && Character.isDigit(e.charAt(i))) n = n * 10 + (e.charAt(i++) - '0');
            product *= n;
            if (i == e.length() || e.charAt(i) != '*') {           // end of a product term
                sum += pendingSign == '+' ? product : -product;
                product = 1;
                if (i < e.length()) pendingSign = e.charAt(i);
            }
            i++;
        }
        return sum;
    }

    static List<String> addOperators(String num, int target) {
        List<String> res = new ArrayList<>();
        dfs(num, target, 0, 0, 0, new StringBuilder(), res);
        Collections.sort(res);
        return res;
    }
    private static void dfs(String num, long target, int i, long value, long last, StringBuilder sb, List<String> res) {
        if (i == num.length()) { if (value == target) res.add(sb.toString()); return; }
        int len = sb.length();
        long x = 0;
        for (int j = i; j < num.length(); j++) {
            if (j > i && num.charAt(i) == '0') break;              // ✂ leading zero
            x = x * 10 + (num.charAt(j) - '0');
            String operand = num.substring(i, j + 1);
            if (i == 0) {
                sb.append(operand); dfs(num, target, j + 1, x, x, sb, res); sb.setLength(len);
            } else {
                sb.append('+').append(operand); dfs(num, target, j + 1, value + x, x, sb, res); sb.setLength(len);
                sb.append('-').append(operand); dfs(num, target, j + 1, value - x, -x, sb, res); sb.setLength(len);
                sb.append('*').append(operand); dfs(num, target, j + 1, value - last + last * x, last * x, sb, res); sb.setLength(len);
            }
        }
    }

    public static void main(String[] args) {
        check("123 -> 6", List.of("1*2*3", "1+2+3"), addOperators("123", 6));
        check("232 -> 8", List.of("2*3+2", "2+3*2"), addOperators("232", 8));
        check("3456237490 -> 9191", List.of(), addOperators("3456237490", 9191));
        check("105 -> 5", List.of("1*0+5", "10-5"), addOperators("105", 5));
        check("overflow-safe", List.of(), addOperators("2147483648", -2147483648));
        Random r = new Random(14);
        for (int t = 0; t < 300; t++) {
            String num = randString(r, 1 + r.nextInt(7), "0123459");
            int target = r.nextInt(3) == 0 ? (int) eval(String.join("+", num.split(""))) : r.nextInt(41) - 20;
            same(num + " -> " + target, brute(num, target), addOperators(num, target));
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
