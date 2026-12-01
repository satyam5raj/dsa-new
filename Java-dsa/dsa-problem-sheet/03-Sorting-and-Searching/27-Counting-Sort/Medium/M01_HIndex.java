/*
 * ============================================================================
 *  MEDIUM 01 : H-INDEX                                        LeetCode #274
 *  https://leetcode.com/problems/h-index/
 *  Stage 3 · Pattern 27 · Counting Sort
 *  Run:  java M01_HIndex.java
 * ============================================================================
 *
 *  PROBLEM
 *    citations[i] = citations of paper i. The h-index is the largest h such that at
 *    least h papers have >= h citations each.
 *      [3,0,6,1,5] -> 3      [1,3,1] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    h can never exceed n (the number of papers), so any citation count above n
 *    can be treated as n. Count papers per citation value (capped), then walk h from
 *    n down, accumulating "papers with >= h citations":
 *
 *      [3,0,6,1,5], n=5   capped: [3,0,5,1,5]
 *      count: 0→1, 1→1, 3→1, 5→2
 *      h=5: papers >= 5 = 2   (< 5)
 *      h=4: 2                 (< 4)
 *      h=3: 2 + 1 = 3 >= 3  -> h = 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each h from n down, count papers with >= h citations -> O(n^2).
 *    2. Sort descending: h = number of positions i with c[i] >= i + 1 -> O(n log n).
 *    3. Counting with capping at n -> O(n) time, O(n) space.
 *    (Binary search on h is also possible: O(n log n).)
 *
 *  APPROACH 1 · BRUTE FORCE — try each h                  Time O(n^2)      Space O(1)
 *  APPROACH 2 · SORT                                      Time O(n log n)  Space O(1)*
 *  APPROACH 3 · CAPPED COUNTING (best)                    Time O(n)        Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Capping makes the value range n, so counting sort applies even though raw
 *    citations can be 1000s.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For every candidate h count qualifying papers: O(n^2)."
 *    Sort:  "Sort descending; the answer is how many papers have citations >= their 1-based rank."
 *    Count: "h is at most n, so I bucket citations with everything above n in bucket n. Then I
 *            walk h from n down, summing bucket sizes; the first h where the running total
 *            reaches h is the answer. O(n)."
 *
 *  EDGE CASES   all zeros -> 0; one paper; citations all huge -> n.
 * ============================================================================
 */

import java.util.*;

public class M01_HIndex {

    static int hIndexBrute(int[] c) {
        for (int h = c.length; h >= 0; h--) {
            int papers = 0;
            for (int x : c) if (x >= h) papers++;
            if (papers >= h) return h;
        }
        return 0;
    }

    static int hIndexSort(int[] citations) {
        int[] c = citations.clone();
        Arrays.sort(c);
        int h = 0;
        for (int i = c.length - 1; i >= 0 && c[i] >= h + 1; i--) h++;   // descending order
        return h;
    }

    static int hIndex(int[] c) {
        int n = c.length;
        int[] cnt = new int[n + 1];
        for (int x : c) cnt[Math.min(x, n)]++;        // cap at n
        int papers = 0;
        for (int h = n; h >= 0; h--) {
            papers += cnt[h];                          // papers with >= h citations
            if (papers >= h) return h;
        }
        return 0;
    }

    public static void main(String[] args) {
        check("[3,0,6,1,5]", 3, hIndex(new int[]{3, 0, 6, 1, 5}));
        check("[1,3,1]", 1, hIndex(new int[]{1, 3, 1}));
        check("[0,0]", 0, hIndex(new int[]{0, 0}));
        check("[100]", 1, hIndex(new int[]{100}));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 15);
            int want = hIndexBrute(a);
            same("sort", want, hIndexSort(a));
            same("count " + Arrays.toString(a), want, hIndex(a));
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
