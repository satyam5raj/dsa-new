/*
 * ============================================================================
 *  EASY 02 : FINAL PRICES WITH A SPECIAL DISCOUNT IN A SHOP   LeetCode #1475
 *  https://leetcode.com/problems/final-prices-with-a-special-discount-in-a-shop/
 *  Stage 2 · Pattern 17 · Monotonic Stack
 *  Run:  java E02_FinalPricesDiscount.java
 * ============================================================================
 *
 *  PROBLEM
 *    For item i the discount is prices[j] for the FIRST j > i with prices[j] <=
 *    prices[i] (0 if none). Return the final prices.
 *      [8,4,6,2,3] -> [4,2,4,2,3]
 *
 *  HOW TO THINK ABOUT IT
 *    "First j to the right with prices[j] <= prices[i]" = next smaller-or-equal.
 *    Increasing stack of indexes; a new price <= top pops it and is its discount.
 *
 *      8 -> push            [8]
 *      4 <= 8 -> 8-4 = 4    [4]
 *      6 -> push            [4,6]
 *      2 <= 6 -> 6-2 = 4; 2 <= 4 -> 4-2 = 2    [2]
 *      3 -> push            [2,3]   leftovers pay full price
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each i scan right for the first smaller-or-equal -> O(n^2).
 *    2. Monotonic increasing stack -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — scan right                  Time O(n^2)  Space O(1)
 *  APPROACH 2 · MONOTONIC STACK (best)                    Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The stack holds only items still waiting for a discount; each item leaves it once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each item scan to the right for the first price <= it: O(n^2)."
 *    Stack: "Keep indexes of items waiting for a discount, prices increasing. A new price
 *            that is <= the top is that item's discount, so I pop and subtract, repeating
 *            while it applies. O(n)."
 *
 *  EDGE CASES   equal prices count ("<="); increasing prices (no discounts).
 * ============================================================================
 */

import java.util.*;

public class E02_FinalPricesDiscount {

    static int[] finalPricesBrute(int[] p) {
        int[] out = p.clone();
        for (int i = 0; i < p.length; i++)
            for (int j = i + 1; j < p.length; j++) if (p[j] <= p[i]) { out[i] = p[i] - p[j]; break; }
        return out;
    }

    static int[] finalPrices(int[] p) {
        int[] out = p.clone();
        Deque<Integer> st = new ArrayDeque<>();                 // indexes, prices increasing
        for (int i = 0; i < p.length; i++) {
            while (!st.isEmpty() && p[i] <= p[st.peek()]) { int j = st.pop(); out[j] = p[j] - p[i]; }
            st.push(i);
        }
        return out;
    }

    public static void main(String[] args) {
        check("[8,4,6,2,3]", new int[]{4, 2, 4, 2, 3}, finalPrices(new int[]{8, 4, 6, 2, 3}));
        check("[1,2,3,4,5]", new int[]{1, 2, 3, 4, 5}, finalPrices(new int[]{1, 2, 3, 4, 5}));
        check("[10,1,1,6]", new int[]{9, 0, 1, 6}, finalPrices(new int[]{10, 1, 1, 6}));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 9);
            same(Arrays.toString(a), finalPricesBrute(a), finalPrices(a));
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
