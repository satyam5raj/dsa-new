/*
 * ============================================================================
 *  HARD 02 : FIND THE WINNER OF THE CIRCULAR GAME             LeetCode #1823
 *  https://leetcode.com/problems/find-the-winner-of-the-circular-game/
 *  Stage 2 · Pattern 18 · Queue and Deque
 *  Run:  java H02_WinnerOfCircularGame.java
 * ============================================================================
 *
 *  PROBLEM
 *    n friends 1..n in a circle. Starting at friend 1, count k friends (including
 *    the current one); the k-th leaves; continue counting from the next friend.
 *    Return the last friend standing (the Josephus problem).
 *      n=5, k=2 -> 3      n=6, k=5 -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Queue simulation: rotate k-1 people from the front to the back, remove the
 *    front. Repeat until one remains.
 *
 *      [1,2,3,4,5] k=2: rotate 1 -> [2,3,4,5,1], remove 2 -> [3,4,5,1]
 *                       rotate 3 -> remove 4 -> [5,1,3] -> remove 1 -> [3,5] -> remove 5 -> [3]
 *
 *    Recurrence (0-indexed): J(1) = 0,  J(n) = (J(n-1) + k) % n.
 *    Why: after the first removal, the game restarts with n-1 people, shifted by k.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Queue simulation -> O(n·k).
 *    2. ArrayList with index (i + k - 1) % size and remove -> O(n^2) worst (shifts),
 *       independent of k.
 *    3. Josephus recurrence -> O(n) time, O(1) space.
 *
 *  APPROACH 1 · BRUTE FORCE — queue rotation              Time O(n·k)  Space O(n)
 *  APPROACH 2 · LIST WITH MODULAR INDEX                   Time O(n^2)  Space O(n)
 *  APPROACH 3 · JOSEPHUS RECURRENCE (best)                Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The recurrence never materialises the circle: it maps the survivor's position
 *    in the smaller game back to the bigger one with one modulo per step.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Queue: "Rotate k−1 people to the back and remove the front, n−1 times: O(n·k)."
 *    List:  "Jump directly to index (i + k − 1) mod size and remove it: O(n) per removal."
 *    Formula:"In 0-based positions, the survivor of n people is (survivor of n−1 people + k)
 *             mod n, starting from 0 for one person. Iterate up to n and add 1. O(n), O(1)."
 *
 *  EDGE CASES   k = 1 -> n; n = 1 -> 1; k > n.
 * ============================================================================
 */

import java.util.*;

public class H02_WinnerOfCircularGame {

    static int winnerQueue(int n, int k) {
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 1; i <= n; i++) q.offer(i);
        while (q.size() > 1) {
            for (int s = 1; s < k; s++) q.offer(q.poll());
            q.poll();
        }
        return q.peek();
    }

    static int winnerList(int n, int k) {
        List<Integer> a = new ArrayList<>();
        for (int i = 1; i <= n; i++) a.add(i);
        int i = 0;
        while (a.size() > 1) {
            i = (i + k - 1) % a.size();
            a.remove(i);                                   // the next person slides into index i
        }
        return a.get(0);
    }

    static int findTheWinner(int n, int k) {
        int pos = 0;                                       // J(1) = 0
        for (int m = 2; m <= n; m++) pos = (pos + k) % m;  // J(m) = (J(m-1) + k) % m
        return pos + 1;
    }

    public static void main(String[] args) {
        check("n=5 k=2", 3, findTheWinner(5, 2));
        check("n=6 k=5", 1, findTheWinner(6, 5));
        check("k=1", 7, findTheWinner(7, 1));
        for (int n = 1; n <= 30; n++)
            for (int k = 1; k <= 12; k++) {
                int want = winnerQueue(n, k);
                same("list n=" + n + " k=" + k, want, winnerList(n, k));
                same("formula n=" + n + " k=" + k, want, findTheWinner(n, k));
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
