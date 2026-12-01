/*
 * ============================================================================
 *  EASY 01 : REVERSE LINKED LIST                              LeetCode #206
 *  https://leetcode.com/problems/reverse-linked-list/
 *  Stage 2 · Pattern 15 · In-place Linked List Reversal
 *  Run:  java E01_ReverseLinkedList.java
 * ============================================================================
 *
 *  PROBLEM
 *    Reverse the list and return the new head.   1→2→3→4→5 -> 5→4→3→2→1
 *
 *  HOW TO THINK ABOUT IT
 *    Flip every arrow. Before flipping cur.next you must SAVE it, or the rest of
 *    the list is lost:
 *
 *      prev  cur  nxt
 *      null  1 →  2 → 3          save nxt=2, 1.next=null, prev=1, cur=2
 *      null← 1    2 → 3          save nxt=3, 2.next=1,    prev=2, cur=3
 *      null← 1 ←  2   3          save nxt=null, 3.next=2, prev=3, cur=null
 *      new head = prev = 3
 *
 *    Recursive view: reverse(head.next) returns the new head; then the node after
 *    head (now the tail of the reversed part) should point back to head.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: push nodes onto a stack, pop to relink -> O(n) space.
 *    2. Recursion -> O(n) stack.
 *    3. Iterative three pointers -> O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — stack of nodes              Time O(n)  Space O(n)
 *  APPROACH 2 · RECURSIVE                                 Time O(n)  Space O(n) stack
 *  APPROACH 3 · ITERATIVE prev/cur/next (best)            Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each node only needs its previous neighbour to be reversed; one variable
 *    holds that, so no stack (explicit or call stack) is needed.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Stack:     "Push all nodes, then pop them to build the reversed links: O(n) space."
 *    Recursive: "Reverse the rest, then make head.next point back to head and cut head.next.
 *                Clean, but the recursion depth is n."
 *    Iterative: "Walk with prev and cur; save next, point cur to prev, advance. When cur is
 *                null, prev is the new head. O(n), O(1)."
 *
 *  EDGE CASES   empty list; single node.
 * ============================================================================
 */

import java.util.*;

public class E01_ReverseLinkedList {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode reverseStack(ListNode head) {
        Deque<ListNode> st = new ArrayDeque<>();
        for (ListNode p = head; p != null; p = p.next) st.push(p);
        ListNode dummy = new ListNode(0), t = dummy;
        while (!st.isEmpty()) t = t.next = st.pop();
        t.next = null;
        return dummy.next;
    }

    static ListNode reverseRecursive(ListNode head) {
        if (head == null || head.next == null) return head;
        ListNode newHead = reverseRecursive(head.next);
        head.next.next = head;        // the node after head is now the tail: point it back
        head.next = null;
        return newHead;
    }

    static ListNode reverseList(ListNode head) {
        ListNode prev = null, cur = head;
        while (cur != null) {
            ListNode nxt = cur.next;  // 1. save
            cur.next = prev;          // 2. flip
            prev = cur;               // 3. advance prev
            cur = nxt;                // 4. advance cur
        }
        return prev;
    }

    public static void main(String[] args) {
        check("1..5", List.of(5, 4, 3, 2, 1), toList(reverseList(build(1, 2, 3, 4, 5))));
        check("1,2", List.of(2, 1), toList(reverseList(build(1, 2))));
        check("empty", List.of(), toList(reverseList(null)));
        Random r = new Random(1);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, r.nextInt(12), 0, 9);
            List<Integer> want = toList(reverseStack(build(a)));
            same("recursive", want, toList(reverseRecursive(build(a))));
            same("iterative " + Arrays.toString(a), want, toList(reverseList(build(a))));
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
