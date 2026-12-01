/*
 * ============================================================================
 *  EASY 02 : MERGE K SORTED LISTS  (revisited)                LeetCode #23
 *  https://leetcode.com/problems/merge-k-sorted-lists/
 *  Stage 6 · Pattern 55 · K-way Merge (heap)
 *  Run:  java E02_MergeKSortedLists.java
 *  Full write-up (collect+sort, one-by-one, heap, divide & conquer):
 *    03-Sorting-and-Searching/31-K-way-Merge/Hard/H01_MergeKSortedLists.java
 * ============================================================================
 *
 *  WHY IT'S THE CANONICAL PROBLEM OF THIS PATTERN
 *    k sorted lists, the next node overall is the smallest head. Min heap of heads:
 *    pop the smallest, attach it, push its next. N total nodes -> O(N log k).
 *      [[1,4,5],[1,3,4],[2,6]] -> [1,1,2,3,4,4,5,6]
 *
 *  APPROACH 1 · MERGE LISTS ONE BY ONE                   Time O(N · k)
 *  APPROACH 2 · MIN HEAP OF HEADS (pattern)              Time O(N log k)  Space O(k)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Put every non-empty head in a min-heap. Pop the smallest, append it, push its successor.
 *     The heap never exceeds k nodes, so each of the N steps is O(log k)."
 * ============================================================================
 */

import java.util.*;

public class E02_MergeKSortedLists {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }

    static ListNode oneByOne(ListNode[] lists) {
        ListNode res = null;
        for (ListNode l : lists) res = merge2(res, l);
        return res;
    }
    static ListNode merge2(ListNode a, ListNode b) {
        ListNode d = new ListNode(0), t = d;
        while (a != null && b != null) { if (a.val <= b.val) { t.next = a; a = a.next; } else { t.next = b; b = b.next; } t = t.next; }
        t.next = a != null ? a : b;
        return d.next;
    }

    static ListNode mergeKLists(ListNode[] lists) {
        PriorityQueue<ListNode> pq = new PriorityQueue<>((x, y) -> x.val - y.val);
        for (ListNode l : lists) if (l != null) pq.offer(l);
        ListNode dummy = new ListNode(0), tail = dummy;
        while (!pq.isEmpty()) {
            ListNode n = pq.poll();
            tail = tail.next = n;
            if (n.next != null) pq.offer(n.next);
        }
        return dummy.next;
    }

    public static void main(String[] args) {
        check("example 1", List.of(1, 1, 2, 3, 4, 4, 5, 6), toList(mergeKLists(new ListNode[]{build(1, 4, 5), build(1, 3, 4), build(2, 6)})));
        check("example 2", List.of(), toList(mergeKLists(new ListNode[]{})));
        check("example 3", List.of(), toList(mergeKLists(new ListNode[]{null})));
        Random r = new Random(164);
        for (int t = 0; t < 300; t++) {
            int k = r.nextInt(6);
            int[][] arrs = new int[k][];
            for (int i = 0; i < k; i++) { arrs[i] = randArray(r, r.nextInt(6), -9, 9); Arrays.sort(arrs[i]); }
            ListNode[] a = new ListNode[k], b = new ListNode[k];
            for (int i = 0; i < k; i++) { a[i] = build(arrs[i]); b[i] = build(arrs[i]); }
            same("random", toList(oneByOne(a)), toList(mergeKLists(b)));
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
