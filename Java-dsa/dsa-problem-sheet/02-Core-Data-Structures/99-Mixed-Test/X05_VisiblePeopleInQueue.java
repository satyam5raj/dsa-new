/*
 * ============================================================================
 *  MIXED 05 : NUMBER OF VISIBLE PEOPLE IN A QUEUE             LeetCode #1944
 *  https://leetcode.com/problems/number-of-visible-people-in-a-queue/
 *  Stage 2 · Mixed Test   ->  PATTERN: Monotonic Stack (scan from the right)
 *  Run:  java X05_VisiblePeopleInQueue.java
 * ============================================================================
 *
 *  PROBLEM
 *    heights distinct, people look to the RIGHT. Person i sees j (> i) if everyone
 *    between them is shorter than BOTH. Return how many each person sees.
 *      [10,6,8,5,11,9] -> [3,1,2,1,1,0]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Each person sees a run of increasingly tall people until the first one taller
 *    than themselves. "Until something taller blocks" = monotonic stack.
 *
 *  HOW TO THINK ABOUT IT
 *    Scan from the right with a stack of people (decreasing from bottom to top):
 *    person i pops everyone shorter (they're all visible, and they're now hidden
 *    behind i for anyone further left), then sees one more if the stack is non-empty
 *    (the first taller person).
 *
 *      i=5 (9):  stack []        sees 0         push   [9]
 *      i=4 (11): pops 9 (+1)     sees 1         push   [11]
 *      i=3 (5):  nothing popped, +1 (11)        push   [11,5]
 *      i=2 (8):  pops 5 (+1), +1 (11) = 2       push   [11,8]
 *      i=1 (6):  +1 (8) = 1                     push   [11,8,6]
 *      i=0 (10): pops 6, 8 (+2), +1 (11) = 3
 *
 *  APPROACH 1 · BRUTE FORCE — scan right tracking the tallest in between   Time O(n^2)
 *  APPROACH 2 · MONOTONIC STACK FROM THE RIGHT (best)                      Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each i walk right, counting j while j is taller than everyone between; stop
 *            after the first person taller than i: O(n^2)."
 *    Stack: "From the right, keep a stack of people not yet hidden. Person i sees every
 *            shorter person it pops, plus the first taller one left on the stack. Each person
 *            is pushed and popped once: O(n)."
 *
 *  EDGE CASES   strictly increasing (each sees 1 except the last); decreasing.
 * ============================================================================
 */

import java.util.*;

public class X05_VisiblePeopleInQueue {

    static int[] canSeeBrute(int[] h) {
        int n = h.length;
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            int tallest = 0;                              // tallest strictly between i and j
            for (int j = i + 1; j < n; j++) {
                if (tallest < Math.min(h[i], h[j])) out[i]++;
                tallest = Math.max(tallest, h[j]);
                if (h[j] > h[i]) break;                   // nobody beyond is visible
            }
        }
        return out;
    }

    static int[] canSeePersonsCount(int[] h) {
        int n = h.length;
        int[] out = new int[n];
        Deque<Integer> st = new ArrayDeque<>();           // heights, increasing towards the bottom
        for (int i = n - 1; i >= 0; i--) {
            while (!st.isEmpty() && st.peek() < h[i]) { st.pop(); out[i]++; }
            if (!st.isEmpty()) out[i]++;                  // the first taller person
            st.push(h[i]);
        }
        return out;
    }

    public static void main(String[] args) {
        check("[10,6,8,5,11,9]", new int[]{3, 1, 2, 1, 1, 0}, canSeePersonsCount(new int[]{10, 6, 8, 5, 11, 9}));
        check("[5,1,2,3,10]", new int[]{4, 1, 1, 1, 0}, canSeePersonsCount(new int[]{5, 1, 2, 3, 10}));
        Random r = new Random(5);
        for (int t = 0; t < 400; t++) {
            List<Integer> v = new ArrayList<>();
            for (int x = 1; x <= 20; x++) v.add(x);
            Collections.shuffle(v, r);
            int[] h = v.subList(0, 1 + r.nextInt(10)).stream().mapToInt(Integer::intValue).toArray();
            same(Arrays.toString(h), canSeeBrute(h), canSeePersonsCount(h));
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
