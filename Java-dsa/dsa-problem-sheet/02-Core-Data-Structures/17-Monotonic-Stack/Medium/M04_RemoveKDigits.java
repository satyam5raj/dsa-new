/*
 * ============================================================================
 *  MEDIUM 04 : REMOVE K DIGITS                                LeetCode #402
 *  https://leetcode.com/problems/remove-k-digits/
 *  Stage 2 · Pattern 17 · Monotonic Stack
 *  Run:  java M04_RemoveKDigits.java
 * ============================================================================
 *
 *  PROBLEM
 *    Remove k digits from num (a string) to make the smallest possible number.
 *    No leading zeros in the answer ("0" if empty).
 *      "1432219", k=3 -> "1219"      "10200", k=1 -> "200"      "10", k=2 -> "0"
 *
 *  HOW TO THINK ABOUT IT
 *    Leftmost digits matter most. Scanning left to right, if a digit is bigger than
 *    the next one, removing it makes the number smaller (a "peak"). Keep an
 *    INCREASING stack; a smaller digit pops bigger ones while removals remain:
 *
 *      1 4 3 2 2 1 9    k = 3
 *      1 -> [1]   4 -> [1,4]   3 < 4 pop (k=2) -> [1,3]   2 < 3 pop (k=1) -> [1,2]
 *      2 -> [1,2,2]   1 < 2 pop (k=0) -> [1,2,1]   9 -> [1,2,1,9]   -> "1219"
 *
 *    If k is left over (digits were increasing), remove from the END. Strip leading zeros.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute (exhaustive): try all C(n, k) choices -> exponential.
 *    2. Greedy one digit at a time: k times, remove the first digit that is bigger than
 *       its successor (or the last digit) -> O(n·k).
 *    3. Same greedy with a monotonic stack -> O(n).
 *
 *  APPROACH 1 · EXHAUSTIVE — all subsets of k removals    Time O(C(n,k) · n)
 *  APPROACH 2 · REMOVE ONE PEAK, k TIMES                  Time O(n·k)
 *  APPROACH 3 · MONOTONIC INCREASING STACK (best)         Time O(n)       Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The one-at-a-time greedy rescans from the start after each removal; the stack
 *    continues where it left off because everything before the top is already
 *    increasing and won't change.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Exhaustive:"Try every way to delete k digits: exponential."
 *    Peaks:     "Removing the first digit that is greater than the next gives the smallest
 *                number with one fewer digit; repeat k times: O(n·k)."
 *    Stack:     "Keep the kept digits increasing. When a smaller digit arrives and I still
 *                have removals, pop bigger digits. Remove any leftover k from the end, strip
 *                leading zeros, and return "0" if nothing remains. O(n)."
 *
 *  EDGE CASES   k == n -> "0"; leading zeros ("10200" -> "200"); increasing digits.
 * ============================================================================
 */

import java.util.*;

public class M04_RemoveKDigits {

    static String clean(String s) {
        int i = 0;
        while (i < s.length() - 1 && s.charAt(i) == '0') i++;
        return s.isEmpty() ? "0" : s.substring(i);
    }

    static String removeExhaustive(String num, int k) {
        int n = num.length();
        String best = null;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) != n - k) continue;              // mask = digits we KEEP
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) sb.append(num.charAt(i));
            String c = clean(sb.toString());
            if (best == null || c.length() < best.length() || (c.length() == best.length() && c.compareTo(best) < 0)) best = c;
        }
        return best;
    }

    static String removePeaks(String num, int k) {
        StringBuilder sb = new StringBuilder(num);
        for (int step = 0; step < k; step++) {
            int i = 0;
            while (i + 1 < sb.length() && sb.charAt(i) <= sb.charAt(i + 1)) i++;   // first peak (or the last digit)
            sb.deleteCharAt(i);
        }
        return clean(sb.toString());
    }

    static String removeKdigits(String num, int k) {
        StringBuilder st = new StringBuilder();                      // used as a stack of digits
        for (char c : num.toCharArray()) {
            while (k > 0 && st.length() > 0 && st.charAt(st.length() - 1) > c) { st.deleteCharAt(st.length() - 1); k--; }
            st.append(c);
        }
        st.setLength(st.length() - k);                               // leftover removals from the end
        return clean(st.toString());
    }

    public static void main(String[] args) {
        check("1432219 k=3", "1219", removeKdigits("1432219", 3));
        check("10200 k=1", "200", removeKdigits("10200", 1));
        check("10 k=2", "0", removeKdigits("10", 2));
        check("112 k=1", "11", removeKdigits("112", 1));
        Random r = new Random(6);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, 1 + r.nextInt(9), "0123456789");
            if (s.length() > 1 && s.charAt(0) == '0') s = "1" + s.substring(1);   // input has no leading zeros
            int k = r.nextInt(s.length() + 1);
            String want = removeExhaustive(s, k);
            same("peaks " + s + " k=" + k, want, removePeaks(s, k));
            same("stack " + s + " k=" + k, want, removeKdigits(s, k));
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
