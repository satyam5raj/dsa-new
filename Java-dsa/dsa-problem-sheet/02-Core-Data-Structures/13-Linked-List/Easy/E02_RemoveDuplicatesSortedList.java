/*
 * ============================================================================
 *  EASY 02 : REMOVE DUPLICATES FROM SORTED LIST               LeetCode #83
 *  https://leetcode.com/problems/remove-duplicates-from-sorted-list/
 *  Stage 2 · Pattern 13 · Linked List
 *  Run:  java E02_RemoveDuplicatesSortedList.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted list. Delete duplicates so each value appears once.
 *      1→1→2→3→3   ->   1→2→3
 *
 *  HOW TO THINK ABOUT IT
 *    Sorted means duplicates are adjacent. Stay on a node while its next has the
 *    same value and skip that next; move on only when the next is different:
 *
 *      cur=1, next=1 equal  -> cur.next = cur.next.next     1 → 2 → 3 → 3
 *      cur=1, next=2        -> cur = 2
 *      cur=2, next=3        -> cur = 3
 *      cur=3, next=3 equal  -> skip                          1 → 2 → 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: collect distinct values (LinkedHashSet), build a new list -> O(n) space.
 *    2. In place: one pointer, skip equal neighbours -> O(n), O(1).
 *    Follow-up LC 82: delete ALL copies of duplicated values -> needs a dummy + prev.
 *
 *  APPROACH 1 · BRUTE FORCE — set + rebuild               Time O(n)  Space O(n)
 *  APPROACH 2 · IN-PLACE SKIP (best)                      Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    No new nodes and no set: sortedness means comparing with the neighbour is enough.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Collect distinct values in order and build a new list: O(n) extra space."
 *    Skip:  "Walk with cur; if cur.next has the same value, bypass it; otherwise advance.
 *            Don't advance after a deletion, because the new next may also be a duplicate."
 *
 *  EDGE CASES   empty; all equal; no duplicates.
 * ============================================================================
 */

import java.util.*;

public class E02_RemoveDuplicatesSortedList {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }

    static ListNode deleteDuplicatesBrute(ListNode head) {
        Set<Integer> s = new LinkedHashSet<>(toList(head));
        return build(s.stream().mapToInt(Integer::intValue).toArray());
    }

    static ListNode deleteDuplicates(ListNode head) {
        ListNode cur = head;
        while (cur != null && cur.next != null) {
            if (cur.next.val == cur.val) cur.next = cur.next.next;   // skip the duplicate, stay put
            else cur = cur.next;
        }
        return head;
    }

    public static void main(String[] args) {
        check("1->1->2", List.of(1, 2), toList(deleteDuplicates(build(1, 1, 2))));
        check("1->1->2->3->3", List.of(1, 2, 3), toList(deleteDuplicates(build(1, 1, 2, 3, 3))));
        check("all equal", List.of(7), toList(deleteDuplicates(build(7, 7, 7))));
        check("empty", List.of(), toList(deleteDuplicates(null)));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, r.nextInt(10), 0, 4);
            Arrays.sort(a);
            same(Arrays.toString(a), toList(deleteDuplicatesBrute(build(a))), toList(deleteDuplicates(build(a))));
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
