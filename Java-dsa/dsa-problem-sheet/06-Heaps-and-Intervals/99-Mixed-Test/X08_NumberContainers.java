/*
 * ============================================================================
 *  MIXED 08 : DESIGN A NUMBER CONTAINER SYSTEM                LeetCode #2349
 *  https://leetcode.com/problems/design-a-number-container-system/
 *  Stage 6 · Mixed Test   ->  PATTERN: Map of heaps with lazy deletion (or TreeSets)
 *  Run:  java X08_NumberContainers.java
 * ============================================================================
 *
 *  PROBLEM
 *    change(index, number) puts number at index (replacing what was there); find(number)
 *    returns the SMALLEST index holding number, or -1. Indices up to 10^9, 10^5 calls.
 *      find(10) -1; change(2,10) change(1,10) change(3,10) change(5,10); find(10) 1;
 *      change(1,20); find(10) 2
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Smallest index per number, with overwrites" -> per-number min structure that tolerates
 *    removals: TreeSet (remove directly) or min heap + lazy deletion (validate the top).
 *
 *  HOW TO THINK ABOUT IT
 *    at: index -> number.
 *    TreeSet version: change removes index from the old number's set, adds to the new one.
 *    Heap version: change only pushes index into the new number's heap. find(number) pops
 *    heap tops while at[top] != number (stale), then peeks.
 *
 *  APPROACH 1 · SCAN ALL INDICES ON find                 find O(n)
 *  APPROACH 2 · TreeSet PER NUMBER                       O(log n)
 *  APPROACH 3 · MIN HEAP PER NUMBER + LAZY DELETION      amortised O(log n), simple change()
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "Look at all indices currently holding the number."
 *    Tree: "Each number keeps a sorted set of its indices; change moves the index between sets."
 *    Heap: "Each number has a min-heap of indices that ever held it. When asked, discard tops that
 *           now hold a different number; the first valid top is the answer."
 *
 *  EDGE CASES   changing an index to the same number; number never seen -> -1.
 * ============================================================================
 */

import java.util.*;

public class X08_NumberContainers {

    interface NC { void change(int i, int n); int find(int n); }

    static class Scan implements NC {
        final Map<Integer, Integer> at = new HashMap<>();
        public void change(int i, int n) { at.put(i, n); }
        public int find(int n) { int best = -1; for (var e : at.entrySet()) if (e.getValue() == n && (best == -1 || e.getKey() < best)) best = e.getKey(); return best; }
    }

    static class TreeNC implements NC {
        final Map<Integer, Integer> at = new HashMap<>(); final Map<Integer, TreeSet<Integer>> idx = new HashMap<>();
        public void change(int i, int n) {
            Integer old = at.put(i, n);
            if (old != null) idx.get(old).remove(i);
            idx.computeIfAbsent(n, x -> new TreeSet<>()).add(i);
        }
        public int find(int n) { TreeSet<Integer> s = idx.get(n); return s == null || s.isEmpty() ? -1 : s.first(); }
    }

    static class NumberContainers implements NC {
        private final Map<Integer, Integer> at = new HashMap<>();
        private final Map<Integer, PriorityQueue<Integer>> heaps = new HashMap<>();
        public void change(int index, int number) {
            at.put(index, number);
            heaps.computeIfAbsent(number, x -> new PriorityQueue<>()).offer(index);
        }
        public int find(int number) {
            PriorityQueue<Integer> h = heaps.get(number);
            if (h == null) return -1;
            while (!h.isEmpty() && at.get(h.peek()) != number) h.poll();   // stale entries
            return h.isEmpty() ? -1 : h.peek();
        }
    }

    public static void main(String[] args) {
        NumberContainers nc = new NumberContainers();
        List<Integer> got = new ArrayList<>(List.of(nc.find(10)));
        nc.change(2, 10); nc.change(1, 10); nc.change(3, 10); nc.change(5, 10);
        got.add(nc.find(10));
        nc.change(1, 20); got.add(nc.find(10));
        check("example", List.of(-1, 1, 2), got);
        Random r = new Random(232);
        for (int t = 0; t < 100; t++) {
            NC a = new Scan(), b = new TreeNC(), c = new NumberContainers();
            for (int op = 0; op < 60; op++) {
                if (r.nextBoolean()) { int i = r.nextInt(10), n = r.nextInt(4); a.change(i, n); b.change(i, n); c.change(i, n); }
                else { int n = r.nextInt(4); int w = a.find(n); same("tree", w, b.find(n)); same("heap", w, c.find(n)); }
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
