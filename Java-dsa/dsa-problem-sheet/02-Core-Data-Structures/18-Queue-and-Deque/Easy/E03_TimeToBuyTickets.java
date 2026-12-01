/*
 * ============================================================================
 *  EASY 03 : TIME NEEDED TO BUY TICKETS                       LeetCode #2073
 *  https://leetcode.com/problems/time-needed-to-buy-tickets/
 *  Stage 2 · Pattern 18 · Queue and Deque
 *  Run:  java E03_TimeToBuyTickets.java
 * ============================================================================
 *
 *  PROBLEM
 *    tickets[i] = tickets person i wants. Each second the front person buys ONE
 *    ticket and goes to the back (or leaves when done). How many seconds until
 *    person k finishes?
 *      [2,3,2], k=2 -> 6        [5,1,1,1], k=0 -> 8
 *
 *  HOW TO THINK ABOUT IT
 *    Simulate with a queue... or count directly. Person k needs t = tickets[k]
 *    rounds. Before k finishes:
 *      - a person in FRONT of k (i <= k) buys min(tickets[i], t) tickets,
 *      - a person BEHIND k (i > k) buys min(tickets[i], t - 1) (k leaves first in the last round).
 *
 *      [2, 3, 2], k=2, t=2:  i=0 -> 2, i=1 -> 2, i=2 -> 2  = 6
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: queue of indexes; each second poll, decrement, re-offer if needed;
 *       stop when k reaches 0 -> O(Σ tickets).
 *    2. One pass formula -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — queue simulation            Time O(Σ tickets)  Space O(n)
 *  APPROACH 2 · ONE-PASS COUNT (best)                     Time O(n)          Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    We only need how many tickets each person buys before k's last purchase,
 *    which is a min() per person, not a second-by-second replay.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Simulate:"Queue of indexes; each second the front buys one ticket and goes back if it
 *              still needs more; stop when person k's count hits 0."
 *    Formula: "Person k needs t rounds. Everyone up to k buys min(their tickets, t); everyone
 *              after k buys min(their tickets, t−1), because k finishes during round t
 *              before them. Sum those. O(n)."
 *
 *  EDGE CASES   k = 0; k = last; tickets[k] = 1.
 * ============================================================================
 */

import java.util.*;

public class E03_TimeToBuyTickets {

    static int timeSimulate(int[] tickets, int k) {
        int[] t = tickets.clone();
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < t.length; i++) q.offer(i);
        int time = 0;
        while (true) {
            int i = q.poll();
            t[i]--; time++;
            if (i == k && t[i] == 0) return time;
            if (t[i] > 0) q.offer(i);
        }
    }

    static int timeRequiredToBuy(int[] tickets, int k) {
        int t = tickets[k], time = 0;
        for (int i = 0; i < tickets.length; i++) time += Math.min(tickets[i], i <= k ? t : t - 1);
        return time;
    }

    public static void main(String[] args) {
        check("[2,3,2] k=2", 6, timeRequiredToBuy(new int[]{2, 3, 2}, 2));
        check("[5,1,1,1] k=0", 8, timeRequiredToBuy(new int[]{5, 1, 1, 1}, 0));
        Random r = new Random(3);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(8), 1, 6);
            int k = r.nextInt(a.length);
            same(Arrays.toString(a) + " k=" + k, timeSimulate(a, k), timeRequiredToBuy(a, k));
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
