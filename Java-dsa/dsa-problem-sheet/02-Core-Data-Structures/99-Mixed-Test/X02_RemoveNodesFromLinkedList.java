/*
 * ============================================================================
 *  MIXED 02 : REMOVE NODES FROM LINKED LIST                   LeetCode #2487
 *  https://leetcode.com/problems/remove-nodes-from-linked-list/
 *  Stage 2 · Mixed Test   ->  PATTERN: Monotonic Stack  /  Reverse + running max
 *  Run:  java X02_RemoveNodesFromLinkedList.java
 * ============================================================================
 *
 *  PROBLEM
 *    Remove every node that has a node with a strictly greater value anywhere to
 *    its right.   5→2→13→3→8 -> 13→8       1→1→1→1 -> 1→1→1→1
 *
 *  SIGNAL YOU SHOULD SPOT
 *    A node survives iff it is >= everything after it. Keeping a non-increasing
 *    sequence where bigger arrivals evict smaller ones = monotonic stack. Or flip the
 *    list so "to the right" becomes "seen so far" and keep a running max.
 *
 *  HOW TO THINK ABOUT IT
 *      5 2 13 3 8
 *      stack: 5 -> 5,2 -> 13 evicts 2, 5 -> 13 -> 13,3 -> 8 evicts 3 -> 13,8
 *
 *      reverse: 8 3 13 2 5, keep nodes >= running max: 8 (max 8), 3 no, 13 (max 13),
 *      2 no, 5 no -> 8 13 -> reverse back: 13 8
 *
 *  APPROACH 1 · BRUTE FORCE — check every node's right side      Time O(n^2)  Space O(1)
 *  APPROACH 2 · MONOTONIC STACK                                  Time O(n)    Space O(n)
 *  APPROACH 3 · REVERSE, KEEP RUNNING MAX, REVERSE (best)        Time O(n)    Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "For each node scan to the end for a larger value: O(n^2)."
 *    Stack:  "Keep survivors on a stack with non-increasing values; a bigger node pops the
 *             smaller ones. Link the stack from bottom to top."
 *    Reverse:"Reversed, a node survives iff it's >= the max seen so far. Reverse, filter with
 *             a running max, reverse back: O(n) time, O(1) extra space."
 *
 *  EDGE CASES   all equal (keep all, strictly greater only); one node; increasing list.
 * ============================================================================
 */

import java.util.*;

public class X02_RemoveNodesFromLinkedList {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode removeBrute(ListNode head) {
        List<Integer> v = toList(head), keep = new ArrayList<>();
        for (int i = 0; i < v.size(); i++) {
            boolean bigger = false;
            for (int j = i + 1; j < v.size() && !bigger; j++) bigger = v.get(j) > v.get(i);
            if (!bigger) keep.add(v.get(i));
        }
        return build(keep.stream().mapToInt(Integer::intValue).toArray());
    }

    static ListNode removeStack(ListNode head) {
        Deque<ListNode> st = new ArrayDeque<>();
        for (ListNode p = head; p != null; p = p.next) {
            while (!st.isEmpty() && st.peek().val < p.val) st.pop();
            st.push(p);
        }
        ListNode next = null;
        while (!st.isEmpty()) { ListNode n = st.pop(); n.next = next; next = n; }   // top is the tail
        return next;
    }

    static ListNode removeNodes(ListNode head) {
        ListNode rev = reverse(head), dummy = new ListNode(0), tail = dummy;
        int max = Integer.MIN_VALUE;
        for (ListNode p = rev; p != null; p = p.next)
            if (p.val >= max) { max = p.val; tail = tail.next = p; }
        tail.next = null;
        return reverse(dummy.next);
    }
    private static ListNode reverse(ListNode h) {
        ListNode prev = null;
        while (h != null) { ListNode nx = h.next; h.next = prev; prev = h; h = nx; }
        return prev;
    }

    public static void main(String[] args) {
        check("5,2,13,3,8", List.of(13, 8), toList(removeNodes(build(5, 2, 13, 3, 8))));
        check("1,1,1,1", List.of(1, 1, 1, 1), toList(removeNodes(build(1, 1, 1, 1))));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 6);
            List<Integer> want = toList(removeBrute(build(a)));
            same("stack", want, toList(removeStack(build(a))));
            same("reverse " + Arrays.toString(a), want, toList(removeNodes(build(a))));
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
