/*
 * ============================================================================
 *  MEDIUM 02 : DESIGN CIRCULAR DEQUE                          LeetCode #641
 *  https://leetcode.com/problems/design-circular-deque/
 *  Stage 2 · Pattern 18 · Queue and Deque
 *  Run:  java M02_DesignCircularDeque.java
 * ============================================================================
 *
 *  PROBLEM
 *    Fixed capacity k: insertFront, insertLast, deleteFront, deleteLast (return
 *    success), getFront, getRear (-1 if empty), isEmpty, isFull.
 *
 *  HOW TO THINK ABOUT IT
 *    Same ring buffer as LC 622, but the head can also move BACKWARDS:
 *      insertFront: head = (head - 1 + k) % k, write there, size++
 *      deleteLast:  size--   (the tail is computed from head + size)
 *
 *       k=4  [ . | a | b | . ]   head=1 size=2
 *       insertFront(z): head = 0 -> [ z | a | b | . ]
 *       insertLast(c):  slot (0+3)%4 = 3 -> [ z | a | b | c ]
 *
 *    The "+ k" before % keeps the index non-negative (Java's % can be negative).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: ArrayList with add(0, x) / remove(0) -> O(n) at the front.
 *    2. Doubly linked list with size -> O(1) but allocates a node per element.
 *    3. Ring buffer with head + size -> O(1), no allocation.
 *
 *  APPROACH 1 · BRUTE FORCE — ArrayList                   front ops O(n)
 *  APPROACH 2 · RING BUFFER (best)                        all O(1), O(k) space
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Both ends become index arithmetic on a fixed array.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "An array of size k plus head and size. Front insert moves head back one slot
 *     modulo k (adding k first so it stays non-negative); back insert writes at
 *     (head+size) % k. Deletes move head forward or just shrink size. All O(1)."
 *
 *  EDGE CASES   capacity 1; wrap in both directions; operations on empty/full.
 * ============================================================================
 */

import java.util.*;

public class M02_DesignCircularDeque {

    interface CD {
        boolean insertFront(int v); boolean insertLast(int v); boolean deleteFront(); boolean deleteLast();
        int getFront(); int getRear(); boolean isEmpty(); boolean isFull();
    }

    static class DequeList implements CD {
        final List<Integer> a = new ArrayList<>(); final int k;
        DequeList(int k) { this.k = k; }
        public boolean insertFront(int v) { if (a.size() == k) return false; a.add(0, v); return true; }
        public boolean insertLast(int v) { if (a.size() == k) return false; a.add(v); return true; }
        public boolean deleteFront() { if (a.isEmpty()) return false; a.remove(0); return true; }
        public boolean deleteLast() { if (a.isEmpty()) return false; a.remove(a.size() - 1); return true; }
        public int getFront() { return a.isEmpty() ? -1 : a.get(0); }
        public int getRear() { return a.isEmpty() ? -1 : a.get(a.size() - 1); }
        public boolean isEmpty() { return a.isEmpty(); }
        public boolean isFull() { return a.size() == k; }
    }

    static class MyCircularDeque implements CD {
        final int[] buf; int head = 0, size = 0;
        MyCircularDeque(int k) { buf = new int[k]; }
        public boolean insertFront(int v) {
            if (size == buf.length) return false;
            head = (head - 1 + buf.length) % buf.length;
            buf[head] = v; size++;
            return true;
        }
        public boolean insertLast(int v) {
            if (size == buf.length) return false;
            buf[(head + size) % buf.length] = v; size++;
            return true;
        }
        public boolean deleteFront() { if (size == 0) return false; head = (head + 1) % buf.length; size--; return true; }
        public boolean deleteLast() { if (size == 0) return false; size--; return true; }
        public int getFront() { return size == 0 ? -1 : buf[head]; }
        public int getRear() { return size == 0 ? -1 : buf[(head + size - 1) % buf.length]; }
        public boolean isEmpty() { return size == 0; }
        public boolean isFull() { return size == buf.length; }
    }

    public static void main(String[] args) {
        MyCircularDeque d = new MyCircularDeque(3);
        List<Object> got = new ArrayList<>(List.of(d.insertLast(1), d.insertLast(2), d.insertFront(3), d.insertFront(4), d.getRear(), d.isFull(), d.deleteLast(), d.insertFront(4), d.getFront()));
        check("LeetCode example", List.of(true, true, true, false, 2, true, true, true, 4), got);
        Random r = new Random(5);
        for (int run = 0; run < 200; run++) {
            int k = 1 + r.nextInt(5);
            CD a = new DequeList(k), b = new MyCircularDeque(k);
            for (int op = 0; op < 40; op++) {
                int v = r.nextInt(100);
                switch (r.nextInt(7)) {
                    case 0 -> same("insertFront", a.insertFront(v), b.insertFront(v));
                    case 1 -> same("insertLast", a.insertLast(v), b.insertLast(v));
                    case 2 -> same("deleteFront", a.deleteFront(), b.deleteFront());
                    case 3 -> same("deleteLast", a.deleteLast(), b.deleteLast());
                    case 4 -> same("getFront", a.getFront(), b.getFront());
                    case 5 -> same("getRear", a.getRear(), b.getRear());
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
