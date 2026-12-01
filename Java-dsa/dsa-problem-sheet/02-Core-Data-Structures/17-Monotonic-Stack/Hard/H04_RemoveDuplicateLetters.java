/*
 * ============================================================================
 *  HARD 04 : REMOVE DUPLICATE LETTERS                         LeetCode #316
 *  https://leetcode.com/problems/remove-duplicate-letters/
 *  Stage 2 · Pattern 17 · Monotonic Stack
 *  Run:  java H04_RemoveDuplicateLetters.java
 * ============================================================================
 *
 *  PROBLEM
 *    Remove duplicate letters so each letter appears exactly once, and the result
 *    is the lexicographically SMALLEST among all such subsequences.
 *      "bcabc" -> "abc"       "cbacdcbc" -> "acdb"
 *
 *  HOW TO THINK ABOUT IT
 *    Like Remove K Digits (keep an increasing stack), with two extra rules:
 *      - a letter already in the stack is skipped (we need it once);
 *      - we may pop a bigger letter only if it APPEARS AGAIN later (last[c] > i),
 *        otherwise we'd lose it for good.
 *
 *      "cbacdcbc"   last: a2 b6 c7 d4
 *      c -> [c]
 *      b < c and c appears later -> pop c -> [b]
 *      a < b and b appears later -> pop b -> [a]
 *      c -> [a,c]
 *      d -> [a,c,d]
 *      c already in stack -> skip
 *      b < d but d never appears again -> keep d -> [a,c,d,b]
 *      c already in -> skip                        -> "acdb"
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: enumerate subsequences that contain every distinct letter once,
 *       keep the smallest -> exponential.
 *    2. Greedy by first character: pick the smallest letter c such that the suffix
 *       starting at its first occurrence still contains every remaining letter; recurse
 *       on that suffix with c removed -> O(26 · n).
 *    3. Monotonic stack with last-occurrence and inStack -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — all valid subsequences       Time exponential
 *  APPROACH 2 · GREEDY FIRST-LETTER RECURSION              Time O(26 · n)
 *  APPROACH 3 · MONOTONIC STACK (best)                     Time O(n)   Space O(26)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The stack makes each greedy decision once: a letter leaves the stack only when
 *    a smaller letter arrives AND the bigger one is guaranteed to come back.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every subsequence with each letter once and take the smallest: exponential."
 *    Greedy:"The first letter of the answer is the smallest letter whose position still
 *            leaves every other letter available later. Choose it, drop everything before
 *            it and its other copies, repeat."
 *    Stack: "Scan once with an increasing stack. Skip letters already used. While the top is
 *            bigger than the current letter and appears again later, pop it (and unmark it).
 *            Then push the current letter. O(n), 26 booleans and last indexes."
 *
 *  EDGE CASES   all distinct (unchanged); one letter repeated; already sorted.
 * ============================================================================
 */

import java.util.*;

public class H04_RemoveDuplicateLetters {

    static String removeBrute(String s) {
        int n = s.length();
        long need = s.chars().distinct().count();
        String best = null;
        for (int mask = 1; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) != need) continue;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) sb.append(s.charAt(i));
            String c = sb.toString();
            if (c.chars().distinct().count() == need && (best == null || c.compareTo(best) < 0)) best = c;
        }
        return best;
    }

    static String removeGreedy(String s) {
        if (s.isEmpty()) return "";
        int[] cnt = new int[26];
        for (char c : s.toCharArray()) cnt[c - 'a']++;
        int pick = 0;                                               // position of the chosen first letter
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) < s.charAt(pick)) pick = i;
            if (--cnt[s.charAt(i) - 'a'] == 0) break;               // can't go further: this letter's last copy
        }
        char c = s.charAt(pick);
        return c + removeGreedy(s.substring(pick + 1).replace(String.valueOf(c), ""));
    }

    static String removeDuplicateLetters(String s) {
        int[] last = new int[26];
        for (int i = 0; i < s.length(); i++) last[s.charAt(i) - 'a'] = i;
        boolean[] inStack = new boolean[26];
        StringBuilder st = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inStack[c - 'a']) continue;
            while (st.length() > 0) {
                char top = st.charAt(st.length() - 1);
                if (top > c && last[top - 'a'] > i) { st.deleteCharAt(st.length() - 1); inStack[top - 'a'] = false; }
                else break;
            }
            st.append(c);
            inStack[c - 'a'] = true;
        }
        return st.toString();
    }

    public static void main(String[] args) {
        check("bcabc", "abc", removeDuplicateLetters("bcabc"));
        check("cbacdcbc", "acdb", removeDuplicateLetters("cbacdcbc"));
        check("abc", "abc", removeDuplicateLetters("abc"));
        Random r = new Random(11);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, 1 + r.nextInt(10), "abcd");
            String want = removeBrute(s);
            same("greedy " + s, want, removeGreedy(s));
            same("stack " + s, want, removeDuplicateLetters(s));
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
