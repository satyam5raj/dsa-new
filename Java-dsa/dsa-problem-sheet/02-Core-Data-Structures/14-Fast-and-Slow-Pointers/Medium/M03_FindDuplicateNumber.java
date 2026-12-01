/*
 * ============================================================================
 *  MEDIUM 03 : FIND THE DUPLICATE NUMBER                      LeetCode #287
 *  https://leetcode.com/problems/find-the-duplicate-number/
 *  Stage 2 · Pattern 14 · Fast and Slow Pointers
 *  Run:  java M03_FindDuplicateNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    n + 1 integers in [1, n]; exactly one value repeats (possibly many times).
 *    Find it WITHOUT modifying nums and with O(1) extra space.
 *      [1,3,4,2,2] -> 2        [3,1,3,4,2] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Treat i -> nums[i] as a "next pointer". Index 0 is the head (no value points
 *    to 0, since values are 1..n). Two indexes holding the same value point to the
 *    same node -> that node has two incoming edges -> it's the ENTRANCE of a cycle.
 *
 *      nums = [1,3,4,2,2]
 *      0 → 1 → 3 → 2 → 4 → 2 → 4 ...      entrance = 2 = the duplicate
 *                  ↑_______↓
 *
 *    Now it's LC 142 exactly.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Sort and look for equal neighbours -> modifies input (or O(n) copy).
 *    2. HashSet -> O(n) space.
 *    3. Binary search on the VALUE: count numbers <= mid; if count > mid, the
 *       duplicate is <= mid (pigeonhole) -> O(n log n), O(1), read-only.
 *    4. Floyd on i -> nums[i] -> O(n), O(1), read-only.
 *
 *  APPROACH 1 · BRUTE FORCE — HashSet                     Time O(n)        Space O(n)
 *  APPROACH 2 · BINARY SEARCH ON VALUE (pigeonhole)       Time O(n log n)  Space O(1)
 *  APPROACH 3 · FLOYD ON i -> nums[i] (best)              Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The constraints rule out sorting (modifies) and sets (memory). Seeing the
 *    array as a linked list turns "duplicate" into "cycle entrance".
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:    "First value seen twice: O(n) memory, which they don't allow."
 *    Binary: "If more than mid numbers are <= mid, the duplicate is in [1, mid]. Binary
 *             search the value range, counting each time: O(n log n), read-only."
 *    Floyd:  "Index 0 starts a path i → nums[i]. The duplicate value has two indexes
 *             pointing to it, so it's where the path enters a cycle. Floyd's two phases
 *             find that entrance in O(n) time and O(1) space without changing nums."
 *
 *  EDGE CASES   duplicate appears more than twice ([2,2,2,2,2]); duplicate is n.
 * ============================================================================
 */

import java.util.*;

public class M03_FindDuplicateNumber {

    static int findDuplicateSet(int[] nums) {
        Set<Integer> s = new HashSet<>();
        for (int x : nums) if (!s.add(x)) return x;
        return -1;
    }

    static int findDuplicateBinary(int[] nums) {
        int lo = 1, hi = nums.length - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1, cnt = 0;
            for (int x : nums) if (x <= mid) cnt++;
            if (cnt > mid) hi = mid; else lo = mid + 1;     // too many small numbers -> answer <= mid
        }
        return lo;
    }

    static int findDuplicate(int[] nums) {
        int slow = 0, fast = 0;
        do { slow = nums[slow]; fast = nums[nums[fast]]; } while (slow != fast);   // phase 1
        slow = 0;
        while (slow != fast) { slow = nums[slow]; fast = nums[fast]; }            // phase 2
        return slow;
    }

    public static void main(String[] args) {
        check("[1,3,4,2,2]", 2, findDuplicate(new int[]{1, 3, 4, 2, 2}));
        check("[3,1,3,4,2]", 3, findDuplicate(new int[]{3, 1, 3, 4, 2}));
        check("[2,2,2,2,2]", 2, findDuplicate(new int[]{2, 2, 2, 2, 2}));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(10), dup = 1 + r.nextInt(n);
            List<Integer> v = new ArrayList<>();
            for (int i = 1; i <= n; i++) v.add(i);
            v.add(dup);
            for (int k = r.nextInt(n); k > 0; k--) { int i = r.nextInt(v.size()); if (v.get(i) != dup) v.set(i, dup); }   // more copies
            Collections.shuffle(v, r);
            int[] a = v.stream().mapToInt(Integer::intValue).toArray();
            int want = findDuplicateSet(a);
            same("binary " + Arrays.toString(a), want, findDuplicateBinary(a));
            same("floyd " + Arrays.toString(a), want, findDuplicate(a));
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
