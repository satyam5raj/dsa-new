/*
 * ============================================================================
 *  MEDIUM 01 : REVERSE LINKED LIST II                         LeetCode #92
 *  https://leetcode.com/problems/reverse-linked-list-ii/
 *  Stage 2 · Pattern 15 · In-place Linked List Reversal
 *  Run:  java M01_ReverseLinkedListII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Reverse the nodes from position left to right (1-indexed) in ONE pass.
 *      1→2→3→4→5, left=2, right=4 -> 1→4→3→2→5
 *
 *  HOW TO THINK ABOUT IT
 *    Head insertion: keep `before` (node at left-1) fixed and `cur` (the original
 *    left node, which will end up last in the segment). Repeatedly take the node
 *    after cur and move it to just after `before`:
 *
 *      before=1, cur=2:   1 → 2 → 3 → 4 → 5
 *      move 3 to front:   1 → 3 → 2 → 4 → 5
 *      move 4 to front:   1 → 4 → 3 → 2 → 5      (right - left = 2 moves)
 *
 *    A dummy head makes left = 1 work the same way.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: copy values to an array, reverse the subarray, write back.
 *    2. Walk to the segment, reverse it with the three-pointer loop, reconnect
 *       both ends (needs care with 4 pointers).
 *    3. Head insertion: one pass, no separate reconnect.
 *
 *  APPROACH 1 · BRUTE FORCE — values array                Time O(n)  Space O(n)
 *  APPROACH 2 · REVERSE SEGMENT + RECONNECT               Time O(n)  Space O(1)
 *  APPROACH 3 · HEAD INSERTION (best)                     Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    No extra memory; head insertion keeps the list connected after every move,
 *    so there's no fragile "reconnect" step at the end.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Array:   "Copy values, reverse positions left..right, write them back."
 *    Segment: "Stop at the node before left, reverse right−left+1 nodes, then attach the
 *              new segment head after 'before' and the old segment head to the node after."
 *    Insert:  "With a dummy, 'before' is the node at left−1 and cur is the left node. I
 *              move cur.next to just after 'before', right−left times. One pass, O(1)."
 *
 *  EDGE CASES   left == right; left = 1; right = n.
 * ============================================================================
 */

import java.util.*;

public class M01_ReverseLinkedListII {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode reverseBetweenArray(ListNode head, int left, int right) {
        List<Integer> v = toList(head);
        Collections.reverse(v.subList(left - 1, right));
        return build(v.stream().mapToInt(Integer::intValue).toArray());
    }

    static ListNode reverseBetweenReconnect(ListNode head, int left, int right) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode before = dummy;
        for (int i = 1; i < left; i++) before = before.next;
        ListNode segHead = before.next, prev = null, cur = segHead;
        for (int i = 0; i <= right - left; i++) { ListNode nx = cur.next; cur.next = prev; prev = cur; cur = nx; }
        before.next = prev;       // new first node of the segment
        segHead.next = cur;       // old first node is now last: attach the remainder
        return dummy.next;
    }

    static ListNode reverseBetween(ListNode head, int left, int right) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode before = dummy;
        for (int i = 1; i < left; i++) before = before.next;
        ListNode cur = before.next;
        for (int i = 0; i < right - left; i++) {
            ListNode move = cur.next;     // node to bring to the front of the segment
            cur.next = move.next;
            move.next = before.next;
            before.next = move;
        }
        return dummy.next;
    }

    public static void main(String[] args) {
        check("1..5 [2,4]", List.of(1, 4, 3, 2, 5), toList(reverseBetween(build(1, 2, 3, 4, 5), 2, 4)));
        check("[5] [1,1]", List.of(5), toList(reverseBetween(build(5), 1, 1)));
        check("3,5 [1,2]", List.of(5, 3), toList(reverseBetween(build(3, 5), 1, 2)));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(9), 0, 9);
            int L = 1 + r.nextInt(a.length), R = L + r.nextInt(a.length - L + 1);
            List<Integer> want = toList(reverseBetweenArray(build(a), L, R));
            same("reconnect", want, toList(reverseBetweenReconnect(build(a), L, R)));
            same("insertion " + Arrays.toString(a) + " [" + L + "," + R + "]", want, toList(reverseBetween(build(a), L, R)));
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
