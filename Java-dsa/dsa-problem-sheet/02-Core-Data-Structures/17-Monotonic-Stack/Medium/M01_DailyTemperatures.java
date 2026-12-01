/*
 * ============================================================================
 *  MEDIUM 01 : DAILY TEMPERATURES                             LeetCode #739
 *  https://leetcode.com/problems/daily-temperatures/
 *  Stage 2 · Pattern 17 · Monotonic Stack
 *  Run:  java M01_DailyTemperatures.java
 * ============================================================================
 *
 *  PROBLEM
 *    answer[i] = days until a WARMER temperature after day i (0 if never).
 *      [73,74,75,71,69,72,76,73] -> [1,1,4,2,1,1,0,0]
 *
 *  HOW TO THINK ABOUT IT
 *    Next greater element, answering with the DISTANCE. Stack of day indexes with
 *    decreasing temperatures:
 *
 *      day 2 (75) waits; 71, 69 wait on top; day 5 (72) pops 69 (1 day) and 71 (2 days);
 *      day 6 (76) pops 72 (1) and 75 (4).
 *
 *    O(1)-extra variant: scan from the RIGHT and jump using answers already known:
 *      to find the next warmer day after i, try j = i+1; if t[j] <= t[i], jump to
 *      j + ans[j] (the next day warmer than j) instead of j+1.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each day scan forward -> O(n^2).
 *    2. Monotonic stack of indexes -> O(n).
 *    3. Backward jumps reusing answers -> O(n), no stack.
 *
 *  APPROACH 1 · BRUTE FORCE — scan forward                Time O(n^2)  Space O(1)
 *  APPROACH 2 · MONOTONIC STACK (best to explain)         Time O(n)    Space O(n)
 *  APPROACH 3 · BACKWARD JUMPS                            Time O(n)    Space O(1) extra
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The stack never revisits a day after it gets its answer. The jump version
 *    skips whole runs of colder days using answers computed earlier.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each day look ahead until a warmer one: O(n^2) for falling temperatures."
 *    Stack: "Days waiting for a warmer day sit on a stack with decreasing temperatures. A
 *            warmer day pops them and their answer is the index difference. O(n)."
 *    Jumps: "Going right to left, I find the next warmer day by jumping along ans[] chains
 *            instead of stepping one by one."
 *
 *  EDGE CASES   strictly decreasing (all 0); equal temperatures are NOT warmer.
 * ============================================================================
 */

import java.util.*;

public class M01_DailyTemperatures {

    static int[] dailyBrute(int[] t) {
        int[] ans = new int[t.length];
        for (int i = 0; i < t.length; i++)
            for (int j = i + 1; j < t.length; j++) if (t[j] > t[i]) { ans[i] = j - i; break; }
        return ans;
    }

    static int[] dailyTemperatures(int[] t) {
        int n = t.length;
        int[] ans = new int[n], st = new int[n];
        int top = 0;
        for (int i = 0; i < n; i++) {
            while (top > 0 && t[i] > t[st[top - 1]]) { int j = st[--top]; ans[j] = i - j; }
            st[top++] = i;
        }
        return ans;
    }

    static int[] dailyJumps(int[] t) {
        int n = t.length;
        int[] ans = new int[n];
        for (int i = n - 2; i >= 0; i--) {
            int j = i + 1;
            while (j < n && t[j] <= t[i]) j = ans[j] == 0 ? n : j + ans[j];   // jump to j's next warmer day
            if (j < n) ans[i] = j - i;
        }
        return ans;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{1, 1, 4, 2, 1, 1, 0, 0}, dailyTemperatures(new int[]{73, 74, 75, 71, 69, 72, 76, 73}));
        check("[30,40,50,60]", new int[]{1, 1, 1, 0}, dailyTemperatures(new int[]{30, 40, 50, 60}));
        check("[30,60,90]", new int[]{1, 1, 0}, dailyTemperatures(new int[]{30, 60, 90}));
        Random r = new Random(3);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 30, 40);
            int[] want = dailyBrute(a);
            same("stack", want, dailyTemperatures(a));
            same("jumps " + Arrays.toString(a), want, dailyJumps(a));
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
