/*
 * ============================================================================
 *  HARD 02 : VALID NUMBER                                     LeetCode #65
 *  https://leetcode.com/problems/valid-number/
 *  Stage 1 · Pattern 03 · String Manipulation
 *  Run:  java H02_ValidNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is s a valid number?  number = (integer | decimal) [ ('e'|'E') integer ]
 *      integer = [sign] digits          decimal = [sign] (d+ "." | d+ "." d+ | "." d+)
 *      valid:   "2", "0089", "-0.1", "+3.14", "4.", "-.9", "2e10", "-90E3", "53.5e93"
 *      invalid: "abc", "1a", "1e", "e3", "99e2.5", "--6", "-+3", "95a54e53", "."
 *
 *  HOW TO THINK ABOUT IT
 *    Read left to right and remember three facts:
 *      seenDigit  — at least one digit in the CURRENT part (mantissa or exponent)
 *      seenDot    — a '.' already appeared (only allowed before 'e')
 *      seenE      — an 'e' already appeared
 *    Rules for each character:
 *      digit  -> seenDigit = true
 *      sign   -> only at index 0 or right after 'e'
 *      '.'    -> not after another '.' and not after 'e'
 *      'e'    -> only once, only after a digit; then RESET seenDigit
 *                (the exponent needs its own digits)
 *      other  -> invalid
 *    At the end: seenDigit must be true.
 *
 *    As a state machine (DFA):
 *      start ─sign→ signed ─digit→ int ─'.'→ dotAfterInt ─digit→ frac
 *        │                  │                                     │
 *        └─'.'→ dotNoInt ─digit→ frac ──────── 'e' ──→ exp ─sign→ expSign ─digit→ expInt
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Write the grammar down first; ask whether spaces are allowed (not here).
 *    2. Brute: one regex that encodes the grammar. Fast to write, hard to
 *       debug, and interviewers usually ask for a manual version.
 *    3. One pass with three booleans.
 *    4. Optionally show the DFA table: most extensible if rules change.
 *
 *  APPROACH 1 · BRUTE FORCE — regex                       Time O(n)  Space O(1)*
 *  APPROACH 2 · ONE PASS WITH FLAGS (best to code live)   Time O(n)  Space O(1)
 *  APPROACH 3 · DFA TRANSITION TABLE                      Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The regex hides the logic: when it's wrong you can't see why. The flags
 *    version makes each rule an explicit line; the DFA makes every valid
 *    transition a table entry, so new rules are just new rows.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Regex: "The grammar fits a regex: sign, then digits with an optional dot,
 *            then an optional exponent with its own sign and digits."
 *    Flags: "I scan once with seenDigit, seenDot, seenE. A sign is only valid
 *            first or right after e. A dot is invalid after a dot or after e.
 *            An e needs a digit before it and resets seenDigit so the exponent
 *            must have digits. Valid if seenDigit at the end."
 *    DFA:   "Each character class moves between named states; an undefined move
 *            means invalid; accept if we end in int, frac, dotAfterInt or expInt."
 *
 *  EDGE CASES   "." ; "e" ; ".e1" ; "4e+" ; "+.8" ; "46.e3" (valid).
 * ============================================================================
 */

import java.util.*;

public class H02_ValidNumber {

    // APPROACH 1: regex
    static boolean isNumberRegex(String s) {
        return s.matches("[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d+)?");
    }

    // APPROACH 2: one pass with three flags
    static boolean isNumber(String s) {
        boolean seenDigit = false, seenDot = false, seenE = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c)) seenDigit = true;
            else if (c == '+' || c == '-') {
                if (i > 0 && s.charAt(i - 1) != 'e' && s.charAt(i - 1) != 'E') return false;
            } else if (c == '.') {
                if (seenDot || seenE) return false;
                seenDot = true;
            } else if (c == 'e' || c == 'E') {
                if (seenE || !seenDigit) return false;
                seenE = true;
                seenDigit = false;                       // the exponent needs its own digits
            } else return false;
        }
        return seenDigit;
    }

    // APPROACH 3: DFA. States: 0 start, 1 signed, 2 int, 3 dotNoInt, 4 dotAfterInt,
    //                          5 frac, 6 exp, 7 expSign, 8 expInt
    static final int DIGIT = 0, SIGN = 1, DOT = 2, EXP = 3;
    static final int[][] NEXT = {
        // digit sign dot  exp
        {2, 1, 3, -1},     // 0 start
        {2, -1, 3, -1},    // 1 signed
        {2, -1, 4, 6},     // 2 int
        {5, -1, -1, -1},   // 3 dotNoInt  (".")
        {5, -1, -1, 6},    // 4 dotAfterInt ("4.")
        {5, -1, -1, 6},    // 5 frac
        {8, 7, -1, -1},    // 6 exp
        {8, -1, -1, -1},   // 7 expSign
        {8, -1, -1, -1},   // 8 expInt
    };
    static boolean isNumberDfa(String s) {
        int state = 0;
        for (char c : s.toCharArray()) {
            int cls = Character.isDigit(c) ? DIGIT : (c == '+' || c == '-') ? SIGN : c == '.' ? DOT : (c == 'e' || c == 'E') ? EXP : -1;
            if (cls < 0 || (state = NEXT[state][cls]) < 0) return false;
        }
        return state == 2 || state == 4 || state == 5 || state == 8;
    }

    public static void main(String[] args) {
        for (String v : new String[]{"2", "0089", "-0.1", "+3.14", "4.", "-.9", "2e10", "-90E3", "3e+7", "+6e-1", "53.5e93", "-123.456e789", "46.e3"})
            check("valid '" + v + "'", true, isNumber(v));
        for (String v : new String[]{"abc", "1a", "1e", "e3", "99e2.5", "--6", "-+3", "95a54e53", ".", ".e1", "4e+", "+"})
            check("invalid '" + v + "'", false, isNumber(v));
        Random r = new Random(8);
        for (int t = 0; t < 3000; t++) {
            String s = randString(r, 1 + r.nextInt(7), "0123.e+-E1");
            boolean want = isNumberRegex(s);
            same("flags '" + s + "'", want, isNumber(s));
            same("dfa '" + s + "'", want, isNumberDfa(s));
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
