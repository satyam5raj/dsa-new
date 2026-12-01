/*
 * ============================================================================
 *  MEDIUM 01 : DESIGN CIRCULAR QUEUE                          LeetCode #622
 *  https://leetcode.com/problems/design-circular-queue/
 *  Stage 2 · Pattern 18 · Queue and Deque
 *  Run:  java M01_DesignCircularQueue.java
 * ============================================================================
 *
 *  PROBLEM
 *    Fixed capacity k: enQueue, deQueue (return success), Front, Rear (-1 if empty),
 *    isEmpty, isFull.
 *
 *  HOW TO THINK ABOUT IT
 *    Ring buffer: an array of k slots, a `head` index and a `size`. The tail slot is
 *    computed, wrapping with modulo:
 *
 *       k = 4       [ . | b | c | d ]     head = 1, size = 3
 *                    0   1   2   3
 *       enQueue(e): write at (head + size) % k = 0  -> [ e | b | c | d ], size 4 (full)
 *       deQueue():  head = (head + 1) % k = 2, size 3
 *       Rear = arr[(head + size - 1) % k]
 *
 *    Keeping `size` avoids the classic "is head == tail empty or full?" ambiguity.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: ArrayList with add / remove(0) -> deQueue is O(n) (shifts).
 *    2. Ring buffer with head + size -> all O(1), no allocation.
 *    3. Mention thread safety if asked (locks or a lock-free design).
 *
 *  APPROACH 1 · BRUTE FORCE — ArrayList                   deQueue O(n)
 *  APPROACH 2 · RING BUFFER (best)                        all O(1), O(k) space
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Nothing moves: only the indexes advance, wrapping around the fixed array.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List: "An ArrayList works but removing from the front shifts everything: O(n)."
 *    Ring: "I keep an array, the head index and the size. Enqueue writes at (head+size) % k,
 *           dequeue advances head modulo k. Front is arr[head], rear is
 *           arr[(head+size−1) % k]. Empty/full are size == 0 / size == k. All O(1)."
 *
 *  EDGE CASES   wrap-around; enQueue when full; Front/Rear when empty.
 * ============================================================================
 */

import java.util.*;

public class M01_DesignCircularQueue {

    interface CQ { boolean enQueue(int v); boolean deQueue(); int Front(); int Rear(); boolean isEmpty(); boolean isFull(); }

    static class CircularQueueList implements CQ {
        final List<Integer> a = new ArrayList<>(); final int k;
        CircularQueueList(int k) { this.k = k; }
        public boolean enQueue(int v) { if (a.size() == k) return false; a.add(v); return true; }
        public boolean deQueue() { if (a.isEmpty()) return false; a.remove(0); return true; }   // O(n) shift
        public int Front() { return a.isEmpty() ? -1 : a.get(0); }
        public int Rear() { return a.isEmpty() ? -1 : a.get(a.size() - 1); }
        public boolean isEmpty() { return a.isEmpty(); }
        public boolean isFull() { return a.size() == k; }
    }

    static class MyCircularQueue implements CQ {
        final int[] buf; int head = 0, size = 0;
        MyCircularQueue(int k) { buf = new int[k]; }
        public boolean enQueue(int v) {
            if (size == buf.length) return false;
            buf[(head + size) % buf.length] = v;
            size++;
            return true;
        }
        public boolean deQueue() {
            if (size == 0) return false;
            head = (head + 1) % buf.length;
            size--;
            return true;
        }
        public int Front() { return size == 0 ? -1 : buf[head]; }
        public int Rear() { return size == 0 ? -1 : buf[(head + size - 1) % buf.length]; }
        public boolean isEmpty() { return size == 0; }
        public boolean isFull() { return size == buf.length; }
    }

    public static void main(String[] args) {
        MyCircularQueue q = new MyCircularQueue(3);
        List<Object> got = new ArrayList<>(List.of(q.enQueue(1), q.enQueue(2), q.enQueue(3), q.enQueue(4), q.Rear(), q.isFull(), q.deQueue(), q.enQueue(4), q.Rear()));
        check("LeetCode example", List.of(true, true, true, false, 3, true, true, true, 4), got);
        Random r = new Random(4);
        for (int run = 0; run < 200; run++) {
            int k = 1 + r.nextInt(5);
            CQ a = new CircularQueueList(k), b = new MyCircularQueue(k);
            for (int op = 0; op < 40; op++) {
                switch (r.nextInt(6)) {
                    case 0, 1 -> { int v = r.nextInt(100); same("enQueue", a.enQueue(v), b.enQueue(v)); }
                    case 2 -> same("deQueue", a.deQueue(), b.deQueue());
                    case 3 -> same("Front", a.Front(), b.Front());
                    case 4 -> same("Rear", a.Rear(), b.Rear());
                    default -> { same("isEmpty", a.isEmpty(), b.isEmpty()); same("isFull", a.isFull(), b.isFull()); }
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
