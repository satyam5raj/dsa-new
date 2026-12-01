/*
 * ============================================================================
 *  EASY 01 : MOVIE FESTIVAL                                   CSES #1629
 *  https://cses.fi/problemset/task/1629
 *  Stage 8 · Pattern 83 · Activity Selection
 *  Run:  java E01_MovieFestival.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n movies with start and end times (n ≤ 2·10^5). You watch a movie entirely; a new one can start at
 *    the moment the previous ends. Maximum number of movies.
 *      [[3,5],[4,9],[5,8]] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Activity selection with half-open intervals: sort by end; take a movie if start >= last end.
 *
 *  APPROACH 1 · ALL SUBSETS (tiny)                       Time O(2^n · n log n)
 *  APPROACH 2 · SORT BY END + GREEDY (best)              Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Sort by ending time; watch each movie that starts no earlier than the last one I watched ended.
 *     Finishing early never hurts."
 *
 *  EDGE CASES   equal end times; back-to-back movies.
 * ============================================================================
 */

import java.util.*;

public class E01_MovieFestival {

    static int brute(int[][] m) {
        int n = m.length, best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            List<int[]> l = new ArrayList<>(); for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) l.add(m[i]);
            l.sort((a, b) -> a[0] - b[0]);
            boolean ok = true; for (int i = 1; i < l.size() && ok; i++) ok = l.get(i)[0] >= l.get(i - 1)[1];
            if (ok) best = Math.max(best, l.size());
        }
        return best;
    }

    static int movieFestival(int[][] movies) {
        int[][] m = movies.clone();
        Arrays.sort(m, (a, b) -> Integer.compare(a[1], b[1]));
        int count = 0; long lastEnd = Long.MIN_VALUE;
        for (int[] x : m) if (x[0] >= lastEnd) { count++; lastEnd = x[1]; }
        return count;
    }

    public static void main(String[] args) {
        check("example", 2, movieFestival(new int[][]{{3, 5}, {4, 9}, {5, 8}}));
        Random r = new Random(369);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10); int[][] m = new int[n][];
            for (int i = 0; i < n; i++) { int a = r.nextInt(20); m[i] = new int[]{a, a + 1 + r.nextInt(6)}; }
            same("random", brute(m), movieFestival(m));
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
