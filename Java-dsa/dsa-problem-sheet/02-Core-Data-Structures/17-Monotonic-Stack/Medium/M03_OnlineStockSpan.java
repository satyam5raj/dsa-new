/*
 * ============================================================================
 *  MEDIUM 03 : ONLINE STOCK SPAN                              LeetCode #901
 *  https://leetcode.com/problems/online-stock-span/
 *  Stage 2 · Pattern 17 · Monotonic Stack
 *  Run:  java M03_OnlineStockSpan.java
 * ============================================================================
 *
 *  PROBLEM
 *    next(price) returns the span: the number of consecutive days up to today
 *    (inclusive) whose price was <= today's price.
 *      100, 80, 60, 70, 60, 75, 85 -> 1, 1, 1, 2, 1, 4, 6
 *
 *  HOW TO THINK ABOUT IT
 *    Span = distance back to the previous GREATER price. Keep a decreasing stack
 *    of (price, span). A new price absorbs every smaller-or-equal entry, adding
 *    their spans (those days are covered too):
 *
 *      75 arrives, stack [(100,1),(80,1),(70,2),(60,1)]
 *      pop (60,1) -> span 2, pop (70,2) -> span 4, stop at 80 -> push (75,4)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: store all prices; on each call walk backwards while <= -> O(n) per call.
 *    2. Monotonic stack of (price, span) -> amortized O(1) per call.
 *
 *  APPROACH 1 · BRUTE FORCE — walk back over history      O(n) per call, O(n^2) total
 *  APPROACH 2 · (price, span) STACK (best)                amortized O(1) per call
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Once a price is absorbed by a bigger later price, it can never be the
 *    blocking price for anyone after, so it's removed for good (its days live on
 *    inside the span of the price that absorbed it).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Keep all prices and count backwards while they're <= today: O(n) per call."
 *    Stack: "The stack holds prices in decreasing order with the span each covers. Today's
 *            span starts at 1 and absorbs the span of every popped smaller-or-equal price.
 *            Each price is pushed and popped once, so it's amortized O(1) per call."
 *
 *  EDGE CASES   strictly decreasing (all 1); strictly increasing (1,2,3,...); equal prices.
 * ============================================================================
 */

import java.util.*;

public class M03_OnlineStockSpan {

    static class StockSpannerBrute {
        final List<Integer> prices = new ArrayList<>();
        int next(int price) {
            prices.add(price);
            int span = 0;
            for (int i = prices.size() - 1; i >= 0 && prices.get(i) <= price; i--) span++;
            return span;
        }
    }

    static class StockSpanner {
        final Deque<int[]> st = new ArrayDeque<>();      // {price, span}, prices decreasing
        int next(int price) {
            int span = 1;
            while (!st.isEmpty() && st.peek()[0] <= price) span += st.pop()[1];
            st.push(new int[]{price, span});
            return span;
        }
    }

    public static void main(String[] args) {
        StockSpanner s = new StockSpanner();
        List<Integer> got = new ArrayList<>();
        for (int p : new int[]{100, 80, 60, 70, 60, 75, 85}) got.add(s.next(p));
        check("LeetCode example", List.of(1, 1, 1, 2, 1, 4, 6), got);
        Random r = new Random(5);
        for (int t = 0; t < 200; t++) {
            StockSpannerBrute b = new StockSpannerBrute();
            StockSpanner f = new StockSpanner();
            for (int k = 0; k < 20; k++) { int p = 1 + r.nextInt(10); same("price " + p, b.next(p), f.next(p)); }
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
