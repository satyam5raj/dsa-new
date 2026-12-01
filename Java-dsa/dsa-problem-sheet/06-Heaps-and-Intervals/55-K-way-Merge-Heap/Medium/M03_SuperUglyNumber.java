/*
 * ============================================================================
 *  MEDIUM 03 : SUPER UGLY NUMBER                              LeetCode #313
 *  https://leetcode.com/problems/super-ugly-number/
 *  Stage 6 · Pattern 55 · K-way Merge (heap)
 *  Run:  java M03_SuperUglyNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    Super ugly numbers have all prime factors in `primes` (1 counts). Return the n-th.
 *      n 12, primes [2,7,13,19] -> 32   (1,2,4,7,8,13,14,16,19,26,28,32)
 *
 *  HOW TO THINK ABOUT IT
 *    Every ugly number (except 1) is an earlier ugly number × some prime. For each prime p,
 *    the sequence ugly[0]·p, ugly[1]·p, ugly[2]·p, ... is SORTED — so we have k sorted
 *    lists (one per prime) that must be merged, removing duplicates (2·7 = 7·2).
 *
 *        prime 2:  2  4  8 14 16 ...       merge all lists, skip duplicates
 *        prime 7:  7 14 28 ...
 *
 *    (a) Heap of (value, prime index, position in ugly): pop the min, append if new,
 *        push value for the next position.
 *    (b) k POINTERS: idx[p] = position in ugly that prime p multiplies next. Each step take
 *        the min of ugly[idx[p]] · primes[p] over all p, then advance EVERY pointer that
 *        produced that min (removes duplicates automatically). O(n · k), no heap.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Test every integer by dividing out primes -> far too slow (answers ~ 2^31).
 *    2. Heap merge of the k implicit lists: each pop pushes one successor -> O(n log k) per
 *       produced value on average (duplicates add a few extra pops).
 *    3. k pointers (DP) -> O(n · k).
 *
 *  APPROACH 1 · TEST EVERY INTEGER (small n only)        Time O(answer · k · log)
 *               (a TreeSet that pops the smallest and inserts x·p for every prime is an easy
 *                correct reference: O(n · k log(n k)) — used in the tests)
 *  APPROACH 2 · HEAP OF k LIST HEADS (pattern)           Time O(n log k) heap ops
 *  APPROACH 3 · k POINTERS DP (best constant)            Time O(n · k)   Space O(n + k)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:    "Check integers one by one: divide out the allowed primes; ugly if 1 remains."
 *    Heap:     "Each prime yields a sorted list ugly[i]·p. A heap holds one head per prime; pop the
 *               smallest, append it unless it equals the last value, and push that prime's next."
 *    Pointers: "Same lists, but take the min over k heads directly and advance every pointer that
 *               produced it."
 *
 *  EDGE CASES   n = 1 -> 1; duplicates across primes; values fit in int per the problem (use long
 *               for products to be safe).
 * ============================================================================
 */

import java.util.*;

public class M03_SuperUglyNumber {

    static int bruteDivide(int n, int[] primes) {                // trial division: only usable for tiny answers
        int count = 0;
        for (int x = 1; ; x++) {
            int v = x;
            for (int p : primes) while (v % p == 0) v /= p;
            if (v == 1 && ++count == n) return x;
        }
    }

    static int viaTreeSet(int n, int[] primes) {                 // independent reference: generate in order
        TreeSet<Long> set = new TreeSet<>(List.of(1L));
        long x = 1;
        for (int i = 0; i < n; i++) { x = set.pollFirst(); for (int p : primes) set.add(x * p); }
        return (int) x;
    }

    static int viaHeap(int n, int[] primes) {
        long[] ugly = new long[n];
        ugly[0] = 1;
        PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));   // {value, prime idx, pos}
        for (int i = 0; i < primes.length; i++) pq.offer(new long[]{primes[i], i, 0});
        for (int filled = 1; filled < n; ) {
            long[] top = pq.poll();
            if (top[0] != ugly[filled - 1]) ugly[filled++] = top[0];   // skip duplicates
            int p = (int) top[1], pos = (int) top[2] + 1;
            pq.offer(new long[]{ugly[pos] * primes[p], p, pos});
        }
        return (int) ugly[n - 1];
    }

    static int nthSuperUglyNumber(int n, int[] primes) {
        long[] ugly = new long[n];
        int[] idx = new int[primes.length];
        ugly[0] = 1;
        for (int i = 1; i < n; i++) {
            long next = Long.MAX_VALUE;
            for (int p = 0; p < primes.length; p++) next = Math.min(next, ugly[idx[p]] * primes[p]);
            ugly[i] = next;
            for (int p = 0; p < primes.length; p++) if (ugly[idx[p]] * primes[p] == next) idx[p]++;   // dedupe
        }
        return (int) ugly[n - 1];
    }

    public static void main(String[] args) {
        check("example 1", 32, nthSuperUglyNumber(12, new int[]{2, 7, 13, 19}));
        check("example 2", 1, nthSuperUglyNumber(1, new int[]{2, 3, 5}));
        check("heap example 1", 32, viaHeap(12, new int[]{2, 7, 13, 19}));
        for (int n = 1; n <= 40; n++) same("trial division n=" + n, bruteDivide(n, new int[]{2, 3, 5}), viaTreeSet(n, new int[]{2, 3, 5}));
        int[][] primeSets = {{2, 3, 5}, {2, 7, 13, 19}, {3, 5}, {2}, {5, 7, 11, 13}};
        for (int[] ps : primeSets)
            for (int n = 1; n <= 30; n++) {
                int want = viaTreeSet(n, ps);
                same("heap n=" + n, want, viaHeap(n, ps));
                same("pointers n=" + n, want, nthSuperUglyNumber(n, ps));
            }
        check("large n agree", viaHeap(100000, new int[]{2, 3, 5, 7, 11}), nthSuperUglyNumber(100000, new int[]{2, 3, 5, 7, 11}));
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
