/*
 * ============================================================================
 *  EASY 02 : MIDDLE OF THE LINKED LIST                        LeetCode #876
 *  https://leetcode.com/problems/middle-of-the-linked-list/
 *  Stage 2 · Pattern 14 · Fast and Slow Pointers
 *  Run:  java E02_MiddleOfLinkedList.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the middle node; with two middles return the SECOND one.
 *      1→2→3→4→5 -> 3        1→2→3→4→5→6 -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Fast moves twice as fast, so when fast finishes, slow has covered half:
 *
 *      1  2  3  4  5  6  null
 *      s  f                         start
 *         s     f                   step 1
 *            s        f             step 2
 *               s           f=null  step 3 -> slow at 4 (second middle)
 *
 *    (Want the FIRST middle instead? Start fast at head.next.)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: put nodes in an array, return arr[n/2] -> O(n) space.
 *    2. Two passes: count n, walk n/2 -> O(1) space.
 *    3. One pass: slow/fast.
 *
 *  APPROACH 1 · BRUTE FORCE — array of nodes              Time O(n)  Space O(n)
 *  APPROACH 2 · COUNT, THEN WALK n/2                      Time O(n)  Space O(1), two passes
 *  APPROACH 3 · SLOW / FAST (best)                        Time O(n)  Space O(1), one pass
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The 2:1 speed ratio finds "half the length" without knowing the length.
 *    It's the building block for palindrome checks, reorder list and merge sort.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Array: "Store nodes in a list and return index n/2."
 *    Count: "Count the length, then walk n/2 steps."
 *    Two:   "Slow moves one, fast moves two; when fast can't move two more, slow is at
 *            the (second) middle. One pass, O(1) space."
 *
 *  EDGE CASES   one node; two nodes (returns the second).
 * ============================================================================
 */

import java.util.*;

public class E02_MiddleOfLinkedList {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode middleArray(ListNode head) {
        List<ListNode> nodes = new ArrayList<>();
        for (ListNode p = head; p != null; p = p.next) nodes.add(p);
        return nodes.get(nodes.size() / 2);
    }

    static ListNode middleCount(ListNode head) {
        int n = 0;
        for (ListNode p = head; p != null; p = p.next) n++;
        ListNode p = head;
        for (int i = 0; i < n / 2; i++) p = p.next;
        return p;
    }

    static ListNode middleNode(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; }
        return slow;
    }

    public static void main(String[] args) {
        check("1..5", List.of(3, 4, 5), toList(middleNode(build(1, 2, 3, 4, 5))));
        check("1..6", List.of(4, 5, 6), toList(middleNode(build(1, 2, 3, 4, 5, 6))));
        check("single", List.of(1), toList(middleNode(build(1))));
        Random r = new Random(2);
        for (int t = 0; t < 300; t++) {
            ListNode h = build(randArray(r, 1 + r.nextInt(12), 0, 9));
            ListNode want = middleArray(h);
            same("count", true, middleCount(h) == want);
            same("slow/fast", true, middleNode(h) == want);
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
