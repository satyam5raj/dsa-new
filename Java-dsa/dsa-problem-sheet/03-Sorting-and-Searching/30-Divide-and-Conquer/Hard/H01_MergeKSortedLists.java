/*
 * ============================================================================
 *  HARD 01 : MERGE K SORTED LISTS  (divide and conquer)       LeetCode #23
 *  https://leetcode.com/problems/merge-k-sorted-lists/
 *  Stage 3 · Pattern 30 · Divide and Conquer
 *  Run:  java H01_MergeKSortedLists.java
 *  Heap version: 31-K-way-Merge/Hard/H01_MergeKSortedLists.java
 * ============================================================================
 *
 *  PROBLEM
 *    Merge k sorted linked lists (N nodes in total) into one sorted list.
 *      [[1,4,5],[1,3,4],[2,6]] -> 1,1,2,3,4,4,5,6
 *
 *  HOW TO THINK ABOUT IT
 *    Merging two lists is easy (LC 21). Merging them ONE BY ONE into a growing result
 *    re-walks the result each time: the first list is copied k times -> O(k·N).
 *    Pair them up like merge sort instead:
 *
 *      round 1:  (L0+L1)  (L2+L3)  (L4+L5) ...     every node moves once
 *      round 2:  (L01+L23) (L45+L67) ...           every node moves once
 *      ... log2(k) rounds -> each node moves log k times -> O(N log k)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: collect all values, sort, rebuild -> O(N log N), O(N).
 *    2. Merge one list at a time -> O(k·N).
 *    3. Divide and conquer pairwise merging -> O(N log k), O(log k) stack (or iterative).
 *    4. (Also O(N log k): a min-heap of the k heads — pattern 31/55.)
 *
 *  APPROACH 1 · BRUTE FORCE — collect + sort              Time O(N log N)  Space O(N)
 *  APPROACH 2 · MERGE SEQUENTIALLY                        Time O(k · N)    Space O(1)
 *  APPROACH 3 · DIVIDE AND CONQUER PAIRWISE (best)        Time O(N log k)  Space O(log k)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Balanced merging keeps every merge between lists of similar size, so each node
 *    participates in only log k merges instead of up to k.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:    "Dump all values, sort, rebuild: ignores that lists are sorted."
 *    Seq:     "Merge list 1 into list 0, then list 2 into the result… early nodes are walked k
 *              times: O(kN)."
 *    D&C:     "Recursively merge the left half of the lists and the right half, then merge the
 *              two results with the two-list merge. log k levels, O(N) per level: O(N log k)."
 *
 *  EDGE CASES   k = 0; empty lists inside; one list.
 * ============================================================================
 */

import java.util.*;

public class H01_MergeKSortedLists {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode merge2(ListNode a, ListNode b) {
        ListNode d = new ListNode(0), t = d;
        while (a != null && b != null) {
            if (a.val <= b.val) { t.next = a; a = a.next; } else { t.next = b; b = b.next; }
            t = t.next;
        }
        t.next = a != null ? a : b;
        return d.next;
    }

    static ListNode mergeSortAll(ListNode[] lists) {
        List<Integer> v = new ArrayList<>();
        for (ListNode l : lists) v.addAll(toList(l));
        Collections.sort(v);
        return build(v.stream().mapToInt(Integer::intValue).toArray());
    }

    static ListNode mergeSequential(ListNode[] lists) {
        ListNode res = null;
        for (ListNode l : lists) res = merge2(res, l);
        return res;
    }

    static ListNode mergeKLists(ListNode[] lists) { return lists.length == 0 ? null : dc(lists, 0, lists.length - 1); }
    private static ListNode dc(ListNode[] lists, int lo, int hi) {
        if (lo == hi) return lists[lo];
        int mid = (lo + hi) >>> 1;
        return merge2(dc(lists, lo, mid), dc(lists, mid + 1, hi));   // combine = two-list merge
    }

    static ListNode[] make(int[][] arrs) { ListNode[] l = new ListNode[arrs.length]; for (int i = 0; i < arrs.length; i++) l[i] = build(arrs[i]); return l; }

    public static void main(String[] args) {
        int[][] ex = {{1, 4, 5}, {1, 3, 4}, {2, 6}};
        check("example", List.of(1, 1, 2, 3, 4, 4, 5, 6), toList(mergeKLists(make(ex))));
        check("k = 0", List.of(), toList(mergeKLists(new ListNode[0])));
        check("[[]]", List.of(), toList(mergeKLists(make(new int[][]{{}}))));
        Random r = new Random(6);
        for (int t = 0; t < 300; t++) {
            int[][] arrs = new int[r.nextInt(7)][];
            for (int i = 0; i < arrs.length; i++) { arrs[i] = randArray(r, r.nextInt(5), -9, 9); Arrays.sort(arrs[i]); }
            List<Integer> want = toList(mergeSortAll(make(arrs)));
            same("sequential", want, toList(mergeSequential(make(arrs))));
            same("d&c", want, toList(mergeKLists(make(arrs))));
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
