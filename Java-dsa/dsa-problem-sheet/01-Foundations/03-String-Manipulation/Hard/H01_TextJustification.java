/*
 * ============================================================================
 *  HARD 01 : TEXT JUSTIFICATION                               LeetCode #68
 *  https://leetcode.com/problems/text-justification/
 *  Stage 1 · Pattern 03 · String Manipulation
 *  Run:  java H01_TextJustification.java
 * ============================================================================
 *
 *  PROBLEM
 *    Pack words into lines of exactly maxWidth characters.
 *    - Greedy: put as many words on a line as fit (with single spaces).
 *    - Spread extra spaces as evenly as possible; leftmost gaps get the extras.
 *    - A line with one word, and the LAST line, are left-justified (pad right).
 *      words = ["This","is","an","example","of","text","justification."], 16
 *        "This    is    an"
 *        "example  of text"
 *        "justification.  "
 *
 *  HOW TO THINK ABOUT IT
 *    Two separate sub-problems:
 *    1. WHICH words go on a line: greedy. Keep adding while
 *          lettersSoFar + wordsSoFar (min one space each) + nextWord <= maxWidth
 *    2. HOW to space them: gaps = count - 1, spaces = maxWidth - letters,
 *          each gap gets spaces / gaps, the first (spaces % gaps) gaps get one more.
 *
 *       "This" "is" "an"   letters = 8, spaces = 8, gaps = 2 -> 4 and 4
 *       "This" + 4 + "is" + 4 + "an"  = "This    is    an"
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Restate the three rules (greedy, even spread with left extras, last
 *       line left-justified). Most bugs come from forgetting one.
 *    2. Brute style: build each line by repeated String concatenation,
 *       adding one space at a time round-robin.
 *    3. Clean style: compute q = spaces / gaps and r = spaces % gaps and emit
 *       each gap directly with a StringBuilder.
 *    4. Test: single word line, last line, one word longer gaps.
 *
 *  APPROACH 1 · BRUTE FORCE — round-robin space insertion   Time O(lines * maxWidth^2)
 *  APPROACH 2 · GREEDY PACKING + ARITHMETIC SPACING (best)  Time O(total chars)  Space O(output)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The brute adds spaces one by one and rebuilds strings each time. The
 *    arithmetic version knows exactly how many spaces each gap needs and writes
 *    every output character once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:   "For each line I hand out extra spaces one at a time to the gaps from
 *              left to right, rebuilding the line: works but quadratic per line."
 *    Optimal: "Greedily pick words while they fit with single spaces. Then the gap
 *              size is (maxWidth − letters) / gaps and the first remainder gaps get
 *              one extra. The last line and single-word lines are joined with one
 *              space and padded on the right. Linear in the output size."
 *
 *  EDGE CASES   one word per line; a word exactly maxWidth long; last line.
 * ============================================================================
 */

import java.util.*;

public class H01_TextJustification {

    // APPROACH 1: round-robin space insertion on Strings
    static List<String> fullJustifyBrute(String[] words, int maxWidth) {
        List<String> out = new ArrayList<>();
        int i = 0;
        while (i < words.length) {
            List<String> line = new ArrayList<>();
            int len = 0;
            while (i < words.length && len + words[i].length() + line.size() <= maxWidth) {
                len += words[i].length(); line.add(words[i++]);
            }
            String[] gaps = new String[Math.max(0, line.size() - 1)];
            Arrays.fill(gaps, i == words.length ? " " : "");
            if (i < words.length && gaps.length > 0)
                for (int k = 0; k < maxWidth - len; k++) gaps[k % gaps.length] += " ";   // one space at a time
            String s = line.get(0);
            for (int g = 0; g < gaps.length; g++) s = s + gaps[g] + line.get(g + 1);
            while (s.length() < maxWidth) s = s + " ";
            out.add(s);
        }
        return out;
    }

    // APPROACH 2: greedy packing + arithmetic spacing
    static List<String> fullJustify(String[] words, int maxWidth) {
        List<String> out = new ArrayList<>();
        int i = 0;
        while (i < words.length) {
            int j = i, letters = 0;
            while (j < words.length && letters + words[j].length() + (j - i) <= maxWidth)
                letters += words[j++].length();                 // words[i..j-1] fit on this line
            int gaps = j - i - 1;
            StringBuilder sb = new StringBuilder(maxWidth);
            if (j == words.length || gaps == 0) {               // last line or single word: left-justify
                for (int k = i; k < j; k++) {
                    if (k > i) sb.append(' ');
                    sb.append(words[k]);
                }
                while (sb.length() < maxWidth) sb.append(' ');
            } else {
                int spaces = maxWidth - letters, each = spaces / gaps, extra = spaces % gaps;
                for (int k = i; k < j; k++) {
                    sb.append(words[k]);
                    if (k < j - 1) sb.append(" ".repeat(each + (k - i < extra ? 1 : 0)));  // leftmost gaps get extras
                }
            }
            out.add(sb.toString());
            i = j;
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", List.of("This    is    an", "example  of text", "justification.  "),
                fullJustify(new String[]{"This", "is", "an", "example", "of", "text", "justification."}, 16));
        check("example 2", List.of("What   must   be", "acknowledgment  ", "shall be        "),
                fullJustify(new String[]{"What", "must", "be", "acknowledgment", "shall", "be"}, 16));
        check("word == width", List.of("abcd", "e   "), fullJustify(new String[]{"abcd", "e"}, 4));
        Random r = new Random(7);
        for (int t = 0; t < 400; t++) {
            int width = 3 + r.nextInt(10);
            String[] w = new String[1 + r.nextInt(8)];
            for (int k = 0; k < w.length; k++) w[k] = randString(r, 1 + r.nextInt(width), "abc");
            same("width " + width + " " + Arrays.toString(w), fullJustifyBrute(w, width), fullJustify(w, width));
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
