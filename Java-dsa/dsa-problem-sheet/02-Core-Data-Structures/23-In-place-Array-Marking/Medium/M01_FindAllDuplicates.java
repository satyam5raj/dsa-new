/*
 * ============================================================================
 *  MEDIUM 01 : FIND ALL DUPLICATES  (sign marking)            LeetCode #442
 *  https://leetcode.com/problems/find-all-duplicates-in-an-array/
 *  Stage 2 · Pattern 23 · In-place Array Marking
 *  Run:  java M01_FindAllDuplicates.java
 *  Cyclic-sort version: 22-Cyclic-Sort/Medium/M01_FindAllDuplicates.java
 * ============================================================================
 *
 *  PROBLEM
 *    Values in 1..n, each appears once or twice. Return the ones appearing twice.
 *      [4,3,2,7,8,2,3,1] -> [2,3]
 *
 *  HOW TO THINK ABOUT IT
 *    Visit each |v|. If nums[|v|-1] is already NEGATIVE, v was seen before -> it's a
 *    duplicate. Otherwise negate it.
 *
 *      v=4 idx3 -> neg    v=3 idx2 -> neg    v=2 idx1 -> neg   v=7, v=8 -> neg
 *      v=2 idx1 already negative -> duplicate 2
 *      v=3 idx2 already negative -> duplicate 3
 *      v=1 idx0 -> neg
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. HashSet of seen values -> O(n) space.
 *    2. Sign marking with a single pass -> O(1) extra.
 *
 *  APPROACH 1 · BRUTE FORCE — HashSet                     Time O(n)  Space O(n)
 *  APPROACH 2 · SIGN MARKING (best)                       Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    One pass, no extra structure; the "seen once" flag lives in the sign.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:   "The second time a value shows up it's a duplicate: O(n) space."
 *    Signs: "nums[v−1] negative means v has been seen. For each |v|, if the slot is already
 *            negative I record v, otherwise I negate it. One pass, O(1) extra."
 *
 *  EDGE CASES   no duplicates; [1,1].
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

    static List<Integer> findDuplicates(int[] a) {
        List<Integer> out = new ArrayList<>();
        for (int x : a) {
            int v = Math.abs(x), i = v - 1;
            if (a[i] < 0) out.add(v);                       // already marked: second occurrence
            else a[i] = -a[i];
        }
        Collections.sort(out);
        return out;
    }

    public static void main(String[] args) {
        check("[4,3,2,7,8,2,3,1]", List.of(2, 3), findDuplicates(new int[]{4, 3, 2, 7, 8, 2, 3, 1}));
        check("[1,1,2]", List.of(1), findDuplicates(new int[]{1, 1, 2}));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(10);
            List<Integer> v = new ArrayList<>(), pool = new ArrayList<>();
            for (int x = 1; x <= n; x++) pool.add(x);
            Collections.shuffle(pool, r);
            for (int x : pool) { if (v.size() < n) v.add(x); if (v.size() < n && r.nextBoolean()) v.add(x); }
            Collections.shuffle(v, r);
            int[] a = v.stream().mapToInt(Integer::intValue).toArray();
            same(Arrays.toString(a), duplicatesSet(a), findDuplicates(a.clone()));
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
