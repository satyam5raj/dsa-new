/*
 * ============================================================================
 *  MEDIUM 02 : DESIGN BROWSER HISTORY                         LeetCode #1472
 *  https://leetcode.com/problems/design-browser-history/
 *  Stage 6 · Pattern 60 · LRU Cache
 *  Run:  java M02_BrowserHistory.java
 * ============================================================================
 *
 *  PROBLEM
 *    BrowserHistory(homepage); visit(url) clears forward history; back(steps) / forward(steps)
 *    move at most that many pages and return the current URL.
 *
 *  HOW TO THINK ABOUT IT
 *    Doubly linked list of pages with a "current" pointer: visit = cut everything after cur,
 *    append; back/forward = walk prev/next. Walking is O(steps).
 *    Better: an ARRAY with `cur` and `end` (last valid index):
 *        visit: cur++, write url at cur, end = cur      (forward pages are logically erased)
 *        back(s): cur = max(0, cur - s)
 *        forward(s): cur = min(end, cur + s)
 *    All O(1) (amortised for the array growth).
 *
 *  APPROACH 1 · TWO STACKS (back stack, forward stack)    back/forward O(steps)
 *  APPROACH 2 · DOUBLY LINKED LIST + CURRENT NODE         back/forward O(steps)
 *  APPROACH 3 · ARRAY + cur + end (best)                  every op O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Stacks: "Moving back pops from the history stack onto the forward stack; visiting clears the
 *             forward stack."
 *    DLL:    "Pages as nodes; visit drops the tail after the current node."
 *    Array:  "Positions are indices. Visiting overwrites at cur + 1 and shrinks the valid end to it;
 *             back and forward are clamped index arithmetic."
 *
 *  EDGE CASES   back beyond the start (clamp to homepage); forward after a visit (nothing ahead).
 * ============================================================================
 */

import java.util.*;

public class M02_BrowserHistory {

    interface B { void visit(String u); String back(int s); String forward(int s); }

    static class Stacks implements B {
        final Deque<String> hist = new ArrayDeque<>(), fwd = new ArrayDeque<>();
        Stacks(String home) { hist.push(home); }
        public void visit(String u) { hist.push(u); fwd.clear(); }
        public String back(int s) { while (s-- > 0 && hist.size() > 1) fwd.push(hist.pop()); return hist.peek(); }
        public String forward(int s) { while (s-- > 0 && !fwd.isEmpty()) hist.push(fwd.pop()); return hist.peek(); }
    }

    static class BrowserHistory implements B {
        private final List<String> pages = new ArrayList<>();
        private int cur = 0, end = 0;
        BrowserHistory(String homepage) { pages.add(homepage); }
        public void visit(String url) {
            cur++;
            if (cur < pages.size()) pages.set(cur, url); else pages.add(url);
            end = cur;                                                 // forward history gone
        }
        public String back(int steps) { cur = Math.max(0, cur - steps); return pages.get(cur); }
        public String forward(int steps) { cur = Math.min(end, cur + steps); return pages.get(cur); }
    }

    public static void main(String[] args) {
        BrowserHistory b = new BrowserHistory("leetcode.com");
        b.visit("google.com"); b.visit("facebook.com"); b.visit("youtube.com");
        List<String> got = new ArrayList<>(List.of(b.back(1), b.back(1), b.forward(1)));
        b.visit("linkedin.com");
        got.addAll(List.of(b.forward(2), b.back(2), b.back(7)));
        check("example", List.of("facebook.com", "google.com", "facebook.com", "linkedin.com", "google.com", "leetcode.com"), got);
        Random r = new Random(202);
        for (int t = 0; t < 100; t++) {
            Stacks a = new Stacks("h"); BrowserHistory c = new BrowserHistory("h");
            for (int op = 0; op < 50; op++) {
                switch (r.nextInt(3)) {
                    case 0 -> { String u = "u" + r.nextInt(100); a.visit(u); c.visit(u); }
                    case 1 -> { int s = 1 + r.nextInt(5); same("back", a.back(s), c.back(s)); }
                    default -> { int s = 1 + r.nextInt(5); same("forward", a.forward(s), c.forward(s)); }
                }
            }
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
