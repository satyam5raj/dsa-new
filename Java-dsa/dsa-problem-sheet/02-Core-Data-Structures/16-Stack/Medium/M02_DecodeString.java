/*
 * ============================================================================
 *  MEDIUM 02 : DECODE STRING                                  LeetCode #394
 *  https://leetcode.com/problems/decode-string/
 *  Stage 2 · Pattern 16 · Stack
 *  Run:  java M02_DecodeString.java
 * ============================================================================
 *
 *  PROBLEM
 *    k[encoded] means "encoded repeated k times"; brackets nest.
 *      "3[a]2[bc]" -> "aaabcbc"      "3[a2[c]]" -> "accaccacc"      "2[abc]3[cd]ef" -> "abcabccdcdcdef"
 *
 *  HOW TO THINK ABOUT IT
 *    Inner brackets must be expanded before outer ones, and when a ']' closes we
 *    need the string and the count from right BEFORE the matching '[' -> stacks.
 *
 *      "3[a2[c]]"
 *      '3'  k = 3
 *      '['  push (count 3, prefix "")     cur = ""
 *      'a'  cur = "a"
 *      '2'  k = 2
 *      '['  push (count 2, prefix "a")    cur = ""
 *      'c'  cur = "c"
 *      ']'  pop (2, "a"): cur = "a" + "c"×2 = "acc"
 *      ']'  pop (3, ""):  cur = "" + "acc"×3 = "accaccacc"
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: find the innermost k[...] (no '[' inside), replace it with its
 *       expansion, repeat until no brackets remain.
 *    2. Two stacks (counts, previous strings) -> one pass.
 *    3. Recursive descent: decode(i) reads until ']' and returns — the call stack
 *       replaces the explicit stacks.
 *
 *  APPROACH 1 · BRUTE FORCE — expand the innermost repeatedly   Time O(out · #brackets)
 *  APPROACH 2 · TWO STACKS (best)                               Time O(out)  Space O(out)
 *  APPROACH 3 · RECURSIVE DESCENT                               Time O(out)  Space O(depth)
 *       (out = length of the decoded string)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The brute rebuilds the whole string for every bracket pair; the stack builds
 *    each piece once, in a single left-to-right scan.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Find an innermost bracket, expand it in place, repeat until none are left."
 *    Stacks: "I keep the current string and number. On '[' I push both and reset; on ']' I
 *             pop the count and the previous string and set cur = prev + cur repeated. Digits
 *             can have several characters, so I accumulate k = k*10 + d."
 *    Rec:    "decode() reads letters and, on a number, reads '[', recursively decodes the
 *             inside, reads ']', and appends it k times."
 *
 *  EDGE CASES   multi-digit counts "12[a]"; no brackets; nested at the start.
 * ============================================================================
 */

import java.util.*;

public class M02_DecodeString {

    static String decodeBrute(String s) {
        while (s.contains("[")) {
            int close = s.indexOf(']'), open = s.lastIndexOf('[', close);   // innermost pair
            int numStart = open;
            while (numStart > 0 && Character.isDigit(s.charAt(numStart - 1))) numStart--;
            int k = Integer.parseInt(s.substring(numStart, open));
            s = s.substring(0, numStart) + s.substring(open + 1, close).repeat(k) + s.substring(close + 1);
        }
        return s;
    }

    static String decodeString(String s) {
        Deque<Integer> counts = new ArrayDeque<>();
        Deque<StringBuilder> prevs = new ArrayDeque<>();
        StringBuilder cur = new StringBuilder();
        int k = 0;
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) k = k * 10 + (c - '0');
            else if (c == '[') { counts.push(k); prevs.push(cur); cur = new StringBuilder(); k = 0; }
            else if (c == ']') {
                String inner = cur.toString();
                cur = prevs.pop();
                cur.append(inner.repeat(counts.pop()));
            } else cur.append(c);
        }
        return cur.toString();
    }

    static int pos;
    static String decodeRecursive(String s) { pos = 0; return parse(s); }
    private static String parse(String s) {
        StringBuilder sb = new StringBuilder();
        while (pos < s.length() && s.charAt(pos) != ']') {
            char c = s.charAt(pos);
            if (Character.isDigit(c)) {
                int k = 0;
                while (Character.isDigit(s.charAt(pos))) k = k * 10 + (s.charAt(pos++) - '0');
                pos++;                                    // skip '['
                String inner = parse(s);
                pos++;                                    // skip ']'
                sb.append(inner.repeat(k));
            } else { sb.append(c); pos++; }
        }
        return sb.toString();
    }

    static String gen(Random r, int depth) {
        StringBuilder sb = new StringBuilder();
        int parts = 1 + r.nextInt(3);
        for (int p = 0; p < parts; p++) {
            if (depth > 0 && r.nextBoolean()) sb.append(1 + r.nextInt(r.nextInt(5) == 0 ? 12 : 3)).append('[').append(gen(r, depth - 1)).append(']');
            else sb.append(randString(r, 1 + r.nextInt(2), "abc"));
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        check("3[a]2[bc]", "aaabcbc", decodeString("3[a]2[bc]"));
        check("3[a2[c]]", "accaccacc", decodeString("3[a2[c]]"));
        check("2[abc]3[cd]ef", "abcabccdcdcdef", decodeString("2[abc]3[cd]ef"));
        check("10[a]", "aaaaaaaaaa", decodeString("10[a]"));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            String s = gen(r, 3), want = decodeBrute(s);
            same("stacks " + s, want, decodeString(s));
            same("recursive " + s, want, decodeRecursive(s));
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
