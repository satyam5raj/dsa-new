/*
 * ============================================================================
 *  HARD 02 : DECODE STRING  (recursive descent)               LeetCode #394
 *  https://leetcode.com/problems/decode-string/
 *  Stage 4 · Pattern 32 · Recursion Fundamentals
 *  Run:  java H02_DecodeString.java
 *  Full write-up (incl. brute force): 02-Core-Data-Structures/16-Stack/Medium/M02_DecodeString.java
 * ============================================================================
 *
 *  RECURSION VS EXPLICIT STACK
 *    Grammar:  encoded := (letters | number '[' encoded ']')*
 *    A function decode() that reads until ']' or the end, calling ITSELF when it meets
 *    "k[", is a direct transcription of that grammar. The call stack remembers the
 *    "string so far" and the repeat count for us — exactly what the explicit-stack
 *    version keeps in two Deques.
 *
 *      "3[a2[c]]"
 *      decode(): reads 3, '[' -> decode() reads 'a', 2, '[' -> decode() reads 'c', hits ']'
 *                returns "c" -> "a" + "cc" = "acc", hits ']' -> returns "acc"
 *      -> "acc" × 3 = "accaccacc"
 *
 *  APPROACH 1 · EXPLICIT TWO-STACK VERSION                Time O(output)  Space O(output)
 *  APPROACH 2 · RECURSIVE DESCENT (best to read)          Time O(output)  Space O(depth + output)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "decode reads characters: letters are appended; a number followed by '[' means recursively
 *     decode the inside, consume ']', and append it k times; ']' or the end returns. The
 *     recursion depth equals the bracket nesting."
 * ============================================================================
 */

import java.util.*;

public class H02_DecodeString {

    static String decodeStacks(String s) {
        Deque<Integer> counts = new ArrayDeque<>();
        Deque<StringBuilder> prevs = new ArrayDeque<>();
        StringBuilder cur = new StringBuilder();
        int k = 0;
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) k = k * 10 + (c - '0');
            else if (c == '[') { counts.push(k); prevs.push(cur); cur = new StringBuilder(); k = 0; }
            else if (c == ']') { String inner = cur.toString(); cur = prevs.pop(); cur.append(inner.repeat(counts.pop())); }
            else cur.append(c);
        }
        return cur.toString();
    }

    static int pos;
    static String decodeString(String s) { pos = 0; return decode(s); }
    private static String decode(String s) {
        StringBuilder sb = new StringBuilder();
        while (pos < s.length() && s.charAt(pos) != ']') {
            char c = s.charAt(pos);
            if (Character.isDigit(c)) {
                int k = 0;
                while (Character.isDigit(s.charAt(pos))) k = k * 10 + (s.charAt(pos++) - '0');
                pos++;                                   // '['
                String inner = decode(s);                // recursion handles the nesting
                pos++;                                   // ']'
                sb.append(inner.repeat(k));
            } else { sb.append(c); pos++; }
        }
        return sb.toString();
    }

    static String gen(Random r, int depth) {
        StringBuilder sb = new StringBuilder();
        for (int p = 1 + r.nextInt(3); p > 0; p--) {
            if (depth > 0 && r.nextBoolean()) sb.append(1 + r.nextInt(r.nextInt(5) == 0 ? 12 : 3)).append('[').append(gen(r, depth - 1)).append(']');
            else sb.append(randString(r, 1 + r.nextInt(2), "abc"));
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        check("3[a]2[bc]", "aaabcbc", decodeString("3[a]2[bc]"));
        check("3[a2[c]]", "accaccacc", decodeString("3[a2[c]]"));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) { String s = gen(r, 3); same(s, decodeStacks(s), decodeString(s)); }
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
