/*
 * ============================================================================
 *  EASY 01 : LINKED LIST CYCLE                                LeetCode #141
 *  https://leetcode.com/problems/linked-list-cycle/
 *  Stage 2 · Pattern 14 · Fast and Slow Pointers
 *  Run:  java E01_LinkedListCycle.java
 * ============================================================================
 *
 *  PROBLEM
 *    Does the list contain a cycle? Follow-up: O(1) memory.
 *      3 → 2 → 0 → -4 → (back to 2)  -> true
 *
 *  HOW TO THINK ABOUT IT
 *    Two runners on a track: if the track is a loop, the faster runner laps the
 *    slower one. If it's a straight road, the faster one simply reaches the end.
 *
 *      step   slow   fast
 *       0      3      3
 *       1      2      0
 *       2      0      2
 *       3     -4     -4     <- meet: cycle
 *
 *    Inside the loop the gap shrinks by exactly 1 each step, so they can't skip
 *    past each other.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: HashSet of visited NODES (not values; values can repeat).
 *    2. Floyd: slow 1 step, fast 2 steps; meet -> cycle, fast null -> no cycle.
 *
 *  APPROACH 1 · BRUTE FORCE — HashSet of nodes            Time O(n)  Space O(n)
 *  APPROACH 2 · FLOYD'S TORTOISE AND HARE (best)          Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The set remembers every node; Floyd remembers nothing — the speed difference
 *    guarantees a meeting within O(n) steps if a loop exists.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:   "Store visited node references; seeing one again means a cycle. O(n) space."
 *    Floyd: "Move slow by one and fast by two. If there's a cycle, fast closes the gap by
 *            one each step and they meet; if fast reaches null, the list ends. O(n) time,
 *            O(1) space."
 *
 *  EDGE CASES   empty; single node without cycle; single node pointing to itself.
 * ============================================================================
 */

import java.util.*;

public class E01_LinkedListCycle {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    /** Build a list; pos = index the tail links back to, or -1 for no cycle. */
    static ListNode buildCycle(int[] vals, int pos) {
        ListNode head = build(vals), tail = head, target = null;
        for (int i = 0; tail != null; i++) { if (i == pos) target = tail; if (tail.next == null) break; tail = tail.next; }
        if (tail != null && pos >= 0) tail.next = target;
        return head;
    }

    static boolean hasCycleSet(ListNode head) {
        Set<ListNode> seen = new HashSet<>();               // ListNode uses identity equals/hashCode
        for (ListNode p = head; p != null; p = p.next) if (!seen.add(p)) return true;
        return false;
    }

    static boolean hasCycle(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) return true;
        }
        return false;
    }

    public static void main(String[] args) {
        check("[3,2,0,-4] pos=1", true, hasCycle(buildCycle(new int[]{3, 2, 0, -4}, 1)));
        check("[1,2] pos=0", true, hasCycle(buildCycle(new int[]{1, 2}, 0)));
        check("[1] no cycle", false, hasCycle(buildCycle(new int[]{1}, -1)));
        check("[1] self loop", true, hasCycle(buildCycle(new int[]{1}, 0)));
        check("empty", false, hasCycle(null));
        Random r = new Random(1);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, r.nextInt(10), 0, 3);
            int pos = a.length == 0 ? -1 : r.nextInt(a.length + 1) - 1;
            ListNode h = buildCycle(a, pos);
            same("random #" + t, hasCycleSet(h), hasCycle(h));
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
