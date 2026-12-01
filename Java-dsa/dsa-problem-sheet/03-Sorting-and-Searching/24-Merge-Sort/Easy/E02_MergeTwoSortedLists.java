/*
 * ============================================================================
 *  EASY 02 : MERGE TWO SORTED LISTS  (revisited as the merge step)   LeetCode #21
 *  https://leetcode.com/problems/merge-two-sorted-lists/
 *  Stage 3 · Pattern 24 · Merge Sort
 *  Run:  java E02_MergeTwoSortedLists.java
 *  Full write-up: 02-Core-Data-Structures/13-Linked-List/Easy/E01_MergeTwoSortedLists.java
 * ============================================================================
 *
 *  WHY IT BELONGS TO MERGE SORT
 *    This IS the "combine" step of merge sort: two sorted inputs, two pointers, take
 *    the smaller head each time. Taking from the left list on ties (<=) keeps the
 *    merge STABLE, which is why merge sort is stable.
 *
 *      a: 1 → 2 → 4      b: 1 → 3 → 4
 *      take a(1), b(1), a(2), b(3), a(4), b(4)   ->  1 1 2 3 4 4
 *
 *  APPROACH 1 · BRUTE FORCE — collect, sort, rebuild      Time O(N log N)  Space O(N)
 *  APPROACH 2 · SPLICE MERGE WITH A DUMMY (best)          Time O(N)        Space O(1)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Two pointers into the sorted lists; attach the smaller head (left on ties for
 *     stability) to a tail behind a dummy node, then attach whatever remains. Linear time,
 *     no new nodes."
 * ============================================================================
 */

import java.util.*;

public class E02_MergeTwoSortedLists {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode mergeBrute(ListNode a, ListNode b) {
        List<Integer> v = toList(a);
        v.addAll(toList(b));
        Collections.sort(v);
        return build(v.stream().mapToInt(Integer::intValue).toArray());
    }

    static ListNode mergeTwoLists(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), t = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { t.next = a; a = a.next; } else { t.next = b; b = b.next; }
            t = t.next;
        }
        t.next = a != null ? a : b;
        return dummy.next;
    }

    public static void main(String[] args) {
        check("1,2,4 + 1,3,4", List.of(1, 1, 2, 3, 4, 4), toList(mergeTwoLists(build(1, 2, 4), build(1, 3, 4))));
        Random r = new Random(2);
        for (int t = 0; t < 300; t++) {
            int[] x = randArray(r, r.nextInt(6), 0, 9), y = randArray(r, r.nextInt(6), 0, 9);
            Arrays.sort(x); Arrays.sort(y);
            same(Arrays.toString(x) + Arrays.toString(y), toList(mergeBrute(build(x), build(y))), toList(mergeTwoLists(build(x), build(y))));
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
