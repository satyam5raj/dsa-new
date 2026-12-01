/*
 * ============================================================================
 *  HARD 03 : SEQUENTIALLY ORDINAL RANK TRACKER                LeetCode #2102
 *  https://leetcode.com/problems/sequentially-ordinal-rank-tracker/
 *  Stage 6 · Pattern 54 · Two Heaps
 *  Run:  java H03_SORTracker.java
 * ============================================================================
 *
 *  PROBLEM
 *    add(name, score). "Better" = higher score, ties -> lexicographically smaller name.
 *    The i-th call to get() returns the i-th best location among all added so far.
 *      add bradford 2, add branford 3, get -> branford, add alps 2, get -> alps, ...
 *
 *  HOW TO THINK ABOUT IT
 *    The query index i only grows by one per get(). Split the locations at that index:
 *      best = the i best so far, in a MIN heap by "goodness" (root = the WORST of them =
 *             the i-th best)
 *      rest = everything else, in a MAX heap by goodness (root = the best of the rest)
 *    add(x): push into best; then move best's worst into rest  (best keeps size i-1 before a get)
 *    get():  move rest's best into best; return best's root; (now best has size i)
 *    Invariant: every element in best is better than every element in rest.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Keep a sorted list; binary insert O(n); get reads index i.
 *    2. Two heaps split at the moving index -> O(log n) both.
 *
 *  APPROACH 1 · SORTED LIST + BINARY INSERT              add O(n), get O(1)
 *  APPROACH 2 · TWO HEAPS AT THE QUERY BOUNDARY (best)   add O(log n), get O(log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List:  "Insert in sorted order; get returns position i, then i++."
 *    Heaps: "One heap holds the top i−1 (worst on top), the other holds the rest (best on top). A
 *            new item passes through the top heap so the boundary stays ordered. get moves the best
 *            of the rest across and returns the top heap's worst — exactly the i-th best."
 *
 *  EDGE CASES   ties on score (name order); many adds before the first get.
 * ============================================================================
 */

import java.util.*;

public class H03_SORTracker {

    record Loc(String name, int score) {}
    static final Comparator<Loc> BETTER_FIRST = (a, b) -> a.score != b.score ? b.score - a.score : a.name.compareTo(b.name);

    static class SortedList {
        final List<Loc> a = new ArrayList<>(); int i = 0;
        void add(String n, int s) { Loc l = new Loc(n, s); int p = Collections.binarySearch(a, l, BETTER_FIRST); a.add(p < 0 ? -p - 1 : p, l); }
        String get() { return a.get(i++).name; }
    }

    static class SORTracker {
        private final PriorityQueue<Loc> best = new PriorityQueue<>(BETTER_FIRST.reversed());   // worst of the best on top
        private final PriorityQueue<Loc> rest = new PriorityQueue<>(BETTER_FIRST);              // best of the rest on top
        void add(String name, int score) {
            best.offer(new Loc(name, score));
            rest.offer(best.poll());                              // keep best at size (gets so far)
        }
        String get() {
            best.offer(rest.poll());
            return best.peek().name;
        }
    }

    public static void main(String[] args) {
        SORTracker t = new SORTracker();
        List<String> got = new ArrayList<>();
        t.add("bradford", 2); t.add("branford", 3); got.add(t.get());
        t.add("alps", 2); got.add(t.get());
        t.add("orland", 2); got.add(t.get());
        t.add("orlando", 3); got.add(t.get());
        t.add("alpine", 2); got.add(t.get());
        got.add(t.get());
        check("example", List.of("branford", "alps", "bradford", "bradford", "bradford", "orland"), got);
        Random r = new Random(162);
        for (int round = 0; round < 100; round++) {
            SortedList a = new SortedList(); SORTracker b = new SORTracker();
            int added = 0, gets = 0;
            Set<String> names = new HashSet<>();
            for (int op = 0; op < 40; op++) {
                if (gets < added && r.nextInt(3) == 0) { gets++; same("get", a.get(), b.get()); }
                else {
                    String n; do n = randString(r, 1 + r.nextInt(3), "abc"); while (!names.add(n));
                    if (names.size() > 30) break;
                    int s = r.nextInt(5); a.add(n, s); b.add(n, s); added++;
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
