/*
 * ============================================================================
 *  MEDIUM 02 : MINIMUM DELETIONS TO MAKE CHARACTER FREQUENCIES UNIQUE   LC #1647
 *  https://leetcode.com/problems/minimum-deletions-to-make-character-frequencies-unique/
 *  Stage 1 · Pattern 05 · Frequency Counting
 *  Run:  java M02_MinDeletionsUniqueFrequencies.java
 * ============================================================================
 *
 *  PROBLEM
 *    Delete characters so that no two DIFFERENT letters have the same (non-zero)
 *    frequency. Return the minimum number of deletions.
 *      "aab" -> 0      "aaabbbcc" -> 2      "ceabaacb" -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Only the 26 counts matter. When two letters share a count, one of them must
 *    drop to the next free count below (possibly 0, which means "removed").
 *
 *      "aaabbbcc"  counts a3 b3 c2
 *      a: 3 is free              -> keep 3           used {3}
 *      b: 3 taken -> 2 free      -> keep 2, 1 del    used {3,2}
 *      c: 2 taken -> 1 free      -> keep 1, 1 del    used {3,2,1}
 *      total deletions = 2
 *
 *    Greedy is optimal: lowering a count to the HIGHEST still-free value never
 *    costs more than lowering it further.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Count letters (26 values).
 *    2. Brute (to show you know it's a search): try every target count for every
 *       letter, keep distinct ones, minimise deletions — exponential.
 *    3. Greedy with a used-set: decrement while the count is taken and > 0.
 *    4. Sorted variant: sort counts descending; each count may be at most
 *       (previous kept count - 1).
 *
 *  APPROACH 1 · BRUTE FORCE — try all target counts      Time exponential (tiny inputs only)
 *  APPROACH 2 · GREEDY WITH A USED SET                    Time O(n + 26^2)  Space O(26)
 *  APPROACH 3 · SORT COUNTS DESCENDING (best, simplest)   Time O(n + 26 log 26) Space O(26)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Greedy avoids exploring choices because the exchange argument shows the
 *    highest free slot is always safe. Sorting removes even the inner
 *    "decrement until free" loop: each count is capped by its predecessor.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Each letter could end at any count from 0 to its frequency; search all
 *            combinations with distinct non-zero values. Exponential."
 *    Set:   "Process letters; while a count is already used and positive, decrement it
 *            and count a deletion; then mark it used. At most 26·26 steps after counting."
 *    Sort:  "Sort counts high to low. Each count can be at most one less than the
 *            previous kept count (and not below 0); the difference is deletions."
 *
 *  EDGE CASES   all distinct already -> 0; all letters same count -> staircase down.
 * ============================================================================
 */

import java.util.*;

public class M02_MinDeletionsUniqueFrequencies {

    // APPROACH 1: exhaustive search over target counts (only for tiny tests)
    static int minDeletionsBrute(String s) {
        int[] cnt = new int[26];
        for (char c : s.toCharArray()) cnt[c - 'a']++;
        List<Integer> f = new ArrayList<>();
        for (int c : cnt) if (c > 0) f.add(c);
        return search(f, 0, new HashSet<>());
    }
    private static int search(List<Integer> f, int i, Set<Integer> used) {
        if (i == f.size()) return 0;
        int best = Integer.MAX_VALUE;
        for (int target = f.get(i); target >= 0; target--) {
            if (target > 0 && used.contains(target)) continue;
            if (target > 0) used.add(target);
            int rest = search(f, i + 1, used);
            if (rest != Integer.MAX_VALUE) best = Math.min(best, f.get(i) - target + rest);
            if (target > 0) used.remove(target);
        }
        return best;
    }

    // APPROACH 2: greedy with a used set
    static int minDeletionsSet(String s) {
        int[] cnt = new int[26];
        for (char c : s.toCharArray()) cnt[c - 'a']++;
        Set<Integer> used = new HashSet<>();
        int del = 0;
        for (int c : cnt) {
            while (c > 0 && used.contains(c)) { c--; del++; }   // slide down to the next free count
            used.add(c);
        }
        return del;
    }

    // APPROACH 3: sort descending, cap each by previous - 1
    static int minDeletions(String s) {
        int[] cnt = new int[26];
        for (char c : s.toCharArray()) cnt[c - 'a']++;
        Arrays.sort(cnt);                                   // ascending; walk from the end
        int del = 0, cap = Integer.MAX_VALUE;
        for (int i = 25; i >= 0 && cnt[i] > 0; i--) {
            int keep = Math.min(cnt[i], Math.max(cap, 0));
            del += cnt[i] - keep;
            cap = keep - 1;                                 // next letter must be strictly smaller
        }
        return del;
    }

    public static void main(String[] args) {
        check("aab", 0, minDeletions("aab"));
        check("aaabbbcc", 2, minDeletions("aaabbbcc"));
        check("ceabaacb", 2, minDeletions("ceabaacb"));
        check("abcd (all count 1)", 3, minDeletions("abcd"));
        Random r = new Random(5);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, 1 + r.nextInt(9), "abcd");
            int want = minDeletionsBrute(s);
            same("set " + s, want, minDeletionsSet(s));
            same("sort " + s, want, minDeletions(s));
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
