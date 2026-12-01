/*
 * ============================================================================
 *  MEDIUM 03 : LONGEST HAPPY STRING                           LeetCode #1405
 *  https://leetcode.com/problems/longest-happy-string/
 *  Stage 8 · Pattern 89 · Greedy with Heap
 *  Run:  java M03_LongestHappyString.java
 * ============================================================================
 *
 *  PROBLEM
 *    Use at most a 'a's, b 'b's, c 'c's to build the LONGEST string with no "aaa", "bbb" or "ccc".
 *    Return any longest one.
 *      a 1, b 1, c 7 -> "ccaccbcc" (length 8)        a 7, b 1, c 0 -> "aabaa" (length 5)
 *
 *  HOW TO THINK ABOUT IT
 *    Spend the most plentiful letter as fast as allowed, because it's the one that can get stuck. Each
 *    step: take the letter with the most remaining; if the string already ends with two of it, use the
 *    SECOND most plentiful letter once instead (a separator). If no letter can be used, stop.
 *
 *  APPROACH 1 · DFS OVER ALL STRINGS (max length)        exponential
 *  APPROACH 2 · MAX-HEAP GREEDY (best)                   Time O((a+b+c) log 3)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Greedy on the largest remaining count, because leftover copies of the most common letter are what
 *     end the string. If it would make three in a row, I insert the next most common letter once and then
 *     go back to the big one."
 *
 *  EDGE CASES   two counts zero -> at most 2 chars; all zero -> "".
 * ============================================================================
 */

import java.util.*;

public class M03_LongestHappyString {

    static int bruteLen(int[] cnt, int last, int run) {
        int best = 0;
        for (int c = 0; c < 3; c++) if (cnt[c] > 0 && !(c == last && run == 2)) {
            cnt[c]--; best = Math.max(best, 1 + bruteLen(cnt, c, c == last ? run + 1 : 1)); cnt[c]++;
        }
        return best;
    }

    static String longestDiverseString(int a, int b, int c) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> y[1] - x[1]);   // {letter, count}
        if (a > 0) pq.offer(new int[]{0, a});
        if (b > 0) pq.offer(new int[]{1, b});
        if (c > 0) pq.offer(new int[]{2, c});
        StringBuilder sb = new StringBuilder();
        while (!pq.isEmpty()) {
            int[] first = pq.poll();
            int n = sb.length();
            boolean blocked = n >= 2 && sb.charAt(n - 1) == 'a' + first[0] && sb.charAt(n - 2) == 'a' + first[0];
            if (!blocked) {
                sb.append((char) ('a' + first[0]));
                if (--first[1] > 0) pq.offer(first);
            } else {
                if (pq.isEmpty()) break;                                    // nothing to separate with
                int[] second = pq.poll();
                sb.append((char) ('a' + second[0]));
                if (--second[1] > 0) pq.offer(second);
                pq.offer(first);
            }
        }
        return sb.toString();
    }

    static boolean happy(String s, int a, int b, int c) {
        if (s.contains("aaa") || s.contains("bbb") || s.contains("ccc")) return false;
        int[] k = new int[3]; for (char ch : s.toCharArray()) k[ch - 'a']++;
        return k[0] <= a && k[1] <= b && k[2] <= c;
    }

    public static void main(String[] args) {
        check("example 1 length", 8, longestDiverseString(1, 1, 7).length());
        check("example 1 happy", true, happy(longestDiverseString(1, 1, 7), 1, 1, 7));
        check("example 2", "aabaa", longestDiverseString(7, 1, 0));
        Random r = new Random(408);
        for (int t = 0; t < 300; t++) {
            int a = r.nextInt(5), b = r.nextInt(5), c = r.nextInt(5);
            String got = longestDiverseString(a, b, c);
            same("happy", true, happy(got, a, b, c));
            same("longest", bruteLen(new int[]{a, b, c}, -1, 0), got.length());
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
