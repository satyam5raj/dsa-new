/*
 * ============================================================================
 *  MEDIUM 03 : REORDER LIST                                   LeetCode #143
 *  https://leetcode.com/problems/reorder-list/
 *  Stage 2 · Pattern 15 · In-place Linked List Reversal
 *  Run:  java M03_ReorderList.java
 * ============================================================================
 *
 *  PROBLEM
 *    L0→L1→…→Ln-1→Ln  becomes  L0→Ln→L1→Ln-1→L2→…  (rearrange nodes in place).
 *      1→2→3→4 -> 1→4→2→3        1→2→3→4→5 -> 1→5→2→4→3
 *
 *  HOW TO THINK ABOUT IT
 *    Alternate "one from the front, one from the back". Three steps:
 *      1. split at the middle (slow/fast),
 *      2. reverse the second half,
 *      3. weave the two halves together.
 *
 *      1 → 2 → 3 | 4 → 5        second half reversed: 5 → 4
 *      weave: 1 → 5 → 2 → 4 → 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: put nodes in an ArrayList, link with two pointers i, j -> O(n) space.
 *    2. Middle + reverse + merge -> O(1) space. Three patterns combined.
 *
 *  APPROACH 1 · BRUTE FORCE — array of nodes              Time O(n)  Space O(n)
 *  APPROACH 2 · MIDDLE + REVERSE + WEAVE (best)           Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The array exists only to reach "the back" quickly; reversing the back half
 *    makes it reachable from the front with no memory.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Array: "Store nodes in a list and link nodes[i] → nodes[j] → nodes[i+1] … moving i and
 *            j inward. O(n) extra space."
 *    Best:  "Find the middle, cut the list, reverse the second half, then alternately take
 *            one node from each half. Each step is O(n) and needs O(1) space."
 *
 *  EDGE CASES   1 or 2 nodes (unchanged); odd vs even length.
 * ============================================================================
 */

import java.util.*;

public class M03_ReorderList {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static void reorderArray(ListNode head) {
        List<ListNode> nodes = new ArrayList<>();
        for (ListNode p = head; p != null; p = p.next) nodes.add(p);
        int i = 0, j = nodes.size() - 1;
        while (i < j) {
            nodes.get(i).next = nodes.get(j);
            i++;
            if (i == j) break;
            nodes.get(j).next = nodes.get(i);
            j--;
        }
        if (!nodes.isEmpty()) nodes.get(i).next = null;
    }

    static void reorderList(ListNode head) {
        if (head == null || head.next == null) return;
        ListNode slow = head, fast = head;
        while (fast.next != null && fast.next.next != null) { slow = slow.next; fast = fast.next.next; }
        ListNode second = slow.next;
        slow.next = null;                                           // 1. cut
        ListNode prev = null;
        while (second != null) { ListNode nx = second.next; second.next = prev; prev = second; second = nx; }  // 2. reverse
        for (ListNode a = head, b = prev; b != null; ) {            // 3. weave
            ListNode an = a.next, bn = b.next;
            a.next = b;
            b.next = an;
            a = an; b = bn;
        }
    }

    public static void main(String[] args) {
        ListNode a = build(1, 2, 3, 4); reorderList(a);
        check("1,2,3,4", List.of(1, 4, 2, 3), toList(a));
        ListNode b = build(1, 2, 3, 4, 5); reorderList(b);
        check("1..5", List.of(1, 5, 2, 4, 3), toList(b));
        Random r = new Random(5);
        for (int t = 0; t < 400; t++) {
            int[] v = randArray(r, 1 + r.nextInt(10), 0, 9);
            ListNode x = build(v), y = build(v);
            reorderArray(x); reorderList(y);
            same(Arrays.toString(v), toList(x), toList(y));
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
