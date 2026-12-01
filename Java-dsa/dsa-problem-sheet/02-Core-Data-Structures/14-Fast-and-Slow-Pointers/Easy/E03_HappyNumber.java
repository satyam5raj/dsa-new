/*
 * ============================================================================
 *  EASY 03 : HAPPY NUMBER                                     LeetCode #202
 *  https://leetcode.com/problems/happy-number/
 *  Stage 2 · Pattern 14 · Fast and Slow Pointers
 *  Run:  java E03_HappyNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    Repeatedly replace n by the sum of the squares of its digits. n is happy if
 *    this reaches 1; otherwise it loops forever.
 *      19 -> 82 -> 68 -> 100 -> 1 (happy)        2 -> 4 -> 16 -> 37 -> ... -> 4 (loop)
 *
 *  HOW TO THINK ABOUT IT
 *    n -> f(n) is a "next pointer". The sequence is an implicit linked list that
 *    either ends at 1 (1 -> 1 is a self-loop) or falls into a cycle not containing 1:
 *
 *      2 → 4 → 16 → 37 → 58 → 89 → 145 → 42 → 20
 *          ↑                                    │
 *          └────────────────────────────────────┘
 *
 *    The values stay small (a 3-digit number maps to at most 243), so a cycle is
 *    guaranteed if we never hit 1.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Spot "repeat until it either stops or loops" -> cycle detection.
 *    2. Brute: HashSet of seen numbers; a repeat means unhappy.
 *    3. Floyd on the sequence: slow = f(slow), fast = f(f(fast)); stop when fast
 *       is 1 or they meet.
 *
 *  APPROACH 1 · BRUTE FORCE — HashSet of seen values      Time O(log n)*  Space O(log n)*
 *  APPROACH 2 · FLOYD ON n -> f(n) (best space)           Time O(log n)*  Space O(1)
 *       (*the sequence quickly drops below 243, then cycles within a small range)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Same idea as linked-list cycles: two speeds detect the loop without storing it.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:   "Keep applying the digit-square sum and store the results; reaching 1 means
 *            happy, seeing a repeat means it's stuck in a loop."
 *    Floyd: "The sequence is a linked list where next(n) is the digit-square sum. Slow does
 *            one step, fast two. If fast reaches 1 it's happy; if they meet first, it's
 *            a cycle without 1. O(1) memory."
 *
 *  EDGE CASES   n = 1 (already happy); 7 is happy; 4 is in the unhappy cycle.
 * ============================================================================
 */

import java.util.*;

public class E03_HappyNumber {

    static int next(int n) {
        int s = 0;
        for (; n > 0; n /= 10) s += (n % 10) * (n % 10);
        return s;
    }

    static boolean isHappySet(int n) {
        Set<Integer> seen = new HashSet<>();
        while (n != 1 && seen.add(n)) n = next(n);
        return n == 1;
    }

    static boolean isHappy(int n) {
        int slow = n, fast = next(n);
        while (fast != 1 && slow != fast) {
            slow = next(slow);
            fast = next(next(fast));
        }
        return fast == 1;
    }

    public static void main(String[] args) {
        check("19", true, isHappy(19));
        check("2", false, isHappy(2));
        check("1", true, isHappy(1));
        check("7", true, isHappy(7));
        for (int n = 1; n <= 2000; n++) same("n=" + n, isHappySet(n), isHappy(n));
        Random r = new Random(3);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(Integer.MAX_VALUE - 1); same("n=" + n, isHappySet(n), isHappy(n)); }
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
