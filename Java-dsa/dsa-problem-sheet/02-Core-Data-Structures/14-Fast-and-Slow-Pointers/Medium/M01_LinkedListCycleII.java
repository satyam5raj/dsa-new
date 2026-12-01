/*
 * ============================================================================
 *  MEDIUM 01 : LINKED LIST CYCLE II                           LeetCode #142
 *  https://leetcode.com/problems/linked-list-cycle-ii/
 *  Stage 2 · Pattern 14 · Fast and Slow Pointers
 *  Run:  java M01_LinkedListCycleII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the node where the cycle begins, or null. O(1) memory, don't modify.
 *      3 → 2 → 0 → -4 → (2)   -> node with value 2
 *
 *  HOW TO THINK ABOUT IT
 *    Phase 1: Floyd finds a meeting point inside the cycle.
 *    Phase 2: put one pointer back at head; move both ONE step at a time; they
 *    meet at the entrance.
 *
 *      head ──a──► entrance ──b──► meet
 *                     ▲              │
 *                     └──── c - b ───┘        c = cycle length
 *
 *    slow walked a + b; fast walked 2(a + b) = a + b + k·c
 *      => a + b = k·c  => a = k·c - b = (c - b) + (k-1)·c
 *    So walking a steps from the meeting point = going (c - b) to the entrance
 *    plus whole laps. Walking a steps from the head also reaches the entrance.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: HashSet; the FIRST node seen twice is the entrance.
 *    2. Floyd phase 1 + phase 2. Be ready to explain the math above.
 *
 *  APPROACH 1 · BRUTE FORCE — HashSet, first repeat       Time O(n)  Space O(n)
 *  APPROACH 2 · FLOYD + RESET TO HEAD (best)              Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The distances in the cycle line up so that the entrance is reachable from
 *    the head and the meeting point in the same number of steps: no memory needed.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:   "Walk and store nodes; the first node I see again is where the cycle starts."
 *    Floyd: "Find a meeting point with slow and fast. Fast has walked twice as far, which
 *            means the head-to-entrance distance equals the meeting-point-to-entrance
 *            distance modulo the cycle length. So I move one pointer to head and step
 *            both by one; they meet at the entrance."
 *
 *  EDGE CASES   no cycle; cycle starts at head; self-loop.
 * ============================================================================
 */

import java.util.*;

public class M01_LinkedListCycleII {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode buildCycle(int[] vals, int pos) {
        ListNode head = build(vals), tail = head, target = null;
        for (int i = 0; tail != null; i++) { if (i == pos) target = tail; if (tail.next == null) break; tail = tail.next; }
        if (tail != null && pos >= 0) tail.next = target;
        return head;
    }
    static ListNode nodeAt(ListNode head, int i) { while (i-- > 0) head = head.next; return head; }

    static ListNode detectCycleSet(ListNode head) {
        Set<ListNode> seen = new HashSet<>();
        for (ListNode p = head; p != null; p = p.next) if (!seen.add(p)) return p;
        return null;
    }

    static ListNode detectCycle(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {                       // phase 2
                slow = head;
                while (slow != fast) { slow = slow.next; fast = fast.next; }
                return slow;
            }
        }
        return null;
    }

    public static void main(String[] args) {
        ListNode a = buildCycle(new int[]{3, 2, 0, -4}, 1);
        check("[3,2,0,-4] pos=1", true, detectCycle(a) == nodeAt(a, 1));
        ListNode b = buildCycle(new int[]{1, 2}, 0);
        check("[1,2] pos=0", true, detectCycle(b) == b);
        check("no cycle", null, detectCycle(buildCycle(new int[]{1}, -1)));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            int[] v = randArray(r, 1 + r.nextInt(12), 0, 3);
            int pos = r.nextInt(v.length + 1) - 1;
            ListNode h = buildCycle(v, pos);
            same("random #" + t, true, detectCycleSet(h) == detectCycle(h));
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
