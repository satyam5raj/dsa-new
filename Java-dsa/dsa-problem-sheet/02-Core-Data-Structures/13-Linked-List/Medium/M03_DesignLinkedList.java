/*
 * ============================================================================
 *  MEDIUM 03 : DESIGN LINKED LIST                             LeetCode #707
 *  https://leetcode.com/problems/design-linked-list/
 *  Stage 2 · Pattern 13 · Linked List
 *  Run:  java M03_DesignLinkedList.java
 * ============================================================================
 *
 *  PROBLEM
 *    Implement get(index), addAtHead(val), addAtTail(val), addAtIndex(index, val)
 *    and deleteAtIndex(index) (0-indexed). Invalid indexes: get returns -1, adds
 *    and deletes do nothing. addAtIndex(size, v) appends.
 *
 *  HOW TO THINK ABOUT IT
 *    Every operation becomes "walk to the node BEFORE position i, then rewire".
 *    A dummy head + a size counter make all positions uniform:
 *
 *      addAtIndex(1, 9):   dummy → 3 → 5        prev = node at index 0 (3)
 *                          9.next = prev.next; prev.next = 9
 *                          dummy → 3 → 9 → 5
 *
 *    Doubly linked with dummy head AND tail: walk from whichever end is closer
 *    (<= n/2 steps), and addAtTail is O(1).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Ask about invalid indexes and whether a doubly linked list is allowed.
 *    2. Brute: wrap an ArrayList (O(n) inserts at the front because of shifting).
 *    3. Singly linked list with dummy + size: O(i) per operation.
 *    4. Doubly linked with two sentinels: O(min(i, n-i)), O(1) at both ends.
 *
 *  APPROACH 1 · BRUTE FORCE — ArrayList-backed            addAtHead O(n), get O(1)
 *  APPROACH 2 · SINGLY LINKED + DUMMY + SIZE              all O(i)
 *  APPROACH 3 · DOUBLY LINKED + 2 SENTINELS (best)        all O(min(i, n-i)), ends O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Linked insertion never shifts elements; sentinels remove the empty-list and
 *    head/tail special cases; the doubly linked version halves the worst walk.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    ArrayList: "Easy to write, but inserting at the head shifts every element: O(n)."
 *    Singly:    "A dummy head and size. To touch index i I walk i steps from the dummy to
 *                the predecessor, then insert or bypass. I validate indexes against size."
 *    Doubly:    "Head and tail sentinels; I walk from the nearer end. Adding at either end
 *                is O(1), and deleting a node is just linking its neighbours."
 *
 *  EDGE CASES   addAtIndex(size); delete the only node; negative or too-large index.
 * ============================================================================
 */

import java.util.*;

public class M03_DesignLinkedList {

    interface MyList { int get(int i); void addAtHead(int v); void addAtTail(int v); void addAtIndex(int i, int v); void deleteAtIndex(int i); }

    // APPROACH 1: ArrayList-backed
    static class ArrayBacked implements MyList {
        final List<Integer> a = new ArrayList<>();
        public int get(int i) { return i >= 0 && i < a.size() ? a.get(i) : -1; }
        public void addAtHead(int v) { a.add(0, v); }
        public void addAtTail(int v) { a.add(v); }
        public void addAtIndex(int i, int v) { if (i >= 0 && i <= a.size()) a.add(i, v); }
        public void deleteAtIndex(int i) { if (i >= 0 && i < a.size()) a.remove(i); }
    }

    // APPROACH 2: singly linked with a dummy head
    static class SinglyLinked implements MyList {
        static class Node { int val; Node next; Node(int v) { val = v; } }
        final Node dummy = new Node(0);
        int size = 0;
        private Node before(int i) { Node p = dummy; for (int k = 0; k < i; k++) p = p.next; return p; }
        public int get(int i) { return i < 0 || i >= size ? -1 : before(i).next.val; }
        public void addAtHead(int v) { addAtIndex(0, v); }
        public void addAtTail(int v) { addAtIndex(size, v); }
        public void addAtIndex(int i, int v) {
            if (i < 0 || i > size) return;
            Node p = before(i), n = new Node(v);
            n.next = p.next; p.next = n;
            size++;
        }
        public void deleteAtIndex(int i) {
            if (i < 0 || i >= size) return;
            Node p = before(i);
            p.next = p.next.next;
            size--;
        }
    }

    // APPROACH 3: doubly linked with head and tail sentinels
    static class MyLinkedList implements MyList {
        static class Node { int val; Node prev, next; Node(int v) { val = v; } }
        final Node head = new Node(0), tail = new Node(0);
        int size = 0;
        MyLinkedList() { head.next = tail; tail.prev = head; }
        private Node nodeAt(int i) {                         // walk from the closer end
            if (i < size / 2) { Node p = head.next; for (int k = 0; k < i; k++) p = p.next; return p; }
            Node p = tail.prev; for (int k = size - 1; k > i; k--) p = p.prev; return p;
        }
        public int get(int i) { return i < 0 || i >= size ? -1 : nodeAt(i).val; }
        public void addAtHead(int v) { insertBefore(head.next, v); }
        public void addAtTail(int v) { insertBefore(tail, v); }
        public void addAtIndex(int i, int v) {
            if (i < 0 || i > size) return;
            insertBefore(i == size ? tail : nodeAt(i), v);
        }
        public void deleteAtIndex(int i) {
            if (i < 0 || i >= size) return;
            Node n = nodeAt(i);
            n.prev.next = n.next; n.next.prev = n.prev;
            size--;
        }
        private void insertBefore(Node at, int v) {
            Node n = new Node(v);
            n.prev = at.prev; n.next = at;
            at.prev.next = n; at.prev = n;
            size++;
        }
    }

    public static void main(String[] args) {
        MyLinkedList l = new MyLinkedList();
        l.addAtHead(1); l.addAtTail(3); l.addAtIndex(1, 2);
        check("get(1) after [1,2,3]", 2, l.get(1));
        l.deleteAtIndex(1);
        check("get(1) after delete", 3, l.get(1));
        check("get(5) invalid", -1, l.get(5));
        Random r = new Random(6);
        for (int t = 0; t < 300; t++) {
            MyList[] impls = {new ArrayBacked(), new SinglyLinked(), new MyLinkedList()};
            for (int op = 0; op < 40; op++) {
                int kind = r.nextInt(5), i = r.nextInt(8) - 1, v = r.nextInt(100);
                int[] got = new int[3];
                for (int k = 0; k < 3; k++) {
                    MyList m = impls[k];
                    switch (kind) {
                        case 0 -> got[k] = m.get(i);
                        case 1 -> m.addAtHead(v);
                        case 2 -> m.addAtTail(v);
                        case 3 -> m.addAtIndex(i, v);
                        default -> m.deleteAtIndex(i);
                    }
                }
                if (kind == 0) { same("singly get", got[0], got[1]); same("doubly get", got[0], got[2]); }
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
