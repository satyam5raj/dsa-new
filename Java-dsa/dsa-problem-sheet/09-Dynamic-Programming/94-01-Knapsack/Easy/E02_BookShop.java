/*
 * ============================================================================
 *  EASY 02 : BOOK SHOP                                        CSES 1158
 *  https://cses.fi/problemset/task/1158
 *  Stage 9 · Pattern 94 · 0/1 Knapsack
 *  Run:  java E02_BookShop.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    n books (<= 1000), book i costs price[i] and has pages[i]. Budget x (<= 10^5). Each book at most
 *    once. Maximum total pages.
 *      x 10, price [4,8,5,3], pages [5,12,8,1] -> 13   (books 1 and 3: price 4+5, pages 5+8)
 *
 *  HOW TO THINK ABOUT IT
 *    Textbook 0/1 knapsack: weight = price, value = pages, capacity = budget. n·x = 10^8 simple
 *    operations — needs the one-row version (a 2-D int table would be 400 MB).
 *
 *  APPROACH 1 · ALL SUBSETS                              Time O(2^n)
 *  APPROACH 2 · ONE-ROW KNAPSACK ON PRICE                Time O(n·x)  Space O(x)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Budget is the capacity, pages are the value. dp[c] = most pages spending at most c; for each book I
 *     update c from x down to its price."
 *
 *  EDGE CASES   all books too expensive -> 0.
 * ============================================================================
 */

import java.util.*;

public class E02_BookShop {

    static int brute(int x, int[] h, int[] s) {
        int n = h.length, best = 0;
        for (int m = 0; m < 1 << n; m++) { int c = 0, p = 0; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { c += h[i]; p += s[i]; } if (c <= x) best = Math.max(best, p); }
        return best;
    }

    static int maxPages(int x, int[] price, int[] pages) {
        int[] dp = new int[x + 1];
        for (int i = 0; i < price.length; i++)
            for (int c = x; c >= price[i]; c--)
                dp[c] = Math.max(dp[c], dp[c - price[i]] + pages[i]);
        return dp[x];
    }

    public static void main(String[] args) {
        check("CSES sample", 13, maxPages(10, new int[]{4, 8, 5, 3}, new int[]{5, 12, 8, 1}));
        Random r = new Random(446);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10); int[] h = randArray(r, n, 1, 15), s = randArray(r, n, 1, 20); int x = r.nextInt(40);
            same("random", brute(x, h, s), maxPages(x, h, s));
        }
        int[] h = new int[1000], s = new int[1000]; Random b = new Random(1); for (int i = 0; i < 1000; i++) { h[i] = 1 + b.nextInt(1000); s[i] = 1 + b.nextInt(1000); }
        check("n 1000, x 10^5 (fast)", true, maxPages(100000, h, s) > 0);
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
