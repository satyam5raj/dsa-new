/*
 * ============================================================================
 *  HARD 03 : STUDENT ATTENDANCE RECORD II                     LeetCode #552
 *  https://leetcode.com/problems/student-attendance-record-ii/
 *  Stage 9 · Pattern 104 · State Machine DP
 *  Run:  java H03_AttendanceRecordII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Records of length n over {'A' absent, 'L' late, 'P' present}. Eligible: fewer than 2 'A' in total AND
 *    never 3+ consecutive 'L'. Count eligible records mod 1e9+7. n <= 10^5.
 *      n 2 -> 8      n 1 -> 3      n 10101 -> 183236316
 *
 *  HOW TO THINK ABOUT IT
 *    The future only depends on (absences so far ∈ {0,1}, trailing L's ∈ {0,1,2}) -> 6 states.
 *      append 'P': (a, l) -> (a, 0)
 *      append 'L': (a, l) -> (a, l+1)  if l < 2
 *      append 'A': (0, l) -> (1, 0)
 *    Each step is a fixed linear map on the 6-vector -> also solvable by 6×6 MATRIX POWER in O(6^3 log n).
 *
 *  APPROACH 1 · ENUMERATE ALL 3^n STRINGS                Time O(3^n · n)
 *  APPROACH 2 · 6-STATE MACHINE (best)                   Time O(n · 6)  Space O(1)
 *  APPROACH 3 · 6×6 MATRIX EXPONENTIATION                Time O(216 log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "All the rules care about is how many A's I've used and how many L's are at the end. That's six
 *     states; each new character moves counts between them. Sum all states after n steps."
 *
 *  EDGE CASES   n = 1 -> 3; large n -> mod each step.
 * ============================================================================
 */

import java.util.*;

public class H03_AttendanceRecordII {

    static final int MOD = 1_000_000_007;

    static int brute(int n) {
        int cnt = 0; int total = (int) Math.pow(3, n);
        for (int code = 0; code < total; code++) {
            int x = code, a = 0, run = 0; boolean ok = true;
            for (int i = 0; i < n && ok; i++) { int c = x % 3; x /= 3; if (c == 0) { a++; run = 0; } else if (c == 1) { run++; if (run == 3) ok = false; } else run = 0; if (a >= 2) ok = false; }
            if (ok) cnt++;
        }
        return cnt;
    }

    static int checkRecord(int n) {
        long[][] dp = new long[2][3]; dp[0][0] = 1;                    // dp[a][l]
        for (int step = 0; step < n; step++) {
            long[][] nd = new long[2][3];
            for (int a = 0; a < 2; a++) for (int l = 0; l < 3; l++) {
                long v = dp[a][l]; if (v == 0) continue;
                nd[a][0] = (nd[a][0] + v) % MOD;                        // P
                if (l < 2) nd[a][l + 1] = (nd[a][l + 1] + v) % MOD;     // L
                if (a == 0) nd[1][0] = (nd[1][0] + v) % MOD;            // A
            }
            dp = nd;
        }
        long s = 0; for (long[] row : dp) for (long v : row) s += v;
        return (int) (s % MOD);
    }

    static int matrixPower(int n) {
        long[][] T = new long[6][6];                                    // state index = a*3 + l; T[to][from]
        for (int a = 0; a < 2; a++) for (int l = 0; l < 3; l++) {
            int from = a * 3 + l;
            T[a * 3][from]++;                                           // P
            if (l < 2) T[a * 3 + l + 1][from]++;                        // L
            if (a == 0) T[3][from]++;                                   // A
        }
        long[][] R = new long[6][6]; for (int i = 0; i < 6; i++) R[i][i] = 1;
        for (int e = n; e > 0; e >>= 1) { if ((e & 1) == 1) R = mul(R, T); T = mul(T, T); }
        long s = 0; for (int i = 0; i < 6; i++) s += R[i][0];           // start vector = state (0,0)
        return (int) (s % MOD);
    }
    private static long[][] mul(long[][] A, long[][] B) { long[][] C = new long[6][6]; for (int i = 0; i < 6; i++) for (int k = 0; k < 6; k++) if (A[i][k] != 0) for (int j = 0; j < 6; j++) C[i][j] = (C[i][j] + A[i][k] * B[k][j]) % MOD; return C; }

    public static void main(String[] args) {
        check("example 1", 8, checkRecord(2));
        check("example 2", 3, checkRecord(1));
        check("example 3", 183236316, checkRecord(10101));
        check("example 3 matrix", 183236316, matrixPower(10101));
        for (int n = 1; n <= 10; n++) { int want = brute(n); same("machine n=" + n, want, checkRecord(n)); same("matrix n=" + n, want, matrixPower(n)); }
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
