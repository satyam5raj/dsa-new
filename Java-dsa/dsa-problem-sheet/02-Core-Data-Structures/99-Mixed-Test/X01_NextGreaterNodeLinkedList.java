/*
 * ============================================================================
 *  MIXED 01 : NEXT GREATER NODE IN LINKED LIST                LeetCode #1019
 *  https://leetcode.com/problems/next-greater-node-in-linked-list/
 *  Stage 2 · Mixed Test   ->  PATTERN: Monotonic Stack (on a linked list)
 *  Run:  java X01_NextGreaterNodeLinkedList.java
 * ============================================================================
 *
 *  PROBLEM
 *    For each node, the value of the first later node with a strictly larger value
 *    (0 if none). Return as an array.
 *      2→1→5 -> [5,5,0]      2→7→4→3→5 -> [7,0,5,5,0]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "First later element that is greater" = next greater element. The list form only
 *    means we can't index backwards: copy values into an array as we go, or keep
 *    (index, value) on the stack.
 *
 *  HOW TO THINK ABOUT IT
 *      values 2 7 4 3 5
 *      2 push | 7 pops 2 (ans 7) | 4 push | 3 push | 5 pops 3, 4 (ans 5) | leftovers 0
 *
 *  APPROACH 1 · BRUTE FORCE — scan ahead from each node    Time O(n^2)  Space O(n) output
 *  APPROACH 2 · MONOTONIC STACK OF INDEXES (best)          Time O(n)    Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "From every node walk forward to the first bigger value: O(n^2)."
 *    Stack: "Walk the list once, storing values in a list. Keep a stack of indexes still
 *            waiting for a bigger value; a bigger value pops them and becomes their answer.
 *            O(n)."
 *
 *  EDGE CASES   strictly decreasing (all 0); equal values are not "greater".
 * ============================================================================
 */

import java.util.*;

public class X01_NextGreaterNodeLinkedList {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static int[] nextLargerBrute(ListNode head) {
        List<Integer> v = toList(head);
        int[] out = new int[v.size()];
        for (int i = 0; i < v.size(); i++)
            for (int j = i + 1; j < v.size(); j++) if (v.get(j) > v.get(i)) { out[i] = v.get(j); break; }
        return out;
    }

    static int[] nextLargerNodes(ListNode head) {
        List<Integer> vals = new ArrayList<>();
        List<Integer> ans = new ArrayList<>();
        Deque<Integer> st = new ArrayDeque<>();                 // indexes waiting for a bigger value
        for (ListNode p = head; p != null; p = p.next) {
            int i = vals.size();
            vals.add(p.val);
            ans.add(0);
            while (!st.isEmpty() && vals.get(st.peek()) < p.val) ans.set(st.pop(), p.val);
            st.push(i);
        }
        return ans.stream().mapToInt(Integer::intValue).toArray();
    }

    public static void main(String[] args) {
        check("2,1,5", new int[]{5, 5, 0}, nextLargerNodes(build(2, 1, 5)));
        check("2,7,4,3,5", new int[]{7, 0, 5, 5, 0}, nextLargerNodes(build(2, 7, 4, 3, 5)));
        Random r = new Random(1);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 6);
            same(Arrays.toString(a), nextLargerBrute(build(a)), nextLargerNodes(build(a)));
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
