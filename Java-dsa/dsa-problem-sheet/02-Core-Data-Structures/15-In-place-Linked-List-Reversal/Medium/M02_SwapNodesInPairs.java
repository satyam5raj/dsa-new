/*
 * ============================================================================
 *  MEDIUM 02 : SWAP NODES IN PAIRS                            LeetCode #24
 *  https://leetcode.com/problems/swap-nodes-in-pairs/
 *  Stage 2 · Pattern 15 · In-place Linked List Reversal
 *  Run:  java M02_SwapNodesInPairs.java
 * ============================================================================
 *
 *  PROBLEM
 *    Swap every two adjacent NODES (not values).   1→2→3→4 -> 2→1→4→3
 *
 *  HOW TO THINK ABOUT IT
 *    It's "reverse in groups of 2". For each pair (a, b) after `prev`:
 *
 *      prev → a → b → rest        prev.next = b
 *                                 a.next    = rest
 *      prev → b → a → rest        b.next    = a       then prev = a
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: swap the VALUES in each pair (usually not allowed — say so).
 *    2. Recursion: swap the first pair, recurse on the rest -> O(n) stack.
 *    3. Iterative with a dummy and three pointers -> O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — swap values                 Time O(n)  Space O(1)  (breaks the rules)
 *  APPROACH 2 · RECURSIVE                                 Time O(n)  Space O(n) stack
 *  APPROACH 3 · ITERATIVE WITH DUMMY (best)               Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Real node swaps (what the problem asks) with no recursion depth.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Values:   "Swapping vals is trivial but the problem wants the nodes moved."
 *    Recursive:"second becomes the head of this pair; first.next = swap(rest); return second."
 *    Iterative:"prev starts at a dummy. For each pair a,b: prev→b, a→b.next, b→a, then prev
 *               moves to a. O(n), O(1)."
 *
 *  EDGE CASES   empty; one node; odd length (last node stays).
 * ============================================================================
 */

import java.util.*;

public class M02_SwapNodesInPairs {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode swapValues(ListNode head) {
        for (ListNode p = head; p != null && p.next != null; p = p.next.next) { int t = p.val; p.val = p.next.val; p.next.val = t; }
        return head;
    }

    static ListNode swapRecursive(ListNode head) {
        if (head == null || head.next == null) return head;
        ListNode second = head.next;
        head.next = swapRecursive(second.next);
        second.next = head;
        return second;
    }

    static ListNode swapPairs(ListNode head) {
        ListNode dummy = new ListNode(0), prev = dummy;
        dummy.next = head;
        while (prev.next != null && prev.next.next != null) {
            ListNode a = prev.next, b = a.next;
            prev.next = b;
            a.next = b.next;
            b.next = a;
            prev = a;
        }
        return dummy.next;
    }

    public static void main(String[] args) {
        check("1,2,3,4", List.of(2, 1, 4, 3), toList(swapPairs(build(1, 2, 3, 4))));
        check("empty", List.of(), toList(swapPairs(null)));
        check("1", List.of(1), toList(swapPairs(build(1))));
        check("1,2,3", List.of(2, 1, 3), toList(swapPairs(build(1, 2, 3))));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, r.nextInt(10), 0, 9);
            List<Integer> want = toList(swapValues(build(a)));
            same("recursive", want, toList(swapRecursive(build(a))));
            same("iterative " + Arrays.toString(a), want, toList(swapPairs(build(a))));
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
