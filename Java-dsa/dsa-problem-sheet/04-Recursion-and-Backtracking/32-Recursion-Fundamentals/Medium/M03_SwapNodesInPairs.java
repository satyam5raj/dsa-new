/*
 * ============================================================================
 *  MEDIUM 03 : SWAP NODES IN PAIRS  (recursion view)          LeetCode #24
 *  https://leetcode.com/problems/swap-nodes-in-pairs/
 *  Stage 4 · Pattern 32 · Recursion Fundamentals
 *  Run:  java M03_SwapNodesInPairs.java
 *  Full write-up: 02-Core-Data-Structures/15-In-place-Linked-List-Reversal/Medium/M02_SwapNodesInPairs.java
 * ============================================================================
 *
 *  THE RECURSION, WRITTEN WITH THE LEAP OF FAITH
 *    swap(head):
 *      base case:  fewer than 2 nodes -> return head unchanged
 *      trust:      rest = swap(head.next.next) correctly swaps everything after the pair
 *      combine:    second = head.next;  head.next = rest;  second.next = head;  return second
 *
 *      1 → 2 → 3 → 4         swap(3→4) returns 4 → 3
 *      second = 2, 1.next = (4 → 3), 2.next = 1   ->   2 → 1 → 4 → 3
 *
 *  APPROACH 1 · RECURSIVE                                 Time O(n)  Space O(n) stack
 *  APPROACH 2 · ITERATIVE WITH A DUMMY (best)             Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Assume the recursive call already swapped the list after the first two nodes. Then I only
 *     need to wire the first pair in front of that result. Base case: zero or one node."
 * ============================================================================
 */

import java.util.*;

public class M03_SwapNodesInPairs {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode swapRec(ListNode head) {
        if (head == null || head.next == null) return head;
        ListNode second = head.next;
        head.next = swapRec(second.next);              // leap of faith
        second.next = head;
        return second;
    }

    static ListNode swapPairs(ListNode head) {
        ListNode dummy = new ListNode(0), prev = dummy;
        dummy.next = head;
        while (prev.next != null && prev.next.next != null) {
            ListNode a = prev.next, b = a.next;
            prev.next = b; a.next = b.next; b.next = a;
            prev = a;
        }
        return dummy.next;
    }

    public static void main(String[] args) {
        check("1,2,3,4", List.of(2, 1, 4, 3), toList(swapRec(build(1, 2, 3, 4))));
        Random r = new Random(4);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, r.nextInt(10), 0, 9);
            same(Arrays.toString(a), toList(swapRec(build(a))), toList(swapPairs(build(a))));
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
