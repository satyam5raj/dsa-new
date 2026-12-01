/*
 * ============================================================================
 *  EASY 03 : REMOVE LINKED LIST ELEMENTS                      LeetCode #203
 *  https://leetcode.com/problems/remove-linked-list-elements/
 *  Stage 2 · Pattern 13 · Linked List
 *  Run:  java E03_RemoveLinkedListElements.java
 * ============================================================================
 *
 *  PROBLEM
 *    Remove every node whose value equals val.
 *      1→2→6→3→4→5→6, val 6  ->  1→2→3→4→5        7→7→7, val 7 -> empty
 *
 *  HOW TO THINK ABOUT IT
 *    Deleting a node needs the node BEFORE it. The head has no "before", which is
 *    why a DUMMY node in front makes every deletion identical:
 *
 *      dummy → 7 → 7 → 1          prev = dummy
 *      prev.next is 7 -> skip  dummy → 7 → 1
 *      prev.next is 7 -> skip  dummy → 1
 *      prev.next is 1 -> keep, prev = 1
 *      return dummy.next = 1
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: build a NEW list of the kept values -> O(n) extra space.
 *    2. In place without dummy: first strip matching heads, then delete inside.
 *    3. Dummy head: one loop, no special case. (Recursion is also neat but O(n) stack.)
 *
 *  APPROACH 1 · BRUTE FORCE — rebuild a new list          Time O(n)  Space O(n)
 *  APPROACH 2 · STRIP HEADS, THEN DELETE INSIDE           Time O(n)  Space O(1)
 *  APPROACH 3 · DUMMY HEAD (best)                         Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The dummy turns two cases (head / not head) into one, which is less code and
 *    fewer bugs; it's the go-to tool for any linked-list deletion.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Rebuild:"Copy the values I keep into a new list: O(n) extra space."
 *    Strip:  "Advance head past matching nodes, then for the rest delete by bypassing
 *             cur.next when it matches."
 *    Dummy:  "Put a dummy before the head so every node has a predecessor; then one loop:
 *             if prev.next matches, skip it, else move prev. Return dummy.next."
 *
 *  EDGE CASES   empty list; every node matches; matches at the head and tail.
 * ============================================================================
 */

import java.util.*;

public class E03_RemoveLinkedListElements {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }

    static ListNode removeBrute(ListNode head, int val) {
        List<Integer> keep = new ArrayList<>();
        for (int x : toList(head)) if (x != val) keep.add(x);
        return build(keep.stream().mapToInt(Integer::intValue).toArray());
    }

    static ListNode removeStrip(ListNode head, int val) {
        while (head != null && head.val == val) head = head.next;    // special case: the head
        for (ListNode cur = head; cur != null && cur.next != null; ) {
            if (cur.next.val == val) cur.next = cur.next.next;
            else cur = cur.next;
        }
        return head;
    }

    static ListNode removeElements(ListNode head, int val) {
        ListNode dummy = new ListNode(0), prev = dummy;
        dummy.next = head;
        while (prev.next != null) {
            if (prev.next.val == val) prev.next = prev.next.next;      // bypass
            else prev = prev.next;
        }
        return dummy.next;
    }

    public static void main(String[] args) {
        check("1,2,6,3,4,5,6 val 6", List.of(1, 2, 3, 4, 5), toList(removeElements(build(1, 2, 6, 3, 4, 5, 6), 6)));
        check("7,7,7,7 val 7", List.of(), toList(removeElements(build(7, 7, 7, 7), 7)));
        check("empty", List.of(), toList(removeElements(null, 1)));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, r.nextInt(10), 0, 3);
            int v = r.nextInt(4);
            List<Integer> want = toList(removeBrute(build(a), v));
            same("strip", want, toList(removeStrip(build(a), v)));
            same("dummy " + Arrays.toString(a) + " v=" + v, want, toList(removeElements(build(a), v)));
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
