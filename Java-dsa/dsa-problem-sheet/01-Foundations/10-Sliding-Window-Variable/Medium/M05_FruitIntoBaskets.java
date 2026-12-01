/*
 * ============================================================================
 *  MEDIUM 05 : FRUIT INTO BASKETS                             LeetCode #904
 *  https://leetcode.com/problems/fruit-into-baskets/
 *  Stage 1 · Pattern 10 · Sliding Window — Variable Size
 *  Run:  java M05_FruitIntoBaskets.java
 * ============================================================================
 *
 *  PROBLEM
 *    fruits[i] is the type of tree i. You have two baskets, each holding ONE type.
 *    Starting at any tree, pick one fruit per tree moving right; stop when a third
 *    type appears. Return the max fruits.
 *      [1,2,1] -> 3      [0,1,2,2] -> 3      [1,2,3,2,2] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Strip the story: longest subarray with AT MOST 2 DISTINCT values.
 *
 *      1 2 3 2 2
 *      [1 2] 3      3 makes 3 types -> drop from the left until 2 types remain
 *        [2 3 2 2]  length 4 ✓
 *
 *    State: count per type in the window + number of distinct types.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Translate the story into "at most 2 distinct" out loud.
 *    2. Brute: every start, extend while <= 2 types -> O(n^2).
 *    3. Window with counts; shrink while distinct > 2 -> O(n).
 *    4. Generalises to "at most k distinct" (LC 340) unchanged.
 *
 *  APPROACH 1 · BRUTE FORCE — extend from each start      Time O(n^2)  Space O(1)
 *  APPROACH 2 · AT-MOST-2-DISTINCT WINDOW (best)          Time O(n)    Space O(n) counts
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    A third type in [L, R] stays there for every longer window from L, so L
 *    moves forward and never back.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "From each tree walk right until a third type: O(n^2)."
 *    Window:"It's the longest subarray with at most two distinct values. I keep counts of
 *            types in the window; when there are three, I remove from the left until a
 *            count hits zero. O(n)."
 *
 *  EDGE CASES   one type only; all distinct -> 2; length 1.
 * ============================================================================
 */

import java.util.*;

public class M05_FruitIntoBaskets {

    static int totalFruitBrute(int[] f) {
        int best = 0;
        for (int L = 0; L < f.length; L++) {
            Set<Integer> types = new HashSet<>();
            for (int R = L; R < f.length; R++) {
                types.add(f[R]);
                if (types.size() > 2) break;
                best = Math.max(best, R - L + 1);
            }
        }
        return best;
    }

    static int totalFruit(int[] f) {
        int[] cnt = new int[Arrays.stream(f).max().orElse(0) + 1];   // count per fruit type
        int distinct = 0, best = 0;
        for (int L = 0, R = 0; R < f.length; R++) {
            if (cnt[f[R]]++ == 0) distinct++;
            while (distinct > 2) if (--cnt[f[L++]] == 0) distinct--;
            best = Math.max(best, R - L + 1);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[1,2,1]", 3, totalFruit(new int[]{1, 2, 1}));
        check("[0,1,2,2]", 3, totalFruit(new int[]{0, 1, 2, 2}));
        check("[1,2,3,2,2]", 4, totalFruit(new int[]{1, 2, 3, 2, 2}));
        check("[3,3,3,1,2,1,1,2,3,3,4]", 5, totalFruit(new int[]{3, 3, 3, 1, 2, 1, 1, 2, 3, 3, 4}));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 3);
            same(Arrays.toString(a), totalFruitBrute(a), totalFruit(a));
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
