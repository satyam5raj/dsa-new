/*
 * ============================================================================
 *  MEDIUM 01 : FIND ALL DUPLICATES IN AN ARRAY                LeetCode #442
 *  https://leetcode.com/problems/find-all-duplicates-in-an-array/
 *  Stage 2 · Pattern 22 · Cyclic Sort
 *  Run:  java M01_FindAllDuplicates.java
 * ============================================================================
 *
 *  PROBLEM
 *    Values in 1..n, each appears once or twice. Return those that appear twice,
 *    in O(n) time and O(1) extra space.
 *      [4,3,2,7,8,2,3,1] -> [2,3]
 *
 *  HOW TO THINK ABOUT IT
 *    After cyclic sort, every value that is NOT at its home index is an extra copy:
 *
 *      [4 3 2 7 8 2 3 1] -> [1 2 3 4 3 2 7 8]
 *       index 4 holds 3, index 5 holds 2  -> duplicates 3 and 2
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. HashSet: the second time you see a value it's a duplicate -> O(n) space.
 *    2. Sort and compare neighbours -> O(n log n).
 *    3. Cyclic sort -> O(n), O(1). (Pattern 23 shows the sign-marking version.)
 *
 *  APPROACH 1 · BRUTE FORCE — HashSet                     Time O(n)        Space O(n)
 *  APPROACH 2 · SORT + NEIGHBOURS                         Time O(n log n)  Space O(1)*
 *  APPROACH 3 · CYCLIC SORT (best)                        Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The range 1..n lets the array index act as the set.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:    "Add values to a set; failed adds are duplicates: O(n) space."
 *    Cyclic: "Place every value at index v−1 when that slot doesn't already hold v. The
 *             values left out of place are the extra copies. O(n) time, O(1) extra."
 *
 *  EDGE CASES   no duplicates; every value duplicated; n = 1.
 * ============================================================================
 */

import java.util.*;

public class M01_FindAllDuplicates {

    static List<Integer> duplicatesSet(int[] a) {
        Set<Integer> seen = new HashSet<>();
        TreeSet<Integer> out = new TreeSet<>();
        for (int x : a) if (!seen.add(x)) out.add(x);
        return new ArrayList<>(out);
    }

    static List<Integer> duplicatesSort(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<Integer> out = new ArrayList<>();
        for (int i = 1; i < a.length; i++) if (a[i] == a[i - 1]) out.add(a[i]);
        return out;
    }

    static List<Integer> findDuplicates(int[] nums) {
        int[] a = nums.clone();
        int i = 0;
        while (i < a.length) {
            int home = a[i] - 1;
            if (a[i] != a[home]) { int t = a[i]; a[i] = a[home]; a[home] = t; } else i++;
        }
        List<Integer> out = new ArrayList<>();
        for (i = 0; i < a.length; i++) if (a[i] != i + 1) out.add(a[i]);
        Collections.sort(out);
        return out;
    }

    public static void main(String[] args) {
        check("[4,3,2,7,8,2,3,1]", List.of(2, 3), findDuplicates(new int[]{4, 3, 2, 7, 8, 2, 3, 1}));
        check("[1,1,2]", List.of(1), findDuplicates(new int[]{1, 1, 2}));
        check("[1]", List.of(), findDuplicates(new int[]{1}));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(10);
            List<Integer> v = new ArrayList<>();
            List<Integer> pool = new ArrayList<>();
            for (int x = 1; x <= n; x++) pool.add(x);
            Collections.shuffle(pool, r);
            for (int x : pool) { if (v.size() < n) v.add(x); if (v.size() < n && r.nextBoolean()) v.add(x); }   // each at most twice
            Collections.shuffle(v, r);
            int[] a = v.stream().mapToInt(Integer::intValue).toArray();
            List<Integer> want = duplicatesSet(a);
            same("sort", want, duplicatesSort(a));
            same("cyclic " + Arrays.toString(a), want, findDuplicates(a));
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
