/*
 * ============================================================================
 *  MIXED 09 : MERGE NODES IN BETWEEN ZEROS                    LeetCode #2181
 *  https://leetcode.com/problems/merge-nodes-in-between-zeros/
 *  Stage 2 · Mixed Test   ->  PATTERN: Linked List traversal (dummy head)
 *  Run:  java X09_MergeNodesBetweenZeros.java
 * ============================================================================
 *
 *  PROBLEM
 *    The list starts and ends with 0, with no two consecutive 0s. Replace every
 *    run of nodes between zeros by one node holding their sum; remove the zeros.
 *      0→3→1→0→4→5→2→0 -> 4→11
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Single forward pass, accumulating, emitting at a delimiter: plain list
 *    traversal with a dummy head (or reuse the zero nodes in place).
 *
 *  HOW TO THINK ABOUT IT
 *      0 | 3 1 | 0 | 4 5 2 | 0
 *          sum 4      sum 11       -> new list 4 → 11
 *
 *  APPROACH 1 · BRUTE FORCE — collect sums in an array, rebuild   Time O(n)  Space O(n)
 *  APPROACH 2 · ONE PASS, BUILD WITH A DUMMY HEAD                 Time O(n)  Space O(k) new nodes
 *  APPROACH 3 · IN PLACE — write each sum into the zero before it Time O(n)  Space O(1) (best)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Array: "Gather segment sums in a list, then build a list from it."
 *    Dummy: "Walk once, summing; at each zero (after the first) append a node with the sum."
 *    Reuse: "Use each zero node as the holder for the following segment's sum and link the
 *            holders together, so no new nodes are allocated."
 *
 *  EDGE CASES   one segment; segments of a single node.
 * ============================================================================
 */

import java.util.*;

public class X09_MergeNodesBetweenZeros {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode mergeArray(ListNode head) {
        List<Integer> sums = new ArrayList<>();
        int s = 0;
        for (ListNode p = head.next; p != null; p = p.next) { if (p.val == 0) { sums.add(s); s = 0; } else s += p.val; }
        return build(sums.stream().mapToInt(Integer::intValue).toArray());
    }

    static ListNode mergeNodesDummy(ListNode head) {
        ListNode dummy = new ListNode(0), tail = dummy;
        int sum = 0;
        for (ListNode p = head.next; p != null; p = p.next) {
            if (p.val == 0) { tail = tail.next = new ListNode(sum); sum = 0; }
            else sum += p.val;
        }
        return dummy.next;
    }

    static ListNode mergeNodes(ListNode head) {
        ListNode holder = head;                          // a zero node that will hold the next sum
        for (ListNode p = head.next; p != null; p = p.next) {
            if (p.val != 0) { holder.val += p.val; continue; }
            if (p.next == null) { holder.next = null; break; }   // final zero: end of the new list
            holder.next = p;                             // next zero becomes the next holder
            holder = p;
        }
        return head;
    }

    public static void main(String[] args) {
        check("0,3,1,0,4,5,2,0", List.of(4, 11), toList(mergeNodes(build(0, 3, 1, 0, 4, 5, 2, 0))));
        check("0,1,0,3,0,2,2,0", List.of(1, 3, 4), toList(mergeNodes(build(0, 1, 0, 3, 0, 2, 2, 0))));
        Random r = new Random(9);
        for (int t = 0; t < 400; t++) {
            List<Integer> v = new ArrayList<>(List.of(0));
            for (int seg = 1 + r.nextInt(4); seg > 0; seg--) { for (int k = 1 + r.nextInt(3); k > 0; k--) v.add(1 + r.nextInt(9)); v.add(0); }
            int[] a = v.stream().mapToInt(Integer::intValue).toArray();
            List<Integer> want = toList(mergeArray(build(a)));
            same("dummy", want, toList(mergeNodesDummy(build(a))));
            same("in place " + v, want, toList(mergeNodes(build(a))));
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
