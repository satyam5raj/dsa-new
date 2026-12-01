/*
 * ============================================================================
 *  MEDIUM 02 : DELETE THE MIDDLE NODE OF A LINKED LIST        LeetCode #2095
 *  https://leetcode.com/problems/delete-the-middle-node-of-a-linked-list/
 *  Stage 2 · Pattern 14 · Fast and Slow Pointers
 *  Run:  java M02_DeleteMiddleNode.java
 * ============================================================================
 *
 *  PROBLEM
 *    Delete the middle node (index n/2, 0-based) and return the head.
 *      1→3→4→7→1→2→6 (n=7, delete index 3 = 7) -> 1→3→4→1→2→6
 *      1→2→3→4 (delete index 2 = 3) -> 1→2→4        [1] -> []
 *
 *  HOW TO THINK ABOUT IT
 *    To delete we need the node BEFORE the middle. Give fast a head start of two
 *    nodes; then slow stops one node earlier than in LC 876:
 *
 *      1  3  4  7  1  2  6
 *      s     f                  start: slow = head, fast = head.next.next
 *         s        f
 *            s           f
 *               ...  fast runs out -> slow = 4 (before the middle 7)
 *      slow.next = slow.next.next
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: count n, walk to index n/2 - 1, bypass -> two passes.
 *    2. One pass with fast two nodes ahead. Handle n = 1 separately.
 *
 *  APPROACH 1 · BRUTE FORCE — count, then walk            Time O(n)  Space O(1), two passes
 *  APPROACH 2 · SLOW / FAST WITH A HEAD START (best)      Time O(n)  Space O(1), one pass
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    One pass, and the head start lands slow exactly on the predecessor.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Count: "Count the nodes, walk to index n/2 − 1 and bypass the next node."
 *    Fast:  "Start fast two nodes ahead so that when it reaches the end, slow is just
 *            before the middle; then unlink slow.next. A single node returns null."
 *
 *  EDGE CASES   one node -> null; two nodes -> delete the second.
 * ============================================================================
 */

import java.util.*;

public class M02_DeleteMiddleNode {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode deleteMiddleCount(ListNode head) {
        int n = 0;
        for (ListNode p = head; p != null; p = p.next) n++;
        if (n == 1) return null;
        ListNode p = head;
        for (int i = 0; i < n / 2 - 1; i++) p = p.next;
        p.next = p.next.next;
        return head;
    }

    static ListNode deleteMiddle(ListNode head) {
        if (head.next == null) return null;
        ListNode slow = head, fast = head.next.next;       // head start of two
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; }
        slow.next = slow.next.next;
        return head;
    }

    public static void main(String[] args) {
        check("1,3,4,7,1,2,6", List.of(1, 3, 4, 1, 2, 6), toList(deleteMiddle(build(1, 3, 4, 7, 1, 2, 6))));
        check("1,2,3,4", List.of(1, 2, 4), toList(deleteMiddle(build(1, 2, 3, 4))));
        check("2,1", List.of(2), toList(deleteMiddle(build(2, 1))));
        check("[1]", List.of(), toList(deleteMiddle(build(1))));
        Random r = new Random(5);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 9);
            same(Arrays.toString(a), toList(deleteMiddleCount(build(a))), toList(deleteMiddle(build(a))));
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
