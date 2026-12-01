/*
 * ============================================================================
 *  MEDIUM 02 : FIND THE DUPLICATE NUMBER  (revisited as cyclic sort)   LC #287
 *  https://leetcode.com/problems/find-the-duplicate-number/
 *  Stage 2 · Pattern 22 · Cyclic Sort
 *  Run:  java M02_FindDuplicate.java
 *  Full write-up (binary search + Floyd, read-only versions):
 *    02-Core-Data-Structures/14-Fast-and-Slow-Pointers/Medium/M03_FindDuplicateNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    n + 1 numbers in 1..n, exactly one value repeats. Find it.
 *    (The real problem forbids modifying nums — cyclic sort breaks that rule, which
 *     is exactly what you should say in an interview.)
 *
 *  HOW TO THINK ABOUT IT
 *    Try to send each value home (index v - 1). The moment you try to place v and
 *    its home ALREADY holds v, you've found the duplicate:
 *
 *      [3 1 3 4 2]
 *      i=0: 3 -> home 2 holds 3 already -> duplicate 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. HashSet -> O(n) space.
 *    2. Cyclic sort -> O(n), O(1) but MODIFIES the array.
 *    3. If modification is forbidden: Floyd's cycle detection (pattern 14).
 *
 *  APPROACH 1 · BRUTE FORCE — HashSet                     Time O(n)  Space O(n)
 *  APPROACH 2 · CYCLIC SORT                               Time O(n)  Space O(1), mutates
 *  APPROACH 3 · FLOYD ON i -> nums[i] (best, read-only)   Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:    "First value seen twice."
 *    Cyclic: "Swap values to their home index; finding the home already occupied by the same
 *             value means that value is duplicated. O(n), O(1) — but it changes the input."
 *    Floyd:  "Treat i → nums[i] as a linked list; the duplicate is the cycle entrance."
 *
 *  EDGE CASES   the duplicate appears many times; duplicate at index 0.
 * ============================================================================
 */

import java.util.*;

public class M02_FindDuplicate {

    static int duplicateSet(int[] a) { Set<Integer> s = new HashSet<>(); for (int x : a) if (!s.add(x)) return x; return -1; }

    static int duplicateCyclic(int[] nums) {
        int[] a = nums.clone();
        int i = 0;
        while (true) {
            int home = a[i] - 1;
            if (home == i) { i++; continue; }              // already home
            if (a[home] == a[i]) return a[i];              // home taken by the same value
            int t = a[i]; a[i] = a[home]; a[home] = t;
        }
    }

    static int duplicateFloyd(int[] a) {
        int slow = 0, fast = 0;
        do { slow = a[slow]; fast = a[a[fast]]; } while (slow != fast);
        slow = 0;
        while (slow != fast) { slow = a[slow]; fast = a[fast]; }
        return slow;
    }

    public static void main(String[] args) {
        check("[1,3,4,2,2]", 2, duplicateCyclic(new int[]{1, 3, 4, 2, 2}));
        check("[3,1,3,4,2]", 3, duplicateCyclic(new int[]{3, 1, 3, 4, 2}));
        Random r = new Random(5);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(10), dup = 1 + r.nextInt(n);
            List<Integer> v = new ArrayList<>();
            for (int x = 1; x <= n; x++) v.add(x);
            v.add(dup);
            for (int k = r.nextInt(n); k > 0; k--) { int i = r.nextInt(v.size()); if (v.get(i) != dup) v.set(i, dup); }
            Collections.shuffle(v, r);
            int[] a = v.stream().mapToInt(Integer::intValue).toArray();
            int want = duplicateSet(a);
            same("cyclic " + Arrays.toString(a), want, duplicateCyclic(a));
            same("floyd", want, duplicateFloyd(a));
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
