/*
 * ============================================================================
 *  EASY 01 : NEXT GREATER ELEMENT I                           LeetCode #496
 *  https://leetcode.com/problems/next-greater-element-i/
 *  Stage 2 · Pattern 17 · Monotonic Stack
 *  Run:  java E01_NextGreaterElementI.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums1 is a subset of nums2 (all distinct). For each x in nums1, find the first
 *    element to the RIGHT of x in nums2 that is greater, or -1.
 *      nums1 = [4,1,2], nums2 = [1,3,4,2] -> [-1,3,-1]
 *
 *  HOW TO THINK ABOUT IT
 *    Compute the next greater element for EVERY value of nums2 once (monotonic
 *    stack), store it in a map, then answer nums1 by lookup.
 *
 *      nums2: 1 3 4 2
 *      1 -> push           stack [1]
 *      3 > 1 -> nge[1]=3   stack [3]
 *      4 > 3 -> nge[3]=4   stack [4]
 *      2 -> push           stack [4,2]   leftovers: nge = -1
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each x, find it in nums2 and scan right -> O(n·m).
 *    2. Monotonic decreasing stack over nums2 + HashMap -> O(n + m).
 *
 *  APPROACH 1 · BRUTE FORCE — find and scan right         Time O(n·m)   Space O(1)
 *  APPROACH 2 · MONOTONIC STACK + MAP (best)              Time O(n + m) Space O(m)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Every nums2 element is pushed and popped once; each query is then O(1).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each query value, locate it in nums2 and walk right to the first bigger
 *            value: O(n·m)."
 *    Stack: "One pass over nums2 with a decreasing stack: when a bigger value arrives, it
 *            is the next greater element of everything it pops. I record that in a map and
 *            answer nums1 with lookups. O(n + m)."
 *
 *  EDGE CASES   the last element of nums2; strictly decreasing nums2 (all -1).
 * ============================================================================
 */

import java.util.*;

public class E01_NextGreaterElementI {

    static int[] nextGreaterBrute(int[] nums1, int[] nums2) {
        int[] out = new int[nums1.length];
        for (int i = 0; i < nums1.length; i++) {
            int j = 0;
            while (nums2[j] != nums1[i]) j++;
            out[i] = -1;
            for (int k = j + 1; k < nums2.length; k++) if (nums2[k] > nums1[i]) { out[i] = nums2[k]; break; }
        }
        return out;
    }

    static int[] nextGreaterElement(int[] nums1, int[] nums2) {
        Map<Integer, Integer> nge = new HashMap<>();
        Deque<Integer> st = new ArrayDeque<>();                 // values, decreasing
        for (int x : nums2) {
            while (!st.isEmpty() && x > st.peek()) nge.put(st.pop(), x);
            st.push(x);
        }
        int[] out = new int[nums1.length];
        for (int i = 0; i < nums1.length; i++) out[i] = nge.getOrDefault(nums1[i], -1);
        return out;
    }

    public static void main(String[] args) {
        check("[4,1,2] in [1,3,4,2]", new int[]{-1, 3, -1}, nextGreaterElement(new int[]{4, 1, 2}, new int[]{1, 3, 4, 2}));
        check("[2,4] in [1,2,3,4]", new int[]{3, -1}, nextGreaterElement(new int[]{2, 4}, new int[]{1, 2, 3, 4}));
        Random r = new Random(1);
        for (int t = 0; t < 400; t++) {
            List<Integer> vals = new ArrayList<>();
            for (int v = 0; v < 15; v++) vals.add(v);
            Collections.shuffle(vals, r);
            int m = 1 + r.nextInt(8);
            int[] nums2 = vals.subList(0, m).stream().mapToInt(Integer::intValue).toArray();
            List<Integer> sub = new ArrayList<>(vals.subList(0, m));
            Collections.shuffle(sub, r);
            int[] nums1 = sub.subList(0, 1 + r.nextInt(m)).stream().mapToInt(Integer::intValue).toArray();
            same(Arrays.toString(nums1) + Arrays.toString(nums2), nextGreaterBrute(nums1, nums2), nextGreaterElement(nums1, nums2));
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
