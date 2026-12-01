/*
 * ============================================================================
 *  MEDIUM 03 : STRING TO INTEGER (ATOI)                       LeetCode #8
 *  https://leetcode.com/problems/string-to-integer-atoi/
 *  Stage 1 · Pattern 03 · String Manipulation
 *  Run:  java M03_StringToInteger.java
 * ============================================================================
 *
 *  PROBLEM
 *    Parse an int like C's atoi:
 *      1. skip leading spaces   2. optional '+' / '-'   3. read digits until a
 *      non-digit   4. clamp to [-2^31, 2^31 - 1]   5. no digits -> 0
 *      "42" -> 42   "   -042" -> -42   "1337c0d3" -> 1337   "0-1" -> 0
 *      "-91283472332" -> -2147483648
 *
 *  HOW TO THINK ABOUT IT
 *    It's a tiny state machine, read left to right:
 *
 *      [spaces] → [sign] → [digits ...] → stop at anything else
 *
 *    The only hard part is overflow. Before doing  res = res*10 + d  check:
 *      res > MAX/10, or res == MAX/10 and d > MAX%10 (= 7)  -> clamp.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Ask/confirm every rule (spaces only at the start? "+-12"? empty?).
 *    2. Brute: parse digits into a long (or BigInteger) and clamp at the end
 *       — but a 200-digit input overflows even a long, so cap early.
 *    3. Int-only: check overflow BEFORE multiplying.
 *    4. Walk through the tricky inputs out loud.
 *
 *  APPROACH 1 · BRUTE FORCE — collect digits, BigInteger, clamp   Time O(n)  Space O(n)
 *  APPROACH 2 · LONG ACCUMULATOR WITH EARLY CLAMP                 Time O(n)  Space O(1)
 *  APPROACH 3 · INT-ONLY WITH PRE-CHECK (best)                    Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    BigInteger builds a copy of the digits; long still needs a cap. The pre-check
 *    is what you'd write in a language without 64-bit ints, and it's what
 *    interviewers want to see: detect overflow before it happens.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BigInteger: "Collect the digit run, parse it as a BigInteger, and clamp:
 *                 simple but allocates."
 *    Long:       "Accumulate into a long and stop once it passes 2^31, so it
 *                 never overflows."
 *    Int-only:   "Before res*10 + d I check whether res > MAX/10, or equal with
 *                 d > 7. If so I return MAX or MIN based on the sign. One pass,
 *                 O(1) space."
 *
 *  EDGE CASES   "" ; "   " ; "+" ; "-" ; "+-12" -> 0 ; "2147483648" ; leading zeros.
 * ============================================================================
 */

import java.math.BigInteger;
import java.util.*;

public class M03_StringToInteger {

    // APPROACH 1: collect digits, BigInteger, clamp
    static int myAtoiBig(String s) {
        int i = 0, n = s.length();
        while (i < n && s.charAt(i) == ' ') i++;
        StringBuilder sb = new StringBuilder();
        if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) sb.append(s.charAt(i++));
        while (i < n && Character.isDigit(s.charAt(i))) sb.append(s.charAt(i++));
        if (sb.length() == 0 || sb.toString().equals("+") || sb.toString().equals("-")) return 0;
        BigInteger v = new BigInteger(sb.toString());
        if (v.compareTo(BigInteger.valueOf(Integer.MAX_VALUE)) > 0) return Integer.MAX_VALUE;
        if (v.compareTo(BigInteger.valueOf(Integer.MIN_VALUE)) < 0) return Integer.MIN_VALUE;
        return v.intValue();
    }

    // APPROACH 2: long accumulator, stop once out of range
    static int myAtoiLong(String s) {
        int i = 0, n = s.length(), sign = 1;
        while (i < n && s.charAt(i) == ' ') i++;
        if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) sign = s.charAt(i++) == '-' ? -1 : 1;
        long res = 0;
        while (i < n && Character.isDigit(s.charAt(i))) {
            res = res * 10 + (s.charAt(i++) - '0');
            if (sign * res >= Integer.MAX_VALUE) return Integer.MAX_VALUE;
            if (sign * res <= Integer.MIN_VALUE) return Integer.MIN_VALUE;
        }
        return (int) (sign * res);
    }

    // APPROACH 3: int-only, check overflow before it happens
    static int myAtoi(String s) {
        int i = 0, n = s.length(), sign = 1, res = 0;
        while (i < n && s.charAt(i) == ' ') i++;                      // 1. spaces
        if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-'))       // 2. sign
            sign = s.charAt(i++) == '-' ? -1 : 1;
        while (i < n && Character.isDigit(s.charAt(i))) {               // 3. digits
            int d = s.charAt(i++) - '0';
            if (res > Integer.MAX_VALUE / 10 || (res == Integer.MAX_VALUE / 10 && d > Integer.MAX_VALUE % 10))
                return sign == 1 ? Integer.MAX_VALUE : Integer.MIN_VALUE; // 4. clamp
            res = res * 10 + d;
        }
        return sign * res;
    }

    public static void main(String[] args) {
        check("42", 42, myAtoi("42"));
        check("   -042", -42, myAtoi("   -042"));
        check("1337c0d3", 1337, myAtoi("1337c0d3"));
        check("0-1", 0, myAtoi("0-1"));
        check("words and 987", 0, myAtoi("words and 987"));
        check("-91283472332 (clamp)", Integer.MIN_VALUE, myAtoi("-91283472332"));
        check("2147483648 (clamp)", Integer.MAX_VALUE, myAtoi("2147483648"));
        check("-2147483648 (exact MIN)", Integer.MIN_VALUE, myAtoi("-2147483648"));
        check("+-12", 0, myAtoi("+-12"));
        check("empty", 0, myAtoi(""));
        Random r = new Random(6);
        for (int t = 0; t < 1000; t++) {
            String s = randString(r, r.nextInt(14), "  +-0123456789a9");
            int want = myAtoiBig(s);
            same("long '" + s + "'", want, myAtoiLong(s));
            same("int '" + s + "'", want, myAtoi(s));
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
