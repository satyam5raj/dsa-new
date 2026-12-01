/*
 * ============================================================================
 *  HARD 01 : REVERSE NODES IN K-GROUP                         LeetCode #25
 *  https://leetcode.com/problems/reverse-nodes-in-k-group/
 *  Stage 2 · Pattern 15 · In-place Linked List Reversal
 *  Run:  java H01_ReverseNodesInKGroup.java
 * ============================================================================
 *
 *  PROBLEM
 *    Reverse the nodes k at a time; a final group with fewer than k nodes stays
 *    as is. O(1) extra memory.
 *      1→2→3→4→5, k=2 -> 2→1→4→3→5       k=3 -> 3→2→1→4→5
 *
 *  HOW TO THINK ABOUT IT
 *    Process group by group with a `groupPrev` pointer (the node before the group):
 *      1. check there are k nodes ahead (else stop),
 *      2. reverse those k nodes,
 *      3. stitch: groupPrev → new group head; old group head (now its tail) →
 *         the node after the group; groupPrev = that tail.
 *
 *      dummy → 1 → 2 → 3 → 4 → 5        k = 3
 *      group [1 2 3] reversed: 3 → 2 → 1, then 1 → 4
 *      dummy → 3 → 2 → 1 → 4 → 5        group [4 5] has < 3 nodes -> stop
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: copy values, reverse each full chunk in the array, rebuild -> O(n) space.
 *    2. Recursive: reverse the first k, recurse on the rest -> O(n/k) stack.
 *    3. Iterative group-by-group with a dummy -> O(1) space.
 *
 *  APPROACH 1 · BRUTE FORCE — values array                Time O(n)  Space O(n)
 *  APPROACH 2 · RECURSIVE PER GROUP                       Time O(n)  Space O(n/k) stack
 *  APPROACH 3 · ITERATIVE WITH STITCHING (best)           Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each node is visited twice (count + reverse) and no structure is allocated;
 *    the only bookkeeping is the node before each group.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Array:     "Collect values, reverse each full block of k, rebuild: O(n) memory."
 *    Recursive: "If k nodes exist, reverse them; the old head becomes the tail and links to
 *                the recursive result for the rest."
 *    Iterative: "With a dummy as groupPrev: find the k-th node; if missing, stop. Reverse the
 *                group with the usual loop, using the node after the group as the initial
 *                'prev' so the tail is already connected. Then link groupPrev to the new head
 *                and advance groupPrev to the old head. O(n), O(1)."
 *
 *  EDGE CASES   k = 1 (unchanged); k == n; n not a multiple of k.
 * ============================================================================
 */

import java.util.*;

public class H01_ReverseNodesInKGroup {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode reverseKGroupArray(ListNode head, int k) {
        List<Integer> v = toList(head);
        for (int s = 0; s + k <= v.size(); s += k) Collections.reverse(v.subList(s, s + k));
        return build(v.stream().mapToInt(Integer::intValue).toArray());
    }

    static ListNode reverseKGroupRecursive(ListNode head, int k) {
        ListNode p = head;
        for (int i = 0; i < k; i++) { if (p == null) return head; p = p.next; }   // fewer than k: keep
        ListNode prev = reverseKGroupRecursive(p, k), cur = head;                // rest first
        for (int i = 0; i < k; i++) { ListNode nx = cur.next; cur.next = prev; prev = cur; cur = nx; }
        return prev;
    }

    static ListNode reverseKGroup(ListNode head, int k) {
        ListNode dummy = new ListNode(0), groupPrev = dummy;
        dummy.next = head;
        while (true) {
            ListNode kth = groupPrev;
            for (int i = 0; i < k && kth != null; i++) kth = kth.next;
            if (kth == null) break;                         // fewer than k nodes remain
            ListNode groupNext = kth.next;
            ListNode prev = groupNext, cur = groupPrev.next; // reverse, linking the tail to groupNext
            while (cur != groupNext) { ListNode nx = cur.next; cur.next = prev; prev = cur; cur = nx; }
            ListNode oldHead = groupPrev.next;               // becomes the group's tail
            groupPrev.next = kth;                            // kth is the group's new head
            groupPrev = oldHead;
        }
        return dummy.next;
    }

    public static void main(String[] args) {
        check("1..5 k=2", List.of(2, 1, 4, 3, 5), toList(reverseKGroup(build(1, 2, 3, 4, 5), 2)));
        check("1..5 k=3", List.of(3, 2, 1, 4, 5), toList(reverseKGroup(build(1, 2, 3, 4, 5), 3)));
        check("k=1", List.of(1, 2, 3), toList(reverseKGroup(build(1, 2, 3), 1)));
        Random r = new Random(7);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 9);
            int k = 1 + r.nextInt(a.length);
            List<Integer> want = toList(reverseKGroupArray(build(a), k));
            same("recursive", want, toList(reverseKGroupRecursive(build(a), k)));
            same("iterative " + Arrays.toString(a) + " k=" + k, want, toList(reverseKGroup(build(a), k)));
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
