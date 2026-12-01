/*
 * ============================================================================
 *  MEDIUM 04 : INSERTION SORT LIST                            LeetCode #147
 *  https://leetcode.com/problems/insertion-sort-list/
 *  Stage 1 · Pattern 12 · Sorting Fundamentals
 *  Run:  java M04_InsertionSortList.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sort a singly linked list using insertion sort; return the new head.
 *      4 -> 2 -> 1 -> 3   ->   1 -> 2 -> 3 -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Build a new sorted list behind a DUMMY head. Take nodes from the input one at
 *    a time and splice each into its place:
 *
 *      sorted: dummy -> 2 -> 4          next node: 1
 *      walk prev from dummy while prev.next.val < 1 -> stays at dummy
 *      splice:  dummy -> 1 -> 2 -> 4
 *
 *    Small speed-up: if the new node is >= the last inserted node, keep searching
 *    from there instead of from the dummy (helps on nearly sorted input).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute (cheating but practical): copy values to an array, sort, write back.
 *    2. The requested algorithm: insertion sort with a dummy head -> O(n^2).
 *    3. Better: merge sort on the list (LC 148) -> O(n log n), O(log n) stack;
 *       linked lists are ideal for merging (no extra buffer needed).
 *
 *  APPROACH 1 · COPY TO ARRAY + Arrays.sort               Time O(n log n)  Space O(n)
 *  APPROACH 2 · INSERTION SORT WITH A DUMMY (asked)       Time O(n^2)      Space O(1)
 *  APPROACH 3 · MERGE SORT THE LIST (best)                Time O(n log n)  Space O(log n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Insertion sort scans the sorted part for every node (O(n^2) on random data).
 *    Merge sort splits with slow/fast pointers and merges by relinking: O(n log n)
 *    and no array copy.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Array:     "Copy values out, sort, write them back: O(n log n) but O(n) memory and
 *                doesn't really sort the list structure."
 *    Insertion: "A dummy head starts an empty sorted list. For each node, walk from the
 *                dummy to the last node smaller than it and splice it in. O(n^2), O(1)."
 *    Merge:     "Find the middle with slow/fast pointers, cut, sort both halves
 *                recursively and merge them by relinking nodes: O(n log n)."
 *
 *  EDGE CASES   empty list; one node; already sorted; duplicates.
 * ============================================================================
 */

import java.util.*;

public class M04_InsertionSortList {

    static class ListNode {
        int val; ListNode next;
        ListNode(int v) { val = v; }
    }

    // APPROACH 1: copy to an array
    static ListNode sortViaArray(ListNode head) {
        List<Integer> vals = new ArrayList<>();
        for (ListNode p = head; p != null; p = p.next) vals.add(p.val);
        Collections.sort(vals);
        ListNode p = head;
        for (int v : vals) { p.val = v; p = p.next; }
        return head;
    }

    // APPROACH 2: insertion sort with a dummy head
    static ListNode insertionSortList(ListNode head) {
        ListNode dummy = new ListNode(Integer.MIN_VALUE), cur = head;
        ListNode prev = dummy;
        while (cur != null) {
            ListNode next = cur.next;
            if (prev.val > cur.val) prev = dummy;                // only restart when needed
            while (prev.next != null && prev.next.val < cur.val) prev = prev.next;
            cur.next = prev.next;                                // splice cur after prev
            prev.next = cur;
            cur = next;
        }
        return dummy.next;
    }

    // APPROACH 3: merge sort on the list
    static ListNode sortList(ListNode head) {
        if (head == null || head.next == null) return head;
        ListNode slow = head, fast = head.next;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; }
        ListNode right = slow.next;
        slow.next = null;                                        // cut in half
        return merge(sortList(head), sortList(right));
    }
    private static ListNode merge(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), t = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { t.next = a; a = a.next; } else { t.next = b; b = b.next; }
            t = t.next;
        }
        t.next = a != null ? a : b;
        return dummy.next;
    }

    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }

    public static void main(String[] args) {
        check("4->2->1->3", List.of(1, 2, 3, 4), toList(insertionSortList(build(4, 2, 1, 3))));
        check("-1->5->3->4->0", List.of(-1, 0, 3, 4, 5), toList(insertionSortList(build(-1, 5, 3, 4, 0))));
        check("empty", List.of(), toList(insertionSortList(null)));
        check("merge sort 3->1->2", List.of(1, 2, 3), toList(sortList(build(3, 1, 2))));
        Random r = new Random(7);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, r.nextInt(10), -5, 5);
            List<Integer> want = toList(sortViaArray(build(a)));
            same("insertion " + Arrays.toString(a), want, toList(insertionSortList(build(a))));
            same("merge " + Arrays.toString(a), want, toList(sortList(build(a))));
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
