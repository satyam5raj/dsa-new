/*
 * ============================================================================
 *  MEDIUM 01 : BOATS TO SAVE PEOPLE                           LeetCode #881
 *  https://leetcode.com/problems/boats-to-save-people/
 *  Stage 8 · Pattern 88 · Greedy with Sorting
 *  Run:  java M01_BoatsToSavePeople.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each boat carries at most 2 people with total weight <= limit (every person weighs <= limit).
 *    Minimum boats.
 *      [1,2], 3 -> 1      [3,2,2,1], 3 -> 3      [3,5,3,4], 5 -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    The heaviest person needs a boat anyway. Who should share it? The LIGHTEST person — if even the
 *    lightest doesn't fit, nobody does; if they fit, pairing them is never worse (exchange argument:
 *    any partner of the heaviest could be swapped for the lightest).
 *    Sort, two pointers: hi always leaves; lo leaves with it if they fit.
 *
 *  APPROACH 1 · TRY EVERY PAIRING (recursion)            exponential
 *  APPROACH 2 · SORT + TWO POINTERS (best)               Time O(n log n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The heaviest remaining person takes a boat now. The best companion is the lightest person, because
 *     that leaves heavier people more options later. Two pointers after sorting."
 *
 *  EDGE CASES   everyone exactly limit -> n boats; lo == hi (single person left).
 * ============================================================================
 */

import java.util.*;

public class M01_BoatsToSavePeople {

    static int brute(List<Integer> p, int limit) {
        if (p.isEmpty()) return 0;
        int first = p.get(0); List<Integer> rest = new ArrayList<>(p.subList(1, p.size()));
        int best = 1 + brute(rest, limit);                                         // first goes alone
        for (int i = 0; i < rest.size(); i++) if (first + rest.get(i) <= limit) {
            List<Integer> r2 = new ArrayList<>(rest); r2.remove(i); best = Math.min(best, 1 + brute(r2, limit));
        }
        return best;
    }

    static int numRescueBoats(int[] people, int limit) {
        int[] a = people.clone(); Arrays.sort(a);
        int boats = 0;
        for (int lo = 0, hi = a.length - 1; lo <= hi; hi--, boats++)
            if (a[lo] + a[hi] <= limit) lo++;
        return boats;
    }

    public static void main(String[] args) {
        check("example 1", 1, numRescueBoats(new int[]{1, 2}, 3));
        check("example 2", 3, numRescueBoats(new int[]{3, 2, 2, 1}, 3));
        check("example 3", 4, numRescueBoats(new int[]{3, 5, 3, 4}, 5));
        Random r = new Random(398);
        for (int t = 0; t < 300; t++) {
            int limit = 3 + r.nextInt(10); int[] a = randArray(r, 1 + r.nextInt(8), 1, limit);
            List<Integer> l = new ArrayList<>(); for (int x : a) l.add(x);
            same("random", brute(l, limit), numRescueBoats(a, limit));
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
