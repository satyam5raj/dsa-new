/*
 * ============================================================================
 *  HARD 02 : SORT A LINKED LIST OF 0s, 1s AND 2s              GeeksforGeeks
 *  (search "Sort a linked list of 0s, 1s and 2s" on geeksforgeeks.org)
 *  Stage 3 · Pattern 29 · Dutch National Flag
 *  Run:  java H02_SortLinkedList012.java
 * ============================================================================
 *
 *  PROBLEM
 *    A singly linked list holds only 0, 1, 2. Sort it.  1→2→2→1→2→0→2→2 -> 0→1→1→2→2→2→2→2
 *    Follow-up: rearrange the NODES (no value overwriting), one pass, O(1) space.
 *
 *  HOW TO THINK ABOUT IT
 *    The array Dutch flag relies on swapping arbitrary positions, which lists can't
 *    do cheaply. The list version of "three regions" is THREE SUB-LISTS: walk once,
 *    append each node to the 0-list, 1-list or 2-list (each with a dummy head and a
 *    tail pointer), then stitch them: zeros → ones → twos.
 *
 *      input   1 2 2 1 2 0 2 2
 *      zeros:  0
 *      ones:   1 1
 *      twos:   2 2 2 2 2
 *      stitch: 0 → 1 → 1 → 2 → 2 → 2 → 2 → 2
 *
 *    Watch out: if the 1-list is empty, the 0-list must connect straight to the 2-list.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Copy to an array and sort, write values back -> O(n log n), O(n).
 *    2. Count 0s/1s/2s, overwrite values in a second pass -> O(n), O(1), but changes
 *       node data instead of node order (not allowed if nodes carry payloads).
 *    3. Three dummy-headed sub-lists, one pass, stitch -> O(n), O(1), real relinking.
 *       It is also STABLE, unlike the array flag.
 *
 *  APPROACH 1 · BRUTE FORCE — array sort, write back      Time O(n log n)  Space O(n)
 *  APPROACH 2 · COUNT AND OVERWRITE VALUES                Time O(n)        Space O(1)
 *  APPROACH 3 · THREE SUB-LISTS, STITCH (best)            Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    It moves nodes rather than data, finishes in one pass, and keeps equal nodes in
 *    their original order.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "Collect values, sort, write back."
 *    Count: "Count each value and overwrite node values in order: O(n), but it changes data,
 *            not links."
 *    Lists: "Three dummy heads with tails. One pass appends each node to its colour's list.
 *            Then link zeros' tail to the first non-empty of ones/twos, ones' tail to twos,
 *            and terminate the twos list. O(n), O(1), stable."
 *
 *  EDGE CASES   empty list; a colour missing; all one colour.
 * ============================================================================
 */

import java.util.*;

public class H02_SortLinkedList012 {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode sortArray(ListNode head) {
        List<Integer> v = toList(head);
        Collections.sort(v);
        ListNode p = head;
        for (int x : v) { p.val = x; p = p.next; }
        return head;
    }

    static ListNode sortCount(ListNode head) {
        int[] c = new int[3];
        for (ListNode p = head; p != null; p = p.next) c[p.val]++;
        ListNode p = head;
        for (int v = 0; v < 3; v++) while (c[v]-- > 0) { p.val = v; p = p.next; }
        return head;
    }

    static ListNode sortList(ListNode head) {
        ListNode zeroD = new ListNode(0), oneD = new ListNode(0), twoD = new ListNode(0);
        ListNode zero = zeroD, one = oneD, two = twoD;
        for (ListNode p = head; p != null; p = p.next) {
            if (p.val == 0) zero = zero.next = p;
            else if (p.val == 1) one = one.next = p;
            else two = two.next = p;
        }
        two.next = null;                                    // end of the final list
        one.next = twoD.next;                               // ones -> twos
        zero.next = oneD.next != null ? oneD.next : twoD.next;   // zeros -> ones, or straight to twos
        return zeroD.next;
    }

    public static void main(String[] args) {
        check("GFG example", List.of(0, 1, 1, 2, 2, 2, 2, 2), toList(sortList(build(1, 2, 2, 1, 2, 0, 2, 2))));
        check("no ones", List.of(0, 0, 2, 2), toList(sortList(build(2, 0, 2, 0))));
        check("empty", List.of(), toList(sortList(null)));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, r.nextInt(12), 0, 2);
            List<Integer> want = toList(sortArray(build(a)));
            same("count", want, toList(sortCount(build(a))));
            same("lists " + Arrays.toString(a), want, toList(sortList(build(a))));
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
