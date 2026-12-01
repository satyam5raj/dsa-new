/*
 * ============================================================================
 *  EASY 02 : TEEMO ATTACKING                                  LeetCode #495
 *  https://leetcode.com/problems/teemo-attacking/
 *  Stage 6 · Pattern 56 · Merge Intervals
 *  Run:  java E02_TeemoAttacking.java
 * ============================================================================
 *
 *  PROBLEM
 *    Attack at time t poisons [t, t + duration - 1]; a new attack resets the timer.
 *    timeSeries is sorted. Total poisoned seconds?
 *      [1,4], 2 -> 4      [1,2], 2 -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Each attack is the interval [t, t + d). The total length of their UNION is the answer.
 *    Already sorted -> sweep: an attack contributes min(d, next attack time - t) (the part
 *    before the next attack takes over); the last attack contributes d.
 *        [1,2], d 2: min(2, 1) + 2 = 3
 *
 *  APPROACH 1 · MARK EVERY POISONED SECOND IN A SET      Time O(n · d)  Space O(n · d)
 *  APPROACH 2 · MERGE INTERVALS, SUM LENGTHS             Time O(n)      Space O(1)
 *  APPROACH 3 · SUM min(d, gap) (best, same thing)       Time O(n)      Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:   "Add every poisoned second to a set and return its size (too slow for big durations)."
 *    Merge: "Attacks are intervals sorted by start; total covered length of their union."
 *    Gap:   "Each attack lasts until the next attack or its duration, whichever is sooner."
 *
 *  EDGE CASES   duration 0; single attack; huge durations (use long if summing; int fits per LC).
 * ============================================================================
 */

import java.util.*;

public class E02_TeemoAttacking {

    static int viaSet(int[] ts, int d) { Set<Integer> s = new HashSet<>(); for (int t : ts) for (int k = 0; k < d; k++) s.add(t + k); return s.size(); }

    static int viaMerge(int[] ts, int d) {
        int total = 0; long curStart = -1, curEnd = -1;              // half-open [start, end)
        for (int t : ts) {
            if (t > curEnd) { total += curEnd - curStart; curStart = t; curEnd = (long) t + d; }
            else curEnd = (long) t + d;
        }
        return (int) (total + (curEnd - curStart));
    }

    static int findPoisonedDuration(int[] timeSeries, int duration) {
        int total = 0;
        for (int i = 0; i < timeSeries.length; i++)
            total += i + 1 < timeSeries.length ? Math.min(duration, timeSeries[i + 1] - timeSeries[i]) : duration;
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 4, findPoisonedDuration(new int[]{1, 4}, 2));
        check("example 2", 3, findPoisonedDuration(new int[]{1, 2}, 2));
        Random r = new Random(171);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 0, 30); Arrays.sort(a);
            int d = r.nextInt(6);
            int want = viaSet(a, d);
            same("merge", want, viaMerge(a, d));
            same("gap", want, findPoisonedDuration(a, d));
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
