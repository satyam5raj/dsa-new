/*
 * ============================================================================
 *  EASY 01 : MAJORITY ELEMENT                                 LeetCode #169
 *  https://leetcode.com/problems/majority-element/
 *  Stage 3 · Pattern 30 · Divide and Conquer
 *  Run:  java E01_MajorityElement.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the element that appears more than n/2 times (it always exists).
 *      [3,2,3] -> 3       [2,2,1,1,1,2,2] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    D&C insight: if x is the majority of the whole array, it must be the majority
 *    of at least ONE half (otherwise it would have <= n/4 + n/4 copies). So:
 *      majority(left), majority(right) -> if equal, done; else count both candidates
 *      in the current range and keep the more frequent.
 *
 *      [2 2 1 1 | 1 2 2]
 *       left -> ? (2 vs 1 tie, pick by count -> 2 or 1)   right -> 2
 *       count candidates over the whole range -> 2 wins
 *
 *    Boyer-Moore voting (the "even better" answer): pair off different values; the
 *    majority survives because it has more copies than everything else combined.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: count each element -> O(n^2).
 *    2. HashMap counts -> O(n), O(n). Or sort, take a[n/2] -> O(n log n).
 *    3. D&C -> O(n log n), O(log n) stack (shows the pattern).
 *    4. Boyer-Moore -> O(n), O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — count every element         Time O(n^2)      Space O(1)
 *  APPROACH 2 · HASHMAP COUNTS                            Time O(n)        Space O(n)
 *  APPROACH 3 · DIVIDE AND CONQUER                        Time O(n log n)  Space O(log n)
 *  APPROACH 4 · BOYER-MOORE VOTING (best)                 Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    D&C reduces work by solving halves and doing an O(n) combine (n log n total).
 *    Boyer-Moore goes further: cancelling pairs never removes the majority's lead.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Count each value's occurrences: O(n^2)."
 *    Map:    "Count in a HashMap and return the value above n/2."
 *    D&C:    "The majority of the whole must be the majority of one half. Recurse on halves;
 *             if they agree return it, otherwise count both candidates in the range."
 *    Voting: "Keep a candidate and a counter; equal values increment, others decrement; at 0,
 *             adopt the current value. The majority survives all cancellations."
 *
 *  EDGE CASES   single element; majority at the ends.
 * ============================================================================
 */

import java.util.*;

public class E01_MajorityElement {

    static int majorityBrute(int[] a) {
        for (int x : a) { int c = 0; for (int y : a) if (y == x) c++; if (c > a.length / 2) return x; }
        return -1;
    }

    static int majorityMap(int[] a) {
        Map<Integer, Integer> c = new HashMap<>();
        for (int x : a) if (c.merge(x, 1, Integer::sum) > a.length / 2) return x;
        return -1;
    }

    static int majorityDC(int[] a) { return dc(a, 0, a.length - 1); }
    private static int dc(int[] a, int lo, int hi) {
        if (lo == hi) return a[lo];
        int mid = (lo + hi) >>> 1;
        int L = dc(a, lo, mid), R = dc(a, mid + 1, hi);
        if (L == R) return L;
        return count(a, L, lo, hi) > count(a, R, lo, hi) ? L : R;   // combine
    }
    private static int count(int[] a, int v, int lo, int hi) { int c = 0; for (int i = lo; i <= hi; i++) if (a[i] == v) c++; return c; }

    static int majorityElement(int[] a) {
        int cand = 0, cnt = 0;
        for (int x : a) {
            if (cnt == 0) cand = x;
            cnt += (x == cand) ? 1 : -1;
        }
        return cand;
    }

    public static void main(String[] args) {
        check("[3,2,3]", 3, majorityElement(new int[]{3, 2, 3}));
        check("[2,2,1,1,1,2,2]", 2, majorityElement(new int[]{2, 2, 1, 1, 1, 2, 2}));
        Random r = new Random(1);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(12), maj = r.nextInt(5);
            List<Integer> v = new ArrayList<>();
            for (int i = 0; i < n / 2 + 1; i++) v.add(maj);
            while (v.size() < n) v.add(r.nextInt(5));
            Collections.shuffle(v, r);
            int[] a = v.stream().mapToInt(Integer::intValue).toArray();
            int want = majorityBrute(a);
            same("map", want, majorityMap(a));
            same("d&c", want, majorityDC(a));
            same("voting " + Arrays.toString(a), want, majorityElement(a));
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
