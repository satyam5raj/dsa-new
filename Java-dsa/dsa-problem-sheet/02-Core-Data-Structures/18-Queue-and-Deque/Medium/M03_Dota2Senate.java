/*
 * ============================================================================
 *  MEDIUM 03 : DOTA2 SENATE                                   LeetCode #649
 *  https://leetcode.com/problems/dota2-senate/
 *  Stage 2 · Pattern 18 · Queue and Deque
 *  Run:  java M03_Dota2Senate.java
 * ============================================================================
 *
 *  PROBLEM
 *    Senators 'R' (Radiant) and 'D' (Dire) act in order, round after round. On
 *    their turn, a senator still in the game bans one opponent (who loses all
 *    future turns). When only one party remains, it wins.
 *      "RD" -> "Radiant"      "RDD" -> "Dire"
 *
 *  HOW TO THINK ABOUT IT
 *    Optimal play: ban the NEXT opponent who would act (the most dangerous one).
 *    Two queues of indexes. Compare the fronts: the smaller index acts first, bans
 *    the other front, and re-enters for the next round at index + n:
 *
 *      "RDD"   R:[0]  D:[1,2]
 *      0 < 1: R(0) bans D(1), R re-queued as 3    R:[3]  D:[2]
 *      2 < 3: D(2) bans R(3), D re-queued as 5    R:[]   D:[5]   -> Dire
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Argue the greedy: banning the next opponent in line is never worse.
 *    2. Brute: simulate on a list, removing banned senators (O(n) per removal) -> O(n^2).
 *    3. Two queues of indexes -> each ban is O(1) -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — list simulation with removals   Time O(n^2)  Space O(n)
 *  APPROACH 2 · TWO INDEX QUEUES (best)                       Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The queues always know who acts next for each side, so finding and removing the
 *    victim is O(1) instead of a scan and a shift.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Walk the circle; each active senator removes the next opponent after them;
 *            removing from a list is O(n), so O(n^2)."
 *    Queues:"Keep the turn indexes of each party in a queue. The front with the smaller
 *            index acts first and bans the other front; it rejoins at index + n for the
 *            next round. The party whose queue is left non-empty wins. O(n)."
 *
 *  EDGE CASES   one party only; alternating "RDRD…".
 * ============================================================================
 */

import java.util.*;

public class M03_Dota2Senate {

    static String predictBrute(String senate) {
        List<Character> s = new ArrayList<>();
        for (char c : senate.toCharArray()) s.add(c);
        int i = 0;
        while (true) {
            boolean hasR = s.contains('R'), hasD = s.contains('D');
            if (!hasR) return "Dire";
            if (!hasD) return "Radiant";
            if (i >= s.size()) i = 0;
            char me = s.get(i);
            int j = (i + 1) % s.size();
            while (s.get(j) == me) j = (j + 1) % s.size();     // next opponent in turn order
            s.remove(j);
            if (j < i) i--;                                    // indexes shift after removal
            i++;
        }
    }

    static String predictPartyVictory(String senate) {
        int n = senate.length();
        Deque<Integer> R = new ArrayDeque<>(), D = new ArrayDeque<>();
        for (int i = 0; i < n; i++) (senate.charAt(i) == 'R' ? R : D).offer(i);
        while (!R.isEmpty() && !D.isEmpty()) {
            int r = R.poll(), d = D.poll();
            if (r < d) R.offer(r + n);                         // R acts first, bans d, comes back next round
            else D.offer(d + n);
        }
        return R.isEmpty() ? "Dire" : "Radiant";
    }

    public static void main(String[] args) {
        check("RD", "Radiant", predictPartyVictory("RD"));
        check("RDD", "Dire", predictPartyVictory("RDD"));
        check("DRRDRDRDRDDRDRDR", "Radiant", predictPartyVictory("DRRDRDRDRDDRDRDR"));
        Random r = new Random(6);
        for (int t = 0; t < 600; t++) {
            String s = randString(r, 1 + r.nextInt(12), "RD");
            same(s, predictBrute(s), predictPartyVictory(s));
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
