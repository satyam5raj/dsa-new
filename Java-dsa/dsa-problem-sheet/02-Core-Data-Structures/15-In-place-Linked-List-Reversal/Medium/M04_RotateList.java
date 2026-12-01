/*
 * ============================================================================
 *  MEDIUM 04 : ROTATE LIST                                    LeetCode #61
 *  https://leetcode.com/problems/rotate-list/
 *  Stage 2 · Pattern 15 · In-place Linked List Reversal
 *  Run:  java M04_RotateList.java
 * ============================================================================
 *
 *  PROBLEM
 *    Rotate the list to the right by k places (k up to 2·10^9).
 *      1→2→3→4→5, k=2 -> 4→5→1→2→3
 *
 *  HOW TO THINK ABOUT IT
 *    Rotating right by k = the last k nodes move to the front. Only k % n matters.
 *    Close the list into a RING, then cut it at the right place:
 *
 *      1 → 2 → 3 → 4 → 5 ─┐     tail.next = head (ring), n = 5, k % n = 2
 *      ↑__________________┘     new tail = node at index n-k-1 = 2 (value 3)
 *      new head = 4; cut 3 → 4:   4 → 5 → 1 → 2 → 3
 *
 *    (Alternative from Pattern 02: reverse all, reverse first k, reverse the rest.)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: move the last node to the front, k times -> O(n·k): times out for huge k.
 *    2. Reduce k by n: O(n · (k % n)) — better, still quadratic.
 *    3. Length + ring + one cut -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — one rotation at a time      Time O(n · k)  Space O(1)
 *  APPROACH 2 · LENGTH + CLOSE RING + CUT (best)          Time O(n)      Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    A rotation doesn't change any link except one: where the list ends. Finding
 *    that position directly replaces k separate moves.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Repeatedly detach the tail and put it in front: O(n·k)."
 *    Ring:  "Count n and find the tail, link the tail to the head, then walk n − k % n − 1
 *            steps to the new tail, set the new head after it and cut. O(n)."
 *
 *  EDGE CASES   empty; k = 0 or multiple of n (unchanged); one node.
 * ============================================================================
 */

import java.util.*;

public class M04_RotateList {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode rotateBrute(ListNode head, int k) {
        if (head == null || head.next == null) return head;
        int n = 0;
        for (ListNode p = head; p != null; p = p.next) n++;
        for (int step = 0; step < k % n; step++) {           // even the brute must reduce k (k ~ 2e9)
            ListNode prev = null, tail = head;
            while (tail.next != null) { prev = tail; tail = tail.next; }
            prev.next = null;
            tail.next = head;
            head = tail;
        }
        return head;
    }

    static ListNode rotateRight(ListNode head, int k) {
        if (head == null || head.next == null) return head;
        int n = 1;
        ListNode tail = head;
        while (tail.next != null) { tail = tail.next; n++; }
        k %= n;
        if (k == 0) return head;
        tail.next = head;                                    // close the ring
        ListNode newTail = head;
        for (int i = 0; i < n - k - 1; i++) newTail = newTail.next;
        ListNode newHead = newTail.next;
        newTail.next = null;                                 // cut
        return newHead;
    }

    public static void main(String[] args) {
        check("1..5 k=2", List.of(4, 5, 1, 2, 3), toList(rotateRight(build(1, 2, 3, 4, 5), 2)));
        check("0,1,2 k=4", List.of(2, 0, 1), toList(rotateRight(build(0, 1, 2), 4)));
        check("k = 2e9", List.of(2, 1), toList(rotateRight(build(1, 2), 2_000_000_001)));
        check("empty", List.of(), toList(rotateRight(null, 3)));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, r.nextInt(8), 0, 9);
            int k = r.nextInt(20);
            same(Arrays.toString(a) + " k=" + k, toList(rotateBrute(build(a), k)), toList(rotateRight(build(a), k)));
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
