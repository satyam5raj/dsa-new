/*
 * ============================================================================
 *  MIXED 05 : AVOID FLOOD IN THE CITY                         LeetCode #1488
 *  https://leetcode.com/problems/avoid-flood-in-the-city/
 *  Stage 6 · Mixed Test   ->  PATTERN: TreeSet of dry days + greedy
 *  Run:  java X05_AvoidFlood.java
 * ============================================================================
 *
 *  PROBLEM
 *    rains[i] > 0: it rains on lake rains[i] (a full lake floods). rains[i] == 0: you may dry
 *    ONE lake. Return ans (-1 on rain days, the lake dried on dry days — any lake if nothing
 *    useful) avoiding all floods, or [] if impossible.
 *      [1,2,0,0,2,1] -> [-1,-1,2,1,-1,-1]       [1,2,0,1,2] -> []
 *
 *  SIGNAL YOU SHOULD SPOT
 *    A later rain on a full lake forces us to have dried it on some dry day BETWEEN its last
 *    rain and now -> "the first available dry day after day X": TreeSet.higher.
 *
 *  HOW TO THINK ABOUT IT
 *    lastRain: lake -> day it was last filled; dryDays: TreeSet of unused dry days so far.
 *    Rain on lake L at day i: if L is full, d = dryDays.higher(lastRain[L]); none -> [];
 *    else ans[d] = L, remove d. Then lastRain[L] = i.
 *    Using the EARLIEST valid dry day is safe: later dry days stay available for later needs.
 *    Unused dry days get any lake (1).
 *
 *  APPROACH 1 · SCAN FORWARD FOR A DRY DAY EACH TIME     Time O(n^2)
 *  APPROACH 2 · TreeSet OF DRY DAYS (pattern)            Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "When a full lake gets rain again, look for an unused dry day after its previous rain."
 *    Tree: "Same, but the unused dry days are a TreeSet, so the first one after a day is higher(),
 *           O(log n)."
 *
 *  EDGE CASES   no dry days; dry days before the first rain of a lake are useless for it.
 * ============================================================================
 */

import java.util.*;

public class X05_AvoidFlood {

    static int[] viaScan(int[] rains) {
        int n = rains.length; int[] ans = new int[n];
        Map<Integer, Integer> last = new HashMap<>();
        boolean[] used = new boolean[n];
        for (int i = 0; i < n; i++) {
            if (rains[i] == 0) { ans[i] = 1; continue; }
            ans[i] = -1;
            Integer prev = last.get(rains[i]);
            if (prev != null) {
                int d = -1;
                for (int j = prev + 1; j < i; j++) if (rains[j] == 0 && !used[j]) { d = j; break; }
                if (d < 0) return new int[0];
                used[d] = true; ans[d] = rains[i];
            }
            last.put(rains[i], i);
        }
        return ans;
    }

    static int[] avoidFlood(int[] rains) {
        int n = rains.length;
        int[] ans = new int[n];
        Map<Integer, Integer> lastRain = new HashMap<>();
        TreeSet<Integer> dryDays = new TreeSet<>();
        for (int i = 0; i < n; i++) {
            if (rains[i] == 0) { dryDays.add(i); ans[i] = 1; continue; }
            ans[i] = -1;
            Integer prev = lastRain.get(rains[i]);
            if (prev != null) {
                Integer d = dryDays.higher(prev);                       // earliest dry day after the last fill
                if (d == null) return new int[0];
                ans[d] = rains[i];
                dryDays.remove(d);
            }
            lastRain.put(rains[i], i);
        }
        return ans;
    }

    static boolean valid(int[] rains, int[] ans) {               // simulate: no flood happens
        Set<Integer> full = new HashSet<>();
        for (int i = 0; i < rains.length; i++) {
            if (rains[i] > 0) { if (ans[i] != -1 || !full.add(rains[i])) return false; }
            else { if (ans[i] < 1) return false; full.remove(ans[i]); }
        }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{-1, -1, 2, 1, -1, -1}, avoidFlood(new int[]{1, 2, 0, 0, 2, 1}));
        check("example 2", new int[]{-1, -1, -1, -1}, avoidFlood(new int[]{1, 2, 3, 4}));
        check("example 3", new int[0], avoidFlood(new int[]{1, 2, 0, 1, 2}));
        Random r = new Random(229);
        for (int t = 0; t < 400; t++) {
            int[] rains = new int[1 + r.nextInt(14)];
            for (int i = 0; i < rains.length; i++) rains[i] = r.nextInt(3) == 0 ? 0 : 1 + r.nextInt(4);
            int[] a = viaScan(rains), b = avoidFlood(rains);
            same("possible", a.length > 0, b.length > 0);
            if (b.length > 0) same("valid plan", true, valid(rains, b));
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
