/*
 * ============================================================================
 *  EASY 02 : N MEETINGS IN ONE ROOM                           GeeksforGeeks
 *  https://www.geeksforgeeks.org/problems/n-meetings-in-one-room-1587115620/1
 *  Stage 8 · Pattern 83 · Activity Selection
 *  Run:  java E02_NMeetings.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    start[i], end[i] for n meetings in one room. A meeting can start only STRICTLY after the previous
 *    one ends (start > last end; touching is not allowed). Maximum number of meetings.
 *      start [1,3,0,5,8,5], end [2,4,6,7,9,9] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Same greedy, CLOSED intervals: sort by end; take if start > lastEnd. The comparison (>= vs >) is
 *    the only difference from Movie Festival — always confirm whether touching endpoints conflict.
 *
 *  APPROACH 1 · ALL SUBSETS (tiny)                       Time O(2^n · n)
 *  APPROACH 2 · SORT BY END + GREEDY (best)              Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Earliest-finishing compatible meeting first; here 'compatible' means it starts strictly after the
 *     last chosen meeting ends."
 *
 *  EDGE CASES   meetings ending and starting at the same time conflict.
 * ============================================================================
 */

import java.util.*;

public class E02_NMeetings {

    static int brute(int[] s, int[] e) {
        int n = s.length, best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            List<int[]> l = new ArrayList<>(); for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) l.add(new int[]{s[i], e[i]});
            l.sort((a, b) -> a[0] - b[0]);
            boolean ok = true; for (int i = 1; i < l.size() && ok; i++) ok = l.get(i)[0] > l.get(i - 1)[1];
            if (ok) best = Math.max(best, l.size());
        }
        return best;
    }

    static int maxMeetings(int[] start, int[] end) {
        int n = start.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Integer.compare(end[a], end[b]));
        int count = 0; long lastEnd = Long.MIN_VALUE;
        for (int i : idx) if (start[i] > lastEnd) { count++; lastEnd = end[i]; }
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 4, maxMeetings(new int[]{1, 3, 0, 5, 8, 5}, new int[]{2, 4, 6, 7, 9, 9}));
        check("example 2", 1, maxMeetings(new int[]{10, 12, 20}, new int[]{20, 25, 30}));
        Random r = new Random(370);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10); int[] s = new int[n], e = new int[n];
            for (int i = 0; i < n; i++) { s[i] = r.nextInt(20); e[i] = s[i] + r.nextInt(6); }
            same("random", brute(s, e), maxMeetings(s, e));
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
