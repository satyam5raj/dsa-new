/*
 * ============================================================================
 *  MEDIUM 01 : MAJORITY ELEMENT II                            LeetCode #229
 *  https://leetcode.com/problems/majority-element-ii/
 *  Stage 1 · Pattern 05 · Frequency Counting
 *  Run:  java M01_MajorityElementII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return all values appearing MORE than n/3 times. Follow-up: O(n) time, O(1) space.
 *      [3,2,3] -> [3]        [1,2] -> [1,2]        [1,1,1,3,3,2,2,2] -> [1,2]
 *
 *  HOW TO THINK ABOUT IT
 *    At most TWO values can exceed n/3 (three of them would need > n elements).
 *    Boyer-Moore voting with two candidates: when you see a third, different
 *    value, it "cancels" one vote from EACH candidate — a group of 3 distinct
 *    values removed together. A real > n/3 element survives the cancellations.
 *
 *      nums: 1 1 1 3 3 2 2 2
 *      c1/cnt1  c2/cnt2
 *      1/1      -          1
 *      1/2      -          1
 *      1/3      -          1
 *      1/3      3/1        3
 *      1/3      3/2        3
 *      1/2      3/1        2  (cancels one of each)
 *      1/1      3/0        2
 *      1/1      2/1        2  (slot 2 was empty -> take 2)
 *    candidates {1, 2} -> second pass counts them: 1×3 > 8/3 ✓, 2×3 ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: count each element by rescanning -> O(n^2).
 *    2. HashMap counts -> O(n) time, O(n) space.
 *    3. Argue "at most 2 answers" -> extended Boyer-Moore, then VERIFY with a
 *       second pass (candidates aren't guaranteed to be majorities).
 *
 *  APPROACH 1 · BRUTE FORCE — rescan to count             Time O(n^2)  Space O(1)
 *  APPROACH 2 · HASHMAP COUNTS                            Time O(n)    Space O(n)
 *  APPROACH 3 · BOYER-MOORE, 2 CANDIDATES (best)          Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The map stores every distinct value; the voting algorithm only stores the
 *    two values that COULD be answers, because cancelling triples of distinct
 *    values never removes more than a third of any value's copies.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Count each value with a full scan and keep those over n/3: O(n^2)."
 *    Map:   "One pass into a HashMap, then filter counts > n/3: O(n) time and space."
 *    Voting:"At most two values can exceed n/3. I keep two candidates with counters:
 *            a match increments, an empty slot adopts the value, otherwise both
 *            counters decrement. Then a second pass confirms the candidates. O(n)
 *            time, O(1) space."
 *
 *  EDGE CASES   n = 1; both candidates equal at the end; no answer.
 * ============================================================================
 */

import java.util.*;

public class M01_MajorityElementII {

    // APPROACH 1: rescan to count
    static List<Integer> majorityBrute(int[] nums) {
        Set<Integer> res = new TreeSet<>();
        for (int x : nums) {
            int c = 0;
            for (int y : nums) if (y == x) c++;
            if (c > nums.length / 3) res.add(x);
        }
        return new ArrayList<>(res);
    }

    // APPROACH 2: HashMap counts
    static List<Integer> majorityMap(int[] nums) {
        Map<Integer, Integer> cnt = new HashMap<>();
        for (int x : nums) cnt.merge(x, 1, Integer::sum);
        List<Integer> res = new ArrayList<>();
        for (var e : cnt.entrySet()) if (e.getValue() > nums.length / 3) res.add(e.getKey());
        Collections.sort(res);
        return res;
    }

    // APPROACH 3: Boyer-Moore with two candidates
    static List<Integer> majorityElement(int[] nums) {
        int c1 = 0, c2 = 1, n1 = 0, n2 = 0;            // c1 != c2 initially
        for (int x : nums) {
            if (x == c1) n1++;
            else if (x == c2) n2++;
            else if (n1 == 0) { c1 = x; n1 = 1; }
            else if (n2 == 0) { c2 = x; n2 = 1; }
            else { n1--; n2--; }                       // cancel a triple of distinct values
        }
        n1 = n2 = 0;                                   // verify
        for (int x : nums) { if (x == c1) n1++; else if (x == c2) n2++; }
        List<Integer> res = new ArrayList<>();
        if (n1 > nums.length / 3) res.add(c1);
        if (n2 > nums.length / 3) res.add(c2);
        Collections.sort(res);
        return res;
    }

    public static void main(String[] args) {
        check("[3,2,3]", List.of(3), majorityElement(new int[]{3, 2, 3}));
        check("[1]", List.of(1), majorityElement(new int[]{1}));
        check("[1,2]", List.of(1, 2), majorityElement(new int[]{1, 2}));
        check("[1,1,1,3,3,2,2,2]", List.of(1, 2), majorityElement(new int[]{1, 1, 1, 3, 3, 2, 2, 2}));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 0, 3);
            List<Integer> want = majorityBrute(a);
            same("map " + Arrays.toString(a), want, majorityMap(a));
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
