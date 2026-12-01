/*
 * ============================================================================
 *  HARD 02 : SORT LIST                                        LeetCode #148
 *  https://leetcode.com/problems/sort-list/
 *  Stage 2 · Pattern 13 · Linked List
 *  Run:  java H02_SortList.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sort a linked list in O(n log n) time. Follow-up: O(1) extra space.
 *      4→2→1→3 -> 1→2→3→4
 *
 *  HOW TO THINK ABOUT IT
 *    Merge sort fits lists perfectly: merging needs no extra buffer (just relink),
 *    and splitting uses slow/fast pointers to find the middle.
 *
 *    Top-down: split in half recursively, merge back. O(log n) recursion stack.
 *
 *    Bottom-up (true O(1) space): merge runs of size 1, then 2, 4, 8 ... in passes:
 *
 *      size 1:  [4][2][1][3]  -> [2 4][1 3]
 *      size 2:  [2 4][1 3]    -> [1 2 3 4]
 *      each pass walks the whole list: cut off two runs, merge them, attach to tail.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: copy values to an array, Arrays.sort, write back -> O(n) space.
 *    2. Top-down merge sort (find middle, cut, recurse, merge).
 *    3. If they push on O(1) space: bottom-up merge sort with a split(head, size)
 *       helper that cuts the list after "size" nodes and returns the rest.
 *
 *  APPROACH 1 · BRUTE FORCE — array sort, write back      Time O(n log n)  Space O(n)
 *  APPROACH 2 · TOP-DOWN MERGE SORT                       Time O(n log n)  Space O(log n) stack
 *  APPROACH 3 · BOTTOM-UP MERGE SORT (best space)         Time O(n log n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Lists can't be quicksorted efficiently (no random access), but they merge for
 *    free. Bottom-up removes the recursion so no stack memory is used.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Array:     "Copy into an array, sort, write values back: O(n) memory."
 *    Top-down:  "Slow/fast pointers find the middle; cut there; sort both halves
 *                recursively; merge with a dummy head. O(n log n), O(log n) stack."
 *    Bottom-up: "Iteratively merge sublists of size 1, 2, 4, … Each pass cuts two runs off
 *                the front, merges them and appends to the result tail. log n passes of
 *                O(n): O(n log n) time with O(1) extra space."
 *
 *  EDGE CASES   empty; one node; already sorted; duplicates; odd length.
 * ============================================================================
 */

import java.util.*;

public class H02_SortList {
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
        for (int size = 1; size < n; size <<= 1) {
            ListNode tail = dummy, cur = dummy.next;
            while (cur != null) {
                ListNode left = cur;
                ListNode right = split(left, size);          // left = first run
                cur = split(right, size);                    // right = second run, cur = rest
                tail.next = merge(left, right);
                while (tail.next != null) tail = tail.next;  // move to the end of the merged part
            }
        }
        return dummy.next;
    }
    /** Cut the list after "size" nodes; return the head of the remainder. */
    private static ListNode split(ListNode head, int size) {
        for (int i = 1; head != null && i < size; i++) head = head.next;
        if (head == null) return null;
        ListNode rest = head.next;
        head.next = null;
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
        check("4->2->1->3", List.of(1, 2, 3, 4), toList(sortList(build(4, 2, 1, 3))));
        check("-1->5->3->4->0", List.of(-1, 0, 3, 4, 5), toList(sortList(build(-1, 5, 3, 4, 0))));
        check("empty", List.of(), toList(sortList(null)));
        Random r = new Random(9);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, r.nextInt(14), -9, 9);
            List<Integer> want = toList(sortArray(build(a)));
            same("top-down", want, toList(sortTopDown(build(a))));
            same("bottom-up " + Arrays.toString(a), want, toList(sortList(build(a))));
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
