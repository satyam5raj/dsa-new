/*
 * ============================================================================
 *  HARD 01 : MERGE K SORTED LISTS  (min-heap)                 LeetCode #23
 *  https://leetcode.com/problems/merge-k-sorted-lists/
 *  Stage 3 · Pattern 31 · K-way Merge
 *  Run:  java H01_MergeKSortedLists.java
 *  Divide-and-conquer version: 30-Divide-and-Conquer/Hard/H01_MergeKSortedLists.java
 * ============================================================================
 *
 *  PROBLEM
 *    Merge k sorted linked lists (N nodes total).  [[1,4,5],[1,3,4],[2,6]] -> 1,1,2,3,4,4,5,6
 *
 *  HOW TO THINK ABOUT IT
 *    The smallest remaining node is always one of the k current heads. Keep the heads
 *    in a min-heap: poll the smallest, append it, push its successor.
 *
 *      heap: 1(a) 1(b) 2(c)
 *      poll 1(a) -> push 4(a)     heap: 1(b) 2(c) 4(a)
 *      poll 1(b) -> push 3(b)     heap: 2(c) 3(b) 4(a)
 *      ...
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: collect values, sort, rebuild -> O(N log N).
 *    2. Merge sequentially -> O(k·N).
 *    3. Min-heap of heads -> O(N log k), O(k).  (D&C pairwise merging is equivalent.)
 *
 *  APPROACH 1 · BRUTE FORCE — collect + sort              Time O(N log N)  Space O(N)
 *  APPROACH 2 · SEQUENTIAL MERGES                         Time O(k · N)    Space O(1)
 *  APPROACH 3 · MIN-HEAP OF HEADS (best)                  Time O(N log k)  Space O(k)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Choosing the next node is O(log k) instead of comparing k heads (O(k)) or
 *    re-walking merged output (sequential).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Gather and sort all values."
 *    Seq:   "Merge lists one at a time: the merged prefix is re-walked each time, O(kN)."
 *    Heap:  "Push every non-null head into a min-heap keyed by value. Repeatedly poll the
 *            smallest, attach it to the result, and push its next. N polls of O(log k)."
 *
 *  EDGE CASES   k = 0; null lists inside the array; one list.
 * ============================================================================
 */

import java.util.*;

public class H01_MergeKSortedLists {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode merge2(ListNode a, ListNode b) {
        ListNode d = new ListNode(0), t = d;
        while (a != null && b != null) { if (a.val <= b.val) { t.next = a; a = a.next; } else { t.next = b; b = b.next; } t = t.next; }
        t.next = a != null ? a : b;
        return d.next;
    }

    static ListNode mergeSortAll(ListNode[] lists) {
        List<Integer> v = new ArrayList<>();
        for (ListNode l : lists) v.addAll(toList(l));
        Collections.sort(v);
        return build(v.stream().mapToInt(Integer::intValue).toArray());
    }

    static ListNode mergeSequential(ListNode[] lists) { ListNode r = null; for (ListNode l : lists) r = merge2(r, l); return r; }

    static ListNode mergeKLists(ListNode[] lists) {
        PriorityQueue<ListNode> pq = new PriorityQueue<>(Comparator.comparingInt(n -> n.val));
        for (ListNode l : lists) if (l != null) pq.offer(l);
        ListNode dummy = new ListNode(0), tail = dummy;
        while (!pq.isEmpty()) {
            ListNode n = pq.poll();
            tail = tail.next = n;
            if (n.next != null) pq.offer(n.next);                // advance that list
        }
        return dummy.next;
    }

    static ListNode[] make(int[][] arrs) { ListNode[] l = new ListNode[arrs.length]; for (int i = 0; i < arrs.length; i++) l[i] = build(arrs[i]); return l; }

    public static void main(String[] args) {
        check("example", List.of(1, 1, 2, 3, 4, 4, 5, 6), toList(mergeKLists(make(new int[][]{{1, 4, 5}, {1, 3, 4}, {2, 6}}))));
        check("k = 0", List.of(), toList(mergeKLists(new ListNode[0])));
        Random r = new Random(5);
        for (int t = 0; t < 300; t++) {
            int[][] arrs = new int[r.nextInt(7)][];
            for (int i = 0; i < arrs.length; i++) { arrs[i] = randArray(r, r.nextInt(5), -9, 9); Arrays.sort(arrs[i]); }
            List<Integer> want = toList(mergeSortAll(make(arrs)));
            same("sequential", want, toList(mergeSequential(make(arrs))));
            same("heap", want, toList(mergeKLists(make(arrs))));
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
