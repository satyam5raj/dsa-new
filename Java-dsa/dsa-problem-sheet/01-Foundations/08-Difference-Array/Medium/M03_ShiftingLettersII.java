/*
 * ============================================================================
 *  MEDIUM 03 : SHIFTING LETTERS II                            LeetCode #2381
 *  https://leetcode.com/problems/shifting-letters-ii/
 *  Stage 1 · Pattern 08 · Difference Array
 *  Run:  java M03_ShiftingLettersII.java
 * ============================================================================
 *
 *  PROBLEM
 *    shifts[i] = [start, end, direction]: shift every letter in s[start..end]
 *    forward (direction 1, 'z' -> 'a') or backward (0, 'a' -> 'z'). Return the result.
 *      s = "abc", [[0,1,0],[1,2,1],[0,2,1]] -> "ace"
 *
 *  HOW TO THINK ABOUT IT
 *    Each shift is "+1 or -1 on a range". Combine them with a difference array,
 *    then shift each letter ONCE by its net amount (mod 26):
 *
 *      index      0    1    2
 *      [0,1,0]   -1        +1       (backward = -1)
 *      [1,2,1]        +1
 *      [0,2,1]   +1
 *      net        0   +1   +2
 *      "abc"  ->  a    c    e
 *
 *    Java trap: ((c - 'a' + net) % 26 + 26) % 26 for negative nets.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: apply each shift letter by letter -> O(n · k).
 *    2. Notice shifts commute (only the net shift per index matters).
 *    3. Difference array of ±1, prefix sum, apply mod 26.
 *
 *  APPROACH 1 · BRUTE FORCE — apply every shift           Time O(n · k)  Space O(n)
 *  APPROACH 2 · DIFFERENCE ARRAY OF SHIFTS (best)         Time O(n + k)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The order of shifts doesn't matter, so we sum them first (O(1) each) and
 *    touch each letter once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Apply each shift to every letter in its range: O(n·k)."
 *    Diff:  "Shifts add up, so I record +1 or −1 at start and the opposite after end.
 *            The prefix sum is each letter's net shift; I apply it mod 26, fixing
 *            negatives. O(n + k)."
 *
 *  EDGE CASES   wrap-around 'z'+1, 'a'-1; net shift > 26 or < -26.
 * ============================================================================
 */

import java.util.*;

public class M03_ShiftingLettersII {

    static String shiftingLettersBrute(String s, int[][] shifts) {
        char[] a = s.toCharArray();
        for (int[] sh : shifts)
            for (int i = sh[0]; i <= sh[1]; i++)
                a[i] = (char) ('a' + ((a[i] - 'a' + (sh[2] == 1 ? 1 : 25)) % 26));   // -1 ≡ +25
        return new String(a);
    }

    static String shiftingLetters(String s, int[][] shifts) {
        int n = s.length();
        int[] diff = new int[n + 1];
        for (int[] sh : shifts) {
            int d = sh[2] == 1 ? 1 : -1;
            diff[sh[0]] += d;
            diff[sh[1] + 1] -= d;
        }
        char[] a = s.toCharArray();
        int net = 0;
        for (int i = 0; i < n; i++) {
            net += diff[i];
            a[i] = (char) ('a' + (((a[i] - 'a' + net) % 26) + 26) % 26);       // handles negative nets
        }
        return new String(a);
    }

    public static void main(String[] args) {
        check("abc", "ace", shiftingLetters("abc", new int[][]{{0, 1, 0}, {1, 2, 1}, {0, 2, 1}}));
        check("dztz", "catz", shiftingLetters("dztz", new int[][]{{0, 0, 0}, {1, 1, 1}}));
        check("wrap a-1", "z", shiftingLetters("a", new int[][]{{0, 0, 0}}));
        Random r = new Random(5);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, 1 + r.nextInt(8), "abxyz");
            int[][] sh = new int[r.nextInt(30)][];
            for (int i = 0; i < sh.length; i++) { int a = r.nextInt(s.length()); sh[i] = new int[]{a, a + r.nextInt(s.length() - a), r.nextInt(2)}; }
            same(s + " #" + t, shiftingLettersBrute(s, sh), shiftingLetters(s, sh));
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
