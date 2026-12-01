/*
 * ============================================================================
 *  EASY 01 : LINKED LIST RANDOM NODE                          LeetCode #382
 *  https://leetcode.com/problems/linked-list-random-node/
 *  Stage 10 · Pattern 123 · Reservoir Sampling
 *  Run:  java E01_LinkedListRandomNode.java
 * ============================================================================
 *
 *  PROBLEM
 *    getRandom() returns a uniformly random node value. Follow-up: the list is huge / length unknown — use
 *    O(1) extra space.
 *      head [1,2,3]: each of 1, 2, 3 returned with probability 1/3
 *
 *  HOW TO THINK ABOUT IT
 *    Copying to an array makes it trivial but costs O(n) memory. Reservoir sampling: walk the list; the i-th
 *    node (1-based) replaces the current pick with probability 1/i.
 *    P(node i survives) = (1/i) · Π_{j=i+1..n} (1 − 1/j) = (1/i) · (i/n) = 1/n.
 *
 *  APPROACH 1 · COPY VALUES TO AN ARRAY, RANDOM INDEX    Time O(1) per pick, Space O(n)
 *  APPROACH 2 · RESERVOIR SAMPLING (follow-up)           Time O(n) per pick, Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Keep the i-th element with probability 1/i. It then has to survive every later replacement, and the
 *     survival probabilities telescope to i/n, so its final probability is exactly 1/n."
 *
 *  EDGE CASES   single node -> always it.
 * ============================================================================
 */

import java.util.*;

public class E01_LinkedListRandomNode {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }

    static final class ArrayCopy { final int[] vals; final Random rnd; ArrayCopy(ListNode h, Random r) { vals = toList(h).stream().mapToInt(Integer::intValue).toArray(); rnd = r; } int getRandom() { return vals[rnd.nextInt(vals.length)]; } }

    static final class Solution {
        final ListNode head; final Random rnd;
        Solution(ListNode head, Random rnd) { this.head = head; this.rnd = rnd; }
        int getRandom() {
            int chosen = head.val, i = 1;
            for (ListNode cur = head.next; cur != null; cur = cur.next) if (rnd.nextInt(++i) == 0) chosen = cur.val;
            return chosen;
        }
    }

    static boolean uniform(int[] counts, double expected) { for (int c : counts) if (Math.abs(c - expected) > 5 * Math.sqrt(expected)) return false; return true; }

    public static void main(String[] args) {
        ListNode head = build(1, 2, 3, 4, 5);
        Solution s = new Solution(head, new Random(659)); ArrayCopy a = new ArrayCopy(head, new Random(660));
        int T = 50000; int[] cs = new int[6], ca = new int[6];
        for (int t = 0; t < T; t++) { cs[s.getRandom()]++; ca[a.getRandom()]++; }
        check("reservoir is uniform", true, uniform(Arrays.copyOfRange(cs, 1, 6), T / 5.0));
        check("array copy is uniform", true, uniform(Arrays.copyOfRange(ca, 1, 6), T / 5.0));
        check("single node", 7, new Solution(build(7), new Random(1)).getRandom());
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
