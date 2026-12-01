/*
 * ============================================================================
 *  MEDIUM 03 : RESTORE IP ADDRESSES                           LeetCode #93
 *  https://leetcode.com/problems/restore-ip-addresses/
 *  Stage 4 · Pattern 38 · Backtracking with Constraints
 *  Run:  java M03_RestoreIPAddresses.java
 * ============================================================================
 *
 *  PROBLEM
 *    Insert 3 dots into a digit string to form all valid IPv4 addresses: 4 parts, each
 *    0..255, no leading zeros (except "0" itself).
 *      "25525511135" -> ["255.255.11.135","255.255.111.35"]      "0000" -> ["0.0.0.0"]
 *
 *  HOW TO THINK ABOUT IT
 *    Choose 4 parts of length 1..3. Constraints per part: no leading zero, value <= 255.
 *    Global constraint: the remaining characters must fit the remaining parts:
 *        partsLeft <= remainingChars <= 3 · partsLeft
 *    That length check kills most branches immediately.
 *
 *      "25525511135" (11 chars): first part must leave 8..9 chars for 3 parts -> "25"? leaves
 *      9 ✓, "255" leaves 8 ✓, "2" leaves 10 > 9 ✗ (pruned)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try every triple of cut positions (i < j < k) and validate the 4 parts.
 *    2. Backtracking part by part with value checks and the length bound.
 *
 *  APPROACH 1 · BRUTE FORCE — all 3-cut positions         Time O(n^3)   (n ≤ 20 -> fine, but blind)
 *  APPROACH 2 · BACKTRACKING + LENGTH PRUNING (best)      Time O(3^4) = O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each part has at most 3 lengths, so at most 81 branches, and the length bound
 *    rejects most of them before any parsing.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every placement of the three dots and check the four pieces."
 *    Back:  "Build parts one at a time, each 1–3 digits, rejecting leading zeros and values
 *            above 255, and skipping when the remaining digits can't fill the remaining parts
 *            (between 1 and 3 each)."
 *
 *  EDGE CASES   length < 4 or > 12 -> []; zeros ("010010"); "0000".
 * ============================================================================
 */

import java.util.*;

public class M03_RestoreIPAddresses {

    static boolean validPart(String p) { return !p.isEmpty() && p.length() <= 3 && (p.length() == 1 || p.charAt(0) != '0') && Integer.parseInt(p) <= 255; }

    static List<String> restoreBrute(String s) {
        List<String> res = new ArrayList<>();
        int n = s.length();
        for (int i = 1; i < n; i++)
            for (int j = i + 1; j < n; j++)
                for (int k = j + 1; k < n; k++) {
                    String a = s.substring(0, i), b = s.substring(i, j), c = s.substring(j, k), d = s.substring(k);
                    if (d.length() <= 3 && validPart(a) && validPart(b) && validPart(c) && validPart(d)) res.add(a + "." + b + "." + c + "." + d);
                }
        Collections.sort(res);
        return res;
    }

    static List<String> restoreIpAddresses(String s) {
        List<String> res = new ArrayList<>();
        dfs(s, 0, new ArrayList<>(), res);
        Collections.sort(res);
        return res;
    }
    private static void dfs(String s, int start, List<String> parts, List<String> res) {
        int left = 4 - parts.size(), remaining = s.length() - start;
        if (left == 0) { if (remaining == 0) res.add(String.join(".", parts)); return; }
        if (remaining < left || remaining > 3 * left) return;          // length pruning
        for (int len = 1; len <= 3 && start + len <= s.length(); len++) {
            String p = s.substring(start, start + len);
            if (!validPart(p)) break;                                   // leading zero / >255: longer is worse
            parts.add(p);
            dfs(s, start + len, parts, res);
            parts.remove(parts.size() - 1);
        }
    }

    public static void main(String[] args) {
        check("25525511135", List.of("255.255.11.135", "255.255.111.35"), restoreIpAddresses("25525511135"));
        check("0000", List.of("0.0.0.0"), restoreIpAddresses("0000"));
        check("101023", restoreBrute("101023"), restoreIpAddresses("101023"));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            String s = randString(r, 1 + r.nextInt(13), "0125");
            same(s, restoreBrute(s), restoreIpAddresses(s));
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
