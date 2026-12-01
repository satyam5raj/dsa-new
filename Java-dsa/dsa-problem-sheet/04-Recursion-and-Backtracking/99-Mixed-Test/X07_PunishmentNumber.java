/*
 * ============================================================================
 *  MIXED 07 : FIND THE PUNISHMENT NUMBER OF AN INTEGER        LeetCode #2698
 *  https://leetcode.com/problems/find-the-punishment-number-of-an-integer/
 *  Stage 4 · Mixed Test   ->  PATTERN: Backtracking partitions
 *  Run:  java X07_PunishmentNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sum of i*i over 1 ≤ i ≤ n (n ≤ 1000) such that the decimal digits of i*i can be
 *    cut into contiguous pieces whose integer values add up to i.
 *      n=10 -> 182   (1, 9: 81 = 8+1, 10: 100 = 10+0)      n=37 -> 1478  (+ 36: 1296 = 1+29+6)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Cut a digit string into pieces with a sum condition" -> partition backtracking
 *    (same skeleton as Palindrome Partitioning / Restore IP).
 *
 *  HOW TO THINK ABOUT IT
 *      can(digits "1296", target 36):
 *        take "1"   -> can("296", 35):  "2" -> can("96", 33) ✗ ... "29" -> can("6", 6) ✓
 *    Prune: if the piece's value already exceeds the remaining target, longer pieces are
 *    even bigger -> break.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all 2^(d-1) cut masks of the square's digits (d ≤ 7), sum the pieces.
 *    2. Backtracking with "remaining target" and the break prune.
 *    3. Precompute once: which i ≤ 1000 qualify (only 10–20 numbers), then answer any n
 *       by summing — useful if there are many queries.
 *
 *  APPROACH 1 · ALL CUT MASKS PER i                      Time O(n · d · 2^d)
 *  APPROACH 2 · BACKTRACKING WITH PRUNING (pattern)      Time O(n · 2^d) worst, pruned
 *  APPROACH 3 · PRECOMPUTED TABLE (best for many queries) O(1000 · ...) once, then O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each i, try every way of cutting i² into pieces and check the sum."
 *    Back:  "Recursively take the next piece's prefix value; subtract it from the target; stop
 *            extending a piece once its value exceeds what's left."
 *    Table: "Compute qualifying numbers once and keep a prefix sum of their squares."
 *
 *  EDGE CASES   pieces with leading zeros are allowed ("100" -> 10 + 0, also "1" + "00").
 * ============================================================================
 */

import java.util.*;

public class X07_PunishmentNumber {

    static boolean bruteOk(int i) {
        String s = String.valueOf(i * i);
        int d = s.length();
        for (int mask = 0; mask < (1 << (d - 1)); mask++) {
            long sum = 0; int start = 0;
            for (int g = 0; g < d; g++)
                if (g == d - 1 || (mask >> g & 1) == 1) { sum += Long.parseLong(s.substring(start, g + 1)); start = g + 1; }
            if (sum == i) return true;
        }
        return false;
    }
    static int brute(int n) { int t = 0; for (int i = 1; i <= n; i++) if (bruteOk(i)) t += i * i; return t; }

    static boolean can(String s, int start, int target) {
        if (start == s.length()) return target == 0;
        int val = 0;
        for (int end = start; end < s.length(); end++) {
            val = val * 10 + (s.charAt(end) - '0');
            if (val > target) break;                               // ✂ longer pieces are only bigger
            if (can(s, end + 1, target - val)) return true;
        }
        return false;
    }
    static int punishmentNumber(int n) { int t = 0; for (int i = 1; i <= n; i++) if (can(String.valueOf(i * i), 0, i)) t += i * i; return t; }

    static final int[] PREFIX = new int[1001];
    static {
        for (int i = 1; i <= 1000; i++) PREFIX[i] = PREFIX[i - 1] + (can(String.valueOf(i * i), 0, i) ? i * i : 0);
    }
    static int punishmentTable(int n) { return PREFIX[n]; }

    public static void main(String[] args) {
        check("n=10", 182, punishmentNumber(10));
        check("n=37", 1478, punishmentNumber(37));
        check("table n=37", 1478, punishmentTable(37));
        List<Integer> qual = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) if (PREFIX[i] != PREFIX[i - 1]) qual.add(i);
        System.out.println("  qualifying i <= 1000: " + qual);
        for (int n = 1; n <= 1000; n += 7) {
            int want = brute(n);
            same("backtrack n=" + n, want, punishmentNumber(n));
            same("table n=" + n, want, punishmentTable(n));
        }
        same("n=1000", brute(1000), punishmentTable(1000));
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
