/*
 * ============================================================================
 *  HARD 01 : MAXIMUM FREQUENCY STACK  (revisited as augmented stacks)   LeetCode #895
 *  https://leetcode.com/problems/maximum-frequency-stack/
 *  Stage 6 · Pattern 62 · Min Stack
 *  Run:  java H01_FreqStack.java
 *  Full write-up (scan, heap, stack per frequency): 06-Heaps-and-Intervals/61-LFU-Cache/Medium/M01_FreqStack.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Each pushed copy is augmented with "the frequency this value reached at this push".
 *    Grouping pushes by that frequency gives one stack per level; the highest non-empty
 *    level answers pop in O(1) — the per-entry information, again, does all the work.
 *    Here the entries are stored as an explicit list of stacks (ArrayList index = frequency)
 *    instead of a map.
 *
 *  APPROACH 1 · HEAP OF (freq at push, push time)        O(log n)
 *  APPROACH 2 · LIST OF STACKS INDEXED BY FREQUENCY      O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Every push records the value's new frequency and drops it onto the stack for that
 *     frequency. The top of the highest stack is the most frequent and, among ties, the latest."
 * ============================================================================
 */

import java.util.*;

public class H01_FreqStack {

    static class HeapFS {
        final Map<Integer, Integer> f = new HashMap<>(); int time = 0;
        final PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] != b[0] ? b[0] - a[0] : b[1] - a[1]);
        void push(int v) { pq.offer(new int[]{f.merge(v, 1, Integer::sum), time++, v}); }
        int pop() { int v = pq.poll()[2]; f.merge(v, -1, Integer::sum); return v; }
    }

    static class FreqStack {
        private final Map<Integer, Integer> freq = new HashMap<>();
        private final List<Deque<Integer>> levels = new ArrayList<>(List.of(new ArrayDeque<>()));   // index 0 unused
        void push(int val) {
            int f = freq.merge(val, 1, Integer::sum);
            if (f == levels.size()) levels.add(new ArrayDeque<>());
            levels.get(f).push(val);
        }
        int pop() {
            Deque<Integer> top = levels.get(levels.size() - 1);
            int v = top.pop();
            freq.merge(v, -1, Integer::sum);
            if (top.isEmpty()) levels.remove(levels.size() - 1);
            return v;
        }
    }

    public static void main(String[] args) {
        FreqStack f = new FreqStack();
        for (int v : new int[]{5, 7, 5, 7, 4, 5}) f.push(v);
        check("example", List.of(5, 7, 5, 4), List.of(f.pop(), f.pop(), f.pop(), f.pop()));
        Random r = new Random(215);
        for (int t = 0; t < 100; t++) {
            HeapFS a = new HeapFS(); FreqStack b = new FreqStack();
            int size = 0;
            for (int op = 0; op < 60; op++) {
                if (size == 0 || r.nextInt(3) > 0) { int v = r.nextInt(5); a.push(v); b.push(v); size++; }
                else { same("pop", a.pop(), b.pop()); size--; }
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
