/*
 * ============================================================================
 *  HARD 03 : MAXIMUM EMPLOYEES TO BE INVITED TO A MEETING     LeetCode #2127
 *  https://leetcode.com/problems/maximum-employees-to-be-invited-to-a-meeting/
 *  Stage 7 · Pattern 68 · Cycle Detection
 *  Run:  java H03_MaxEmployeesInvited.java
 * ============================================================================
 *
 *  PROBLEM
 *    n ≤ 10^5 employees at a round table; employee i attends only if seated next to
 *    favorite[i] (≠ i). Maximum number of employees that can be invited.
 *      [2,2,1,2] -> 3       [1,2,0] -> 3       [3,0,1,4,1] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    favorite[] is a functional graph: each component is ONE cycle with trees feeding in.
 *    Two ways to fill a table:
 *      (a) one big cycle of length >= 3: everyone on it sits in cycle order; nobody else can join
 *          (the table is closed). Candidate = longest cycle.
 *      (b) 2-cycles (a <-> b, mutual favourites): a and b sit together, and each can have a CHAIN
 *          of fans on its outer side (longest path into a, longest path into b). Several such
 *          groups can sit at the same table in a row. Candidate = Σ over 2-cycles of
 *          (2 + longestArm(a) + longestArm(b)).
 *    Answer = max(a, b).
 *    Longest arms: Kahn's peel from in-degree-0 nodes computes depth[v] = longest chain ending
 *    at v; whatever isn't peeled lies on cycles.
 *
 *  APPROACH 1 · TRY SUBSETS + SEATINGS (tiny n)          exponential
 *  APPROACH 2 · KAHN DEPTHS + CYCLE LENGTHS (best)       Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Choose invitees and a seating, check everyone sits next to their favourite."
 *    Smart: "It's a functional graph. A long cycle fills a table on its own. Mutual pairs can each
 *            bring two chains of fans, and all such groups can share one table. Peel non-cycle
 *            nodes with Kahn to get chain lengths, then measure cycles; take the better option."
 *
 *  EDGE CASES   all in one cycle; several mutual pairs.
 * ============================================================================
 */

import java.util.*;

public class H03_MaxEmployeesInvited {

    static int brute(int[] fav) {                                     // try every subset and every circular order
        int n = fav.length, best = 0;
        for (int mask = 1; mask < (1 << n); mask++) {
            int k = Integer.bitCount(mask);
            if (k <= best || k < 2) continue;
            int[] people = new int[k]; int idx = 0;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) people[idx++] = i;
            if (permOK(people, 1, fav)) best = k;
        }
        return best;
    }
    private static boolean permOK(int[] p, int i, int[] fav) {         // p[0] fixed (rotations)
        if (i == p.length) {
            int k = p.length;
            for (int j = 0; j < k; j++) { int f = fav[p[j]]; if (p[(j + 1) % k] != f && p[(j - 1 + k) % k] != f) return false; }
            return true;
        }
        for (int j = i; j < p.length; j++) { int t = p[i]; p[i] = p[j]; p[j] = t; boolean ok = permOK(p, i + 1, fav); t = p[i]; p[i] = p[j]; p[j] = t; if (ok) return true; }
        return false;
    }

    static int maximumInvitations(int[] favorite) {
        int n = favorite.length;
        int[] indeg = new int[n], depth = new int[n];
        for (int f : favorite) indeg[f]++;
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) q.add(i);
        boolean[] peeled = new boolean[n];
        while (!q.isEmpty()) {
            int u = q.poll(); peeled[u] = true;
            int v = favorite[u];
            depth[v] = Math.max(depth[v], depth[u] + 1);              // longest chain of fans ending at v
            if (--indeg[v] == 0) q.add(v);
        }
        int bigCycle = 0, pairs = 0;
        boolean[] done = new boolean[n];
        for (int i = 0; i < n; i++) {
            if (peeled[i] || done[i]) continue;
            int len = 0;
            for (int u = i; !done[u]; u = favorite[u]) { done[u] = true; len++; }
            if (len == 2) pairs += 2 + depth[i] + depth[favorite[i]];
            else bigCycle = Math.max(bigCycle, len);
        }
        return Math.max(bigCycle, pairs);
    }

    public static void main(String[] args) {
        check("example 1", 3, maximumInvitations(new int[]{2, 2, 1, 2}));
        check("example 2", 3, maximumInvitations(new int[]{1, 2, 0}));
        check("example 3", 4, maximumInvitations(new int[]{3, 0, 1, 4, 1}));
        Random r = new Random(277);
        for (int t = 0; t < 120; t++) {
            int n = 2 + r.nextInt(6);
            int[] fav = new int[n];
            for (int i = 0; i < n; i++) { do fav[i] = r.nextInt(n); while (fav[i] == i); }
            same("random", brute(fav), maximumInvitations(fav));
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
