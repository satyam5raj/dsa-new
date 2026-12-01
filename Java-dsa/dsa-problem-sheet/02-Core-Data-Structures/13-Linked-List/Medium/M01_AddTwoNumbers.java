/*
 * ============================================================================
 *  MEDIUM 01 : ADD TWO NUMBERS                                LeetCode #2
 *  https://leetcode.com/problems/add-two-numbers/
 *  Stage 2 · Pattern 13 · Linked List
 *  Run:  java M01_AddTwoNumbers.java
 * ============================================================================
 *
 *  PROBLEM
 *    Two non-negative numbers stored as lists of digits in REVERSE order (ones
 *    digit first). Return their sum in the same format. Lists can be 100 long.
 *      (2→4→3) + (5→6→4) = 7→0→8     because 342 + 465 = 807
 *
 *  HOW TO THINK ABOUT IT
 *    Reverse order is a gift: it's exactly how you add on paper, from the ones
 *    digit, carrying left.
 *
 *         2 → 4 → 3
 *       + 5 → 6 → 4
 *       ───────────
 *         7   10  7+1?     digit = sum % 10, carry = sum / 10
 *         7 → 0 → 8
 *
 *    Keep going while EITHER list has digits OR carry is non-zero.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: convert to numbers, add, convert back. Breaks with long (100 digits)
 *       -> needs BigInteger; says nothing about your list skills.
 *    2. Digit-by-digit with carry and a dummy head -> O(max(m,n)).
 *    Follow-up LC 445 (digits most-significant first): use stacks or reverse.
 *
 *  APPROACH 1 · BRUTE FORCE — BigInteger round trip       Time O(m+n)      Space O(m+n)
 *  APPROACH 2 · DIGIT-BY-DIGIT WITH CARRY (best)          Time O(max(m,n)) Space O(1) extra
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    No overflow limit and no conversions; it streams through both lists once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Convert both lists to BigIntegers, add, and write the digits back. Works but
 *            sidesteps the point of the question."
 *    Carry: "Walk both lists together, adding digits plus carry. Append sum % 10 to the
 *            result through a dummy head and keep sum / 10 as the carry. Continue while
 *            either list or the carry remains, so 5 + 5 produces 0 → 1."
 *
 *  EDGE CASES   different lengths; final carry (9→9 + 1 -> 0→0→1); zero.
 * ============================================================================
 */

import java.math.BigInteger;
import java.util.*;

public class M01_AddTwoNumbers {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }

    static ListNode addBrute(ListNode a, ListNode b) {
        BigInteger x = toBig(a).add(toBig(b));
        String s = new StringBuilder(x.toString()).reverse().toString();
        return build(s.chars().map(c -> c - '0').toArray());
    }
    static BigInteger toBig(ListNode h) {
        StringBuilder sb = new StringBuilder();
        for (; h != null; h = h.next) sb.append(h.val);
        return new BigInteger(sb.reverse().toString());
    }

    static ListNode addTwoNumbers(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), tail = dummy;
        int carry = 0;
        while (a != null || b != null || carry != 0) {
            int sum = carry;
            if (a != null) { sum += a.val; a = a.next; }
            if (b != null) { sum += b.val; b = b.next; }
            tail = tail.next = new ListNode(sum % 10);
            carry = sum / 10;
        }
        return dummy.next;
    }

    public static void main(String[] args) {
        check("342 + 465", List.of(7, 0, 8), toList(addTwoNumbers(build(2, 4, 3), build(5, 6, 4))));
        check("0 + 0", List.of(0), toList(addTwoNumbers(build(0), build(0))));
        check("9999999 + 9999", List.of(8, 9, 9, 9, 0, 0, 0, 1), toList(addTwoNumbers(build(9, 9, 9, 9, 9, 9, 9), build(9, 9, 9, 9))));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            int[] x = randArray(r, 1 + r.nextInt(30), 0, 9), y = randArray(r, 1 + r.nextInt(30), 0, 9);
            if (x[x.length - 1] == 0) x[x.length - 1] = 1;           // no leading zeros
            if (y[y.length - 1] == 0) y[y.length - 1] = 1;
            same("random #" + t, toList(addBrute(build(x), build(y))), toList(addTwoNumbers(build(x), build(y))));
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
