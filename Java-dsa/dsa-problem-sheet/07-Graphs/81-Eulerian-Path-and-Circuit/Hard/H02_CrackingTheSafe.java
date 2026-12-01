/*
 * ============================================================================
 *  HARD 02 : CRACKING THE SAFE                                LeetCode #753
 *  https://leetcode.com/problems/cracking-the-safe/
 *  Stage 7 · Pattern 81 · Eulerian Path and Circuit
 *  Run:  java H02_CrackingTheSafe.java
 * ============================================================================
 *
 *  PROBLEM
 *    Password = n digits, each in 0..k-1. The safe checks the LAST n typed digits after every
 *    keystroke. Return a SHORTEST string guaranteed to contain every possible password as a substring.
 *    (k^n ≤ 4096.)
 *      n 1, k 2 -> "10" (or "01")       n 2, k 2 -> "01100" (any valid of length 5)
 *
 *  HOW TO THINK ABOUT IT
 *    Minimum length = k^n + n - 1 (each new keystroke can create at most one new password).
 *    De Bruijn sequence: nodes = all (n-1)-digit strings, edges = n-digit passwords (node u + digit d
 *    goes to the last n-1 digits of u+d). Every password is exactly one edge, every node has
 *    in = out = k -> an Euler CIRCUIT exists; walking it types each password once.
 *    Hierholzer from "00..0" (n-1 zeros); append the digit of each edge when popping.
 *    Brute/standard alternative: DFS over passwords with backtracking (visited set) — usually finds
 *    it quickly but is exponential in the worst case.
 *
 *  APPROACH 1 · DFS + BACKTRACKING OVER PASSWORDS        exponential worst
 *  APPROACH 2 · EULER CIRCUIT ON THE DE BRUIJN GRAPH (best)   Time O(k^n · n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Make (n−1)-digit states nodes; typing digit d moves to the next state and 'uses' one password.
 *     Every node has k ins and k outs, so an Euler circuit covers every password exactly once, giving
 *     the minimal length k^n + n − 1. Hierholzer builds it."
 *
 *  EDGE CASES   n = 1 (nodes are the empty string: answer is all digits once); k = 1.
 * ============================================================================
 */

import java.util.*;

public class H02_CrackingTheSafe {

    static String backtracking(int n, int k) {
        int total = (int) Math.pow(k, n);
        StringBuilder sb = new StringBuilder("0".repeat(n));
        Set<String> seen = new HashSet<>(List.of(sb.toString()));
        dfs(sb, seen, n, k, total);
        return sb.toString();
    }
    private static boolean dfs(StringBuilder sb, Set<String> seen, int n, int k, int total) {
        if (seen.size() == total) return true;
        String suffix = sb.substring(sb.length() - n + 1);
        for (int d = 0; d < k; d++) {
            String pw = suffix + d;
            if (seen.add(pw)) { sb.append(d); if (dfs(sb, seen, n, k, total)) return true; sb.deleteCharAt(sb.length() - 1); seen.remove(pw); }
        }
        return false;
    }

    static String crackSafe(int n, int k) {
        if (n == 1) { StringBuilder sb = new StringBuilder(); for (int d = 0; d < k; d++) sb.append(d); return sb.toString(); }
        int nodes = (int) Math.pow(k, n - 1);                         // node = (n-1)-digit number in base k
        int[] next = new int[nodes];                                  // next digit to try per node
        Deque<int[]> st = new ArrayDeque<>();                         // {node, digit used to arrive}
        st.push(new int[]{0, -1});
        StringBuilder rev = new StringBuilder();
        while (!st.isEmpty()) {
            int[] top = st.peek(); int u = top[0];
            if (next[u] < k) { int d = next[u]++; st.push(new int[]{(u * k + d) % nodes, d}); }
            else { st.pop(); if (top[1] >= 0) rev.append(top[1]); }
        }
        return "0".repeat(n - 1) + rev.reverse();                    // start node digits + edge digits
    }

    static boolean valid(String s, int n, int k) {
        if (s.length() != (int) Math.pow(k, n) + n - 1) return false;
        Set<String> seen = new HashSet<>();
        for (int i = 0; i + n <= s.length(); i++) seen.add(s.substring(i, i + n));
        return seen.size() == (int) Math.pow(k, n);
    }

    public static void main(String[] args) {
        check("example 1 valid", true, valid(crackSafe(1, 2), 1, 2));
        check("example 2 valid", true, valid(crackSafe(2, 2), 2, 2));
        for (int n = 1; n <= 4; n++) for (int k = 1; k <= 10; k++) {
            if (Math.pow(k, n) > 4096) continue;
            same("euler n=" + n + " k=" + k, true, valid(crackSafe(n, k), n, k));
            if (Math.pow(k, n) <= 256) same("backtracking n=" + n + " k=" + k, true, valid(backtracking(n, k), n, k));
        }
        check("max size n=4 k=8", true, valid(crackSafe(4, 8), 4, 8));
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
