/*
 * ============================================================================
 *  EASY 02 : MERGE TWO SORTED LISTS  (k = 2)                  LeetCode #21
 *  https://leetcode.com/problems/merge-two-sorted-lists/
 *  Stage 3 · Pattern 31 · K-way Merge
 *  Run:  java E02_MergeTwoSortedLists.java
 *  Full write-up: 02-Core-Data-Structures/13-Linked-List/Easy/E01_MergeTwoSortedLists.java
 * ============================================================================
 *
 *  K-WAY VIEW
 *    The k-way merge loop is "take the smallest head, advance that source". With two
 *    sources the smallest head is found with one comparison, no heap needed. This
 *    function is also the "combine" step of the divide-and-conquer k-way merge.
 *
 *  APPROACH 1 · BRUTE FORCE — collect + sort              Time O(N log N)
 *  APPROACH 2 · TWO-HEAD MERGE (best)                     Time O(N)  Space O(1)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Compare the two heads, attach the smaller to the result, advance it; attach the rest at
 *     the end. k-way merge with k = 2."
 * ============================================================================
 */

import java.util.*;

public class E02_MergeTwoSortedLists {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static ListNode mergeBrute(ListNode a, ListNode b) {
        List<Integer> v = toList(a); v.addAll(toList(b)); Collections.sort(v);
        return build(v.stream().mapToInt(Integer::intValue).toArray());
    }

    static ListNode mergeTwoLists(ListNode a, ListNode b) {
        ListNode d = new ListNode(0), t = d;
        while (a != null && b != null) {
            if (a.val <= b.val) { t.next = a; a = a.next; } else { t.next = b; b = b.next; }
            t = t.next;
        }
        t.next = a != null ? a : b;
        return d.next;
    }

    public static void main(String[] args) {
        check("example", List.of(1, 1, 2, 3, 4, 4), toList(mergeTwoLists(build(1, 2, 4), build(1, 3, 4))));
        Random r = new Random(2);
        for (int t = 0; t < 300; t++) {
            int[] x = randArray(r, r.nextInt(6), 0, 9), y = randArray(r, r.nextInt(6), 0, 9);
            Arrays.sort(x); Arrays.sort(y);
            same("merge", toList(mergeBrute(build(x), build(y))), toList(mergeTwoLists(build(x), build(y))));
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
