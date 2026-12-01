/*
 * ============================================================================
 *  MEDIUM 02 : MAXIMUM ICE CREAM BARS                         LeetCode #1833
 *  https://leetcode.com/problems/maximum-ice-cream-bars/
 *  Stage 3 · Pattern 27 · Counting Sort
 *  Run:  java M02_MaxIceCreamBars.java
 * ============================================================================
 *
 *  PROBLEM
 *    costs[i] = price of bar i, coins = budget. Maximum number of bars you can buy.
 *    The problem asks you to solve it with COUNTING SORT. costs[i] <= 10^5.
 *      costs [1,3,2,4,1], coins 7 -> 4      (1 + 1 + 2 + 3)
 *
 *  HOW TO THINK ABOUT IT
 *    Greedy: buy the cheapest bars first. "Cheapest first" needs order, and the
 *    price range is small -> count bars per price, then walk prices upward buying as
 *    many as the budget allows at each price:
 *
 *      count: 1→2, 2→1, 3→1, 4→1        coins 7
 *      price 1: buy 2 (coins 5)  price 2: buy 1 (coins 3)  price 3: buy 1 (coins 0)  -> 4
 *
 *    At a price p with c bars, buy min(c, coins / p) at once.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Sort + greedy -> O(n log n).
 *    2. Counting sort + greedy -> O(n + maxCost).
 *
 *  APPROACH 1 · BRUTE FORCE — sort + greedy               Time O(n log n)        Space O(1)*
 *  APPROACH 2 · COUNTING + GREEDY (best)                  Time O(n + maxCost)    Space O(maxCost)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Greedy only needs prices in increasing order, and counting provides that in
 *    linear time for a bounded range.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "Cheapest first is optimal (exchange argument). Sort and buy until money runs out."
 *    Count: "Prices are at most 10^5: count bars per price and walk prices upward, buying
 *            min(count, coins / price) at each price. O(n + 10^5)."
 *
 *  EDGE CASES   can't afford any; can afford all; many bars at one price.
 * ============================================================================
 */

import java.util.*;

public class M02_MaxIceCreamBars {

    static int maxIceCreamSort(int[] costs, int coins) {
        int[] c = costs.clone();
        Arrays.sort(c);
        int bought = 0;
        for (int p : c) { if (p > coins) break; coins -= p; bought++; }
        return bought;
    }

    static int maxIceCream(int[] costs, int coins) {
        int max = 0;
        for (int c : costs) max = Math.max(max, c);
        int[] cnt = new int[max + 1];
        for (int c : costs) cnt[c]++;
        int bought = 0;
        for (int p = 1; p <= max && coins >= p; p++) {
            int take = Math.min(cnt[p], coins / p);
            bought += take;
            coins -= take * p;
        }
        return bought;
    }

    public static void main(String[] args) {
        check("[1,3,2,4,1] coins 7", 4, maxIceCream(new int[]{1, 3, 2, 4, 1}, 7));
        check("[10,6,8,7,7,8] coins 5", 0, maxIceCream(new int[]{10, 6, 8, 7, 7, 8}, 5));
        check("[1,6,3,1,2,5] coins 20", 6, maxIceCream(new int[]{1, 6, 3, 1, 2, 5}, 20));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            int[] c = randArray(r, 1 + r.nextInt(12), 1, 10);
            int coins = r.nextInt(50);
            same(Arrays.toString(c) + " coins=" + coins, maxIceCreamSort(c, coins), maxIceCream(c, coins));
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
