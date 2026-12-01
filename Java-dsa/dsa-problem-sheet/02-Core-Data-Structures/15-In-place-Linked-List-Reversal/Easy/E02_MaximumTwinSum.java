/*
 * ============================================================================
 *  EASY 02 : MAXIMUM TWIN SUM OF A LINKED LIST                LeetCode #2130
 *  https://leetcode.com/problems/maximum-twin-sum-of-a-linked-list/
 *  Stage 2 · Pattern 15 · In-place Linked List Reversal
 *  Run:  java E02_MaximumTwinSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Even length n. Node i and node n-1-i are twins. Return the max twin sum.
 *      5→4→2→1 -> 6  (5+1 and 4+2)       4→2→2→3 -> 7
 *
 *  HOW TO THINK ABOUT IT
 *    Twins are "first with last, second with second-to-last": walk the first half
 *    forward and the second half BACKWARD at the same time. Reverse the second half:
 *
 *      5 → 4 | 2 → 1         reverse second half: 1 → 2
 *      pairs: (5, 1), (4, 2) -> sums 6, 6 -> 6
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: copy values into an array, two pointers from both ends -> O(n) space.
 *    2. Stack of the first half's values -> O(n) space.
 *    3. Middle with slow/fast, reverse second half in place, walk both halves -> O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — array + two pointers        Time O(n)  Space O(n)
 *  APPROACH 2 · MIDDLE + REVERSE SECOND HALF (best)       Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Reversing half the list provides the backward walk without copying.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Array: "Copy values, then pair index i with n−1−i: O(n) extra space."
 *    Best:  "Find the middle with slow/fast, reverse the second half in place, then move
 *            one pointer from the head and one from the reversed half, adding pairs and
 *            tracking the max. O(n), O(1)."
 *
 *  EDGE CASES   n = 2.
 * ============================================================================
 */

import java.util.*;

public class E02_MaximumTwinSum {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static int pairSumArray(ListNode head) {
        List<Integer> v = toList(head);
        int best = 0;
        for (int i = 0, j = v.size() - 1; i < j; i++, j--) best = Math.max(best, v.get(i) + v.get(j));
        return best;
    }

    static int pairSum(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; }   // slow = start of 2nd half
        ListNode prev = null;
        while (slow != null) { ListNode nx = slow.next; slow.next = prev; prev = slow; slow = nx; }  // reverse it
        int best = 0;
        for (ListNode a = head, b = prev; b != null; a = a.next, b = b.next) best = Math.max(best, a.val + b.val);
        return best;
    }

    public static void main(String[] args) {
        check("5,4,2,1", 6, pairSum(build(5, 4, 2, 1)));
        check("4,2,2,3", 7, pairSum(build(4, 2, 2, 3)));
        check("1,100000", 100001, pairSum(build(1, 100000)));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 2 * (1 + r.nextInt(6)), 1, 20);
            same(Arrays.toString(a), pairSumArray(build(a)), pairSum(build(a)));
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
