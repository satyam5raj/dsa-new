/*
 * ============================================================================
 *  HARD 01 : DESIGN FRONT MIDDLE BACK QUEUE                   LeetCode #1670
 *  https://leetcode.com/problems/design-front-middle-back-queue/
 *  Stage 2 · Pattern 18 · Queue and Deque
 *  Run:  java H01_FrontMiddleBackQueue.java
 * ============================================================================
 *
 *  PROBLEM
 *    pushFront, pushMiddle, pushBack, popFront, popMiddle, popBack (-1 if empty).
 *    With two middle positions, choose the FRONT-most one.
 *      [1, 2, 3, 4, 5, 6]: pushMiddle goes between 3 and 4; popMiddle removes 3.
 *
 *  HOW TO THINK ABOUT IT
 *    Split the queue into two deques, kept balanced so that
 *        size(left) == size(right)  or  size(left) == size(right) - 1
 *    Then the middle is always at the seam:
 *
 *        left  [1, 2]     right [3, 4, 5]
 *        pushMiddle(x): left.addLast(x)         -> left [1,2,x]  (rebalance)
 *        popMiddle():   sizes equal -> left.pollLast(), else right.pollFirst()
 *
 *    After every operation, rebalance by moving one element across the seam.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: ArrayList; middle index = size/2 (push) or (size-1)/2 (pop) -> O(n).
 *    2. Two deques + a rebalance invariant -> O(1) everything.
 *
 *  APPROACH 1 · BRUTE FORCE — ArrayList with index math   push/pop front & middle O(n)
 *  APPROACH 2 · TWO BALANCED DEQUES (best)                all O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The middle is always one of the four deque ends, and a rebalance moves at most
 *    one element, so nothing ever shifts.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List:   "Insert at index size/2 and remove at (size−1)/2 — correct, but O(n)."
 *    Deques: "Two deques where the right one has the same size or one more. Front ops use
 *             the left deque, back ops the right one, and the middle is the seam: push to the
 *             end of the left, pop from the end of the left when sizes are equal, otherwise
 *             from the start of the right. After each op I move one element if the sizes
 *             drift. All O(1)."
 *
 *  EDGE CASES   pops on empty -> -1; size 1; even vs odd sizes for the middle.
 * ============================================================================
 */

import java.util.*;

public class H01_FrontMiddleBackQueue {

    interface FMB { void pushFront(int v); void pushMiddle(int v); void pushBack(int v); int popFront(); int popMiddle(); int popBack(); }

    static class QueueList implements FMB {
        final List<Integer> a = new ArrayList<>();
        public void pushFront(int v) { a.add(0, v); }
        public void pushMiddle(int v) { a.add(a.size() / 2, v); }
        public void pushBack(int v) { a.add(v); }
        public int popFront() { return a.isEmpty() ? -1 : a.remove(0); }
        public int popMiddle() { return a.isEmpty() ? -1 : a.remove((a.size() - 1) / 2); }
        public int popBack() { return a.isEmpty() ? -1 : a.remove(a.size() - 1); }
    }

    static class FrontMiddleBackQueue implements FMB {
        final Deque<Integer> left = new ArrayDeque<>(), right = new ArrayDeque<>();
        private void balance() {                      // keep right.size() == left.size() or left.size() + 1
            if (left.size() > right.size()) right.offerFirst(left.pollLast());
            else if (right.size() > left.size() + 1) left.offerLast(right.pollFirst());
        }
        public void pushFront(int v) { left.offerFirst(v); balance(); }
        public void pushMiddle(int v) { left.offerLast(v); balance(); }
        public void pushBack(int v) { right.offerLast(v); balance(); }
        public int popFront() {
            if (right.isEmpty()) return -1;
            int v = left.isEmpty() ? right.pollFirst() : left.pollFirst();
            balance();
            return v;
        }
        public int popMiddle() {
            if (right.isEmpty()) return -1;
            int v = left.size() == right.size() ? left.pollLast() : right.pollFirst();   // front-most middle
            balance();
            return v;
        }
        public int popBack() {
            if (right.isEmpty()) return -1;
            int v = right.pollLast();
            balance();
            return v;
        }
    }

    public static void main(String[] args) {
        FrontMiddleBackQueue q = new FrontMiddleBackQueue();
        q.pushFront(1); q.pushBack(2); q.pushMiddle(3); q.pushMiddle(4);
        List<Integer> got = List.of(q.popFront(), q.popMiddle(), q.popMiddle(), q.popBack(), q.popFront());
        check("LeetCode example", List.of(1, 3, 4, 2, -1), got);
        Random r = new Random(8);
        for (int run = 0; run < 300; run++) {
            FMB a = new QueueList(), b = new FrontMiddleBackQueue();
            for (int op = 0; op < 40; op++) {
                int v = r.nextInt(100);
                switch (r.nextInt(6)) {
                    case 0 -> { a.pushFront(v); b.pushFront(v); }
                    case 1 -> { a.pushMiddle(v); b.pushMiddle(v); }
                    case 2 -> { a.pushBack(v); b.pushBack(v); }
                    case 3 -> same("popFront", a.popFront(), b.popFront());
                    case 4 -> same("popMiddle", a.popMiddle(), b.popMiddle());
                    default -> same("popBack", a.popBack(), b.popBack());
                }
            }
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
