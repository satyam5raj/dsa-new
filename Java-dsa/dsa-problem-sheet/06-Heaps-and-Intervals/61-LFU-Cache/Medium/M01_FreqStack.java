/*
 * ============================================================================
 *  MEDIUM 01 : MAXIMUM FREQUENCY STACK                        LeetCode #895
 *  https://leetcode.com/problems/maximum-frequency-stack/
 *  Stage 6 · Pattern 61 · LFU Cache
 *  Run:  java M01_FreqStack.java
 * ============================================================================
 *
 *  PROBLEM
 *    push(val); pop() removes and returns the MOST FREQUENT element; ties -> the one pushed
 *    most recently.
 *      push 5,7,5,7,4,5 -> pop 5, pop 7, pop 5, pop 4
 *
 *  HOW TO THINK ABOUT IT
 *    Frequency buckets where each bucket is a STACK:
 *        freq: val -> current count
 *        group: count -> stack of values that reached this count (in push order)
 *        maxFreq
 *    push(v): f = ++freq[v]; group[f].push(v); maxFreq = max(maxFreq, f)
 *    pop():   v = group[maxFreq].pop(); freq[v]--; if group[maxFreq] empty, maxFreq--
 *    A value with count 3 sits in stacks 1, 2 and 3 — popping it from stack 3 leaves its
 *    lower copies in place, which is exactly its state with count 2.
 *
 *        after pushes: group1 [5,7,4], group2 [5,7], group3 [5]
 *        pop -> 5 (group3), pop -> 7 (group2 top), pop -> 5 (group2), pop -> 4 (group1 top)
 *
 *  APPROACH 1 · LIST, SCAN FOR (max freq, latest)        pop O(n)
 *  APPROACH 2 · HEAP OF (freq, time, val)                O(log n)
 *  APPROACH 3 · STACK PER FREQUENCY (best)               O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "Keep pushes in a list; pop finds the most frequent value, latest on ties."
 *    Heap: "Each push adds (its new count, push time, value); the heap orders by count then time.
 *           Old entries stay valid because they describe lower counts."
 *    Stacks: "One stack per frequency level; a value is pushed onto the stack for its new count.
 *             Pop from the highest non-empty stack; frequencies drop by one."
 *
 *  EDGE CASES   all distinct values (plain stack behaviour).
 * ============================================================================
 */

import java.util.*;

public class M01_FreqStack {

    interface FS { void push(int v); int pop(); }

    static class Scan implements FS {
        final List<Integer> l = new ArrayList<>();
        public void push(int v) { l.add(v); }
        public int pop() {
            Map<Integer, Integer> c = new HashMap<>(); for (int x : l) c.merge(x, 1, Integer::sum);
            int max = Collections.max(c.values());
            for (int i = l.size() - 1; ; i--) if (c.get(l.get(i)) == max) return l.remove(i);
        }
    }

    static class HeapFS implements FS {
        final Map<Integer, Integer> freq = new HashMap<>(); int time = 0;
        final PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] != b[0] ? b[0] - a[0] : b[1] - a[1]);
        public void push(int v) { pq.offer(new int[]{freq.merge(v, 1, Integer::sum), time++, v}); }
        public int pop() { int v = pq.poll()[2]; freq.merge(v, -1, Integer::sum); return v; }
    }

    static class FreqStack implements FS {
        private final Map<Integer, Integer> freq = new HashMap<>();
        private final Map<Integer, Deque<Integer>> group = new HashMap<>();
        private int maxFreq = 0;
        public void push(int val) {
            int f = freq.merge(val, 1, Integer::sum);
            group.computeIfAbsent(f, x -> new ArrayDeque<>()).push(val);
            maxFreq = Math.max(maxFreq, f);
        }
        public int pop() {
            int v = group.get(maxFreq).pop();
            freq.merge(v, -1, Integer::sum);
            if (group.get(maxFreq).isEmpty()) maxFreq--;
            return v;
        }
    }

    public static void main(String[] args) {
        FreqStack f = new FreqStack();
        for (int v : new int[]{5, 7, 5, 7, 4, 5}) f.push(v);
        check("example", List.of(5, 7, 5, 4), List.of(f.pop(), f.pop(), f.pop(), f.pop()));
        Random r = new Random(206);
        for (int t = 0; t < 100; t++) {
            FS a = new Scan(), b = new HeapFS(), c = new FreqStack();
            int size = 0;
            for (int op = 0; op < 60; op++) {
                if (size == 0 || r.nextInt(3) > 0) { int v = r.nextInt(5); a.push(v); b.push(v); c.push(v); size++; }
                else { int w = a.pop(); same("heap", w, b.pop()); same("stacks", w, c.pop()); size--; }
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
