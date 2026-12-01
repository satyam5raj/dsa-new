/*
 * ============================================================================
 *  MEDIUM 03 : MAXIMUM NUMBER OF ROBOTS WITHIN BUDGET         LeetCode #2398
 *  https://leetcode.com/problems/maximum-number-of-robots-within-budget/
 *  Stage 2 · Pattern 19 · Monotonic Queue
 *  Run:  java M03_MaxRobotsWithinBudget.java
 * ============================================================================
 *
 *  PROBLEM
 *    Running k CONSECUTIVE robots costs  max(chargeTimes) + k * sum(runningCosts)
 *    over those robots. Return the max k with total cost <= budget.
 *      charge [3,6,1,3,4], running [2,1,3,4,5], budget 25 -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Longest window whose cost fits. Cost only grows when the window grows (max
 *    can't drop, k grows, sum grows) -> variable sliding window. The window needs:
 *      sum(running)  -> running sum
 *      max(charge)   -> monotonic decreasing deque
 *
 *      window [3,6,1] charge max 6, sum running 6, k 3 -> 6 + 3·6 = 24 <= 25 ✓
 *      add robot 3: max 6, sum 10, k 4 -> 6 + 40 = 46 > 25 -> shrink
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every start, extend while tracking max and sum -> O(n^2).
 *    2. Binary search on k + fixed-window check -> O(n log n).
 *    3. Variable window + max deque -> O(n). Use long (k·sum up to 10^15).
 *
 *  APPROACH 1 · BRUTE FORCE — extend from each start      Time O(n^2)      Space O(1)
 *  APPROACH 2 · VARIABLE WINDOW + MAX DEQUE (best)        Time O(n)        Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Cost is monotone in the window, so two pointers work; the deque keeps the max
 *    current as the left edge moves.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Fix the first robot, add robots one by one tracking max charge and running
 *            sum until over budget: O(n^2)."
 *    Best:  "Since cost grows with the window, I slide a window: add robot R, and while
 *            max + size·sum exceeds the budget, drop robot L. A decreasing deque gives the
 *            max charge; a running sum gives the cost sum. O(n), long arithmetic."
 *
 *  EDGE CASES   no robot affordable -> 0; budget huge -> n.
 * ============================================================================
 */

import java.util.*;

public class M03_MaxRobotsWithinBudget {

    static int maxRobotsBrute(int[] charge, int[] running, long budget) {
        int best = 0;
        for (int L = 0; L < charge.length; L++) {
            long sum = 0;
            int mx = 0;
            for (int R = L; R < charge.length; R++) {
                sum += running[R]; mx = Math.max(mx, charge[R]);
                if (mx + (long) (R - L + 1) * sum > budget) break;
                best = Math.max(best, R - L + 1);
            }
        }
        return best;
    }

    static int maximumRobots(int[] charge, int[] running, long budget) {
        Deque<Integer> dq = new ArrayDeque<>();              // indexes, charge decreasing
        long sum = 0;
        int best = 0;
        for (int L = 0, R = 0; R < charge.length; R++) {
            while (!dq.isEmpty() && charge[dq.peekLast()] <= charge[R]) dq.pollLast();
            dq.offerLast(R);
            sum += running[R];
            while (!dq.isEmpty() && charge[dq.peekFirst()] + (long) (R - L + 1) * sum > budget) {
                sum -= running[L];
                if (dq.peekFirst() == L) dq.pollFirst();
                L++;
            }
            best = Math.max(best, R - L + 1);
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 3, maximumRobots(new int[]{3, 6, 1, 3, 4}, new int[]{2, 1, 3, 4, 5}, 25));
        check("example 2", 0, maximumRobots(new int[]{11, 12, 19}, new int[]{10, 8, 7}, 19));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            int n = 1 + r.nextInt(10);
            int[] c = randArray(r, n, 1, 10), run = randArray(r, n, 1, 6);
            long budget = r.nextInt(120);
            same("random #" + t, maxRobotsBrute(c, run, budget), maximumRobots(c, run, budget));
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
