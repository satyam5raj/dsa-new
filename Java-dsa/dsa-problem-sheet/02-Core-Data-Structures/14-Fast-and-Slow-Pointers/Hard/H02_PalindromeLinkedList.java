/*
 * ============================================================================
 *  HARD 02 : PALINDROME LINKED LIST                           LeetCode #234
 *  https://leetcode.com/problems/palindrome-linked-list/
 *  Stage 2 · Pattern 14 · Fast and Slow Pointers
 *  Run:  java H02_PalindromeLinkedList.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is the list a palindrome? Follow-up: O(n) time, O(1) space.
 *      1→2→2→1 -> true      1→2 -> false
 *
 *  HOW TO THINK ABOUT IT
 *    We can't walk backwards, so make the second half walk backwards:
 *      1. slow/fast to find the middle,
 *      2. reverse the second half in place,
 *      3. compare the first half with the reversed second half,
 *      4. (good manners) reverse it back.
 *
 *      1 → 2 → 3 → 2 → 1
 *              slow                  second half starts after slow (odd length:
 *      1 → 2 → 3    1 → 2            the middle 3 belongs to neither comparison)
 *      compare 1=1, 2=2 ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: copy values to an array, two pointers -> O(n) space.
 *    2. Stack: push all values, then pop while walking from the head -> O(n) space.
 *    3. Middle + reverse second half + compare + restore -> O(1) space.
 *
 *  APPROACH 1 · BRUTE FORCE — copy to array               Time O(n)  Space O(n)
 *  APPROACH 2 · STACK OF VALUES                           Time O(n)  Space O(n)
 *  APPROACH 3 · MIDDLE + REVERSE HALF (best)              Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The list's own pointers are reused to provide a backwards walk, so no copy
 *    is needed. It combines three patterns: fast/slow, in-place reversal, two pointers.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Array: "Copy the values and check with two pointers: O(n) memory."
 *    Stack: "A stack gives the values in reverse; compare while walking forward."
 *    Best:  "Find the middle with slow/fast, reverse the second half, compare node by node
 *            from both ends, then reverse it back so the input isn't left modified. O(n)
 *            time, O(1) space."
 *
 *  EDGE CASES   one node; two nodes; odd vs even length.
 * ============================================================================
 */

import java.util.*;

public class H02_PalindromeLinkedList {
    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } }
    static ListNode build(int... v) { ListNode d = new ListNode(0), t = d; for (int x : v) t = t.next = new ListNode(x); return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> l = new ArrayList<>(); for (; h != null; h = h.next) l.add(h.val); return l; }
    static boolean isPalindromeArray(ListNode head) {
        List<Integer> v = toList(head);
        for (int L = 0, R = v.size() - 1; L < R; L++, R--) if (!v.get(L).equals(v.get(R))) return false;
        return true;
    }

    static boolean isPalindromeStack(ListNode head) {
        Deque<Integer> st = new ArrayDeque<>();
        for (ListNode p = head; p != null; p = p.next) st.push(p.val);
        for (ListNode p = head; p != null; p = p.next) if (p.val != st.pop()) return false;
        return true;
    }

    static boolean isPalindrome(ListNode head) {
        if (head == null || head.next == null) return true;
        ListNode slow = head, fast = head;
        while (fast.next != null && fast.next.next != null) { slow = slow.next; fast = fast.next.next; }
        ListNode second = reverse(slow.next);           // slow = end of the first half
        boolean ok = true;
        for (ListNode p = head, q = second; q != null; p = p.next, q = q.next)
            if (p.val != q.val) { ok = false; break; }
        slow.next = reverse(second);                    // restore the input
        return ok;
    }
    private static ListNode reverse(ListNode h) {
        ListNode prev = null;
        while (h != null) { ListNode nx = h.next; h.next = prev; prev = h; h = nx; }
        return prev;
    }

    public static void main(String[] args) {
        check("1,2,2,1", true, isPalindrome(build(1, 2, 2, 1)));
        check("1,2", false, isPalindrome(build(1, 2)));
        check("1,2,3,2,1", true, isPalindrome(build(1, 2, 3, 2, 1)));
        ListNode h = build(1, 2, 3, 2, 1);
        isPalindrome(h);
        check("input restored", List.of(1, 2, 3, 2, 1), toList(h));
        Random r = new Random(8);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(8), 0, 2);
            if (t % 3 == 0) for (int i = 0; i < a.length / 2; i++) a[a.length - 1 - i] = a[i];   // force palindromes
            boolean want = isPalindromeArray(build(a));
            same("stack", want, isPalindromeStack(build(a)));
            ListNode x = build(a);
            same("reverse half " + Arrays.toString(a), want, isPalindrome(x));
            same("restored", toList(build(a)), toList(x));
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
