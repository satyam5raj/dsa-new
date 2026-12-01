/*
 * ============================================================================
 *  MEDIUM 02 : ONLINE STOCK SPAN  (revisited as an augmented stack)   LeetCode #901
 *  https://leetcode.com/problems/online-stock-span/
 *  Stage 6 · Pattern 62 · Min Stack
 *  Run:  java M02_StockSpanner.java
 *  Full write-up (monotonic stack): 02-Core-Data-Structures/17-Monotonic-Stack/Medium/M03_OnlineStockSpan.java
 * ============================================================================
 *
 *  WHY IT'S AN AUGMENTED-STACK PROBLEM
 *    The span of today's price = consecutive days back (including today) with price <= today.
 *    Each stack entry stores (price, span) — the span AUGMENTS the entry just like minSoFar
 *    in Min Stack. When today's price pops a smaller-or-equal entry, today inherits its whole
 *    span at once, so each entry is popped once -> amortised O(1).
 *      100, 80, 60, 70, 60, 75, 85 -> 1, 1, 1, 2, 1, 4, 6
 *
 *  APPROACH 1 · WALK BACK THROUGH ALL PRICES             O(n) per call
 *  APPROACH 2 · STACK OF (price, span)                   amortised O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Each stack entry carries how many days it already covers. A new price absorbs every entry
 *     that isn't higher, adding their spans to its own, and is pushed with the total."
 * ============================================================================
 */

import java.util.*;

public class M02_StockSpanner {

    static class Walk { final List<Integer> p = new ArrayList<>(); int next(int price) { p.add(price); int s = 0; for (int i = p.size() - 1; i >= 0 && p.get(i) <= price; i--) s++; return s; } }

    static class StockSpanner {
        private final Deque<int[]> st = new ArrayDeque<>();           // {price, span}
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
        check("example", List.of(1, 1, 1, 2, 1, 4, 6), got);
        Random r = new Random(213);
        for (int t = 0; t < 100; t++) {
            Walk a = new Walk(); StockSpanner b = new StockSpanner();
            for (int i = 0; i < 50; i++) { int p = r.nextInt(20); same("span", a.next(p), b.next(p)); }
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
