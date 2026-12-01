/*
 * ============================================================================
 *  EASY 01 : LINKED LIST CYCLE  (revisited as graph cycle detection)   LeetCode #141
 *  https://leetcode.com/problems/linked-list-cycle/
 *  Stage 7 · Pattern 68 · Cycle Detection
 *  Run:  java E01_LinkedListCycle.java
 *  Full write-up (set vs Floyd): 02-Core-Data-Structures/14-Fast-and-Slow-Pointers/Easy/E01_LinkedListCycle.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    A linked list is a FUNCTIONAL graph: every node has at most one outgoing edge (next).
 *    Cycle detection in functional graphs:
 *      - "visited set" = graph DFS with a seen set,
 *      - Floyd's tortoise and hare = O(1)-memory special case,
 *      - for graphs where EVERY node has one out-edge (arrays like edges[i]), walk with
 *        timestamps (see H01 Longest Cycle) — the same idea scaled up.
 *
 *  APPROACH 1 · VISITED SET (graph DFS)                  Time O(n)  Space O(n)
 *  APPROACH 2 · FLOYD (functional graph only)            Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Following next pointers is walking a graph where each node has one outgoing edge. Revisiting
 *     a node means a cycle; Floyd detects that with two pointers instead of a set."
 * ============================================================================
 */

import java.util.*;

public class E01_LinkedListCycle {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }

    static boolean viaSet(ListNode head) { Set<ListNode> seen = new HashSet<>(); for (ListNode p = head; p != null; p = p.next) if (!seen.add(p)) return true; return false; }

    static boolean hasCycle(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; if (slow == fast) return true; }
        return false;
    }

    static ListNode withCycle(int[] vals, int pos) {
        ListNode head = build(vals); if (pos < 0 || head == null) return head;
        ListNode tail = head, target = null; int i = 0;
        for (ListNode p = head; p != null; p = p.next, i++) { if (i == pos) target = p; tail = p; }
        tail.next = target; return head;
    }

    public static void main(String[] args) {
        check("example 1", true, hasCycle(withCycle(new int[]{3, 2, 0, -4}, 1)));
        check("example 2", true, hasCycle(withCycle(new int[]{1, 2}, 0)));
        check("example 3", false, hasCycle(withCycle(new int[]{1}, -1)));
        Random r = new Random(269);
        for (int t = 0; t < 300; t++) {
            int n = r.nextInt(15); int[] v = randArray(r, n, 0, 9);
            ListNode h = withCycle(v, n == 0 ? -1 : r.nextInt(n + 1) - 1);
            same("random", viaSet(h), hasCycle(h));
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
