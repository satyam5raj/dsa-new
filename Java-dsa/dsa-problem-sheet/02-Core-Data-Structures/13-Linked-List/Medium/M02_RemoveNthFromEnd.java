/*
 * ============================================================================
 *  MEDIUM 02 : REMOVE NTH NODE FROM END OF LIST               LeetCode #19
 *  https://leetcode.com/problems/remove-nth-node-from-end-of-list/
 *  Stage 2 · Pattern 13 · Linked List
 *  Run:  java M02_RemoveNthFromEnd.java
 * ============================================================================
 *
 *  PROBLEM
 *    Remove the n-th node from the END and return the head. Do it in one pass?
 *      1→2→3→4→5, n=2  ->  1→2→3→5
 *
 *  HOW TO THINK ABOUT IT
 *    Move the fast pointer n+1 steps ahead of the slow pointer (both start at a dummy). Then move
 *    both until fast falls off the end: slow is right BEFORE the target.
 *
 *      dummy 1 2 3 4 5 null       n = 2, gap of n+1 = 3
 *      slow       fast             (fast moved 3 steps)
 *      ...move both...
 *                slow     fast=null    slow = 3, slow.next = 4 is the target
 *      slow.next = slow.next.next  ->  1 2 3 5
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: copy node references into an ArrayList, unlink index size-n.
 *    2. Two passes: count length L, then walk to node L-n (before the target).
 *    3. One pass: two pointers with a gap of n+1 from a dummy.
 *
 *  APPROACH 1 · BRUTE FORCE — array of nodes              Time O(L)  Space O(L)
 *  APPROACH 2 · TWO PASSES (count, then walk)             Time O(L)  Space O(1)
 *  APPROACH 3 · ONE PASS WITH A GAP (best)                Time O(L)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The gap encodes "n from the end" without knowing the length: when the lead
 *    pointer finishes, the trailing pointer is exactly in position.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Array:  "Store the nodes in a list so I can index from the end: O(L) space."
 *    Two:    "Count the length first, then stop at node L−n and bypass the next node."
 *    Gap:    "Fast starts n+1 nodes ahead of slow, both from a dummy. When fast hits null,
 *             slow.next is the node to delete. The dummy covers deleting the head."
 *
 *  EDGE CASES   remove the head (n == L); single node; n == 1 (the tail).
 * ============================================================================
 */

import java.util.*;

public class M02_RemoveNthFromEnd {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }

    static ListNode removeNthBrute(ListNode head, int n) {
        List<ListNode> nodes = new ArrayList<>();
        for (ListNode p = head; p != null; p = p.next) nodes.add(p);
        int idx = nodes.size() - n;
        if (idx == 0) return head.next;
        nodes.get(idx - 1).next = nodes.get(idx).next;
        return head;
    }

    static ListNode removeNthTwoPass(ListNode head, int n) {
        int len = 0;
        for (ListNode p = head; p != null; p = p.next) len++;
        ListNode dummy = new ListNode(0), p = dummy;
        dummy.next = head;
        for (int i = 0; i < len - n; i++) p = p.next;     // stop before the target
        p.next = p.next.next;
        return dummy.next;
    }

    static ListNode removeNthFromEnd(ListNode head, int n) {
        ListNode dummy = new ListNode(0), slow = dummy, fast = dummy;
        dummy.next = head;
        for (int i = 0; i <= n; i++) fast = fast.next;    // gap of n+1
        while (fast != null) { slow = slow.next; fast = fast.next; }
        slow.next = slow.next.next;
        return dummy.next;
    }

    public static void main(String[] args) {
        check("1..5 n=2", List.of(1, 2, 3, 5), toList(removeNthFromEnd(build(1, 2, 3, 4, 5), 2)));
        check("[1] n=1", List.of(), toList(removeNthFromEnd(build(1), 1)));
        check("[1,2] n=1", List.of(1), toList(removeNthFromEnd(build(1, 2), 1)));
        check("[1,2] n=2 (head)", List.of(2), toList(removeNthFromEnd(build(1, 2), 2)));
        Random r = new Random(5);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(9), 0, 9);
            int n = 1 + r.nextInt(a.length);
            List<Integer> want = toList(removeNthBrute(build(a), n));
            same("two pass", want, toList(removeNthTwoPass(build(a), n)));
            same("one pass " + Arrays.toString(a) + " n=" + n, want, toList(removeNthFromEnd(build(a), n)));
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
