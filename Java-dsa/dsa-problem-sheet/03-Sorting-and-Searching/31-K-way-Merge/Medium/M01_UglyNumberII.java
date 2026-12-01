/*
 * ============================================================================
 *  MEDIUM 01 : UGLY NUMBER II                                 LeetCode #264
 *  https://leetcode.com/problems/ugly-number-ii/
 *  Stage 3 · Pattern 31 · K-way Merge
 *  Run:  java M01_UglyNumberII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Ugly numbers have no prime factors other than 2, 3, 5 (1 is ugly). Return the
 *    n-th ugly number.   n = 10 -> 12   (1,2,3,4,5,6,8,9,10,12)
 *
 *  HOW TO THINK ABOUT IT
 *    Every ugly number (except 1) is an earlier ugly number times 2, 3 or 5. So the
 *    sequence is the merge of THREE implicit sorted lists:
 *        ugly × 2:  2  4  6  8  10 12 ...
 *        ugly × 3:  3  6  9  12 15 ...
 *        ugly × 5:  5  10 15 20 ...
 *    Merge them with three pointers (one per list), taking the minimum each step and
 *    advancing EVERY pointer that produced it (that's how duplicates like 6 = 2·3 =
 *    3·2 are skipped).
 *
 *      ugly: 1
 *      p2→1 p3→1 p5→1   candidates 2,3,5 -> take 2, advance p2
 *      p2→2 p3→1 p5→1   candidates 4,3,5 -> take 3, advance p3
 *      ...   candidates 6 (2·3) and 6 (3·2) -> take 6, advance BOTH
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: test 1, 2, 3, ... dividing out 2, 3, 5 until n found -> very slow (the
 *       1690th ugly number is about 2·10^9).
 *    2. Min-heap + seen-set: pop the smallest, push ×2 ×3 ×5 -> O(n log n).
 *    3. Three-pointer merge -> O(n), O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — test every integer          Time O(answer · log)   (huge)
 *  APPROACH 2 · MIN-HEAP + HASHSET                        Time O(n log n)        Space O(n)
 *  APPROACH 3 · 3-WAY MERGE WITH POINTERS (best)          Time O(n)              Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    With only 3 sources, a heap is unnecessary: comparing 3 heads directly is O(1).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check each integer for only 2/3/5 factors: far too many integers."
 *    Heap:  "Start from 1; each popped value generates three new ones, skipping duplicates
 *            with a set. The n-th pop is the answer."
 *    Merge: "The sequence is the union of ugly×2, ugly×3, ugly×5, each sorted. Three pointers
 *            into the answer array give the next candidate of each list; I take the minimum and
 *            advance all pointers that hit it."
 *
 *  EDGE CASES   n = 1 -> 1; duplicates (6, 10, 15, 30...); long in the heap version.
 * ============================================================================
 */

import java.util.*;

public class M01_UglyNumberII {

    static boolean isUgly(long x) { for (int p : new int[]{2, 3, 5}) while (x % p == 0) x /= p; return x == 1; }

    static int nthBrute(int n) {
        long x = 0;
        while (n > 0) if (isUgly(++x)) n--;
        return (int) x;
    }

    static int nthHeap(int n) {
        PriorityQueue<Long> pq = new PriorityQueue<>();
        Set<Long> seen = new HashSet<>();
        pq.offer(1L); seen.add(1L);
        long cur = 1;
        for (int i = 0; i < n; i++) {
            cur = pq.poll();
            for (long f : new long[]{2, 3, 5}) if (seen.add(cur * f)) pq.offer(cur * f);
        }
        return (int) cur;
    }

    static int nthUglyNumber(int n) {
        int[] u = new int[n];
        u[0] = 1;
        int p2 = 0, p3 = 0, p5 = 0;
        for (int i = 1; i < n; i++) {
            int a = u[p2] * 2, b = u[p3] * 3, c = u[p5] * 5;
            u[i] = Math.min(a, Math.min(b, c));
            if (u[i] == a) p2++;                       // advance every source that produced it
            if (u[i] == b) p3++;
            if (u[i] == c) p5++;
        }
        return u[n - 1];
    }

    public static void main(String[] args) {
        check("n=10", 12, nthUglyNumber(10));
        check("n=1", 1, nthUglyNumber(1));
        check("n=1690", 2123366400, nthUglyNumber(1690));
        for (int n = 1; n <= 300; n++) {
            int want = nthBrute(n);
            same("heap n=" + n, want, nthHeap(n));
            same("merge n=" + n, want, nthUglyNumber(n));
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
