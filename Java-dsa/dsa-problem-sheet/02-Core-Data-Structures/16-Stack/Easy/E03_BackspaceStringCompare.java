/*
 * ============================================================================
 *  EASY 03 : BACKSPACE STRING COMPARE                         LeetCode #844
 *  https://leetcode.com/problems/backspace-string-compare/
 *  Stage 2 · Pattern 16 · Stack
 *  Run:  java E03_BackspaceStringCompare.java
 * ============================================================================
 *
 *  PROBLEM
 *    '#' is a backspace. Are s and t equal after typing them into editors?
 *      "ab#c", "ad#c" -> true ("ac")      "a#c", "b" -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Typing is a stack: letters push, '#' pops. Build both and compare.
 *    O(1) space: read from the END. A '#' means "skip the next real char to my
 *    left". Walk both strings backwards, skipping, and compare char by char:
 *
 *      s = "ab##c"   from the right: c ✓ | # # -> skip b, a | done -> "c"
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Stack/StringBuilder simulation for both strings -> O(n+m) space.
 *    2. Follow-up "O(1) space": two pointers from the end with skip counters.
 *
 *  APPROACH 1 · BUILD WITH A STACK (StringBuilder)        Time O(n+m)  Space O(n+m)
 *  APPROACH 2 · TWO POINTERS FROM THE END (best)          Time O(n+m)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    A backspace only affects characters to its LEFT, so scanning right-to-left
 *    knows whether a character survives without storing anything.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Stack:   "Simulate the editor: push letters, pop on '#', then compare the results."
 *    Pointers:"From the end of each string, find the next character that survives: a '#'
 *              adds a pending skip, a letter with pending skips is skipped. Compare the two
 *              surviving characters; repeat. O(n+m) time, O(1) space."
 *
 *  EDGE CASES   "#" on an empty editor does nothing; strings that become empty.
 * ============================================================================
 */

import java.util.*;

public class E03_BackspaceStringCompare {

    static String type(String s) {
        StringBuilder st = new StringBuilder();              // StringBuilder used as a char stack
        for (char c : s.toCharArray()) {
            if (c != '#') st.append(c);
            else if (st.length() > 0) st.deleteCharAt(st.length() - 1);
        }
        return st.toString();
    }

    static boolean backspaceCompareStack(String s, String t) { return type(s).equals(type(t)); }

    static boolean backspaceCompare(String s, String t) {
        int i = s.length() - 1, j = t.length() - 1;
        while (i >= 0 || j >= 0) {
            i = nextSurvivor(s, i);
            j = nextSurvivor(t, j);
            if (i < 0 && j < 0) return true;
            if (i < 0 || j < 0 || s.charAt(i) != t.charAt(j)) return false;
            i--; j--;
        }
        return true;
    }
    /** Index of the next character (moving left from i) that is not erased; -1 if none. */
    private static int nextSurvivor(String s, int i) {
        int skip = 0;
        for (; i >= 0; i--) {
            if (s.charAt(i) == '#') skip++;
            else if (skip > 0) skip--;
            else break;
        }
        return i;
    }

    public static void main(String[] args) {
        check("ab#c / ad#c", true, backspaceCompare("ab#c", "ad#c"));
        check("ab## / c#d#", true, backspaceCompare("ab##", "c#d#"));
        check("a#c / b", false, backspaceCompare("a#c", "b"));
        check("### / empty", true, backspaceCompare("###", ""));
        Random r = new Random(3);
        for (int t = 0; t < 1000; t++) {
            String a = randString(r, r.nextInt(8), "ab#"), b = randString(r, r.nextInt(8), "ab#");
            same(a + " / " + b, backspaceCompareStack(a, b), backspaceCompare(a, b));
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
