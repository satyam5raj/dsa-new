/*
 * ============================================================================
 *  MEDIUM 04 : RESTAURANT CUSTOMERS                           CSES 1619
 *  https://cses.fi/problemset/task/1619
 *  Stage 10 · Pattern 120 · Line Sweep
 *  Run:  java M04_RestaurantCustomers.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    n customers (<= 2·10^5) with arrival and leaving times (all 2n times distinct, <= 10^9). Maximum number
 *    of customers in the restaurant at the same time.
 *      (5,8), (2,4), (3,9) -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Classic sweep. With all times distinct no tie rule is needed. Two-pointer variant: sort arrivals and
 *    departures separately and merge them like merge sort.
 *
 *  APPROACH 1 · COUNT PRESENT CUSTOMERS AT EACH ARRIVAL  Time O(n^2)
 *  APPROACH 2 · SORT ARRIVALS AND DEPARTURES, MERGE (best)   Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The count only changes at arrivals and departures. Walking through both sorted lists, I add one for an
 *     arrival, subtract one for a departure, and keep the maximum."
 *
 *  EDGE CASES   one customer -> 1.
 * ============================================================================
 */

import java.util.*;

public class M04_RestaurantCustomers {

    static int brute(int[][] c) { int best = 0; for (int[] a : c) { int k = 0; for (int[] b : c) if (b[0] <= a[0] && a[0] < b[1]) k++; best = Math.max(best, k); } return best; }

    static int maxCustomers(int[][] customers) {
        int n = customers.length; int[] in = new int[n], out = new int[n];
        for (int i = 0; i < n; i++) { in[i] = customers[i][0]; out[i] = customers[i][1]; }
        Arrays.sort(in); Arrays.sort(out);
        int i = 0, j = 0, cur = 0, best = 0;
        while (i < n) { if (in[i] < out[j]) { cur++; i++; best = Math.max(best, cur); } else { cur--; j++; } }
        return best;
    }

    public static void main(String[] args) {
        check("CSES sample", 2, maxCustomers(new int[][]{{5, 8}, {2, 4}, {3, 9}}));
        Random r = new Random(639);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8); List<Integer> times = new ArrayList<>(); for (int i = 1; i <= 2 * n; i++) times.add(i * 3); Collections.shuffle(times, r);
            int[][] c = new int[n][]; for (int i = 0; i < n; i++) { int a = times.get(2 * i), b = times.get(2 * i + 1); c[i] = new int[]{Math.min(a, b), Math.max(a, b)}; }
            same("random", brute(c), maxCustomers(c));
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
