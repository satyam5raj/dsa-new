/*
 * ============================================================================
 *  EASY 01 : MERGE TWO SORTED LISTS  (revisited as k-way merge, k = 2)   LeetCode #21
 *  https://leetcode.com/problems/merge-two-sorted-lists/
 *  Stage 6 · Pattern 55 · K-way Merge (heap)
 *  Run:  java E01_MergeTwoSortedLists.java
 *  Full write-up: 02-Core-Data-Structures/13-Linked-List/Easy/E01_MergeTwoSortedLists.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Merging 2 lists is the k-way merge with k = 2. The "heap of heads" has two entries, so
 *    comparing the two heads directly IS the heap pop. Writing it once with a real heap
 *    shows the general template; the two-pointer version is the optimal special case.
 *
 *  APPROACH 1 · GENERAL HEAP OF HEADS (k = 2)            Time O(n log 2)  Space O(1) heap
 *  APPROACH 2 · TWO POINTERS + DUMMY HEAD (best)         Time O(n + m)    Space O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "With a dummy head I repeatedly attach the smaller of the two heads and advance it; that's a
 *     two-element heap. When one runs out, attach the rest of the other."
 * ============================================================================
 */

import java.util.*;

public class E01_MergeTwoSortedLists {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }

    static ListNode viaHeap(ListNode a, ListNode b) {
        PriorityQueue<ListNode> pq = new PriorityQueue<>((x, y) -> x.val - y.val);
        if (a != null) pq.offer(a);
        if (b != null) pq.offer(b);
        ListNode dummy = new ListNode(0), tail = dummy;
        while (!pq.isEmpty()) { ListNode n = pq.poll(); tail = tail.next = n; if (n.next != null) pq.offer(n.next); }
        return dummy.next;
    }

    static ListNode mergeTwoLists(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.next = a; a = a.next; } else { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = a != null ? a : b;
        return dummy.next;
    }

    public static void main(String[] args) {
        check("example 1", List.of(1, 1, 2, 3, 4, 4), toList(mergeTwoLists(build(1, 2, 4), build(1, 3, 4))));
        check("example 2", List.of(), toList(mergeTwoLists(null, null)));
        Random r = new Random(163);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, r.nextInt(10), -9, 9), b = randArray(r, r.nextInt(10), -9, 9);
            Arrays.sort(a); Arrays.sort(b);
            same("random", toList(viaHeap(build(a), build(b))), toList(mergeTwoLists(build(a), build(b))));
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
