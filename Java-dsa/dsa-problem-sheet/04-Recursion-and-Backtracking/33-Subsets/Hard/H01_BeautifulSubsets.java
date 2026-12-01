/*
 * ============================================================================
 *  HARD 01 : THE NUMBER OF BEAUTIFUL SUBSETS                  LeetCode #2597
 *  https://leetcode.com/problems/the-number-of-beautiful-subsets/
 *  Stage 4 · Pattern 33 · Subsets
 *  Run:  java H01_BeautifulSubsets.java
 * ============================================================================
 *
 *  PROBLEM
 *    A subset is beautiful if no two of its elements have absolute difference k.
 *    Count NON-EMPTY beautiful subsets. n <= 18 (in LC it's n <= 18; later versions 20).
 *      [2,4,6], k=2 -> 4   ({2},{4},{6},{2,6})       [1], k=1 -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    BACKTRACKING: include nums[i] only if neither nums[i]-k nor nums[i]+k is
 *    currently in the subset (keep counts in a map). This prunes whole branches early.
 *
 *    BETTER (counting only): numbers only conflict with numbers that differ by k, so
 *    they only interact with numbers having the SAME remainder mod k. Within a
 *    remainder class, sort the distinct values; consecutive values that differ by
 *    exactly k conflict — like adjacent houses in House Robber:
 *        for value v with frequency f: ways to use it = 2^f - 1 (non-empty choice of copies)
 *        take[v] = (2^f - 1) · (skip[prev] if prev == v - k else total[prev])
 *        skip[v] = total[prev]
 *    Multiply the totals of all classes and subtract 1 (the empty subset).
 *
 *      [2,4,6], k=2: one class 2 -> 4 -> 6, each adjacent pair conflicts
 *      like robbing houses 2,4,6: choices {}, {2}, {4}, {6}, {2,6} = 5 -> minus empty = 4
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every subset, check all pairs -> O(2^n · n^2).
 *    2. Backtracking with a count map, prune on conflict -> O(2^n) worst, much less usually.
 *    3. Group by value mod k, house-robber DP per group -> O(n log n).
 *
 *  APPROACH 1 · BRUTE FORCE — check every subset          Time O(2^n · n^2)
 *  APPROACH 2 · BACKTRACKING WITH PRUNING                 Time O(2^n) worst  Space O(n)
 *  APPROACH 3 · GROUP BY MOD k + HOUSE-ROBBER DP (best)   Time O(n log n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Conflicts only happen along chains v, v+k, v+2k, ..., so the problem splits into
 *    independent chains where a linear DP counts choices instead of listing them.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Enumerate subsets and test every pair for difference k."
 *    Back:  "Build subsets with include/skip, keeping a count of chosen values; I only include
 *            x if x−k and x+k aren't chosen. Count leaves minus the empty subset."
 *    DP:    "Two numbers conflict only if they're in the same residue class mod k and k apart.
 *            In each class, sorted distinct values form a chain; it's house robber where taking
 *            a value with frequency f gives 2^f − 1 options. Multiply the classes' counts and
 *            subtract the empty subset."
 *
 *  EDGE CASES   duplicates (same value never conflicts with itself, difference 0 != k);
 *               k larger than all differences (answer 2^n - 1).
 * ============================================================================
 */

import java.util.*;

public class H01_BeautifulSubsets {

    static int beautifulBrute(int[] a, int k) {
        int n = a.length, cnt = 0;
        for (int mask = 1; mask < (1 << n); mask++) {
            boolean ok = true;
            for (int i = 0; i < n && ok; i++)
                for (int j = i + 1; j < n && ok; j++)
                    if ((mask >> i & 1) == 1 && (mask >> j & 1) == 1 && Math.abs(a[i] - a[j]) == k) ok = false;
            if (ok) cnt++;
        }
        return cnt;
    }

    static int beautifulSubsets(int[] a, int k) { return dfs(a, k, 0, new HashMap<>()) - 1; }   // minus empty
    private static int dfs(int[] a, int k, int i, Map<Integer, Integer> chosen) {
        if (i == a.length) return 1;
        int total = dfs(a, k, i + 1, chosen);                          // skip
        if (chosen.getOrDefault(a[i] - k, 0) == 0 && chosen.getOrDefault(a[i] + k, 0) == 0) {
            chosen.merge(a[i], 1, Integer::sum);
            total += dfs(a, k, i + 1, chosen);                         // take (no conflict)
            chosen.merge(a[i], -1, Integer::sum);
        }
        return total;
    }

    static long beautifulDP(int[] a, int k) {
        Map<Integer, TreeMap<Integer, Integer>> groups = new HashMap<>();   // residue -> (value -> freq)
        for (int x : a) groups.computeIfAbsent(x % k, r -> new TreeMap<>()).merge(x, 1, Integer::sum);
        long result = 1;
        for (TreeMap<Integer, Integer> g : groups.values()) {
            long take = 0, skip = 1;                                    // over values seen so far in the chain
            Integer prev = null;
            for (var e : g.entrySet()) {
                int v = e.getKey();
                long ways = (1L << e.getValue()) - 1;                   // non-empty choice of copies of v
                long total = take + skip;
                long newTake = (prev != null && prev == v - k) ? skip * ways : total * ways;   // can't follow a taken v-k
                skip = total;
                take = newTake;
                prev = v;
            }
            result *= take + skip;
        }
        return result - 1;                                              // remove the empty subset
    }

    public static void main(String[] args) {
        check("[2,4,6] k=2", 4, beautifulSubsets(new int[]{2, 4, 6}, 2));
        check("[1] k=1", 1, beautifulSubsets(new int[]{1}, 1));
        check("dp [2,4,6] k=2", 4L, beautifulDP(new int[]{2, 4, 6}, 2));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 1, 10);
            int k = 1 + r.nextInt(4);
            int want = beautifulBrute(a, k);
            same("backtracking " + Arrays.toString(a) + " k=" + k, want, beautifulSubsets(a, k));
            same("dp", (long) want, beautifulDP(a, k));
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
