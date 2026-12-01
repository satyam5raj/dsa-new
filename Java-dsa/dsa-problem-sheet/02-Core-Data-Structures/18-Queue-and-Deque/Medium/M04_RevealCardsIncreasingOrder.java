/*
 * ============================================================================
 *  MEDIUM 04 : REVEAL CARDS IN INCREASING ORDER               LeetCode #950
 *  https://leetcode.com/problems/reveal-cards-in-increasing-order/
 *  Stage 2 · Pattern 18 · Queue and Deque
 *  Run:  java M04_RevealCardsIncreasingOrder.java
 * ============================================================================
 *
 *  PROBLEM
 *    Repeat: reveal the top card, then move the next top card to the bottom.
 *    Order the deck so the cards are revealed in increasing order (values distinct).
 *      [17,13,11,2,3,5,7] -> [2,13,3,11,5,17,7]
 *
 *  HOW TO THINK ABOUT IT
 *    Simulate the process on POSITIONS, not values. A queue of indexes 0..n-1
 *    tells us which position gets revealed 1st, 2nd, 3rd...; put the k-th smallest
 *    card in the k-th revealed position:
 *
 *      queue [0,1,2,3,4,5,6]
 *      reveal 0 (gets 2), move 1 to bottom   [2,3,4,5,6,1]
 *      reveal 2 (gets 3), move 3 to bottom   [4,5,6,1,3]
 *      reveal 4 (gets 5) ...
 *
 *    Or run the process BACKWARDS with a deque: from the largest card down, move
 *    the bottom card to the top, then put the new card on top.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try every permutation and simulate -> O(n! · n) (tiny n only).
 *    2. Sort + simulate with a queue of indexes -> O(n log n).
 *    3. Reverse simulation with a deque -> O(n log n) (same cost, neat to mention).
 *
 *  APPROACH 1 · BRUTE FORCE — all permutations             Time O(n! · n)
 *  APPROACH 2 · SORT + INDEX-QUEUE SIMULATION (best)       Time O(n log n)  Space O(n)
 *  APPROACH 3 · REVERSE SIMULATION WITH A DEQUE            Time O(n log n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The reveal order of POSITIONS doesn't depend on the card values, so we compute
 *    it once instead of searching over arrangements.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Try orders until one reveals increasingly: factorial."
 *    Queue:  "I simulate the procedure on a queue of positions to learn which position is
 *             revealed k-th, and place the k-th smallest card there. O(n log n) for sorting."
 *    Reverse:"Undo the steps from the end: for each card from largest to smallest, move the
 *             bottom card to the top, then put this card on top."
 *
 *  EDGE CASES   one card; two cards.
 * ============================================================================
 */

import java.util.*;

public class M04_RevealCardsIncreasingOrder {

    static List<Integer> reveal(int[] deck) {
        Deque<Integer> q = new ArrayDeque<>();
        for (int x : deck) q.offer(x);
        List<Integer> out = new ArrayList<>();
        while (!q.isEmpty()) { out.add(q.poll()); if (!q.isEmpty()) q.offer(q.poll()); }
        return out;
    }

    static int[] deckBrute(int[] deck) {
        int[][] found = new int[1][];
        permute(deck.clone(), 0, found);
        return found[0];
    }
    private static void permute(int[] a, int i, int[][] found) {
        if (found[0] != null) return;
        if (i == a.length) {
            List<Integer> r = reveal(a);
            for (int k = 1; k < r.size(); k++) if (r.get(k) < r.get(k - 1)) return;
            found[0] = a.clone();
            return;
        }
        for (int j = i; j < a.length; j++) {
            int t = a[i]; a[i] = a[j]; a[j] = t;
            permute(a, i + 1, found);
            t = a[i]; a[i] = a[j]; a[j] = t;
        }
    }

    static int[] deckRevealedIncreasing(int[] deck) {
        int n = deck.length;
        int[] sorted = deck.clone(), out = new int[n];
        Arrays.sort(sorted);
        Deque<Integer> pos = new ArrayDeque<>();
        for (int i = 0; i < n; i++) pos.offer(i);
        for (int card : sorted) {
            out[pos.poll()] = card;                       // this position is revealed next
            if (!pos.isEmpty()) pos.offer(pos.poll());    // next position goes to the bottom
        }
        return out;
    }

    static int[] deckReverse(int[] deck) {
        int[] sorted = deck.clone();
        Arrays.sort(sorted);
        Deque<Integer> d = new ArrayDeque<>();            // front = top of the deck
        for (int i = sorted.length - 1; i >= 0; i--) {
            if (!d.isEmpty()) d.offerFirst(d.pollLast()); // undo "move top to bottom"
            d.offerFirst(sorted[i]);                      // undo "reveal"
        }
        return d.stream().mapToInt(Integer::intValue).toArray();
    }

    public static void main(String[] args) {
        check("LeetCode example", new int[]{2, 13, 3, 11, 5, 17, 7}, deckRevealedIncreasing(new int[]{17, 13, 11, 2, 3, 5, 7}));
        check("[1,1000]", new int[]{1, 1000}, deckRevealedIncreasing(new int[]{1000, 1}));
        Random r = new Random(7);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(7);
            List<Integer> vals = new ArrayList<>();
            for (int v = 1; v <= 20; v++) vals.add(v);
            Collections.shuffle(vals, r);
            int[] deck = vals.subList(0, n).stream().mapToInt(Integer::intValue).toArray();
            int[] want = deckBrute(deck);                 // the answer is unique
            same("queue " + Arrays.toString(deck), want, deckRevealedIncreasing(deck));
            same("reverse " + Arrays.toString(deck), want, deckReverse(deck));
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
