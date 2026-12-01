/*
 * ============================================================================
 *  MEDIUM 02 : SORT LIST  (merge sort on a linked list)       LeetCode #148
 *  https://leetcode.com/problems/sort-list/
 *  Stage 3 · Pattern 24 · Merge Sort
 *  Run:  java M02_SortList.java
 *  Full write-up (with dry runs): 02-Core-Data-Structures/13-Linked-List/Hard/H02_SortList.java
 * ============================================================================
 *
 *  WHY MERGE SORT IS THE RIGHT SORT FOR LISTS
 *    - Quicksort/heapsort need random access; lists don't have it.
 *    - Merging two lists needs NO buffer: just relink nodes.
 *    - Splitting uses slow/fast pointers (or counting in the bottom-up version).
 *    Bottom-up merge sort achieves O(n log n) time with O(1) extra space.
 *
 *  APPROACH 1 · BRUTE FORCE — values to array, sort, write back   Time O(n log n)  Space O(n)
 *  APPROACH 2 · TOP-DOWN MERGE SORT                               Time O(n log n)  Space O(log n)
 *  APPROACH 3 · BOTTOM-UP MERGE SORT (best)                       Time O(n log n)  Space O(1)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Lists merge for free, so merge sort fits. Top-down: find the middle with slow/fast,
 *     cut, sort halves, merge. For O(1) space, go bottom-up: repeatedly cut runs of size
 *     1, 2, 4… off the front, merge pairs of runs, and append them to a tail pointer."
 * ============================================================================
 */

import java.util.*;

public class M02_SortList {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode sortArray(ListNode head) {
        List<Integer> v = toList(head);
        Collections.sort(v);
        ListNode p = head;
        for (int x : v) { p.val = x; p = p.next; }
        return head;
    }

    static ListNode sortTopDown(ListNode head) {
        if (head == null || head.next == null) return head;
        ListNode slow = head, fast = head.next;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; }
        ListNode right = slow.next;
        slow.next = null;
        return merge(sortTopDown(head), sortTopDown(right));
    }

    static ListNode sortList(ListNode head) {
        int n = 0;
        for (ListNode p = head; p != null; p = p.next) n++;
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        for (int size = 1; size < n; size *= 2) {
            ListNode tail = dummy, cur = dummy.next;
            while (cur != null) {
                ListNode left = cur, right = cut(left, size);
                cur = cut(right, size);
                tail.next = merge(left, right);
                while (tail.next != null) tail = tail.next;
            }
        }
        return dummy.next;
    }
    private static ListNode cut(ListNode h, int size) {
        for (int i = 1; h != null && i < size; i++) h = h.next;
        if (h == null) return null;
        ListNode rest = h.next;
        h.next = null;
        return rest;
    }
    private static ListNode merge(ListNode a, ListNode b) {
        ListNode d = new ListNode(0), t = d;
        while (a != null && b != null) {
            if (a.val <= b.val) { t.next = a; a = a.next; } else { t.next = b; b = b.next; }
            t = t.next;
        }
        t.next = a != null ? a : b;
        return d.next;
    }

    public static void main(String[] args) {
        check("4,2,1,3", List.of(1, 2, 3, 4), toList(sortList(build(4, 2, 1, 3))));
        Random r = new Random(4);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, r.nextInt(14), -9, 9);
            List<Integer> want = toList(sortArray(build(a)));
            same("top-down", want, toList(sortTopDown(build(a))));
            same("bottom-up", want, toList(sortList(build(a))));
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
