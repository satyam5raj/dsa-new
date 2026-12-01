/*
 * ============================================================================
 *  EASY 03 : HOW MANY NUMBERS ARE SMALLER THAN THE CURRENT NUMBER   LC #1365
 *  https://leetcode.com/problems/how-many-numbers-are-smaller-than-the-current-number/
 *  Stage 1 · Pattern 12 · Sorting Fundamentals
 *  Run:  java E03_HowManySmaller.java
 * ============================================================================
 *
 *  PROBLEM
 *    For each nums[i], count how many nums[j] < nums[i]. Values 0..100.
 *      [8,1,2,2,3] -> [4,0,1,1,3]
 *
 *  HOW TO THINK ABOUT IT
 *    In sorted order, the count of smaller numbers is the index of the FIRST
 *    occurrence of the value:
 *
 *      sorted  1 2 2 3 8
 *      index   0 1 2 3 4      first index: 1→0, 2→1, 3→3, 8→4
 *
 *    With values in 0..100, counting sort + prefix sums gives the same:
 *      smaller[v] = count[0] + ... + count[v-1]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: compare every pair -> O(n^2).
 *    2. Sort a copy, record the first index of each value -> O(n log n).
 *    3. Counting + prefix sum over 0..100 -> O(n + 101).
 *
 *  APPROACH 1 · BRUTE FORCE — compare all pairs           Time O(n^2)       Space O(1)
 *  APPROACH 2 · SORT + FIRST INDEX                        Time O(n log n)   Space O(n)
 *  APPROACH 3 · COUNTING PREFIX (best)                    Time O(n + 101)   Space O(101)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    "How many are smaller" is a RANK question, and ranks come from sorted order
 *    (or prefix counts when the value range is small).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each element count smaller elements: O(n^2)."
 *    Sort:  "In a sorted copy the first position of a value equals how many are smaller;
 *            I store that per value: O(n log n)."
 *    Count: "Values are at most 100: count them, prefix-sum so prefix[v] is the number of
 *            values below v, then answer each element in O(1). O(n + 101)."
 *
 *  EDGE CASES   all equal -> all zeros; duplicates.
 * ============================================================================
 */

import java.util.*;

public class E03_HowManySmaller {

    static int[] smallerBrute(int[] a) {
        int[] out = new int[a.length];
        for (int i = 0; i < a.length; i++) for (int x : a) if (x < a[i]) out[i]++;
        return out;
    }

    static int[] smallerSort(int[] a) {
        int[] s = a.clone();
        Arrays.sort(s);
        Map<Integer, Integer> first = new HashMap<>();
        for (int i = 0; i < s.length; i++) first.putIfAbsent(s[i], i);
        int[] out = new int[a.length];
        for (int i = 0; i < a.length; i++) out[i] = first.get(a[i]);
        return out;
    }

    static int[] smallerNumbersThanCurrent(int[] a) {
        int[] cnt = new int[102];
        for (int x : a) cnt[x + 1]++;                       // shift by one: cnt[v+1] counts value v
        for (int v = 1; v < 102; v++) cnt[v] += cnt[v - 1]; // cnt[v] = number of values < v
        int[] out = new int[a.length];
        for (int i = 0; i < a.length; i++) out[i] = cnt[a[i]];
        return out;
    }

    public static void main(String[] args) {
        check("[8,1,2,2,3]", new int[]{4, 0, 1, 1, 3}, smallerNumbersThanCurrent(new int[]{8, 1, 2, 2, 3}));
        check("[6,5,4,8]", new int[]{2, 1, 0, 3}, smallerNumbersThanCurrent(new int[]{6, 5, 4, 8}));
        check("[7,7,7,7]", new int[]{0, 0, 0, 0}, smallerNumbersThanCurrent(new int[]{7, 7, 7, 7}));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 0, 100);
            int[] want = smallerBrute(a);
            same("sort", want, smallerSort(a));
            same("count " + Arrays.toString(a), want, smallerNumbersThanCurrent(a));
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
