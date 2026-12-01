/*
 * ============================================================================
 *  EASY 01 : CONTAINS DUPLICATE II                            LeetCode #219
 *  https://leetcode.com/problems/contains-duplicate-ii/
 *  Stage 1 · Pattern 10 · Sliding Window — Variable Size
 *  Run:  java E01_ContainsDuplicateII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is there i != j with nums[i] == nums[j] and |i - j| <= k?
 *      [1,2,3,1], k=3 -> true      [1,2,3,1,2,3], k=2 -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Only the last k elements matter for index i. Keep them in a set — a window
 *    of at most k values that slides with i:
 *
 *      k = 2:  [1 2] 3 1 2 3     3 not in {1,2}; add 3; drop 1 -> {2,3}
 *               1 [2 3] 1        1 not in {2,3}; add 1; drop 2 -> {3,1}
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each i, look back up to k positions -> O(n·k).
 *    2. HashMap value -> last index; check i - last <= k -> O(n), O(n) space.
 *    3. Sliding HashSet holding only the last k values -> O(n), O(k) space.
 *
 *  APPROACH 1 · BRUTE FORCE — look back k steps           Time O(n·k)  Space O(1)
 *  APPROACH 2 · LAST-INDEX HASHMAP                        Time O(n)    Space O(n)
 *  APPROACH 3 · SLIDING WINDOW SET OF SIZE k (best)       Time O(n)    Space O(min(n,k))
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The set answers "any equal value within the last k?" in O(1); the window
 *    keeps memory bounded by k.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "For each index compare with the previous k elements: O(n·k)."
 *    Map:    "Store each value's latest index; if the gap to the previous one is <= k,
 *             return true: O(n) time and space."
 *    Window: "Keep a set of the last k values. If the new value is already there it's a
 *             close duplicate; otherwise add it and remove the value that falls out of the
 *             window. O(n) time, O(k) space."
 *
 *  EDGE CASES   k = 0 -> always false; k >= n.
 * ============================================================================
 */

import java.util.*;

public class E01_ContainsDuplicateII {

    static boolean containsNearbyDuplicateBrute(int[] a, int k) {
        for (int i = 0; i < a.length; i++)
            for (int j = Math.max(0, i - k); j < i; j++) if (a[i] == a[j]) return true;
        return false;
    }

    static boolean containsNearbyDuplicateMap(int[] a, int k) {
        Map<Integer, Integer> last = new HashMap<>();
        for (int i = 0; i < a.length; i++) {
            Integer p = last.put(a[i], i);
            if (p != null && i - p <= k) return true;
        }
        return false;
    }

    static boolean containsNearbyDuplicate(int[] a, int k) {
        Set<Integer> window = new HashSet<>();
        for (int i = 0; i < a.length; i++) {
            if (!window.add(a[i])) return true;              // already in the last k
            if (window.size() > k) window.remove(a[i - k]);  // keep only the last k values
        }
        return false;
    }

    public static void main(String[] args) {
        check("[1,2,3,1] k=3", true, containsNearbyDuplicate(new int[]{1, 2, 3, 1}, 3));
        check("[1,0,1,1] k=1", true, containsNearbyDuplicate(new int[]{1, 0, 1, 1}, 1));
        check("[1,2,3,1,2,3] k=2", false, containsNearbyDuplicate(new int[]{1, 2, 3, 1, 2, 3}, 2));
        check("k=0", false, containsNearbyDuplicate(new int[]{1, 1}, 0));
        Random r = new Random(1);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 0, 5);
            int k = r.nextInt(5);
            boolean want = containsNearbyDuplicateBrute(a, k);
            same("map", want, containsNearbyDuplicateMap(a, k));
            same("window " + Arrays.toString(a) + " k=" + k, want, containsNearbyDuplicate(a, k));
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
